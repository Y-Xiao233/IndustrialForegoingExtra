package net.yxiao233.industrialforegoingextra;

import com.hrznstudio.titanium.module.ModuleController;
import com.hrznstudio.titanium.tab.TitaniumTab;
import com.mojang.logging.LogUtils;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.yxiao233.industrialforegoingextra.api.registry.RegistryHelper;
import net.yxiao233.industrialforegoingextra.client.event.IFEClientEvent;
import net.yxiao233.industrialforegoingextra.common.registry.IFEDataComponents;
import net.yxiao233.industrialforegoingextra.common.registry.IFEItems;
import net.yxiao233.industrialforegoingextra.common.registry.IFERecipes;
import net.yxiao233.industrialforegoingextra.datagen.*;
import net.yxiao233.industrialforegoingextra.util.BigBlockCapabilitiesHelper;
import org.slf4j.Logger;

import java.util.concurrent.CompletableFuture;

@Mod(IndustrialForegoingExtra.MODID)
public class IndustrialForegoingExtra extends ModuleController {
    public static final String MODID = "industrialforegoingextra";
    public static final Logger LOGGER = LogUtils.getLogger();
    public static TitaniumTab TAB = new TitaniumTab(makeId("main"));
    public static DeferredHolder<CreativeModeTab, CreativeModeTab> CREATIVE_MODE_TAB;
    public IndustrialForegoingExtra(IEventBus modEventBus, ModContainer modContainer) {
        super(modContainer);
        modEventBus.addListener(BigBlockCapabilitiesHelper::registryBoundingCapabilities);
        IFEDataComponents.DATA_COMPONENTS.register(modEventBus);
        NeoForge.EVENT_BUS.addListener((OnDatapackSyncEvent event) -> event.sendRecipes(
                IFERecipes.INFUSER.asType(), IFERecipes.ARCANE_DRAGON_EGG_FORGING.asType(),
                IFERecipes.SHAPED.asType(), IFERecipes.SHAPELESS.asType()));

        if(FMLEnvironment.getDist() == Dist.CLIENT){
            modEventBus.addListener(IFEClientEvent::registerFluidModels);
            modEventBus.addListener(IFEClientEvent::registerExtensions);
        }
    }
    public static Identifier makeId(String path){
        return Identifier.fromNamespaceAndPath(MODID,path);
    }

    @Override
    protected void initModules() {
        RegistryHelper.initAllRegistryModule(getRegistries());

        CREATIVE_MODE_TAB = this.addCreativeTab("main",() -> new ItemStack(IFEItems.SPEED_ADDONS.getAddonItem(3)),MODID + ".main",TAB);
    }

    @Override
    public void addDataProvider(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput packOutput = generator.getPackOutput();
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();

        generator.addProvider(true, IFEBlockLootTablesProvider.create(packOutput,lookupProvider));
        generator.addProvider(true, new IFEItemModelProvider(packOutput));
        generator.addProvider(true, new IFEBlockTagProvider(packOutput,lookupProvider));
        generator.addProvider(true, new IFEItemTagProvider(packOutput,lookupProvider));
        generator.addProvider(true, new IFERecipeProvider.Runner(packOutput, lookupProvider, event.getResourceManager(PackType.SERVER_DATA)));
    }
}
