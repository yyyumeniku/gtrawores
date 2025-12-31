package com.cleanroommc.gtrawores;

import com.cleanroommc.gtrawores.proxy.CommonProxy;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(modid = GTRawOresTags.MOD_ID, 
     name = GTRawOresTags.MOD_NAME, 
     version = GTRawOresTags.VERSION,
     dependencies = "required-after:gregtech")
public class GTRawOres {

    public static final Logger LOGGER = LogManager.getLogger(GTRawOresTags.MOD_NAME);

    @Mod.Instance(GTRawOresTags.MOD_ID)
    public static GTRawOres instance;

    @SidedProxy(clientSide = "com.cleanroommc.gtrawores.proxy.ClientProxy",
                serverSide = "com.cleanroommc.gtrawores.proxy.CommonProxy")
    public static CommonProxy proxy;

    public static final CreativeTabs CREATIVE_TAB = new CreativeTabs(GTRawOresTags.MOD_ID) {
        @Override
        public ItemStack createIcon() {
            return RawOreHandler.getTabIcon();
        }
    };

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        proxy.preInit(event);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init(event);
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        proxy.postInit(event);
    }
}
