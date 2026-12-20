package net.yxiao233.industrialforegoingextra.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.Direction;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.yxiao233.industrialforegoingextra.api.renderer.IFEBaseBlockEntityRenderer;
import net.yxiao233.industrialforegoingextra.common.registry.IFERenderTypes;
import net.yxiao233.industrialforegoingextra.common.tile.DragonGeneratorTile;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;

public class DragonGeneratorRenderer extends IFEBaseBlockEntityRenderer<DragonGeneratorTile, DragonGeneratorRenderer.State> {
    private static final int GHOST_COLOR = 0x40FFFFFF;

    public DragonGeneratorRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    public static final class State extends BlockEntityRenderState {
        final List<BlockStateModelPart> parts = new ArrayList<>();
    }

    @Override
    public @NonNull State createRenderState() {
        return new State();
    }

    @Override
    @SuppressWarnings("deprecation")
    public void extractRenderState(@NonNull DragonGeneratorTile entity, @NonNull State state, float partialTick, @NonNull Vec3 camera, ModelFeatureRenderer.CrumblingOverlay overlay) {
        super.extractRenderState(entity, state, partialTick, camera, overlay);
        state.parts.clear();
        if (!entity.isCurrentBlockAbove()) {
            var model = Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(Blocks.DRAGON_EGG.defaultBlockState());
            model.collectParts(RandomSource.create(42L), state.parts);
        }
    }

    @Override
    public void submit(State state, @NonNull PoseStack pose, @NonNull SubmitNodeCollector collector, @NonNull CameraRenderState camera) {
        if (state.parts.isEmpty()) return;
        pose.pushPose();
        pose.translate(0, 1, 0);
        collector.submitCustomGeometry(pose, IFERenderTypes.GHOST, (poseStack, buffer) -> {
            QuadInstance instance = new QuadInstance();
            instance.setColor(GHOST_COLOR);
            instance.setLightCoords(LightCoordsUtil.FULL_BRIGHT);
            instance.setOverlayCoords(OverlayTexture.NO_OVERLAY);
            for (BlockStateModelPart part : state.parts) {
                for (Direction direction : Direction.values()) {
                    for (BakedQuad quad : part.getQuads(direction)) {
                        buffer.putBakedQuad(poseStack, quad, instance);
                    }
                }
                for (BakedQuad quad : part.getQuads(null)) {
                    buffer.putBakedQuad(poseStack, quad, instance);
                }
            }
        });
        pose.popPose();
    }
}
