package com.cukkoo.purrprise.client.render;

import com.cukkoo.purrprise.PurrpriseMod;
import com.cukkoo.purrprise.block.BoxColor;
import com.cukkoo.purrprise.block.GiftBoxBlock;
import com.cukkoo.purrprise.block.entity.GiftBoxBlockEntity;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;

public class GiftBoxBlockEntityRenderer implements BlockEntityRenderer<GiftBoxBlockEntity> {
    private static final Identifier LID_RED = PurrpriseMod.id("textures/block/gift_box_lid.png");
    private static final Identifier LID_PINK = PurrpriseMod.id("textures/block/gift_box_lid_pink.png");
    private static final Identifier LID_BLUE = PurrpriseMod.id("textures/block/gift_box_lid_blue.png");
    private static final Identifier LID_BLACK = PurrpriseMod.id("textures/block/gift_box_lid_black.png");
    private static final Identifier CAT_SPRITE_TEXTURE = PurrpriseMod.id("textures/entity/cat_dance.png");

    // 15 sutun x 16 satir = 240 kare (256x256/kare, 20 FPS = 12 saniye tam akici dans)
    public static final int GRID_COLS = 15;
    public static final int GRID_ROWS = 16;
    public static final int TOTAL_FRAMES = 240;
    public static final int TICKS_PER_FRAME = 1;

    private final BlockEntityRendererFactory.Context context;

    public GiftBoxBlockEntityRenderer(BlockEntityRendererFactory.Context context) {
        this.context = context;
    }

    private static Identifier getLidTexture(BoxColor color) {
        return switch (color) {
            case PINK -> LID_PINK;
            case BLUE -> LID_BLUE;
            case BLACK -> LID_BLACK;
            default -> LID_RED;
        };
    }

    private static float easeOutBack(float x) {
        float c1 = 1.70158f;
        float c3 = c1 + 1.0f;
        float xm1 = x - 1.0f;
        return 1.0f + c3 * xm1 * xm1 * xm1 + c1 * xm1 * xm1;
    }

    private static float smoothStep(float x) {
        return x * x * (3.0f - 2.0f * x);
    }

    @Override
    public void render(GiftBoxBlockEntity entity, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider vertexConsumers, int light, int overlay) {
        BlockState state = entity.getCachedState();
        if (!(state.getBlock() instanceof GiftBoxBlock)) {
            return;
        }

        boolean isOpen = state.get(GiftBoxBlock.OPEN);
        float rawLid = MathHelper.lerp(tickDelta, entity.getPrevLidAngle(), entity.getLidAngle());
        float lidMotion = isOpen ? easeOutBack(rawLid) : smoothStep(rawLid);
        float time = entity.getAnimationTicks() + tickDelta;
        float beat = (isOpen && rawLid > 0.85f) ? MathHelper.abs(MathHelper.sin(time * 0.38f)) : 0.0f;

        Direction facing = state.get(GiftBoxBlock.FACING);
        Identifier lidTex = getLidTexture(state.get(GiftBoxBlock.COLOR));

        renderLid(matrices, vertexConsumers, lidTex, facing, lidMotion, beat, light, overlay);

        if (rawLid > 0.08f) {
            renderDancingCat(entity, tickDelta, rawLid, beat, matrices, vertexConsumers);
        }
    }

    private void renderLid(MatrixStack matrices, VertexConsumerProvider vertexConsumers,
                           Identifier lidTex, Direction facing, float lidMotion, float beat,
                           int light, int overlay) {
        matrices.push();
        matrices.translate(0.5, 0.0, 0.5);

        float yaw = switch (facing) {
            case SOUTH -> 180.0f;
            case WEST -> 90.0f;
            case EAST -> -90.0f;
            default -> 0.0f;
        };
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(yaw));
        matrices.translate(-0.5, 0.0, -0.5);

