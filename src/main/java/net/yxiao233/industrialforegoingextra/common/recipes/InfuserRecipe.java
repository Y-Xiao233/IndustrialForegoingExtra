package net.yxiao233.industrialforegoingextra.common.recipes;

import com.hrznstudio.titanium.component.fluid.FluidTankComponent;
import com.hrznstudio.titanium.component.inventory.InventoryComponent;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidStackTemplate;
import net.yxiao233.industrialforegoingextra.api.recipe.BaseRecipe;
import net.yxiao233.industrialforegoingextra.api.registry.DeferredRecipe;
import net.yxiao233.industrialforegoingextra.common.registry.IFERecipes;
import net.yxiao233.industrialforegoingextra.util.MachineTransfer;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public class InfuserRecipe extends BaseRecipe<InfuserRecipe> {
    public static final MapCodec<InfuserRecipe> CODEC = RecordCodecBuilder.mapCodec((in) -> {
        return in.group(ItemStackTemplate.CODEC.fieldOf("input").forGetter((o) -> {
            return o.input;
        }), FluidStackTemplate.CODEC.fieldOf("inputFluid").forGetter((o) -> {
            return o.inputFluid;
        }), Codec.INT.fieldOf("processingTime").forGetter((o) -> {
            return o.processingTime;
        }), ItemStackTemplate.CODEC.fieldOf("output").forGetter((o) -> {
            return o.output;
        })).apply(in, InfuserRecipe::new);
    });

    public ItemStackTemplate input;
    public FluidStackTemplate inputFluid;
    public int processingTime;
    public ItemStackTemplate output;

    public InfuserRecipe() {}

    public InfuserRecipe(ItemStackTemplate input, FluidStackTemplate inputFluid, int processingTime, ItemStackTemplate output) {
        this.input = input;
        this.inputFluid = inputFluid;
        this.processingTime = processingTime;
        this.output = output;
    }

    public InfuserRecipe(ItemStack input, FluidStack inputFluid, int processingTime, ItemStack output) {
        this(ItemStackTemplate.fromNonEmptyStack(input), FluidStackTemplate.fromNonEmptyStack(inputFluid), processingTime, ItemStackTemplate.fromNonEmptyStack(output));
    }

    public ItemStack getInputStack() {
        return input.create();
    }

    public FluidStack getInputFluidStack() {
        return inputFluid.create();
    }

    public ItemStack getOutputStack() {
        return output.create();
    }

    public boolean matches(InventoryComponent<?> handler, FluidTankComponent<?> tank) {
        if (input == null && tank == null && inputFluid == null) {
            return false;
        }
        if (!ItemStack.isSameItem(handler.getStackInSlot(0), getInputStack())) {
            return false;
        }
        return MachineTransfer.drain(tank, getInputFluidStack(), true) == inputFluid.amount();
    }

    @Override
    public @NotNull Optional<ItemStack> getOutput() {
        return Optional.of(getOutputStack());
    }

    @Override
    public @NotNull ItemStack getResultItem(@NotNull HolderLookup.Provider provider) {
        return getOutputStack();
    }

    @Override
    public DeferredRecipe<InfuserRecipe> getDeferredRecipe() {
        return IFERecipes.INFUSER;
    }
}
