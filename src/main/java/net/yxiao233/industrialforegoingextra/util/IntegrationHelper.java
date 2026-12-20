package net.yxiao233.industrialforegoingextra.util;

import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLLoader;

public class IntegrationHelper {
    public static boolean isModLoadedBeforeRegistry(String modId){
        return !FMLLoader.getCurrent().getLoadingModList().getMods().stream().filter(info -> info.getModId().equals(modId)).toList().isEmpty();
    }
    public static boolean isModLoaded(String modId){
        return ModList.get().isLoaded(modId);
    }
}
