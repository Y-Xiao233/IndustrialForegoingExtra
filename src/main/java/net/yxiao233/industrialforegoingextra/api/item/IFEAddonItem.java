package net.yxiao233.industrialforegoingextra.api.item;

import com.buuz135.industrial.item.addon.AddonItem;
import com.hrznstudio.titanium.api.ISpecialCreativeTabItem;
import com.hrznstudio.titanium.item.AugmentWrapper;
import com.hrznstudio.titanium.item.BasicItem;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.yxiao233.industrialforegoingextra.IndustrialForegoingExtra;
import net.yxiao233.industrialforegoingextra.api.addon.IAddonType;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

public abstract class IFEAddonItem extends AddonItem implements ISpecialCreativeTabItem {
    private final int tier;
    private final IAddonType type;
    protected IFEAddonItem(IAddonType type, int tier, Properties properties, float formula) {
        super(type.getTypeId() + "_addon_tier" + (tier > 0 ? "_" + tier : ""), IndustrialForegoingExtra.TAB, properties.stacksTo(16)
                .component(AugmentWrapper.ATTACHMENT.get(), java.util.Map.of(type.getAugmentType().getType(), formula)));
        this.type = type;
        this.tier = tier;
    }

    @Override
    public @NotNull Component getName(ItemStack stack) {
        var name = Component.translatable("item.industrialforegoing.addon")
                .append(Component.translatable("item.industrialforegoingextra." + type.getTypeId()));
        if (tier > 0) name.append(Component.translatable("item.industrialforegoing.tier")).append(Integer.toString(getTier()));
        return name;
    }

    @Override
    public void addToTab(BuildCreativeModeTabContentsEvent event) {
        event.accept(this);
    }

    @Override
    public boolean hasTooltipDetails(@Nullable BasicItem.Key key) {
        return key == null;
    }

    public int getTier(){
        return tier;
    }
    public IAddonType getType(){
        return type;
    }

    @Override
    public void registerRecipe(RecipeOutput recipeOutput) {

    }
}
