package com.niixlabs.aerial.api.rendering;

import com.mojang.blaze3d.vertex.VertexBuffer;

public final class ChunkMesh implements AutoCloseable {
    private final int chunkX;
    private final int chunkZ;
    private final int minY;
    private final int maxY;
    private final VertexBuffer opaqueBuffer;
    private final VertexBuffer translucentBuffer;

    public ChunkMesh(
            int chunkX,
            int chunkZ,
            int minY,
            int maxY,
            VertexBuffer opaqueBuffer,
            VertexBuffer translucentBuffer
    ) {
        this.chunkX = chunkX;
        this.chunkZ = chunkZ;
        this.minY = minY;
        this.maxY = maxY;
        this.opaqueBuffer = opaqueBuffer;
        this.translucentBuffer = translucentBuffer;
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

    public VertexBuffer opaqueBuffer() {
        return opaqueBuffer;
    }

    public VertexBuffer translucentBuffer() {
        return translucentBuffer;
    }

    @Override
    public void close() {
        if (opaqueBuffer != null) {
            opaqueBuffer.close();
        }
        if (translucentBuffer != null) {
            translucentBuffer.close();
        }
    }
}