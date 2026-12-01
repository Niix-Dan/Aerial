package com.niixlabs.aerial.core.chunk;

import com.mojang.serialization.Dynamic;
import com.niixlabs.aerial.api.chunk.PlayerAnchorResolver;
import com.niixlabs.aerial.api.chunk.SessionAnchor;
import com.niixlabs.aerial.api.config.GeneralConfigView;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;

public final class SavedPlayerAnchorResolver implements PlayerAnchorResolver {
    private final GeneralConfigView generalConfig;

    public SavedPlayerAnchorResolver(GeneralConfigView generalConfig) {
        this.generalConfig = generalConfig;
    }

    @Override
    public SessionAnchor resolve(MinecraftServer server) {
        ServerLevel overworld = server.overworld();
        BlockPos spawnPos = overworld.getSharedSpawnPos();
        CompoundTag playerTag = server.getWorldData().getLoadedPlayerTag();
        if (playerTag == null || !playerTag.contains("Pos", Tag.TAG_LIST)) {
            return SessionAnchor.of(
                    Level.OVERWORLD,
                    spawnPos.getX() + 0.5,
                    spawnPos.getY(),
                    spawnPos.getZ() + 0.5,
                    overworld.dimensionType().hasCeiling(),
                    generalConfig.enableCeilingCutaway(),
                    generalConfig.ceilingCutawayOffset()
            );
        }

        ListTag posList = playerTag.getList("Pos", Tag.TAG_DOUBLE);
        if (posList.size() < 3) {
            return SessionAnchor.of(
                    Level.OVERWORLD,
                    spawnPos.getX() + 0.5,
                    spawnPos.getY(),
                    spawnPos.getZ() + 0.5,
                    overworld.dimensionType().hasCeiling(),
                    generalConfig.enableCeilingCutaway(),
                    generalConfig.ceilingCutawayOffset()
            );
        }

        ResourceKey<Level> dimension = Level.OVERWORLD;
        if (playerTag.contains("Dimension")) {
            dimension = DimensionType.parseLegacy(
                    new Dynamic<>(NbtOps.INSTANCE, playerTag.get("Dimension"))
            ).result().orElse(Level.OVERWORLD);
        }

        ServerLevel targetLevel = server.getLevel(dimension);
        if (targetLevel == null) {
            targetLevel = overworld;
            dimension = Level.OVERWORLD;
        }

        return SessionAnchor.of(
                dimension,
                posList.getDouble(0),
                posList.getDouble(1),
                posList.getDouble(2),
                targetLevel.dimensionType().hasCeiling(),
                generalConfig.enableCeilingCutaway(),
                generalConfig.ceilingCutawayOffset()
        );
    }
}