package com.niixlabs.aerial.client.camera;

import com.niixlabs.aerial.api.camera.CameraPose;
import com.niixlabs.aerial.api.camera.WorldCamera3D;
import com.niixlabs.aerial.api.chunk.SessionAnchor;
import com.niixlabs.aerial.api.config.CameraConfigView;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class CinematicDiveCamera implements WorldCamera3D {
    private final CameraConfigView config;
    private final Vector3f currentDir = new Vector3f(0.0f, -1.0f, 0.0f);
    private final Vector3f startDir = new Vector3f();
    private final Vector3f targetDir = new Vector3f();
    private final Vector3f tempToTarget = new Vector3f();
    private final Vector3f tempMidDir = new Vector3f();
    private float fixedTargetY = 72.0f;
    private float fixedCameraY = 195.0f;
    private float orbitRadius = 76.0f;
    private float angleRadians;
    private boolean cutawayMode;
    private float currentX;
    private float currentY = 195.0f;
    private float currentZ;
    private float currentYaw;
    private float currentPitch = 58.0f;
    private float currentFov = 52.0f;
    private boolean diving;
    private float diveElapsed;
    private float startX;
    private float startY;
    private float startZ;
    private float startFov = 52.0f;
    private float targetX;
    private float targetY;
    private float targetZ;
    private float targetYaw;
    private float targetFov = 70.0f;

    public CinematicDiveCamera(CameraConfigView config) {
        this.config = config;
    }

    public void rotateOrbit(float radians) {
        if (diving) {
            return;
        }
        angleRadians += radians;
        updateOrbitState();
    }

    @Override
    public void reset(SessionAnchor anchor) {
        this.cutawayMode = anchor.ceilingCutaway();
        this.fixedTargetY = (float) anchor.y();
        this.fixedCameraY = cutawayMode
                ? this.fixedTargetY + config.cutawayClearanceAboveAnchor()
                : Math.max(config.minOpenCameraY(), this.fixedTargetY + config.openClearanceAboveAnchor());
        this.orbitRadius = cutawayMode ? config.cutawayOrbitRadius() : config.openOrbitRadius();
        this.angleRadians = 0.0f;
        this.diving = false;
        this.diveElapsed = 0.0f;
        this.currentFov = config.orbitFov();
        updateOrbitState();
    }

    @Override
    public void startDive(
            float targetPreviewX,
            float targetPreviewY,
            float targetPreviewZ,
            float targetYaw,
            float targetPitch,
            float targetFov
    ) {
        if (diving) {
            return;
        }
        this.diving = true;
        this.diveElapsed = 0.0f;
        this.startX = this.currentX;
        this.startY = this.currentY;
        this.startZ = this.currentZ;
        this.startFov = this.currentFov;
        this.startDir.set(this.currentDir).normalize();
        applyTarget(targetPreviewX, targetPreviewY, targetPreviewZ, targetYaw, targetPitch, targetFov);
    }

    @Override
    public void updateDiveTarget(
            float targetPreviewX,
            float targetPreviewY,
            float targetPreviewZ,
            float targetYaw,
            float targetPitch,
            float targetFov
    ) {
        if (!diving) {
            return;
        }
        applyTarget(targetPreviewX, targetPreviewY, targetPreviewZ, targetYaw, targetPitch, targetFov);
    }

    @Override
    public void tick(float deltaSeconds) {
        if (!diving) {
            this.orbitRadius = cutawayMode ? config.cutawayOrbitRadius() : config.openOrbitRadius();
            this.currentFov = config.orbitFov();
            angleRadians += config.orbitSpeedRadPerSec() * deltaSeconds;
            updateOrbitState();
            return;
        }

        float duration = Math.max(0.1f, config.diveDurationSeconds());
        diveElapsed = Math.min(duration, diveElapsed + deltaSeconds);
        float t = diveProgress();
        float horizEase = easeInOutCubic(t);
        float vertEase = (float) Math.pow(horizEase, 1.35);

        currentX = Mth.lerp(horizEase, startX, targetX);
        currentY = Mth.lerp(vertEase, startY, targetY);
        currentZ = Mth.lerp(horizEase, startZ, targetZ);

        tempToTarget.set(targetX - currentX, targetY - currentY, targetZ - currentZ);
        if (tempToTarget.lengthSquared() > 0.0025f) {
            tempToTarget.normalize();
        } else {
            tempToTarget.set(targetDir);
        }

        float startBlend = smoothstep(0.0f, 0.35f, t);
        tempMidDir.set(startDir).lerp(tempToTarget, startBlend);
        if (tempMidDir.lengthSquared() > 0.0001f) {
            tempMidDir.normalize();
        } else {
            tempMidDir.set(targetDir);
        }

        float endBlend = smoothstep(0.38f, 1.0f, t);
        currentDir.set(tempMidDir).lerp(targetDir, endBlend);
        if (currentDir.lengthSquared() > 0.0001f) {
            currentDir.normalize();
        } else {
            currentDir.set(targetDir);
        }

        syncAnglesFromDirection(currentDir, targetYaw);
        currentFov = Mth.lerp(smoothstep(0.0f, 0.85f, t), startFov, targetFov);
    }

    @Override
    public void buildViewMatrix(Matrix4f target) {
        float pitchRad = (float) Math.toRadians(currentPitch);
        float yawRad = (float) Math.toRadians(currentYaw);
        target.identity()
                .rotateX(pitchRad)
                .rotateY(yawRad + (float) Math.PI)
                .translate(-currentX, -currentY, -currentZ);
    }

    @Override
    public CameraPose currentWorldPose(SessionAnchor anchor) {
        return new CameraPose(
                anchor.x() + currentX,
                currentY,
                anchor.z() + currentZ,
                currentYaw,
                currentPitch,
                currentFov
        );
    }

    @Override
    public float cameraX() {
        return currentX;
    }

    @Override
    public float cameraZ() {
        return currentZ;
    }

    @Override
    public float fovDegrees() {
        return currentFov;
    }

    @Override
    public boolean isDiving() {
        return diving;
    }

    @Override
    public float diveProgress() {
        if (!diving) {
            return 0.0f;
        }
        float duration = Math.max(0.1f, config.diveDurationSeconds());
        return Mth.clamp(diveElapsed / duration, 0.0f, 1.0f);
    }

    private void updateOrbitState() {
        currentX = (float) Math.cos(angleRadians) * orbitRadius;
        currentY = fixedCameraY;
        currentZ = (float) Math.sin(angleRadians) * orbitRadius;
        currentDir.set(-currentX, fixedTargetY - currentY, -currentZ).normalize();
        syncAnglesFromDirection(currentDir, currentYaw);
    }

    private void applyTarget(
            float targetPreviewX,
            float targetPreviewY,
            float targetPreviewZ,
            float targetYaw,
            float targetPitch,
            float targetFov
    ) {
        this.targetX = targetPreviewX;
        this.targetY = targetPreviewY;
        this.targetZ = targetPreviewZ;
        this.targetYaw = targetYaw;
        this.targetFov = targetFov;

        float yawRad = (float) Math.toRadians(targetYaw);
        float pitchRad = (float) Math.toRadians(targetPitch);
        float cosPitch = Mth.cos(pitchRad);
        this.targetDir.set(
                -Mth.sin(yawRad) * cosPitch,
                -Mth.sin(pitchRad),
                Mth.cos(yawRad) * cosPitch
        ).normalize();
    }

    private void syncAnglesFromDirection(Vector3f dir, float fallbackYaw) {
        float horizSq = (dir.x * dir.x) + (dir.z * dir.z);
        this.currentYaw = horizSq > 1.0e-6f
                ? (float) Math.toDegrees(Math.atan2(-dir.x, dir.z))
                : fallbackYaw;
        this.currentPitch = (float) Math.toDegrees(Math.asin(Mth.clamp(-dir.y, -1.0f, 1.0f)));
    }

    private float easeInOutCubic(float t) {
        return t < 0.5f
                ? 4.0f * t * t * t
                : 1.0f - (float) Math.pow(-2.0f * t + 2.0f, 3.0) / 2.0f;
    }

    private float smoothstep(float edge0, float edge1, float x) {
        float t = Mth.clamp((x - edge0) / (edge1 - edge0), 0.0f, 1.0f);
        return t * t * (3.0f - (2.0f * t));
    }
}