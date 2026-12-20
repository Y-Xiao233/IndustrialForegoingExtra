package net.yxiao233.industrialforegoingextra.client.event;

import com.hrznstudio.titanium.fluid.TitaniumFluidRenderProperties;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.yxiao233.industrialforegoingextra.common.registry.IFEFluids;

import java.util.function.Supplier;

public final class IFEClientEvent {
    public static void registerExtensions(RegisterClientExtensionsEvent event) {
        event.registerFluidType(IFEFluids.LIQUID_DRAGON_BREATH.renderProperties, IFEFluids.LIQUID_DRAGON_BREATH.getFluidType());
        event.registerFluidType(IFEFluids.LIQUID_SCULK_MATTER.renderProperties, IFEFluids.LIQUID_SCULK_MATTER.getFluidType());
        event.registerFluidType(IFEFluids.LIQUID_MALIC_ACID.renderProperties, IFEFluids.LIQUID_MALIC_ACID.getFluidType());
        event.registerFluidType(IFEFluids.DRAGON_STAR_ESSENCE.renderProperties, IFEFluids.DRAGON_STAR_ESSENCE.getFluidType());
    }

    public static void registerFluidModels(RegisterFluidModelsEvent event) {
        register(event, IFEFluids.LIQUID_DRAGON_BREATH.getSourceFluid(), IFEFluids.LIQUID_DRAGON_BREATH.getFlowingFluid());
        register(event, IFEFluids.LIQUID_SCULK_MATTER.getSourceFluid(), IFEFluids.LIQUID_SCULK_MATTER.getFlowingFluid());
        register(event, IFEFluids.LIQUID_MALIC_ACID.getSourceFluid(), IFEFluids.LIQUID_MALIC_ACID.getFlowingFluid());
        register(event, IFEFluids.DRAGON_STAR_ESSENCE.getSourceFluid(), IFEFluids.DRAGON_STAR_ESSENCE.getFlowingFluid());
    }

    private static void register(RegisterFluidModelsEvent event, Supplier<Fluid> source, Supplier<Fluid> flowing) {
        var textures = (TitaniumFluidRenderProperties) IClientFluidTypeExtensions.of(source.get());
        event.register(new FluidModel.Unbaked(new Material(textures.getStillTexture()),
                new Material(textures.getFlowingTexture()), null, textures.getTintSource()), source, flowing);
    }
}
