package net.yxiao233.industrialforegoingextra.compact.kubejs.component;

import dev.latvian.mods.kubejs.recipe.component.IngredientComponent;
import dev.latvian.mods.kubejs.recipe.component.ListRecipeComponent;
import dev.latvian.mods.kubejs.util.IntBounds;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.Optional;

public class IngredientsComponent{
    public static final ListRecipeComponent<Ingredient> INGREDIENTS = ListRecipeComponent.create(IngredientComponent.INGREDIENT,true,true);
    public static final ListRecipeComponent<Ingredient> OPTIONAL_INGREDIENTS = ListRecipeComponent.create(IngredientComponent.OPTIONAL_INGREDIENT, true, true, IntBounds.OPTIONAL, Optional.empty());
}

