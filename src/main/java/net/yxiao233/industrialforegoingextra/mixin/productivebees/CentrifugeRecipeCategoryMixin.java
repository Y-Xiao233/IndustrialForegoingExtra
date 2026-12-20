package net.yxiao233.industrialforegoingextra.mixin.productivebees;

import cy.jdkdigital.productivebees.common.recipe.CentrifugeRecipe;
import cy.jdkdigital.productivebees.compat.jei.CentrifugeRecipeCategory;
import cy.jdkdigital.productivebees.init.ModRecipeTypes;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.resources.Identifier;
import net.yxiao233.industrialforegoingextra.util.RecipeUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(CentrifugeRecipeCategory.class)
public abstract class CentrifugeRecipeCategoryMixin implements IRecipeCategory<CentrifugeRecipe> {
    @Override
    public @Nullable Identifier getIdentifier(@NotNull CentrifugeRecipe recipe) {
        return RecipeUtil.getRecipeId(ModRecipeTypes.CENTRIFUGE_TYPE.get(), recipe);
    }
}
