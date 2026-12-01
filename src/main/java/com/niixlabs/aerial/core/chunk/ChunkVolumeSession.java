package com.niixlabs.aerial.core.chunk;

import com.niixlabs.aerial.api.chunk.ChunkVolumeSink;
import com.niixlabs.aerial.api.chunk.ChunkVolumeSnapshot;
import com.niixlabs.aerial.api.chunk.ChunkVolumeSource;
import com.niixlabs.aerial.api.chunk.SessionAnchor;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

public final class ChunkVolumeSession implements ChunkVolumeSink, ChunkVolumeSource {
    private static final int REANCHOR_CLEAR_CHUNK_DISTANCE = 16;
    private static final SessionAnchor DEFAULT_ANCHOR =
            SessionAnchor.of(Level.OVERWORLD, 0.5, 72.0, 0.5, false);

    private final AtomicBoolean active = new AtomicBoolean(false);
    private final AtomicReference<SessionAnchor> anchor = new AtomicReference<>(DEFAULT_ANCHOR);
    private final ConcurrentHashMap<Long, ChunkVolumeSnapshot> snapshots = new ConcurrentHashMap<>();
    private final Set<Long> queuedKeys = ConcurrentHashMap.newKeySet();
    private final ConcurrentLinkedQueue<Long> dirtyQueue = new ConcurrentLinkedQueue<>();

    @Override
    public boolean isActive() {
        return active.get();
    }

    @Override
    public SessionAnchor getAnchor() {
        return anchor.get();
    }

    @Override
    public void begin(SessionAnchor newAnchor) {
        active.set(true);
        anchor.set(newAnchor);
        snapshots.clear();
        queuedKeys.clear();
        dirtyQueue.clear();
    }

    @Override
    public void beginIfInactive(SessionAnchor newAnchor) {
        if (active.compareAndSet(false, true)) {
            anchor.set(newAnchor);
            snapshots.clear();
            queuedKeys.clear();
            dirtyQueue.clear();
        }
    }

    @Override
    public void updateAnchor(SessionAnchor newAnchor) {
        SessionAnchor previous = anchor.getAndSet(newAnchor);
        boolean dimensionChanged = !previous.dimension().equals(newAnchor.dimension());
        boolean cutawayChanged = previous.ceilingCutaway() != newAnchor.ceilingCutaway()
                || Math.abs(previous.ceilingCutoffY() - newAnchor.ceilingCutoffY()) > 4;
        boolean movedFar = previous.chunkPos().getChessboardDistance(newAnchor.chunkPos()) > REANCHOR_CLEAR_CHUNK_DISTANCE;
        if (dimensionChanged || cutawayChanged || movedFar) {
            snapshots.clear();
            queuedKeys.clear();
            dirtyQueue.clear();
        }
    }

    @Override
    public void publish(ChunkVolumeSnapshot snapshot) {
        if (!active.get()) {
            return;
        }
        long key = ChunkPos.asLong(snapshot.chunkX(), snapshot.chunkZ());
        boolean[] flags = new boolean[2];
        snapshots.compute(key, (k, existing) -> {
            if (existing != null && snapshot.statusIndex() < existing.statusIndex()) {
                return existing;
            }
            flags[0] = true;
            flags[1] = existing == null;
            return snapshot;
        });
        if (flags[0]) {
            enqueueKey(key);
            if (flags[1]) {
                enqueueIfPresent(snapshot.chunkX() + 1, snapshot.chunkZ());
                enqueueIfPresent(snapshot.chunkX() - 1, snapshot.chunkZ());
                enqueueIfPresent(snapshot.chunkX(), snapshot.chunkZ() + 1);
                enqueueIfPresent(snapshot.chunkX(), snapshot.chunkZ() - 1);
            }
        }
    }

    @Override
    public void end() {
        active.set(false);
    }

    @Override
    public List<ChunkVolumeSnapshot> pollDirtyChunks(int maxBatch) {
        List<ChunkVolumeSnapshot> result = new ArrayList<>();
        for (int i = 0; i < maxBatch; i++) {
            Long key = dirtyQueue.poll();
            if (key == null) {
                break;
            }
            queuedKeys.remove(key);
            ChunkVolumeSnapshot snapshot = snapshots.get(key);
            if (snapshot != null) {
                result.add(snapshot);
            }
        }
        return result;
    }

    @Override
    public ChunkVolumeSnapshot findSnapshot(int chunkX, int chunkZ) {
        return snapshots.get(ChunkPos.asLong(chunkX, chunkZ));
    }

    @Override
    public int getCapturedChunkCount() {
        return snapshots.size();
    }

    @Override
    public void clear() {
        active.set(false);
        dirtyQueue.clear();
        queuedKeys.clear();
        snapshots.clear();
    }

    private void enqueueIfPresent(int chunkX, int chunkZ) {
        long neighborKey = ChunkPos.asLong(chunkX, chunkZ);
        if (snapshots.containsKey(neighborKey)) {
            enqueueKey(neighborKey);
        }
    }

    private void enqueueKey(long key) {
        if (queuedKeys.add(key)) {
            dirtyQueue.offer(key);
        }
    }
}