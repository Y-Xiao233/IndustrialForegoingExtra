package net.yxiao233.industrialforegoingextra.api.recipe;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.criterion.RecipeUnlockedTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.conditions.RegisteredCondition;
import net.yxiao233.industrialforegoingextra.api.registry.DeferredRecipe;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public abstract class BaseRecipe<T extends Recipe<CraftingInput>> implements Recipe<CraftingInput> {
    @Override
    public boolean matches(@NotNull CraftingInput craftingInput, @NotNull Level level) {
        return false;
    }

    @Override
    public @NotNull ItemStack assemble(@NotNull CraftingInput craftingInput) {
        return getOutput().map(ItemStack::copy).orElse(ItemStack.EMPTY);
    }

    public Identifier generateRL(String key) {
        return getDeferredRecipe().rl().withPath(path -> path + "/" + key);
    }

    public static <T extends BaseRecipe<?>> void createRecipe(RecipeOutput recipeOutput, Identifier rl, T recipe) {
        ResourceKey<Recipe<?>> key = ResourceKey.create(Registries.RECIPE, rl);
        AdvancementHolder advancementHolder = recipeOutput.advancement().addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(key)).rewards(AdvancementRewards.Builder.recipe(key)).requirements(AdvancementRequirements.Strategy.OR).build(rl);
        List<ICondition> conditions = new ArrayList<>();
        recipe.getOutput().ifPresent(stack -> conditions.add(new RegisteredCondition<>(stack.typeHolder().unwrapKey().orElseThrow())));

        recipeOutput.accept(key, recipe, advancementHolder, conditions.toArray(new ICondition[0]));
    }

    // Machine recipes cannot be placed by the vanilla crafting book.
    @Override
    public boolean isSpecial() { return true; }

    @Override
    public boolean showNotification() { return false; }

    @Override
    public String group() { return ""; }

    @Override
    public PlacementInfo placementInfo() { return PlacementInfo.NOT_PLACEABLE; }

    @Override
    public RecipeBookCategory recipeBookCategory() { return RecipeBookCategories.CRAFTING_MISC; }

    public abstract @NotNull Optional<ItemStack> getOutput();

    public @NotNull ItemStack getResultItem(HolderLookup.@NotNull Provider provider){
        return getOutput().map(ItemStack::copy).orElse(ItemStack.EMPTY);
    }

    public abstract DeferredRecipe<T> getDeferredRecipe();

    @Override
    public @NotNull RecipeType<T> getType() {
        return getDeferredRecipe().asType();
    }

    @Override
    public @NotNull RecipeSerializer<T> getSerializer() {
        return getDeferredRecipe().asSerializer();
    }
}
