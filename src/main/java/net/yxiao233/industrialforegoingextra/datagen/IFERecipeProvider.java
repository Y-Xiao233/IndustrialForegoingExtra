package net.yxiao233.industrialforegoingextra.datagen;

import com.buuz135.industrial.module.ModuleCore;
import com.buuz135.industrial.module.ModuleResourceProduction;
import com.buuz135.industrial.utils.IndustrialTags;
import com.hrznstudio.titanium.api.IRecipeProvider;
import com.hrznstudio.titanium.block.BasicBlock;
import cy.jdkdigital.productivebees.init.ModBlocks;
import cy.jdkdigital.productivebees.init.ModItems;
import net.minecraft.advancements.criterion.InventoryChangeTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponentInitializers;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagLoader;
import net.minecraft.util.Util;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.conditions.ModLoadedCondition;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.yxiao233.industrialforegoingextra.IndustrialForegoingExtra;
import net.yxiao233.industrialforegoingextra.api.item.IFEAddonItem;
import net.yxiao233.industrialforegoingextra.common.registry.IFEItems;
import net.yxiao233.industrialforegoingextra.compact.productivebees.ModuleBeeRegistries;
import org.jspecify.annotations.NonNull;

import java.util.Arrays;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

public class IFERecipeProvider extends RecipeProvider {
    private IFERecipeProvider(HolderLookup.Provider lookup, RecipeOutput output) {
        super(lookup, output);
    }

    public static class Runner extends RecipeProvider.Runner {
        private final ResourceManager resources;

        public Runner(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup, ResourceManager resources) {
            super(output, lookup);
            this.resources = resources;
        }

        @Override
        protected @NonNull RecipeProvider createRecipeProvider(HolderLookup.@NonNull Provider lookup, @NonNull RecipeOutput output) {
            // The datagen process doesn't run the server reload that normally binds stack components.
            var builtins = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
            var tags = TagLoader.loadTagsForExistingRegistries(resources, builtins);
            tags.forEach(Registry.PendingTags::apply);
            var worldWind = RegistryDataLoader.load(resources, builtins.listRegistries().toList(),
                    RegistryDataLoader.WORLDGEN_REGISTRIES, Util.backgroundExecutor(), tags).join();
            var context = HolderLookup.Provider.create(Stream.concat(builtins.listRegistries(), worldWind.listRegistries()));
            BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(context).forEach(DataComponentInitializers.PendingComponents::apply);
            return new IFERecipeProvider(lookup, output);
        }

        @Override
        public @NonNull String getName() {
            return "Industrial Foregoing Extra recipes";
        }
    }
    public static final String modId = IndustrialForegoingExtra.MODID;

    @Override
    protected void buildRecipes() {
        RecipeOutput recipeOutput = output;

        BuiltInRegistries.ITEM.stream().forEach(reg ->{
            //Upgrades
            if(reg instanceof IFEAddonItem addonItem){
                addonItem.registerRecipe(recipeOutput);
            }
        });

        BuiltInRegistries.BLOCK.stream().forEach((reg) -> {
            if(reg instanceof BasicBlock){
                String nameSpace = BuiltInRegistries.BLOCK.getKey(reg).getNamespace();
                if(nameSpace.equals("industrialforegoingextra")){
                    ((IRecipeProvider) reg).registerRecipe(recipeOutput);
                }
            }
        });

        shapeless(RecipeCategory.MISC, IFEItems.LASER_LENS_SCULK.get())
                .requires(Ingredient.of(Arrays.stream(ModuleCore.LASER_LENS).map(DeferredHolder::get)))
                .requires(Items.SCULK,4)
                .unlockedBy("has_lens", has(ModuleCore.LASER_LENS[0].get()))
                .save(recipeOutput);

        shapeless(RecipeCategory.MISC, IFEItems.LASER_LENS_DRAGON.get())
                .requires(Ingredient.of(Arrays.stream(ModuleCore.LASER_LENS).map(DeferredHolder::get)))
                .requires(IFEItems.DRAGON_STAR.get(),4)
                .unlockedBy("has_lens", has(ModuleCore.LASER_LENS[0].get()))
                .save(recipeOutput);

        shapeless(RecipeCategory.MISC, ModuleCore.LASER_LENS[0].get())
                .requires(IFEItems.LASER_LENS_SCULK.get())
                .requires(IFESerializableProvider.tagValue(Tags.Items.DYES_WHITE))
                .unlockedBy("has_lens", has(ModuleCore.LASER_LENS[0].get()))
                .save(recipeOutput, modId + ":laser_lens0_sculk");

        shapeless(RecipeCategory.MISC, ModuleCore.LASER_LENS[0].get())
                .requires(IFEItems.LASER_LENS_DRAGON.get())
                .requires(IFESerializableProvider.tagValue(Tags.Items.DYES_WHITE))
                .unlockedBy("has_lens", has(ModuleCore.LASER_LENS[0].get()))
                .save(recipeOutput, modId + ":laser_lens0_dragon");

        ShapedRecipeBuilder.shaped(BuiltInRegistries.ITEM, RecipeCategory.MISC, Items.SCULK)
                .pattern("AA")
                .pattern("AA")
                .define('A',Items.ECHO_SHARD)
                .unlockedBy("has_ingredient", InventoryChangeTrigger.TriggerInstance.hasItems(Items.ECHO_SHARD))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(BuiltInRegistries.ITEM, RecipeCategory.MISC, IFEItems.SIMULATED_CARD.get())
                .pattern("ABA")
                .pattern("CDC")
                .pattern("AEA")
                .define('A', IFESerializableProvider.tagValue(IndustrialTags.Items.PLASTIC))
                .define('B', Items.NETHER_STAR)
                .define('C', Items.OBSERVER)
                .define('D', Items.REPEATER)
                .define('E', IFESerializableProvider.tagValue(IndustrialTags.Items.GEAR_GOLD))
                .unlockedBy("has_ingredient", InventoryChangeTrigger.TriggerInstance.hasItems(Items.NETHER_STAR))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(BuiltInRegistries.ITEM, RecipeCategory.MISC, ModItems.STURDY_BEE_CAGE.get())
                .pattern("CAC")
                .pattern("ABA")
                .pattern("CAC")
                .define('A', ModItems.BEE_CAGE.get())
                .define('B', IFEItems.APPLE_CORE.get())
                .define('C', IFESerializableProvider.tagValue(IndustrialTags.Items.PLASTIC))
                .unlockedBy("has_ingredient", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.BEE_CAGE.get()))
                .save(recipeOutput.withConditions(new ModLoadedCondition("productivebees")));

