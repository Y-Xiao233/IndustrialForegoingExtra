package net.yxiao233.industrialforegoingextra.compact.productivebees.tile;

import com.buuz135.industrial.block.tile.IndustrialProcessingTile;
import com.buuz135.industrial.utils.ItemStackUtils;
import com.hrznstudio.titanium.annotation.Save;
import com.hrznstudio.titanium.component.energy.EnergyStorageComponent;
import com.hrznstudio.titanium.component.inventory.SidedInventoryComponent;
import com.hrznstudio.titanium.util.RecipeUtil;
import cy.jdkdigital.productivebees.common.crafting.ingredient.BeeIngredient;
import cy.jdkdigital.productivebees.common.recipe.BeeBreedingRecipe;
import cy.jdkdigital.productivebees.init.ModRecipeTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.yxiao233.industrialforegoingextra.compact.productivebees.ModuleBeeRegistries;
import net.yxiao233.industrialforegoingextra.compact.productivebees.ProductiveBeesHelper;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class BreedingChamberTile extends IndustrialProcessingTile<BreedingChamberTile> {
    @Save
    private final SidedInventoryComponent<BreedingChamberTile> input1;
    @Save
    private final SidedInventoryComponent<BreedingChamberTile> input2;
    @Save
    private final SidedInventoryComponent<BreedingChamberTile> output;
    private List<BeeBreedingRecipe> recipes = List.of();

    public BreedingChamberTile(BlockPos blockPos, BlockState blockState) {
        super(ModuleBeeRegistries.BREEDING_CHAMBER, 84, 41, blockPos, blockState);

        super.addInventory(this.input1 = (SidedInventoryComponent<BreedingChamberTile>) new SidedInventoryComponent<BreedingChamberTile>("input1", 40, 40, 1, 0).setColor(DyeColor.GREEN)
                .setOnSlotChanged((stack, integer) -> checkForRecipe())
                .setInputFilter((itemStack, integer) -> canInsert(itemStack))
                .setOutputFilter((stack, integer) -> false)
                .setComponentHarness(this)
        );
        super.addInventory(this.input2 = (SidedInventoryComponent<BreedingChamberTile>) new SidedInventoryComponent<BreedingChamberTile>("input2", 62, 40, 1, 1).setColor(DyeColor.BLUE)
                .setOnSlotChanged((stack, integer) -> checkForRecipe())
                .setInputFilter((itemStack, integer) -> canInsert(itemStack))
                .setOutputFilter((stack, integer) -> false)
                .setComponentHarness(this)
        );

        super.addInventory(this.output = (SidedInventoryComponent<BreedingChamberTile>) new SidedInventoryComponent<BreedingChamberTile>("output", 113, 40, 1, 2).setColor(DyeColor.RED)
                .setInputFilter((stack, integer) -> false)
                .setComponentHarness(this)
        );
    }

    public void checkForRecipe() {
        if (level == null || !isServer()) return;

        ItemStack first = input1.getStackInSlot(0);
        ItemStack second = input2.getStackInSlot(0);
        if (first.isEmpty() || second.isEmpty()) {
            recipes = List.of();
            return;
        }
        if (!recipes.isEmpty() && ProductiveBeesHelper.matchBreedingRecipe(recipes.getFirst(), level, first, second)) {
            return;
        }

        recipes = RecipeUtil.getRecipes(level, ModRecipeTypes.BEE_BREEDING_TYPE.get()).stream()
                .filter(recipe -> ProductiveBeesHelper.matchBreedingRecipe(recipe, level, first, second))
                .filter(recipe -> recipe.offspring.get() != null)
                .toList();
    }

    @Override
    public boolean canIncrease() {
        ItemStack first = input1.getStackInSlot(0);
        ItemStack second = input2.getStackInSlot(0);
        if (first.isEmpty() || second.isEmpty()) return false;

        ItemStack result = output.getStackInSlot(0);
        if (!recipes.isEmpty()) {
            return result.isEmpty() && ProductiveBeesHelper.matchBreedingRecipe(recipes.getFirst(), level, first, second);
        }
        return ItemStack.isSameItemSameComponents(first, second) && ProductiveBeesHelper.getBeeType(first) != null
                && (result.isEmpty() || ItemStack.isSameItemSameComponents(first, result));
    }

    public boolean canInsert(ItemStack stack) {
        return ProductiveBeesHelper.isBeeEgg(stack);
    }

    @Override
    public Runnable onFinish() {
        return () -> {
            if (!canIncrease()) return;
            if (recipes.isEmpty()) {
                ItemStackUtils.insertForced(this.output, input1.getStackInSlot(0).copy(), false);
            } else {
                BeeBreedingRecipe beeBreedingRecipe = recipes.get(level.getRandom().nextInt(recipes.size()));
                BeeIngredient beeIngredient = beeBreedingRecipe.offspring.get();
                if (beeIngredient != null) {
                    ItemStack stack = ProductiveBeesHelper.beeEggFromEntity(beeIngredient);
                    if (stack != null) {
                        ItemStackUtils.insertForced(this.output, stack, false);
                    }
                }
            }
            this.checkForRecipe();
        };
    }

    @Override
    protected int getTickPower() {
        return 10000;
    }

    @Override
    public void setChanged() {
        super.setChanged();
        checkForRecipe();
    }

    @Override
    protected @NotNull EnergyStorageComponent<BreedingChamberTile> createEnergyStorage() {
        return new EnergyStorageComponent<>(10000000, 4, 14);
    }

    @Override
    public @NotNull BreedingChamberTile getSelf() {
        return this;
    }
}
