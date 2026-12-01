package com.niixlabs.aerial.api.rendering;

import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;

public final class CompiledChunkGeometry implements AutoCloseable {
    private final int chunkX;
    private final int chunkZ;
    private final int minY;
    private final int maxY;
    private final MeshData opaqueData;
    private final ByteBufferBuilder opaqueAllocator;
    private final MeshData translucentData;
    private final ByteBufferBuilder translucentAllocator;

    public CompiledChunkGeometry(
            int chunkX,
            int chunkZ,
            int minY,
            int maxY,
            MeshData opaqueData,
            ByteBufferBuilder opaqueAllocator,
            MeshData translucentData,
            ByteBufferBuilder translucentAllocator
    ) {
        this.chunkX = chunkX;
        this.chunkZ = chunkZ;
        this.minY = minY;
        this.maxY = maxY;
        this.opaqueData = opaqueData;
        this.opaqueAllocator = opaqueAllocator;
        this.translucentData = translucentData;
        this.translucentAllocator = translucentAllocator;
    }

    public int chunkX() {
        return chunkX;
    }

    public int chunkZ() {
        return chunkZ;
    }

    public int minY() {
        return minY;
    }

    public int maxY() {
        return maxY;
    }

    public MeshData opaqueData() {
        return opaqueData;
    }

    public ByteBufferBuilder opaqueAllocator() {
        return opaqueAllocator;
    }

    public MeshData translucentData() {
        return translucentData;
    }

    public ByteBufferBuilder translucentAllocator() {
        return translucentAllocator;
    }

    @Override
    public void close() {
        if (opaqueData != null) {
            opaqueData.close();
        }
        if (opaqueAllocator != null) {
            opaqueAllocator.close();
        }
        if (translucentData != null) {
            translucentData.close();
        }
        if (translucentAllocator != null) {
            translucentAllocator.close();
        }
    }
}