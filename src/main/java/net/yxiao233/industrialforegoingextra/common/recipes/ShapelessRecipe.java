package net.yxiao233.industrialforegoingextra.common.recipes;

import com.hrznstudio.titanium.component.fluid.FluidTankComponent;
import com.hrznstudio.titanium.component.inventory.InventoryComponent;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.util.RecipeMatcher;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidStackTemplate;
import net.yxiao233.industrialforegoingextra.api.recipe.BaseRecipe;
import net.yxiao233.industrialforegoingextra.api.registry.DeferredRecipe;
import net.yxiao233.industrialforegoingextra.common.registry.IFERecipes;
import net.yxiao233.industrialforegoingextra.common.tile.FluidCraftingTableTile;
import net.yxiao233.industrialforegoingextra.util.MachineTransfer;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ShapelessRecipe extends BaseRecipe<ShapelessRecipe> {
    public static final MapCodec<ShapelessRecipe> CODEC = RecordCodecBuilder.mapCodec((in) -> {
        return in.group(Ingredient.CODEC.listOf(0, 9).fieldOf("inputs").forGetter((o) -> {
            return o.inputs;
        }), FluidStackTemplate.CODEC.fieldOf("inputFluid").forGetter((o) -> {
            return o.inputFluid;
        }), ItemStackTemplate.CODEC.fieldOf("output").forGetter((o) -> {
            return o.output;
        })).apply(in, ShapelessRecipe::new);
    });

    public List<Ingredient> inputs;
    public FluidStackTemplate inputFluid;
    public ItemStackTemplate output;

    public ShapelessRecipe(List<Ingredient> inputs, FluidStackTemplate inputFluid, ItemStackTemplate output) {
        this.inputs = inputs;
        this.inputFluid = inputFluid;
        this.output = output;
    }

    public ShapelessRecipe(List<Ingredient> inputs, FluidStack inputFluid, ItemStack output) {
        this(inputs, FluidStackTemplate.fromNonEmptyStack(inputFluid), ItemStackTemplate.fromNonEmptyStack(output));
    }

    public FluidStack getInputFluidStack() {
        return inputFluid.create();
    }

    public ItemStack getOutputStack() {
        return output.create();
    }

    public boolean matches(InventoryComponent<FluidCraftingTableTile> inputs, FluidTankComponent<FluidCraftingTableTile> tank) {
        if (this.inputs == null || tank == null || this.inputFluid == null) {
            return false;
        }
        List<ItemStack> stacks = new ArrayList<>();
        for (int i = 0; i < inputs.getSlots(); i++) {
            ItemStack stack = inputs.getStackInSlot(i);
            if (!stack.isEmpty()) {
                stacks.add(stack);
            }
        }
        return RecipeMatcher.findMatches(stacks, this.inputs) != null
                && MachineTransfer.drain(tank, getInputFluidStack(), true) == inputFluid.amount();
    }

    @Override
    public @NotNull Optional<ItemStack> getOutput() {
        return Optional.of(getOutputStack());
    }

    @Override
    public DeferredRecipe<ShapelessRecipe> getDeferredRecipe() {
        return IFERecipes.SHAPELESS;
    }
}
