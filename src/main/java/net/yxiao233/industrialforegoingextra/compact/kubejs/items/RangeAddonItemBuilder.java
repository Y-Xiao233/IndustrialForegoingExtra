package net.yxiao233.industrialforegoingextra.compact.kubejs.items;

import com.buuz135.industrial.item.addon.RangeAddonItem;
import com.hrznstudio.titanium.item.BasicItem;
import dev.latvian.mods.kubejs.item.ItemBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.yxiao233.industrialforegoingextra.api.item.IFEAddonItem;

import java.util.List;

public class RangeAddonItemBuilder extends ItemBuilder {
    private int tier;
    public RangeAddonItemBuilder(Identifier id) {
        super(id);
    }
    public RangeAddonItemBuilder setTier(int tier){
        this.tier = tier;
        return this;
    }

    @Override
    public Item createObject() {
        // RangeAddonItem constructs its own properties, losing KubeJS's registry key.
        int range = tier;
        return new IFEAddonItem(RangeAddonItem.RANGE::getType, range, createItemProperties(), range) {
            @Override
            public Component getName(ItemStack stack) {
                return Component.translatable("item.industrialforegoing.addon")
                        .append(Component.translatable("item.industrialforegoing.range_addon"))
                        .append(Component.translatable("item.industrialforegoing.tier"))
                        .append(Integer.toString(range + 1));
            }

            @Override
            public void addTooltipDetails(BasicItem.Key key, ItemStack stack, List<Component> tooltip, boolean advanced) {
                tooltip.add(Component.translatable("text.industrialforegoing.extra_range")
                        .append(" +" + (range + 1)).withStyle(ChatFormatting.GRAY));
            }
        };
    }
}
