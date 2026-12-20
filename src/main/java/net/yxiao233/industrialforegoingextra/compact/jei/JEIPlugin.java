package net.yxiao233.industrialforegoingextra.compact.jei;

import com.buuz135.industrial.plugin.jei.IndustrialRecipeTypes;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.resources.Identifier;
import net.yxiao233.industrialforegoingextra.IndustrialForegoingExtra;
import net.yxiao233.industrialforegoingextra.api.jei.AbstractJEICategory;
import net.yxiao233.industrialforegoingextra.common.registry.IFEBlocks;
import net.yxiao233.industrialforegoingextra.common.registry.IFEItems;
import net.yxiao233.industrialforegoingextra.compact.productivebees.ModuleBeeRegistries;
import net.yxiao233.industrialforegoingextra.util.IntegrationHelper;
import net.yxiao233.industrialforegoingextra.util.JeiHelper;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

@JeiPlugin
public class JEIPlugin implements IModPlugin {
    private final List<AbstractJEICategory<?>> categories = new ArrayList<>();
    @Override
    public @NotNull Identifier getPluginUid() {
        return IndustrialForegoingExtra.makeId("jei_plugin");
    }

    @Override
    public void onRuntimeAvailable(@NotNull IJeiRuntime jeiRuntime) {
        JeiHelper.hideItem(jeiRuntime,IFEItems.AIR);
    }

    @Override
    public void registerCategories(@NotNull IRecipeCategoryRegistration registration) {
        JeiHelper.loadCategoriesFromAnnotation(registration,categories);
    }

    @Override
    public void registerRecipeCatalysts(@NotNull IRecipeCatalystRegistration registration) {
        JeiHelper.registerRecipeCatalysts(registration,categories);
        if(IntegrationHelper.isModLoadedBeforeRegistry("productivebees")){
            ModuleBeeRegistries.registryJeiCatalyst(registration);
        }
        registration.addCraftingStation(IndustrialRecipeTypes.DISSOLUTION, IFEBlocks.BIG_DISSOLUTION_CHAMBER);
    }

    @Override
    public void registerRecipes(@NotNull IRecipeRegistration registration) {
        JeiHelper.registerRecipes(registration,categories);
    }
}
