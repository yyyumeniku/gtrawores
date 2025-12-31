package com.cleanroommc.gtrawores;

import net.minecraftforge.common.config.Config;
import net.minecraftforge.common.config.ConfigManager;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Config(modid = GTRawOresTags.MOD_ID)
public class GTRawOresConfig {

    @Config.Comment("Set to true to make GT ores drop raw ores instead of ore blocks")
    @Config.Name("Enable Raw Ore Drops")
    public static boolean enableRawOreDrops = true;

    @Config.Comment("Set to true to enable fortune enchantment on raw ore drops")
    @Config.Name("Enable Fortune")
    public static boolean enableFortune = true;

    @Config.Comment("Set to true to add raw ore block variants (9 raw ores = 1 block)")
    @Config.Name("Enable Raw Ore Blocks")
    public static boolean enableRawOreBlocks = true;

    @Config.Comment("Set to true to add smelting recipes for raw ores")
    @Config.Name("Enable Smelting Recipes")
    public static boolean enableSmeltingRecipes = true;

    @Config.Comment("Set to true to add GT machine recipes (macerator, etc.) for raw ores")
    @Config.Name("Enable GT Machine Recipes")
    public static boolean enableGTRecipes = true;

    @Config.Comment("Base amount of raw ore dropped per ore block (before fortune)")
    @Config.Name("Base Drop Amount")
    @Config.RangeInt(min = 1, max = 64)
    public static int baseDropAmount = 1;

    @Config.Comment("Material names to exclude from raw ore generation (comma separated, e.g. 'iron,gold')")
    @Config.Name("Blacklisted Materials")
    public static String[] blacklistedMaterials = {};

    @Mod.EventBusSubscriber(modid = GTRawOresTags.MOD_ID)
    public static class ConfigSyncHandler {
        @SubscribeEvent
        public static void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
            if (event.getModID().equals(GTRawOresTags.MOD_ID)) {
                ConfigManager.sync(GTRawOresTags.MOD_ID, Config.Type.INSTANCE);
            }
        }
    }
}
