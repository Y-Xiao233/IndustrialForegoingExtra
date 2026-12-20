package net.yxiao233.industrialforegoingextra.common.block;

import com.buuz135.industrial.module.ModuleCore;
import com.buuz135.industrial.utils.IndustrialTags;
import net.minecraft.advancements.criterion.InventoryChangeTrigger;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.common.Tags;
import net.yxiao233.industrialforegoingextra.api.block.IFEBlock;
import net.yxiao233.industrialforegoingextra.common.registry.IFETags;
import net.yxiao233.industrialforegoingextra.common.tile.FermenterTile;
import net.yxiao233.industrialforegoingextra.datagen.IFESerializableProvider;
import org.jetbrains.annotations.NotNull;

public class FermenterBlock extends IFEBlock<FermenterTile> {
    public FermenterBlock() {
        super("fermenter", Properties.ofFullCopy(Blocks.IRON_BLOCK), FermenterTile.class);
    }

    @Override
    public BlockEntityType.BlockEntitySupplier<?> getTileEntityFactory() {
        return FermenterTile::new;
    }

    @NotNull
    @Override
    public RotationType getRotationType() {
        return RotationType.FOUR_WAY;
    }

    @Override
    public void registerRecipe(@NotNull RecipeOutput output) {
        ShapedRecipeBuilder.shaped(BuiltInRegistries.ITEM, RecipeCategory.MISC, this)
                .pattern("PDP")
                .pattern("SMS")
                .pattern("ARA")
                .define('P', IFESerializableProvider.tagValue(IndustrialTags.Items.PLASTIC))
                .define('D', IFESerializableProvider.tagValue(IFETags.Items.GEARS_SCULK))
                .define('S', IFESerializableProvider.tagValue(IFETags.Items.ROTTEN_CROPS))
                .define('A', ModuleCore.PINK_SLIME_INGOT.get())
                .define('M', IFESerializableProvider.tagValue(IndustrialTags.Items.MACHINE_FRAME_PITY))
                .define('R', IFESerializableProvider.tagValue(Tags.Items.CROPS))
                .unlockedBy("has_ingredient", InventoryChangeTrigger.TriggerInstance.hasItems(ModuleCore.PINK_SLIME_INGOT.get()))
                .save(output);
    }
}
