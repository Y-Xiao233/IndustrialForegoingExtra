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
import net.yxiao233.industrialforegoingextra.api.block.IFEBlock;
import net.yxiao233.industrialforegoingextra.common.tile.InfuserTile;
import net.yxiao233.industrialforegoingextra.datagen.IFESerializableProvider;
import org.jetbrains.annotations.NotNull;

public class InfuserBlock extends IFEBlock<InfuserTile> {
    public InfuserBlock() {
        super("infuser", Properties.ofFullCopy(Blocks.IRON_BLOCK), InfuserTile.class);
    }

    @Override
    public BlockEntityType.BlockEntitySupplier<?> getTileEntityFactory() {
        return InfuserTile::new;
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
                .define('A', Items.BUCKET)
                .define('B', IFESerializableProvider.tagValue(IndustrialTags.Items.MACHINE_FRAME_PITY))
                .define('D',Items.DRAGON_EGG)
                .unlockedBy("has_ingredient", InventoryChangeTrigger.TriggerInstance.hasItems(Items.BUCKET))
                .save(consumer);
    }
}
