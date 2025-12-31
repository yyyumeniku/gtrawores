package com.cleanroommc.gtrawores.proxy;

import com.cleanroommc.gtrawores.GTRawOres;
import com.cleanroommc.gtrawores.GTRawOresTags;
import com.cleanroommc.gtrawores.RawOreHandler;
import com.cleanroommc.gtrawores.block.BlockRawOre;
import com.cleanroommc.gtrawores.item.ItemRawOre;
import com.cleanroommc.gtrawores.item.ItemRawOreBlock;
import gregtech.api.unification.material.info.MaterialIconSet;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.color.IItemColor;
import net.minecraftforge.client.event.ColorHandlerEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@Mod.EventBusSubscriber(modid = GTRawOresTags.MOD_ID, value = Side.CLIENT)
public class ClientProxy extends CommonProxy {

    private static final Set<String> SUPPORTED_ICON_SETS = new HashSet<>(Arrays.asList(
        "metallic", "shiny", "diamond"
    ));

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
    }

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);
    }

    @Override
    public void postInit(FMLPostInitializationEvent event) {
        super.postInit(event);
    }

    private static String resolveIconSetName(MaterialIconSet iconSet) {
        String name = iconSet.name.toLowerCase();
        return SUPPORTED_ICON_SETS.contains(name) ? name : "dull";
    }

    @SubscribeEvent
    public static void registerModels(ModelRegistryEvent event) {
        RawOreHandler.registerBlockStateMappers();
        
        for (ItemRawOre item : RawOreHandler.getAllRawOres()) {
            String iconSetName = resolveIconSetName(item.getMaterial().getMaterialIconSet());
            String modelName = "dull".equals(iconSetName) ? "raw_ore" : "raw_ore_" + iconSetName;
            ModelLoader.setCustomModelResourceLocation(item, 0,
                new ModelResourceLocation(GTRawOresTags.MOD_ID + ":" + modelName, "inventory"));
        }

        for (ItemRawOreBlock item : RawOreHandler.getAllRawOreBlockItems()) {
            ModelLoader.setCustomModelResourceLocation(item, 0,
                new ModelResourceLocation(GTRawOresTags.MOD_ID + ":raw_ore_block", "inventory"));
        }
    }

    @SubscribeEvent
    public static void registerItemColors(ColorHandlerEvent.Item event) {
        IItemColor rawOreColor = (stack, tintIndex) -> {
            if ((tintIndex == 0 || tintIndex == 1) && stack.getItem() instanceof ItemRawOre) {
                return ((ItemRawOre) stack.getItem()).getMaterial().getMaterialRGB();
            }
            return 0xFFFFFF;
        };

        IItemColor rawOreBlockColor = (stack, tintIndex) -> {
            if (tintIndex == 0 && stack.getItem() instanceof ItemRawOreBlock) {
                return ((ItemRawOreBlock) stack.getItem()).getMaterial().getMaterialRGB();
            }
            return 0xFFFFFF;
        };

        for (ItemRawOre item : RawOreHandler.getAllRawOres()) {
            event.getItemColors().registerItemColorHandler(rawOreColor, item);
        }

        for (ItemRawOreBlock item : RawOreHandler.getAllRawOreBlockItems()) {
            event.getItemColors().registerItemColorHandler(rawOreBlockColor, item);
        }
    }

    @SubscribeEvent
    public static void registerBlockColors(ColorHandlerEvent.Block event) {
        for (BlockRawOre block : RawOreHandler.getAllRawOreBlocks()) {
            event.getBlockColors().registerBlockColorHandler(
                (state, world, pos, tintIndex) -> {
                    if (tintIndex == 0 && state.getBlock() instanceof BlockRawOre) {
                        return ((BlockRawOre) state.getBlock()).getMaterial().getMaterialRGB();
                    }
                    return 0xFFFFFF;
                },
                block
            );
        }
    }
}
