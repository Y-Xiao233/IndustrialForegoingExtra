package net.yxiao233.industrialforegoingextra.common.item;

import com.hrznstudio.titanium.item.BasicItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.yxiao233.industrialforegoingextra.api.addon.IFEAddonType;
import net.yxiao233.industrialforegoingextra.api.item.IFEAddonItem;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import javax.annotation.Nullable;

public class IFEProcessingAddonItem extends IFEAddonItem {
    public IFEProcessingAddonItem(int tier) {
        this(tier, new Properties());
    }

    public IFEProcessingAddonItem(int tier, Properties properties) {
        super(IFEAddonType.PROCESSING, tier, properties, (float)(1 + tier));
    }

    @Override
    public void addTooltipDetails(@Nullable BasicItem.Key key, @NotNull ItemStack stack, List<Component> tooltip, boolean advanced) {
        String var10001 = String.valueOf(ChatFormatting.GRAY);
        tooltip.add(Component.literal(var10001 + Component.translatable("text.industrialforegoing.tooltip.processing").getString() + "x" + (double) (this.getTier() + 1)));
    }
}
