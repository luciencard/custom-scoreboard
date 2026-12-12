package com.faissal.customscoreboard.forge;

import com.faissal.customscoreboard.CustomScoreboard;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(CustomScoreboard.MOD_ID)
public class CustomScoreboardForge {
    public CustomScoreboardForge(FMLJavaModLoadingContext context) {
        // Client-only mod on this version: nothing to do on a dedicated server
        if (FMLEnvironment.dist == Dist.CLIENT) ForgeClient.init(context);
    }
}
