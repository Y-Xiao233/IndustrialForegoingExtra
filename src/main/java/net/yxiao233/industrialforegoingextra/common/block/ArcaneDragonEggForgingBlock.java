package net.yxiao233.industrialforegoingextra.common.block;

import com.buuz135.industrial.utils.IndustrialTags;
import net.minecraft.advancements.criterion.InventoryChangeTrigger;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.common.Tags;
import net.yxiao233.industrialforegoingextra.api.block.IFEBlock;
import net.yxiao233.industrialforegoingextra.common.tile.ArcaneDragonEggForgingTile;
import net.yxiao233.industrialforegoingextra.datagen.IFESerializableProvider;
import org.jetbrains.annotations.NotNull;

public class ArcaneDragonEggForgingBlock extends IFEBlock<ArcaneDragonEggForgingTile> {
    public ArcaneDragonEggForgingBlock() {
        super("arcane_dragon_egg_forging", Properties.ofFullCopy(Blocks.IRON_BLOCK), ArcaneDragonEggForgingTile.class);
    }

    @Override
    public BlockEntityType.BlockEntitySupplier<?> getTileEntityFactory() {
        return ArcaneDragonEggForgingTile::new;
    }

    @NotNull
    @Override
    public RotationType getRotationType() {
        return RotationType.FOUR_WAY;
    }

    @Override
    public void registerRecipe(@NotNull RecipeOutput consumer) {
        ShapedRecipeBuilder.shaped(BuiltInRegistries.ITEM, RecipeCategory.MISC, this)
                .pattern("ABA").pattern("BDB").pattern("ABA")
                .define('A', IFESerializableProvider.tagValue(Tags.Items.CHESTS))
                .define('D', IFESerializableProvider.tagValue(IndustrialTags.Items.MACHINE_FRAME_SUPREME))
                .define('B', Items.SCULK)
                .unlockedBy("has_ingredient", InventoryChangeTrigger.TriggerInstance.hasItems(Items.SCULK))
                .save(consumer);
    }
}