        float hingeY = 10.0f / 16.0f;
        float hingeZ = 14.5f / 16.0f;
        matrices.translate(0.5, hingeY, hingeZ);
        float lidDeg = Math.max(0.0f, lidMotion * 110.0f + beat * 2.6f);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(lidDeg));
        matrices.translate(-0.5, -hingeY, -hingeZ);

        float p = 1.0f / 16.0f;
        float x1 = 1.5f * p;
        float x2 = 14.5f * p;
        float y1 = 10.0f * p;
        float y2 = 12.5f * p;
        float z1 = 1.5f * p;
        float z2 = 14.5f * p;

        VertexConsumer vc = vertexConsumers.getBuffer(RenderLayer.getEntityCutout(lidTex));
        Matrix4f mat = matrices.peek().getPositionMatrix();

        addQuad(vc, mat,
                x1, y2, z2, 0.0f, 0.5f,
                x2, y2, z2, 0.5f, 0.5f,
                x2, y2, z1, 0.5f, 0.0f,
                x1, y2, z1, 0.0f, 0.0f,
                0, 1, 0, light, overlay);

        addQuad(vc, mat,
                x1, y1, z1, 0.5f, 0.0f,
                x2, y1, z1, 1.0f, 0.0f,
                x2, y1, z2, 1.0f, 0.5f,
                x1, y1, z2, 0.5f, 0.5f,
                0, -1, 0, light, overlay);

        addQuad(vc, mat,
                x1, y1, z2, 0.0f, 0.75f,
                x2, y1, z2, 0.5f, 0.75f,
                x2, y2, z2, 0.5f, 0.5f,
                x1, y2, z2, 0.0f, 0.5f,
                0, 0, 1, light, overlay);

        addQuad(vc, mat,
                x2, y1, z1, 0.0f, 0.75f,
                x1, y1, z1, 0.5f, 0.75f,
                x1, y2, z1, 0.5f, 0.5f,
                x2, y2, z1, 0.0f, 0.5f,
                0, 0, -1, light, overlay);

        addQuad(vc, mat,
                x1, y1, z1, 0.5f, 0.75f,
                x1, y1, z2, 1.0f, 0.75f,
                x1, y2, z2, 1.0f, 0.5f,
                x1, y2, z1, 0.5f, 0.5f,
                -1, 0, 0, light, overlay);

        addQuad(vc, mat,
                x2, y1, z2, 0.5f, 0.75f,
                x2, y1, z1, 1.0f, 0.75f,
                x2, y2, z1, 1.0f, 0.5f,
                x2, y2, z2, 0.5f, 0.5f,
                1, 0, 0, light, overlay);

        renderLidBow(vc, mat, light, overlay);
        matrices.pop();
    }

    private void renderDancingCat(GiftBoxBlockEntity entity, float tickDelta, float rawLid, float beat,
                                  MatrixStack matrices, VertexConsumerProvider vertexConsumers) {
        matrices.push();

        // Yastigin ust yuzeyine oturt + muzigin ritmiyle hafif canli ziplama
        double pillowTopY = (4.35 / 16.0) + (beat * 0.014);
        matrices.translate(0.5, pillowTopY, 0.5);

        Camera camera = this.context.getEntityRenderDispatcher().camera;
        float camYaw = (camera != null) ? camera.getYaw() : 0.0f;
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0f - camYaw));

        // Yayli acilis buyumesi + hafif ritmik esneme (squash & stretch)
        float popScale = MathHelper.clamp(easeOutBack(MathHelper.clamp(rawLid * 1.15f, 0.0f, 1.0f)), 0.05f, 1.12f);
        float baseSize = 0.62f * popScale;
        float scaleX = baseSize * (1.0f - beat * 0.024f);
        float scaleY = baseSize * (1.0f + beat * 0.042f);
        matrices.scale(scaleX, scaleY, baseSize);

        float time = entity.getAnimationTicks() + tickDelta;
        int currentFrame = Math.min(TOTAL_FRAMES - 1, Math.max(0, (int) (time / TICKS_PER_FRAME)));
        int col = currentFrame % GRID_COLS;
        int row = currentFrame / GRID_COLS;

        float epsU = 0.5f / (GRID_COLS * 160.0f);
        float epsV = 0.5f / (GRID_ROWS * 160.0f);

        float uMin = ((float) col / (float) GRID_COLS) + epsU;
        float uMax = ((float) (col + 1) / (float) GRID_COLS) - epsU;
        float vMin = ((float) row / (float) GRID_ROWS) + epsV;
        float vMax = ((float) (row + 1) / (float) GRID_ROWS) - epsV;

        VertexConsumer consumer = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(CAT_SPRITE_TEXTURE));
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        int fullBright = LightmapTextureManager.MAX_LIGHT_COORDINATE;

        consumer.vertex(matrix, -0.5f, 0.0f, 0.0f)
                .color(255, 255, 255, 255)
                .texture(uMin, vMax)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(fullBright)
                .normal(0.0f, 0.0f, 1.0f);

        consumer.vertex(matrix, 0.5f, 0.0f, 0.0f)
                .color(255, 255, 255, 255)
                .texture(uMax, vMax)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(fullBright)
                .normal(0.0f, 0.0f, 1.0f);

        consumer.vertex(matrix, 0.5f, 1.0f, 0.0f)
                .color(255, 255, 255, 255)
                .texture(uMax, vMin)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(fullBright)
                .normal(0.0f, 0.0f, 1.0f);

        consumer.vertex(matrix, -0.5f, 1.0f, 0.0f)
                .color(255, 255, 255, 255)
                .texture(uMin, vMin)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(fullBright)
                .normal(0.0f, 0.0f, 1.0f);

        matrices.pop();
    }

    private static void renderLidBow(VertexConsumer vc, Matrix4f mat, int light, int overlay) {
        float p = 1.0f / 16.0f;
        addBox(vc, mat, 1.4f * p, 12.45f * p, 6.8f * p, 14.6f * p, 12.75f * p, 9.2f * p, 0.0f, 0.75f, 0.5f, 1.0f, light, overlay);
        addBox(vc, mat, 6.8f * p, 12.45f * p, 1.4f * p, 9.2f * p, 12.75f * p, 14.6f * p, 0.0f, 0.75f, 0.5f, 1.0f, light, overlay);
        addBox(vc, mat, 6.5f * p, 12.5f * p, 6.5f * p, 9.5f * p, 14.2f * p, 9.5f * p, 0.0f, 0.75f, 0.5f, 1.0f, light, overlay);
        addBox(vc, mat, 3.6f * p, 12.6f * p, 6.9f * p, 6.6f * p, 14.6f * p, 9.1f * p, 0.0f, 0.75f, 0.5f, 1.0f, light, overlay);
        addBox(vc, mat, 9.4f * p, 12.6f * p, 6.9f * p, 12.4f * p, 14.6f * p, 9.1f * p, 0.0f, 0.75f, 0.5f, 1.0f, light, overlay);
        addBox(vc, mat, 6.9f * p, 12.6f * p, 3.6f * p, 9.1f * p, 14.6f * p, 6.6f * p, 0.0f, 0.75f, 0.5f, 1.0f, light, overlay);
        addBox(vc, mat, 6.9f * p, 12.6f * p, 9.4f * p, 9.1f * p, 14.6f * p, 12.4f * p, 0.0f, 0.75f, 0.5f, 1.0f, light, overlay);
    }

    private static void addBox(VertexConsumer vc, Matrix4f mat,
                               float x1, float y1, float z1, float x2, float y2, float z2,
                               float u1, float v1, float u2, float v2, int light, int overlay) {
        addQuad(vc, mat, x1, y2, z2, u1, v2, x2, y2, z2, u2, v2, x2, y2, z1, u2, v1, x1, y2, z1, u1, v1, 0, 1, 0, light, overlay);
        addQuad(vc, mat, x1, y1, z1, u1, v1, x2, y1, z1, u2, v1, x2, y1, z2, u2, v2, x1, y1, z2, u1, v2, 0, -1, 0, light, overlay);
        addQuad(vc, mat, x1, y1, z2, u1, v2, x2, y1, z2, u2, v2, x2, y2, z2, u2, v1, x1, y2, z2, u1, v1, 0, 0, 1, light, overlay);
        addQuad(vc, mat, x2, y1, z1, u1, v2, x1, y1, z1, u2, v2, x1, y2, z1, u2, v1, x2, y2, z1, u1, v1, 0, 0, -1, light, overlay);
        addQuad(vc, mat, x1, y1, z1, u1, v2, x1, y1, z2, u2, v2, x1, y2, z2, u2, v1, x1, y2, z1, u1, v1, -1, 0, 0, light, overlay);
        addQuad(vc, mat, x2, y1, z2, u1, v2, x2, y1, z1, u2, v2, x2, y2, z1, u2, v1, x2, y2, z2, u1, v1, 1, 0, 0, light, overlay);
    }

    private static void addQuad(VertexConsumer vc, Matrix4f mat,
                                float x1, float y1, float z1, float u1, float v1,
                                float x2, float y2, float z2, float u2, float v2,
                                float x3, float y3, float z3, float u3, float v3,
                                float x4, float y4, float z4, float u4, float v4,
                                float nx, float ny, float nz, int light, int overlay) {
        vc.vertex(mat, x1, y1, z1).color(255, 255, 255, 255).texture(u1, v1).overlay(overlay).light(light).normal(nx, ny, nz);
        vc.vertex(mat, x2, y2, z2).color(255, 255, 255, 255).texture(u2, v2).overlay(overlay).light(light).normal(nx, ny, nz);
        vc.vertex(mat, x3, y3, z3).color(255, 255, 255, 255).texture(u3, v3).overlay(overlay).light(light).normal(nx, ny, nz);
        vc.vertex(mat, x4, y4, z4).color(255, 255, 255, 255).texture(u4, v4).overlay(overlay).light(light).normal(nx, ny, nz);
    }
}