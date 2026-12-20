package net.yxiao233.industrialforegoingextra.common.block;

import com.buuz135.industrial.utils.IndustrialTags;
import net.minecraft.advancements.criterion.InventoryChangeTrigger;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.common.Tags;
import net.yxiao233.industrialforegoingextra.api.block.IFEBlock;
import net.yxiao233.industrialforegoingextra.common.registry.IFETags;
import net.yxiao233.industrialforegoingextra.common.tile.SaucepanTile;
import net.yxiao233.industrialforegoingextra.datagen.IFESerializableProvider;
import org.jetbrains.annotations.NotNull;

public class SaucepanBlock extends IFEBlock<SaucepanTile> {
    public SaucepanBlock() {
        super("saucepan", Properties.ofFullCopy(Blocks.IRON_BLOCK), SaucepanTile.class);
    }

    @Override
    public BlockEntityType.BlockEntitySupplier<?> getTileEntityFactory() {
        return SaucepanTile::new;
    }

    @NotNull
    @Override
    public RotationType getRotationType() {
        return RotationType.FOUR_WAY;
    }

    @Override
    @SuppressWarnings("deprecation")
    public void registerRecipe(@NotNull RecipeOutput output) {
        ShapedRecipeBuilder.shaped(BuiltInRegistries.ITEM, RecipeCategory.MISC, this)
                .pattern("PDP")
                .pattern("SMS")
                .pattern("ARA")
                .define('P', IFESerializableProvider.tagValue(IndustrialTags.Items.PLASTIC))
                .define('D', IFESerializableProvider.tagValue(IFETags.Items.GEARS_NETHERITE))
                .define('S', IFESerializableProvider.tagValue(Tags.Items.SLIME_BALLS))
                .define('A', Items.BRICK)
                .define('M', IFESerializableProvider.tagValue(IndustrialTags.Items.MACHINE_FRAME_PITY))
                .define('R', IFESerializableProvider.tagValue(ItemTags.MEAT))
                .unlockedBy("has_ingredient", InventoryChangeTrigger.TriggerInstance.hasItems(Items.BRICK))
                .save(output);
    }
}
