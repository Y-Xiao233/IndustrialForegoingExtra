package net.yxiao233.industrialforegoingextra.util;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.item.crafting.RecipeMap;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;
import net.yxiao233.industrialforegoingextra.IndustrialForegoingExtra;

@EventBusSubscriber(modid = IndustrialForegoingExtra.MODID, value = Dist.CLIENT)
public class RecipeUtil {
    private static RecipeMap recipes = RecipeMap.EMPTY;

    @SubscribeEvent
    public static void receiveRecipes(RecipesReceivedEvent event) {
        recipes = event.getRecipeMap();
    }

    public static RecipeMap clientRecipes() {
        return recipes;
    }

    public static <I extends RecipeInput, T extends Recipe<I>> Identifier getRecipeId(RecipeType<T> type, T recipe) {
        return recipes.byType(type).stream()
                .filter(holder -> holder.value().equals(recipe))
                .map(holder -> holder.id().identifier()).findFirst().orElse(null);
    }
}
