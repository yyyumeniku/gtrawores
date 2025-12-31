package com.cleanroommc.gtrawores.proxy;

import com.cleanroommc.gtrawores.GTRawOres;
import com.cleanroommc.gtrawores.RawOreHandler;
import com.cleanroommc.gtrawores.recipe.GTRawOreRecipes;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

public class CommonProxy {

    public void preInit(FMLPreInitializationEvent event) {
    }

    public void init(FMLInitializationEvent event) {
        RawOreHandler.registerOreDict();
        RawOreHandler.registerRecipes();
    }

    public void postInit(FMLPostInitializationEvent event) {
        GTRawOreRecipes.registerGTRecipes();
    }
}
