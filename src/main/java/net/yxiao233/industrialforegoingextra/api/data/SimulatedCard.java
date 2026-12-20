package net.yxiao233.industrialforegoingextra.api.data;

import com.hrznstudio.titanium.module.DeferredRegistryHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.yxiao233.industrialforegoingextra.common.config.tool.SimulatedCardConfig;
import net.yxiao233.industrialforegoingextra.common.registry.IFEDataComponents;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.function.Consumer;

public class SimulatedCard extends Item implements ISimulatedCard{
    public SimulatedCard() {
        this(DeferredRegistryHelper.applyItemRegistrationId(new Properties()));
    }

    protected SimulatedCard(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public int getMaxFluidDataStorage() {
        return SimulatedCardConfig.maxFluidDataStorage;
    }

    @Override
    public int getMaxMobDataStorage() {
        return SimulatedCardConfig.maxMobDataStorage;
    }

    @Override
    public int getMaxOreDataStorage() {
        return SimulatedCardConfig.maxOreDataStorage;
    }

    public void setType(ItemStack card, String type){
        if(!card.has(IFEDataComponents.DATA_TYPE)){
            card.set(IFEDataComponents.DATA_TYPE, type);
        }
    }

    public String getType(ItemStack stack) {
        if(stack.has(IFEDataComponents.DATA_TYPE)){
            return stack.get(IFEDataComponents.DATA_TYPE);
        }
        return null;
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context, @NotNull TooltipDisplay display, @NotNull Consumer<Component> consumer, @NotNull TooltipFlag flag) {
        List<Component> tooltips = new java.util.ArrayList<>();
        if(stack.has(IFEDataComponents.MOB_DATA)){
            MobData mobData = stack.get(IFEDataComponents.MOB_DATA);
            if(mobData != null){
                mobData.appendHoverTip(tooltips);
            }
        }else if(stack.has(IFEDataComponents.ORE_DATA)){
            OreData oreData = stack.get(IFEDataComponents.ORE_DATA);
            if(oreData != null){
                oreData.appendHoverTip(context.registries(),tooltips);
            }
        }else if(stack.has(IFEDataComponents.FLUID_DATA)){
            FluidData fluidData = stack.get(IFEDataComponents.FLUID_DATA);
            if(fluidData != null){
                fluidData.appendHoverTip(context.registries(),tooltips);
            }
        }
        tooltips.forEach(consumer);
    }
}
