package net.yxiao233.industrialforegoingextra.datagen;

import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.core.Holder;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.yxiao233.industrialforegoingextra.IndustrialForegoingExtra;
import net.yxiao233.industrialforegoingextra.common.registry.IFEBlocks;
import net.yxiao233.industrialforegoingextra.common.registry.IFEItems;
import net.yxiao233.industrialforegoingextra.compact.productivebees.ModuleBeeRegistries;

import java.util.stream.Stream;

public class IFEItemModelProvider extends ModelProvider {
    public IFEItemModelProvider(PackOutput output) {
        super(output, IndustrialForegoingExtra.MODID);
    }

    @Override
    protected void registerModels(BlockModelGenerators blocks, ItemModelGenerators items) {
        IFEBlockStateProvider.generate(blocks);
        getKnownItems().map(Holder::value)
                .filter(item -> !(item instanceof BlockItem))
                .forEach(item -> items.generateFlatItem(item, ModelTemplates.FLAT_ITEM));
    }

    @Override
    protected Stream<? extends Holder<Item>> getKnownItems() {
        // The imprisonment tool has a hand-authored, tinted client item definition.
        return super.getKnownItems().filter(holder -> holder.value() != IFEItems.ADVANCED_MOB_IMPRISONMENT.get()
                && holder.value() != IFEItems.AIR.get());
    }

    @Override
    protected Stream<? extends Holder<Block>> getKnownBlocks() {
        // The other block states are supplied by the resource pack.
        return super.getKnownBlocks().filter(holder -> holder.value() == IFEBlocks.BIG_DISSOLUTION_CHAMBER.getBlock()
                || (ModuleBeeRegistries.BEE_CONVERTER != null && (holder.value() == ModuleBeeRegistries.BEE_CONVERTER.getBlock()
                || holder.value() == ModuleBeeRegistries.BEE_FISHING_DEVICE.getBlock()
                || holder.value() == ModuleBeeRegistries.BEE_SPAWNER.getBlock()
                || holder.value() == ModuleBeeRegistries.BREEDING_CHAMBER.getBlock())));
    }
}
