package net.yxiao233.industrialforegoingextra.mixin.productivebees;

import cy.jdkdigital.productivebees.common.recipe.BeeSpawningRecipe;
import cy.jdkdigital.productivebees.compat.jei.BeeSpawningRecipeCategory;
import cy.jdkdigital.productivebees.init.ModRecipeTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.resources.Identifier;
import net.yxiao233.industrialforegoingextra.compact.productivebees.ProductiveBeesHelper;
import net.yxiao233.industrialforegoingextra.util.RecipeUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

@Mixin(BeeSpawningRecipeCategory.class)
public abstract class BeeSpawningRecipeCategoryMixin implements IRecipeCategory<BeeSpawningRecipe> {
    @Inject(method = "setRecipe(Lmezz/jei/api/gui/builder/IRecipeLayoutBuilder;Lcy/jdkdigital/productivebees/common/recipe/BeeSpawningRecipe;Lmezz/jei/api/recipe/IFocusGroup;)V", at = @At("TAIL"))
    private void cdp2$setRecipe(IRecipeLayoutBuilder builder, BeeSpawningRecipe recipe, IFocusGroup focuses, CallbackInfo ci){
        recipe.output.forEach(result ->{
            Optional.ofNullable(ProductiveBeesHelper.beeEggFromEntity(result.get()))
                    .ifPresent(egg -> builder.addInvisibleIngredients(RecipeIngredientRole.OUTPUT).add(egg));
        });
    }

    @Override
    public @Nullable Identifier getIdentifier(@NotNull BeeSpawningRecipe recipe) {
        return RecipeUtil.getRecipeId(ModRecipeTypes.BEE_SPAWNING_TYPE.get(), recipe);
    }
}
