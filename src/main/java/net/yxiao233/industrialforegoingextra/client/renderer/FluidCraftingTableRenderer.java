package net.yxiao233.industrialforegoingextra.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.yxiao233.industrialforegoingextra.api.renderer.IFEBaseBlockEntityRenderer;
import net.yxiao233.industrialforegoingextra.common.config.machine.FluidCraftingTableConfig;
import net.yxiao233.industrialforegoingextra.common.tile.FluidCraftingTableTile;
import net.yxiao233.industrialforegoingextra.util.RendererHelper;

public class FluidCraftingTableRenderer extends IFEBaseBlockEntityRenderer<FluidCraftingTableTile, FluidCraftingTableRenderer.State> {
    public FluidCraftingTableRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    public static final class State extends BlockEntityRenderState {
        FluidStack fluid = FluidStack.EMPTY;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(FluidCraftingTableTile entity, State state, float partialTick, Vec3 camera,
                                   ModelFeatureRenderer.CrumblingOverlay overlay) {
        super.extractRenderState(entity, state, partialTick, camera, overlay);
        state.fluid = entity.isFluidRender ? entity.inputFluid.getFluid().copy() : FluidStack.EMPTY;
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        RendererHelper.renderFullFluid(pose, collector, state.fluid, FluidCraftingTableConfig.maxInputTankSize, state.lightCoords);
    }
}
