package com.topdownloading.client.rendering;

import com.topdownloading.api.chunk.ChunkVolumeSnapshot;
import com.topdownloading.api.chunk.ChunkVolumeSource;
import com.topdownloading.api.rendering.AsyncMeshPipeline;
import com.topdownloading.api.rendering.ChunkGeometryCompiler;
import com.topdownloading.api.rendering.CompiledChunkGeometry;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.world.level.ChunkPos;

public final class ThreadedChunkMeshPipeline implements AsyncMeshPipeline {
    private static final int MAX_PENDING_TASKS = 48;

    private final ChunkGeometryCompiler compiler;
    private final ExecutorService executor;
    private final ConcurrentLinkedQueue<CompiledChunkGeometry> completedQueue = new ConcurrentLinkedQueue<>();
    private final Set<Long> inFlightKeys = ConcurrentHashMap.newKeySet();
    private final AtomicInteger pendingTasks = new AtomicInteger(0);
    private final AtomicInteger generationEpoch = new AtomicInteger(0);

    public ThreadedChunkMeshPipeline(ChunkGeometryCompiler compiler) {
        this.compiler = compiler;
        int workers = Math.max(2, Math.min(4, Runtime.getRuntime().availableProcessors() / 2));
        AtomicInteger threadIndex = new AtomicInteger(1);
        this.executor = Executors.newFixedThreadPool(workers, runnable -> {
            Thread thread = new Thread(runnable, "topdownloading-mesh-" + threadIndex.getAndIncrement());
            thread.setDaemon(true);
            thread.setPriority(Thread.NORM_PRIORITY - 1);
            return thread;
        });
    }

    @Override
    public void pumpDirtyChunks(ChunkVolumeSource source, int maxDispatch) {
        int availableSlots = MAX_PENDING_TASKS - pendingTasks.get();
        if (availableSlots <= 0) {
            return;
        }
        int dispatchCount = Math.min(maxDispatch, availableSlots);
        int epoch = generationEpoch.get();

        for (ChunkVolumeSnapshot snapshot : source.pollDirtyChunks(dispatchCount)) {
            long key = ChunkPos.asLong(snapshot.chunkX(), snapshot.chunkZ());
            if (!inFlightKeys.add(key)) {
                continue;
            }
            pendingTasks.incrementAndGet();
            executor.execute(() -> compileTask(snapshot, source, key, epoch));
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
        inFlightKeys.clear();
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
            completedQueue.offer(geometry);
        } catch (Throwable ignored) {
        } finally {
            inFlightKeys.remove(key);
            pendingTasks.decrementAndGet();
        }
    }

    private void drainCompleted() {
        CompiledChunkGeometry stale;
        while ((stale = completedQueue.poll()) != null) {
            stale.close();
        }
    }
}