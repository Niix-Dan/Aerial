package com.niixlabs.aerial.client.hud;

import com.niixlabs.aerial.api.hud.GenerationStageProgress;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.status.ChunkStatus;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ChunkGenerationProgressTracker {
    private static final List<Stage> STAGES = List.of(
            new Stage("hud.aerial.stage.structure_starts", ChunkStatus.STRUCTURE_STARTS),
            new Stage("hud.aerial.stage.structure_references", ChunkStatus.STRUCTURE_REFERENCES),
            new Stage("hud.aerial.stage.biomes", ChunkStatus.BIOMES),
            new Stage("hud.aerial.stage.noise", ChunkStatus.NOISE),
            new Stage("hud.aerial.stage.surface", ChunkStatus.SURFACE),
            new Stage("hud.aerial.stage.carvers", ChunkStatus.CARVERS),
            new Stage("hud.aerial.stage.features", ChunkStatus.FEATURES),
            new Stage("hud.aerial.stage.initialize_light", ChunkStatus.INITIALIZE_LIGHT),
            new Stage("hud.aerial.stage.light", ChunkStatus.LIGHT),
            new Stage("hud.aerial.stage.spawn", ChunkStatus.SPAWN),
            new Stage("hud.aerial.stage.full", ChunkStatus.FULL)
    );

    private static final Map<Long, ChunkStatus> CHUNK_STATUSES = new HashMap<>();
    private static Object activeListener;
    private static int totalChunks;

    private ChunkGenerationProgressTracker() {
    }

    public static synchronized void begin(Object listener, int fullDiameter) {
        CHUNK_STATUSES.clear();
        activeListener = listener;
        int diameter = Math.max(0, fullDiameter);
        totalChunks = diameter * diameter;
    }

    public static synchronized void clear() {
        CHUNK_STATUSES.clear();
        activeListener = null;
        totalChunks = 0;
    }

    public static synchronized boolean end(Object listener) {
        if (activeListener == listener) {
            activeListener = null;
            return true;
        }
        return false;
    }

    public static synchronized void update(Object listener, ChunkPos pos, ChunkStatus status, int fullDiameter) {
        if (listener != activeListener) {
            return;
        }
        int diameter = Math.max(0, fullDiameter);
        totalChunks = diameter * diameter;
        long key = pos.toLong();
        if (status == null) {
            CHUNK_STATUSES.remove(key);
        } else {
            CHUNK_STATUSES.put(key, status);
        }
    }

    public static synchronized List<GenerationStageProgress> snapshot() {
        int total = totalChunks;
        if (total == 0 || CHUNK_STATUSES.isEmpty()) {
            return List.of();
        }

        List<ChunkStatus> chunkStatuses = new ArrayList<>(CHUNK_STATUSES.values());
        int[] completed = new int[STAGES.size()];
        for (int i = 0; i < STAGES.size(); i++) {
            ChunkStatus target = STAGES.get(i).status();
            for (ChunkStatus chunkStatus : chunkStatuses) {
                if (chunkStatus.isOrAfter(target)) {
                    completed[i]++;
                }
            }
        }

        List<GenerationStageProgress> result = new ArrayList<>(STAGES.size());
        for (int i = 0; i < STAGES.size(); i++) {
            result.add(new GenerationStageProgress(
                    STAGES.get(i).labelKey(),
                    Math.min(completed[i], total),
                    total
            ));
        }
        return List.copyOf(result);
    }

    private record Stage(String labelKey, ChunkStatus status) {
    }
}