        ShapedRecipeBuilder.shaped(BuiltInRegistries.ITEM, RecipeCategory.MISC, ModuleBeeRegistries.BEE_FISHING_DEVICE)
                .pattern("ABA")
                .pattern("BCB")
                .pattern("ABA")
                .define('A', IFESerializableProvider.tagValue(IndustrialTags.Items.MACHINE_FRAME_ADVANCED))
                .define('B', ModItems.STURDY_BEE_CAGE.get())
                .define('C', ModuleResourceProduction.MARINE_FISHER)
                .unlockedBy("has_ingredient", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.STURDY_BEE_CAGE.get()))
                .save(recipeOutput.withConditions(new ModLoadedCondition("productivebees")));

        ShapedRecipeBuilder.shaped(BuiltInRegistries.ITEM, RecipeCategory.MISC, ModuleBeeRegistries.BEE_CONVERTER)
                .pattern("ABA")
                .pattern("BCB")
                .pattern("ABA")
                .define('A', IFESerializableProvider.tagValue(IndustrialTags.Items.MACHINE_FRAME_ADVANCED))
                .define('B', ModItems.STURDY_BEE_CAGE.get())
                .define('C', ModuleResourceProduction.BLOCK_PLACER)
                .unlockedBy("has_ingredient", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.STURDY_BEE_CAGE.get()))
                .save(recipeOutput.withConditions(new ModLoadedCondition("productivebees")));

        ShapedRecipeBuilder.shaped(BuiltInRegistries.ITEM, RecipeCategory.MISC, ModuleBeeRegistries.BREEDING_CHAMBER)
                .pattern("ABA")
                .pattern("BCB")
                .pattern("ABA")
                .define('A', IFESerializableProvider.tagValue(IndustrialTags.Items.MACHINE_FRAME_ADVANCED))
                .define('B', ModItems.STURDY_BEE_CAGE.get())
                .define('C', ModBlocks.BREEDING_CHAMBER.get())
                .unlockedBy("has_ingredient", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.STURDY_BEE_CAGE.get()))
                .save(recipeOutput.withConditions(new ModLoadedCondition("productivebees")));

        ShapedRecipeBuilder.shaped(BuiltInRegistries.ITEM, RecipeCategory.MISC, ModuleBeeRegistries.BEE_SPAWNER)
                .pattern("ACA")
                .pattern("DBE")
                .pattern("AFA")
                .define('A', ModItems.STURDY_BEE_CAGE.get())
                .define('B', IFESerializableProvider.tagValue(IndustrialTags.Items.MACHINE_FRAME_ADVANCED))
                .define('C', ModBlocks.END_NEST.get())
                .define('D', ModBlocks.OAK_WOOD_NEST.get())
                .define('E', ModBlocks.COARSE_DIRT_NEST.get())
                .define('F', ModBlocks.SOUL_SAND_NEST.get())
                .unlockedBy("has_ingredient", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.STURDY_BEE_CAGE.get()))
                .save(recipeOutput.withConditions(new ModLoadedCondition("productivebees")));

        IFESerializableProvider.init(recipeOutput);
    }
}
