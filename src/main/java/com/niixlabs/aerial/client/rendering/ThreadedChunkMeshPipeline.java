package com.niixlabs.aerial.client.rendering;

import com.mojang.logging.LogUtils;
import com.niixlabs.aerial.api.chunk.ChunkVolumeSnapshot;
import com.niixlabs.aerial.api.chunk.ChunkVolumeSource;
import com.niixlabs.aerial.api.rendering.AsyncMeshPipeline;
import com.niixlabs.aerial.api.rendering.ChunkGeometryCompiler;
import com.niixlabs.aerial.api.rendering.CompiledChunkGeometry;
import net.minecraft.world.level.ChunkPos;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public final class ThreadedChunkMeshPipeline implements AsyncMeshPipeline {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int MAX_PENDING_TASKS = 48;
    private static final int MAX_COMPILE_ATTEMPTS = 3;

    private final ChunkGeometryCompiler compiler;
    private final ExecutorService executor;
    private final ConcurrentLinkedQueue<CompiledChunkGeometry> completedQueue = new ConcurrentLinkedQueue<>();
    private final ConcurrentHashMap<Long, Integer> inFlightEpochs = new ConcurrentHashMap<>();
    private final Set<Long> deferredKeys = ConcurrentHashMap.newKeySet();
    private final ConcurrentLinkedQueue<Long> deferredQueue = new ConcurrentLinkedQueue<>();
    private final ConcurrentHashMap<Long, Integer> failedAttempts = new ConcurrentHashMap<>();
    private final AtomicInteger pendingTasks = new AtomicInteger(0);
    private final AtomicInteger generationEpoch = new AtomicInteger(0);

    public ThreadedChunkMeshPipeline(ChunkGeometryCompiler compiler) {
        this.compiler = compiler;
        int workers = Math.max(2, Math.min(4, Runtime.getRuntime().availableProcessors() / 2));
        AtomicInteger threadIndex = new AtomicInteger(1);
        this.executor = Executors.newFixedThreadPool(workers, runnable -> {
            Thread thread = new Thread(runnable, "aerial-mesh-" + threadIndex.getAndIncrement());
            thread.setDaemon(true);
            thread.setPriority(Thread.NORM_PRIORITY - 1);
            return thread;
        });
    }

    @Override
    public void pumpDirtyChunks(ChunkVolumeSource source, int maxDispatch) {
        int availableSlots = MAX_PENDING_TASKS - pendingTasks.get();
        int dispatchBudget = Math.min(maxDispatch, availableSlots);
        if (dispatchBudget <= 0) {
            return;
        }
        int epoch = generationEpoch.get();
        int dispatched = 0;

        for (ChunkVolumeSnapshot snapshot : source.pollDirtyChunks(dispatchBudget)) {
            long key = ChunkPos.asLong(snapshot.chunkX(), snapshot.chunkZ());
            if (dispatch(snapshot, source, key, epoch)) {
                dispatched++;
            }
        }

        int deferredToCheck = deferredQueue.size();
        while (dispatched < dispatchBudget && deferredToCheck-- > 0) {
            Long key = deferredQueue.poll();
            if (key == null) {
                break;
            }
            deferredKeys.remove(key);
            ChunkVolumeSnapshot snapshot = source.findSnapshot(ChunkPos.getX(key), ChunkPos.getZ(key));
            if (snapshot != null && dispatch(snapshot, source, key, epoch)) {
                dispatched++;
            }
        }
    }

    @Override
    public List<CompiledChunkGeometry> pollCompleted(int maxBatch) {
        List<CompiledChunkGeometry> batch = new ArrayList<>();
        for (int i = 0; i < maxBatch; i++) {
            CompiledChunkGeometry next = completedQueue.poll();
            if (next == null) {
                break;
            }
            batch.add(next);
        }
        return batch;
    }

    @Override
    public void reset() {
        generationEpoch.incrementAndGet();
        inFlightEpochs.clear();
        deferredKeys.clear();
        deferredQueue.clear();
        failedAttempts.clear();
        drainCompleted();
    }

    @Override
    public void close() {
        reset();
        executor.shutdownNow();
        drainCompleted();
    }

    private void compileTask(ChunkVolumeSnapshot snapshot, ChunkVolumeSource source, long key, int epoch) {
        try {
            if (epoch != generationEpoch.get()) {
                return;
            }
            CompiledChunkGeometry geometry = compiler.compile(snapshot, source);
            if (epoch != generationEpoch.get()) {
                geometry.close();
                return;
            }
            failedAttempts.remove(key);
            completedQueue.offer(geometry);
        } catch (RuntimeException exception) {
            if (epoch != generationEpoch.get()) {
                return;
            }
            int attempts = failedAttempts.merge(key, 1, Integer::sum);
            if (attempts < MAX_COMPILE_ATTEMPTS && epoch == generationEpoch.get()) {
                LOGGER.warn(
                        "Failed to compile chunk ({}, {}) on attempt {}/{}",
                        snapshot.chunkX(),
                        snapshot.chunkZ(),
                        attempts,
                        MAX_COMPILE_ATTEMPTS,
                        exception
                );
                defer(key);
            } else {
                failedAttempts.remove(key);
                LOGGER.error(
                        "Giving up compiling chunk ({}, {}) after {} attempts",
                        snapshot.chunkX(),
                        snapshot.chunkZ(),
                        attempts,
                        exception
                );
            }
        } finally {
            inFlightEpochs.remove(key, epoch);
            pendingTasks.decrementAndGet();
        }
    }

    private boolean dispatch(ChunkVolumeSnapshot snapshot, ChunkVolumeSource source, long key, int epoch) {
        if (inFlightEpochs.putIfAbsent(key, epoch) != null) {
            defer(key);
            return false;
        }
        pendingTasks.incrementAndGet();
        executor.execute(() -> compileTask(snapshot, source, key, epoch));
        return true;
    }

    private void defer(long key) {
        if (deferredKeys.add(key)) {
            deferredQueue.offer(key);
        }
    }

    private void drainCompleted() {
        CompiledChunkGeometry stale;
        while ((stale = completedQueue.poll()) != null) {
            stale.close();
        }
    }
}