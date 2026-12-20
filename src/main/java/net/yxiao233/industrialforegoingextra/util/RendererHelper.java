package net.yxiao233.industrialforegoingextra.util;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.neoforged.neoforge.fluids.FluidStack;

public final class RendererHelper {
    private RendererHelper() {}

    public static void renderFullFluid(PoseStack pose, SubmitNodeCollector collector, FluidStack stack, int capacity, int light) {
        if (stack.isEmpty() || capacity <= 0) return;
        var model = Minecraft.getInstance().getModelManager().getFluidStateModelSet().get(stack.getFluid().defaultFluidState());
        var icon = model.stillMaterial().sprite();
        int color = model.fluidTintSource() == null ? -1 : model.fluidTintSource().colorAsStack(stack);
        float height = Math.min(stack.getAmount() / (float) capacity, 0.995F);
        collector.submitCustomGeometry(pose, RenderTypes.text(icon.atlasLocation()), (transform, vb) -> {
            var matrix = transform.pose();
            // Top face
            vb.addVertex(matrix, 0.005F, height, 0.005F).setColor(color).setUv(icon.getU0(), icon.getV1()).setLight(light);
            vb.addVertex(matrix, 0.005F, height, 0.995F).setColor(color).setUv(icon.getU0(), icon.getV0()).setLight(light);
            vb.addVertex(matrix, 0.995F, height, 0.995F).setColor(color).setUv(icon.getU1(), icon.getV0()).setLight(light);
            vb.addVertex(matrix, 0.995F, height, 0.005F).setColor(color).setUv(icon.getU1(), icon.getV1()).setLight(light);

            // Bottom face
            vb.addVertex(matrix, 0.005F, 0.005F, 0.005F).setColor(color).setUv(icon.getU0(), icon.getV1()).setLight(light);
            vb.addVertex(matrix, 0.995F, 0.005F, 0.005F).setColor(color).setUv(icon.getU0(), icon.getV0()).setLight(light);
            vb.addVertex(matrix, 0.995F, 0.005F, 0.995F).setColor(color).setUv(icon.getU1(), icon.getV0()).setLight(light);
            vb.addVertex(matrix, 0.005F, 0.005F, 0.995F).setColor(color).setUv(icon.getU1(), icon.getV1()).setLight(light);

            // South face
            vb.addVertex(matrix, 0.005F, 0.005F, 0.995F).setColor(color).setUv(icon.getU0(), icon.getV1()).setLight(light);
            vb.addVertex(matrix, 0.995F, 0.005F, 0.995F).setColor(color).setUv(icon.getU1(), icon.getV1()).setLight(light);
            vb.addVertex(matrix, 0.995F, height, 0.995F).setColor(color).setUv(icon.getU1(), icon.getV0()).setLight(light);
            vb.addVertex(matrix, 0.005F, height, 0.995F).setColor(color).setUv(icon.getU0(), icon.getV0()).setLight(light);

            // North face
            vb.addVertex(matrix, 0.005F, 0.005F, 0.005F).setColor(color).setUv(icon.getU0(), icon.getV0()).setLight(light);
            vb.addVertex(matrix, 0.005F, height, 0.005F).setColor(color).setUv(icon.getU0(), icon.getV1()).setLight(light);
            vb.addVertex(matrix, 0.995F, height, 0.005F).setColor(color).setUv(icon.getU1(), icon.getV1()).setLight(light);
            vb.addVertex(matrix, 0.995F, 0.005F, 0.005F).setColor(color).setUv(icon.getU1(), icon.getV0()).setLight(light);

            // East face
            vb.addVertex(matrix, 0.995F, 0.005F, 0.005F).setColor(color).setUv(icon.getU0(), icon.getV0()).setLight(light);
            vb.addVertex(matrix, 0.995F, height, 0.005F).setColor(color).setUv(icon.getU0(), icon.getV1()).setLight(light);
            vb.addVertex(matrix, 0.995F, height, 0.995F).setColor(color).setUv(icon.getU1(), icon.getV1()).setLight(light);
            vb.addVertex(matrix, 0.995F, 0.005F, 0.995F).setColor(color).setUv(icon.getU1(), icon.getV0()).setLight(light);

            // West face
            vb.addVertex(matrix, 0.005F, 0.005F, 0.995F).setColor(color).setUv(icon.getU0(), icon.getV0()).setLight(light);
            vb.addVertex(matrix, 0.005F, height, 0.995F).setColor(color).setUv(icon.getU0(), icon.getV1()).setLight(light);
            vb.addVertex(matrix, 0.005F, height, 0.005F).setColor(color).setUv(icon.getU1(), icon.getV1()).setLight(light);
            vb.addVertex(matrix, 0.005F, 0.005F, 0.005F).setColor(color).setUv(icon.getU1(), icon.getV0()).setLight(light);
        });
    }
}
