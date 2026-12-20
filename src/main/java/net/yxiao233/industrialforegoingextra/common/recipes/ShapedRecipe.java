package net.yxiao233.industrialforegoingextra.common.recipes;

import com.hrznstudio.titanium.component.fluid.FluidTankComponent;
import com.hrznstudio.titanium.component.inventory.InventoryComponent;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidStackTemplate;
import net.yxiao233.industrialforegoingextra.api.recipe.BaseRecipe;
import net.yxiao233.industrialforegoingextra.api.registry.DeferredRecipe;
import net.yxiao233.industrialforegoingextra.common.registry.IFEItems;
import net.yxiao233.industrialforegoingextra.common.registry.IFERecipes;
import net.yxiao233.industrialforegoingextra.common.tile.FluidCraftingTableTile;
import net.yxiao233.industrialforegoingextra.util.MachineTransfer;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;

public class ShapedRecipe extends BaseRecipe<ShapedRecipe> {
    public static final MapCodec<ShapedRecipe> CODEC = RecordCodecBuilder.mapCodec((in) -> {
        return in.group(Ingredient.CODEC.listOf(0, 9).fieldOf("inputs").forGetter((o) -> {
            return o.inputs;
        }), FluidStackTemplate.CODEC.fieldOf("inputFluid").forGetter((o) -> {
            return o.inputFluid;
        }), ItemStackTemplate.CODEC.fieldOf("output").forGetter((o) -> {
            return o.output;
        })).apply(in, ShapedRecipe::new);
    });

    public List<Ingredient> inputs;
    public FluidStackTemplate inputFluid;
    public ItemStackTemplate output;

    public ShapedRecipe(List<Ingredient> inputs, FluidStackTemplate inputFluid, ItemStackTemplate output) {
        this.inputs = inputs;
        this.inputFluid = inputFluid;
        this.output = output;
    }

    public ShapedRecipe(List<Ingredient> inputs, FluidStack inputFluid, ItemStack output) {
        this(inputs, FluidStackTemplate.fromNonEmptyStack(inputFluid), ItemStackTemplate.fromNonEmptyStack(output));
    }

    public FluidStack getInputFluidStack() {
        return inputFluid.create();
    }

    public ItemStack getOutputStack() {
        return output.create();
    }

    public boolean matches(InventoryComponent<FluidCraftingTableTile> inputs, FluidTankComponent<FluidCraftingTableTile> tank) {
        if (this.inputs == null || this.inputs.size() != inputs.getSlots() || tank == null || this.inputFluid == null) {
            return false;
        }
        for (int i = 0; i < this.inputs.size(); i++) {
            ItemStack stack = inputs.getStackInSlot(i);
            // Recipes use the mod's placeholder item for empty grid cells.
            if (!this.inputs.get(i).test(stack.isEmpty() ? IFEItems.AIR.get().getDefaultInstance() : stack)) {
                return false;
            }
        }
        return MachineTransfer.drain(tank, getInputFluidStack(), true) == inputFluid.amount();
    }

    @Override
    public @NotNull Optional<ItemStack> getOutput() {
        return Optional.of(getOutputStack());
    }

    @Override
    public DeferredRecipe<ShapedRecipe> getDeferredRecipe() {
        return IFERecipes.SHAPED;
    }
}
