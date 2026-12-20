package net.yxiao233.industrialforegoingextra.compact.productivebees.tile;

import com.buuz135.industrial.block.tile.IndustrialProcessingTile;
import com.buuz135.industrial.utils.ItemStackUtils;
import com.hrznstudio.titanium.annotation.Save;
import com.hrznstudio.titanium.component.energy.EnergyStorageComponent;
import com.hrznstudio.titanium.component.inventory.SidedInventoryComponent;
import com.hrznstudio.titanium.util.RecipeUtil;
import cy.jdkdigital.productivebees.common.crafting.ingredient.BeeIngredient;
import cy.jdkdigital.productivebees.common.recipe.BeeConversionRecipe;
import cy.jdkdigital.productivebees.init.ModRecipeTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.yxiao233.industrialforegoingextra.compact.productivebees.ModuleBeeRegistries;
import net.yxiao233.industrialforegoingextra.compact.productivebees.ProductiveBeesHelper;
import org.jetbrains.annotations.NotNull;

public class BeeConverterTile extends IndustrialProcessingTile<BeeConverterTile> {
    @Save
    private final SidedInventoryComponent<BeeConverterTile> input1;
    @Save
    private final SidedInventoryComponent<BeeConverterTile> input2;
    @Save
    private final SidedInventoryComponent<BeeConverterTile> output;
    private BeeConversionRecipe recipe;
    public BeeConverterTile(BlockPos blockPos, BlockState blockState) {
        super(ModuleBeeRegistries.BEE_CONVERTER,84,41, blockPos, blockState);

        super.addInventory(this.input1 = (SidedInventoryComponent<BeeConverterTile>) new SidedInventoryComponent<BeeConverterTile>("input1",40,40,1,0).setColor(DyeColor.GREEN)
                .setOnSlotChanged((stack, integer) -> checkForRecipe())
                .setInputFilter((itemStack, integer) -> !ProductiveBeesHelper.isBeeEgg(itemStack))
                .setOutputFilter((stack, integer) -> false)
                .setComponentHarness(this)
        );
        super.addInventory(this.input2 = (SidedInventoryComponent<BeeConverterTile>) new SidedInventoryComponent<BeeConverterTile>("input2",62,40,1,1).setColor(DyeColor.BLUE)
                .setOnSlotChanged((stack, integer) -> checkForRecipe())
                .setInputFilter((itemStack, integer) -> ProductiveBeesHelper.isBeeEgg(itemStack))
                .setOutputFilter((stack, integer) -> false)
                .setComponentHarness(this)
        );

        super.addInventory(this.output = (SidedInventoryComponent<BeeConverterTile>) new SidedInventoryComponent<BeeConverterTile>("output",113,40,1,2).setColor(DyeColor.RED)
                .setInputFilter((stack, integer) -> false)
                .setComponentHarness(this)
        );
    }

    public void checkForRecipe() {
        if (level == null || !isServer()) return;

        ItemStack item = input1.getStackInSlot(0);
        ItemStack bee = input2.getStackInSlot(0);
        if (item.isEmpty() || bee.isEmpty()) {
            recipe = null;
            return;
        }
        if (recipe != null && ProductiveBeesHelper.matchBeeConversionRecipe(recipe, level, bee, item)) {
            return;
        }

        recipe = RecipeUtil.getRecipes(level, ModRecipeTypes.BEE_CONVERSION_TYPE.get()).stream()
                .filter(candidate -> ProductiveBeesHelper.matchBeeConversionRecipe(candidate, level, bee, item))
                .filter(candidate -> candidate.result.get() != null)
                .findFirst().orElse(null);
    }

    @Override
    public boolean canIncrease() {
        if (recipe == null || !ProductiveBeesHelper.matchBeeConversionRecipe(recipe, level,
                input2.getStackInSlot(0), input1.getStackInSlot(0))) {
            return false;
        }
        BeeIngredient result = recipe.result.get();
        if (result == null) return false;
        ItemStack egg = ProductiveBeesHelper.beeEggFromEntity(result);
        return egg != null && !egg.isEmpty() && ItemStackUtils.insertForced(output, egg, true).isEmpty();
    }

    @Override
    public Runnable onFinish() {
        return () -> {
            if (!canIncrease()) return;
            ItemStack egg = ProductiveBeesHelper.beeEggFromEntity(recipe.result.get());
            if (egg != null && ItemStackUtils.insertForced(output, egg, false).isEmpty()) {
                ItemStackUtils.extractForced(input1, 0, 1);
                ItemStackUtils.extractForced(input2, 0, 1);
            }
            checkForRecipe();
        };
    }

    @Override
    protected int getTickPower() {
        return 10000;
    }

    @Override
    protected @NotNull EnergyStorageComponent<BeeConverterTile> createEnergyStorage() {
        return new EnergyStorageComponent<>(10000000, 4, 14);
    }

    @Override
    public @NotNull BeeConverterTile getSelf() {
        return this;
    }
}
