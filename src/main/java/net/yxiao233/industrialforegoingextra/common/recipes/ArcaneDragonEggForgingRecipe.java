package net.yxiao233.industrialforegoingextra.common.recipes;

import com.hrznstudio.titanium.component.fluid.FluidTankComponent;
import com.hrznstudio.titanium.component.inventory.InventoryComponent;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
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

@SuppressWarnings("OptionalUsedAsFieldOrParameterType")
public class ArcaneDragonEggForgingRecipe extends BaseRecipe<ArcaneDragonEggForgingRecipe> {
    public static final MapCodec<ArcaneDragonEggForgingRecipe> CODEC = RecordCodecBuilder.mapCodec((in) -> {
        return in.group(ItemStackTemplate.CODEC.fieldOf("input").forGetter((o) -> {
            return o.input;
        }), FluidStackTemplate.CODEC.fieldOf("inputFluid1").forGetter((o) -> {
            return o.inputFluid1;
        }), FluidStackTemplate.CODEC.fieldOf("inputFluid2").forGetter((o) -> {
            return o.inputFluid2;
        }), Codec.INT.fieldOf("processingTime").forGetter((o) -> {
            return o.processingTime;
        }), ItemStackTemplate.CODEC.optionalFieldOf("output").forGetter((o) -> {
            return o.output;
        }), FluidStackTemplate.CODEC.optionalFieldOf("outputFluid").forGetter((o) -> {
            return o.outputFluid;
        })).apply(in, ArcaneDragonEggForgingRecipe::new);
    });

    public ItemStackTemplate input;
    public FluidStackTemplate inputFluid1;
    public FluidStackTemplate inputFluid2;
    public int processingTime;
    public Optional<ItemStackTemplate> output;
    public Optional<FluidStackTemplate> outputFluid;

    public ArcaneDragonEggForgingRecipe() {}

    public ArcaneDragonEggForgingRecipe(ItemStackTemplate input, FluidStackTemplate inputFluid1, FluidStackTemplate inputFluid2, int processingTime, Optional<ItemStackTemplate> output, Optional<FluidStackTemplate> outputFluid) {
        this.input = input;
        this.inputFluid1 = inputFluid1;
        this.inputFluid2 = inputFluid2;
        this.processingTime = processingTime;
        this.output = output;
        this.outputFluid = outputFluid;
    }

    public ArcaneDragonEggForgingRecipe(ItemStack input, FluidStack inputFluid1, FluidStack inputFluid2, int processingTime, Optional<ItemStack> output, Optional<FluidStack> outputFluid) {
        this(ItemStackTemplate.fromNonEmptyStack(input),
                FluidStackTemplate.fromNonEmptyStack(inputFluid1),
                FluidStackTemplate.fromNonEmptyStack(inputFluid2),
                processingTime,
                output.filter(stack -> !stack.isEmpty()).map(ItemStackTemplate::fromNonEmptyStack),
                outputFluid.filter(stack -> !stack.isEmpty()).map(FluidStackTemplate::fromNonEmptyStack));
    }

    public ItemStack getInputStack() {
        return input.create();
    }

    public FluidStack getInputFluid1Stack() {
        return inputFluid1.create();
    }

    public FluidStack getInputFluid2Stack() {
        return inputFluid2.create();
    }

    public Optional<ItemStack> getOutputStack() {
        return output.map(ItemStackTemplate::create);
    }

    public Optional<FluidStack> getOutputFluidStack() {
        return outputFluid.map(FluidStackTemplate::create);
    }

    public boolean matches(InventoryComponent<?> handler, FluidTankComponent<?> tank1, FluidTankComponent<?> tank2) {
        if (input == null && tank1 == null && tank2 == null && inputFluid1 == null && inputFluid2 == null) {
            return false;
        }

        if (!ItemStack.isSameItem(handler.getStackInSlot(0), getInputStack())) {
            return false;
        }

        boolean if1 = MachineTransfer.drain(tank1, getInputFluid1Stack(), true) == inputFluid1.amount();
        boolean if2 = MachineTransfer.drain(tank2, getInputFluid2Stack(), true) == inputFluid2.amount();
        return if1 && if2;
    }

    @Override
    public @NotNull Optional<ItemStack> getOutput() {
        return getOutputStack();
    }

    @Override
    public DeferredRecipe<ArcaneDragonEggForgingRecipe> getDeferredRecipe() {
        return IFERecipes.ARCANE_DRAGON_EGG_FORGING;
    }
}
