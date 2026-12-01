package com.niixlabs.aerial.api.camera;

import com.niixlabs.aerial.api.chunk.SessionAnchor;
import org.joml.Matrix4f;

public interface WorldCamera3D {
    void reset(SessionAnchor anchor);

    void startDive(
            float targetPreviewX,
            float targetPreviewY,
            float targetPreviewZ,
            float targetYaw,
            float targetPitch,
            float targetFov
    );

    void updateDiveTarget(
            float targetPreviewX,
            float targetPreviewY,
            float targetPreviewZ,
            float targetYaw,
            float targetPitch,
            float targetFov
    );

    void tick(float deltaSeconds);

    void buildViewMatrix(Matrix4f target);

    CameraPose currentWorldPose(SessionAnchor anchor);

    float cameraX();

    float cameraZ();

    float fovDegrees();

    boolean isDiving();

    float diveProgress();
}