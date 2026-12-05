package com.niixlabs.aerial.client.rendering;

import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.niixlabs.aerial.api.camera.WorldCamera3D;
import com.niixlabs.aerial.api.chunk.SessionAnchor;
import com.niixlabs.aerial.api.config.RenderingConfigView;
import com.niixlabs.aerial.api.rendering.ChunkMesh;
import com.niixlabs.aerial.api.rendering.CompiledChunkGeometry;
import com.niixlabs.aerial.api.rendering.WorldViewportRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import org.joml.FrustumIntersection;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public final class MinecraftWorldViewportRenderer implements WorldViewportRenderer {
    private static final float NEAR_PLANE = 0.5f;

    private final RenderingConfigView config;
    private final Map<Long, ChunkMesh> meshes = new HashMap<>();
    private final List<ChunkMesh> visibleMeshes = new ArrayList<>();
    private final List<ChunkMesh> translucentMeshes = new ArrayList<>();
    private final Matrix4f projectionMatrix = new Matrix4f();
    private final Matrix4f viewMatrix = new Matrix4f();
    private final Matrix4f viewProjectionMatrix = new Matrix4f();
    private final Matrix4f chunkModelView = new Matrix4f();
    private final FrustumIntersection frustum = new FrustumIntersection();
    private ResourceLocation whiteLightmapLocation;
    private TextureTarget offscreenTarget;

    public MinecraftWorldViewportRenderer(RenderingConfigView config) {
        this.config = config;
    }

    @Override
    public void uploadGeometry(CompiledChunkGeometry geometry) {
        VertexBuffer opaqueVbo = uploadAndRelease(geometry.opaqueData(), geometry.opaqueAllocator());
        VertexBuffer translucentVbo = uploadAndRelease(geometry.translucentData(), geometry.translucentAllocator());
        ChunkMesh mesh = new ChunkMesh(
                geometry.chunkX(),
                geometry.chunkZ(),
                geometry.minY(),
                geometry.maxY(),
                opaqueVbo,
                translucentVbo
        );

        long key = ChunkPos.asLong(mesh.chunkX(), mesh.chunkZ());
        ChunkMesh previous = meshes.put(key, mesh);
        if (previous != null) {
            previous.close();
        }
    }

    @Override
    public void render(SessionAnchor anchor, WorldCamera3D camera) {
        Window window = Minecraft.getInstance().getWindow();
        float aspect = (float) window.getWidth() / Math.max(1.0f, (float) window.getHeight());
        renderScene(anchor, camera, aspect);
    }

    public void renderPreviewRegion(
            GuiGraphics guiGraphics,
            int x,
            int y,
            int width,
            int height,
            SessionAnchor anchor,
            WorldCamera3D camera,
            float alpha
    ) {
        if (width <= 0 || height <= 0 || alpha <= 0.001f) {
            return;
        }

        Window window = Minecraft.getInstance().getWindow();
        double guiScale = window.getGuiScale();
        int targetWidth = Math.max(1, (int) Math.ceil(width * guiScale));
        int targetHeight = Math.max(1, (int) Math.ceil(height * guiScale));
        ensureOffscreenTarget(targetWidth, targetHeight);
        offscreenTarget.bindWrite(true);
        try {
            renderScene(anchor, camera, (float) targetWidth / targetHeight);
        } finally {
            Minecraft.getInstance().getMainRenderTarget().bindWrite(true);
        }
        blitOffscreen(guiGraphics, x, y, width, height, alpha);
    }

    private void renderScene(SessionAnchor anchor, WorldCamera3D camera, float aspect) {
        ensureWhiteLightmap();

        Matrix4f savedProjection = new Matrix4f(RenderSystem.getProjectionMatrix());
        VertexSorting savedSorting = RenderSystem.getVertexSorting();
        float savedFogStart = RenderSystem.getShaderFogStart();
        float savedFogEnd = RenderSystem.getShaderFogEnd();
        FogShape savedFogShape = RenderSystem.getShaderFogShape();
        float[] savedFogColor = RenderSystem.getShaderFogColor().clone();

        projectionMatrix.identity().perspective(
                (float) Math.toRadians(camera.fovDegrees()),
                aspect,
                NEAR_PLANE,
                config.farPlane()
        );
        camera.buildViewMatrix(viewMatrix);
        viewProjectionMatrix.set(projectionMatrix).mul(viewMatrix);
        frustum.set(viewProjectionMatrix);

        float[] skyColor = resolveSkyColor(anchor.dimension());

        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.depthFunc(GL11.GL_LEQUAL);
        RenderSystem.enableCull();
        RenderSystem.clearColor(skyColor[0], skyColor[1], skyColor[2], 1.0f);
        RenderSystem.clear(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT, Minecraft.ON_OSX);

        RenderSystem.setProjectionMatrix(projectionMatrix, VertexSorting.DISTANCE_TO_ORIGIN);
        RenderSystem.setShaderFogStart(config.fogStart());
        RenderSystem.setShaderFogEnd(Math.max(config.fogStart() + 16.0f, config.fogEnd()));
        RenderSystem.setShaderFogShape(FogShape.SPHERE);
        RenderSystem.setShaderFogColor(skyColor[0], skyColor[1], skyColor[2], 1.0f);
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);

        collectVisibleMeshes(anchor);
        renderPass(RenderType.cutoutMipped(), anchor, visibleMeshes, ChunkMesh::opaqueBuffer, true);

        if (!translucentMeshes.isEmpty()) {
            translucentMeshes.sort((a, b) -> Float.compare(
                    distanceSqToCamera(b, anchor, camera),
                    distanceSqToCamera(a, anchor, camera)
            ));
            renderPass(RenderType.translucent(), anchor, translucentMeshes, ChunkMesh::translucentBuffer, false);
        }

        RenderSystem.setProjectionMatrix(savedProjection, savedSorting);
        RenderSystem.setShaderFogStart(savedFogStart);
        RenderSystem.setShaderFogEnd(savedFogEnd);
        RenderSystem.setShaderFogShape(savedFogShape);
        RenderSystem.setShaderFogColor(savedFogColor[0], savedFogColor[1], savedFogColor[2], savedFogColor[3]);
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(true);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
    }

    @Override
    public void renderWithAlpha(
            GuiGraphics guiGraphics,
            int guiWidth,
            int guiHeight,
            SessionAnchor anchor,
            WorldCamera3D camera,
            float alpha
    ) {
        if (alpha <= 0.001f) {
            return;
        }
        if (alpha >= 0.999f) {
            render(anchor, camera);
            return;
        }

        Window window = Minecraft.getInstance().getWindow();
        ensureOffscreenTarget(window.getWidth(), window.getHeight());

        offscreenTarget.bindWrite(true);
        render(anchor, camera);
        Minecraft.getInstance().getMainRenderTarget().bindWrite(true);

        blitOffscreen(guiGraphics, 0, 0, guiWidth, guiHeight, alpha);
    }

    @Override
    public int getMeshCount() {
        return meshes.size();
    }

    @Override
    public void close() {
        for (ChunkMesh mesh : meshes.values()) {
            mesh.close();
        }
        meshes.clear();
        visibleMeshes.clear();
        translucentMeshes.clear();
        if (offscreenTarget != null) {
            offscreenTarget.destroyBuffers();
            offscreenTarget = null;
        }
        if (whiteLightmapLocation != null) {
            Minecraft.getInstance().getTextureManager().release(whiteLightmapLocation);
            whiteLightmapLocation = null;
        }
    }

    private float[] resolveSkyColor(ResourceKey<Level> dimension) {
        if (config.useCustomSkyColor()) {
            int rgb = config.customSkyColorRgb();
            return new float[]{
                    ((rgb >> 16) & 0xFF) / 255.0f,
                    ((rgb >> 8) & 0xFF) / 255.0f,
                    (rgb & 0xFF) / 255.0f
            };
        }
        if (Level.NETHER.equals(dimension)) {
            return new float[]{0.20f, 0.04f, 0.04f};
        }
        if (Level.END.equals(dimension)) {
            return new float[]{0.05f, 0.03f, 0.09f};
        }
        return new float[]{0.56f, 0.74f, 0.96f};
    }

    private void collectVisibleMeshes(SessionAnchor anchor) {
        visibleMeshes.clear();
        translucentMeshes.clear();
        for (ChunkMesh mesh : meshes.values()) {
            float offsetX = (float) ((mesh.chunkX() * 16.0) - anchor.x());
            float offsetZ = (float) ((mesh.chunkZ() * 16.0) - anchor.z());
            if (!frustum.testAab(
                    offsetX - 1.0f,
                    mesh.minY() - 1.0f,
                    offsetZ - 1.0f,
                    offsetX + 17.0f,
                    mesh.maxY() + 2.0f,
                    offsetZ + 17.0f
            )) {
                continue;
            }
            if (mesh.opaqueBuffer() != null) {
                visibleMeshes.add(mesh);
            }
            if (mesh.translucentBuffer() != null) {
                translucentMeshes.add(mesh);
            }
        }
    }

    private VertexBuffer uploadAndRelease(MeshData meshData, ByteBufferBuilder allocator) {
        if (meshData == null) {
            if (allocator != null) {
                allocator.close();
            }
            return null;
        }
        try {
            VertexBuffer buffer = new VertexBuffer(VertexBuffer.Usage.STATIC);
            buffer.bind();
            buffer.upload(meshData);
            VertexBuffer.unbind();
            return buffer;
        } finally {
            if (allocator != null) {
                allocator.close();
            }
        }
    }

    private void renderPass(
            RenderType renderType,
            SessionAnchor anchor,
            List<ChunkMesh> drawList,
            Function<ChunkMesh, VertexBuffer> bufferSelector,
            boolean writeDepth
    ) {
        if (drawList.isEmpty()) {
            return;
        }
        renderType.setupRenderState();
        RenderSystem.enableDepthTest();
        RenderSystem.depthFunc(GL11.GL_LEQUAL);
        RenderSystem.depthMask(writeDepth);
        RenderSystem.enableCull();
        RenderSystem.setShaderTexture(2, whiteLightmapLocation);

        ShaderInstance shader = RenderSystem.getShader();
        if (shader != null) {
            if (shader.CHUNK_OFFSET != null) {
                shader.CHUNK_OFFSET.set(0.0f, 0.0f, 0.0f);
            }
            for (ChunkMesh mesh : drawList) {
                VertexBuffer vbo = bufferSelector.apply(mesh);
                if (vbo == null) {
                    continue;
                }
                float offsetX = (float) ((mesh.chunkX() * 16.0) - anchor.x());
                float offsetZ = (float) ((mesh.chunkZ() * 16.0) - anchor.z());
                chunkModelView.set(viewMatrix).translate(offsetX, 0.0f, offsetZ);
                vbo.bind();
                vbo.drawWithShader(chunkModelView, projectionMatrix, shader);
            }
            VertexBuffer.unbind();
        }

        RenderSystem.depthMask(true);
        renderType.clearRenderState();
    }

    private void blitOffscreen(
            GuiGraphics guiGraphics,
            int x,
            int y,
            int width,
            int height,
            float alpha
    ) {
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0, offscreenTarget.getColorTextureId());
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);

        Matrix4f pose = guiGraphics.pose().last().pose();
        BufferBuilder buffer = Tesselator.getInstance()
                .begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        buffer.addVertex(pose, x, y + height, 0.0f).setUv(0.0f, 0.0f).setColor(1.0f, 1.0f, 1.0f, alpha);
        buffer.addVertex(pose, x + width, y + height, 0.0f).setUv(1.0f, 0.0f).setColor(1.0f, 1.0f, 1.0f, alpha);
        buffer.addVertex(pose, x + width, y, 0.0f).setUv(1.0f, 1.0f).setColor(1.0f, 1.0f, 1.0f, alpha);
        buffer.addVertex(pose, x, y, 0.0f).setUv(0.0f, 1.0f).setColor(1.0f, 1.0f, 1.0f, alpha);
        BufferUploader.drawWithShader(buffer.buildOrThrow());

        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
    }

    private void ensureOffscreenTarget(int width, int height) {
        int safeWidth = Math.max(1, width);
        int safeHeight = Math.max(1, height);
        if (offscreenTarget == null) {
            offscreenTarget = new TextureTarget(safeWidth, safeHeight, true, Minecraft.ON_OSX);
        } else if (offscreenTarget.width != safeWidth || offscreenTarget.height != safeHeight) {
            offscreenTarget.resize(safeWidth, safeHeight, Minecraft.ON_OSX);
        }
    }

    private float distanceSqToCamera(ChunkMesh mesh, SessionAnchor anchor, WorldCamera3D camera) {
        float cx = (float) ((mesh.chunkX() * 16.0) + 8.0 - anchor.x());
        float cz = (float) ((mesh.chunkZ() * 16.0) + 8.0 - anchor.z());
        float dx = cx - camera.cameraX();
        float dz = cz - camera.cameraZ();
        return (dx * dx) + (dz * dz);
    }

    private void ensureWhiteLightmap() {
        if (whiteLightmapLocation != null) {
            return;
        }
        DynamicTexture texture = new DynamicTexture(1, 1, false);
        NativeImage image = texture.getPixels();
        if (image != null) {
            image.setPixelRGBA(0, 0, 0xFFFFFFFF);
            texture.upload();
        }
        whiteLightmapLocation = Minecraft.getInstance()
                .getTextureManager()
                .register("aerial_lightmap", texture);
    }
}