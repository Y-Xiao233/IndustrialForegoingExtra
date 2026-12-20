package net.yxiao233.industrialforegoingextra.compact.jade.provider;

import com.hrznstudio.titanium.block.tile.MachineTile;
import com.hrznstudio.titanium.component.inventory.SidedInventoryComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.yxiao233.industrialforegoingextra.compact.jade.IFEJadeIds;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.ui.Element;
import snownee.jade.api.ui.JadeUI;

import java.util.ArrayList;
import java.util.List;

public class MachineTileProvider implements IBlockComponentProvider {
    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig iPluginConfig) {
        List<Element> elements = new ArrayList<>();
        BlockEntity blockEntity = accessor.getBlockEntity();
        int x = 0;
        if(blockEntity instanceof MachineTile<?> machine){
            SidedInventoryComponent<?> augmentInventory = machine.getAugmentInventory();
            for (int i = 0; i < augmentInventory.getSlots(); i++) {
                ItemStack stack = augmentInventory.getStackInSlot(i);
                if(!stack.isEmpty()){
                    elements.add(item(stack, x));
                    x += 6;
                }
            }
            tooltip.add(elements);
        }
    }

    public Element item(ItemStack stack, int x) {
        try {
            return JadeUI.item(stack, 0.55f)
                    .size(10, 10).offset(x, -2);

        } catch (NullPointerException e) {
            return JadeUI.item(new ItemStack(Items.BARRIER), 0.55f)
                    .size(10, 10).offset(x, -2);
        }
    }

    @Override
    public Identifier getUid() {
        return IFEJadeIds.MACHINE_TILE;
    }
}
