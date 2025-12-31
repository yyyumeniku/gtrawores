package com.cleanroommc.gtrawores;

import com.cleanroommc.gtrawores.block.BlockRawOre;
import com.cleanroommc.gtrawores.item.ItemRawOre;
import com.cleanroommc.gtrawores.item.ItemRawOreBlock;
import gregtech.api.GregTechAPI;
import gregtech.api.unification.material.Material;
import gregtech.api.unification.material.properties.OreProperty;
import gregtech.api.unification.material.properties.PropertyKey;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.oredict.OreDictionary;

import java.util.*;

@Mod.EventBusSubscriber(modid = GTRawOresTags.MOD_ID)
public class RawOreHandler {

    private static final Map<Material, ItemRawOre> RAW_ORE_ITEMS = new HashMap<>();
    private static final Map<Material, BlockRawOre> RAW_ORE_BLOCKS = new HashMap<>();
    private static final Map<Material, ItemRawOreBlock> RAW_ORE_BLOCK_ITEMS = new HashMap<>();
    private static final Set<String> BLACKLIST = new HashSet<>();
    
    private static final Set<String> DYNAORES_MATERIALS = new HashSet<>(Arrays.asList(
        "gold", "coal", "diamond", "emerald", "lapis", "redstone", "quartz",
        "copper", "tin", "lead", "silver", "nickel", "platinum", "aluminum", "aluminium",
        "zinc", "uranium", "osmium", "iridium", "mithril", "tungsten", "titanium",
        "cobalt", "ardite", "bronze", "steel", "electrum", "invar", "constantan",
        "mana", "refined_glowstone", "refined_obsidian"
    ));

    public static void initBlacklist() {
        BLACKLIST.clear();
        for (String name : GTRawOresConfig.blacklistedMaterials) {
            BLACKLIST.add(name.trim().toLowerCase());
        }
    }

    public static boolean isBlacklisted(Material material) {
        return BLACKLIST.contains(material.toString().toLowerCase());
    }
    
    public static boolean isDynaOresHandled(Material material) {
        if (!Loader.isModLoaded("dynaores")) return false;
        
        String matName = material.toString().toLowerCase();
        if (DYNAORES_MATERIALS.contains(matName)) return true;
        
        String capitalizedName = capitalize(matName);
        boolean hasOre = !OreDictionary.getOres("ore" + capitalizedName, false).isEmpty();
        boolean hasIngot = !OreDictionary.getOres("ingot" + capitalizedName, false).isEmpty();
        
        return hasOre && hasIngot;
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void registerBlocks(RegistryEvent.Register<Block> event) {
        if (!GTRawOresConfig.enableRawOreBlocks) return;
        initBlacklist();
        
        for (Material material : GregTechAPI.materialManager.getRegisteredMaterials()) {
            if (!material.hasProperty(PropertyKey.ORE)) continue;
            if (isBlacklisted(material)) continue;
            if (isDynaOresHandled(material)) continue;

            BlockRawOre rawOreBlock = new BlockRawOre(material);
            event.getRegistry().register(rawOreBlock);
            RAW_ORE_BLOCKS.put(material, rawOreBlock);
        }
    }
    
    @SideOnly(Side.CLIENT)
    public static void registerBlockStateMappers() {
        for (BlockRawOre block : RAW_ORE_BLOCKS.values()) {
            ModelLoader.setCustomStateMapper(block, new net.minecraft.client.renderer.block.statemap.StateMapperBase() {
                @Override
                @javax.annotation.Nonnull
                protected net.minecraft.client.renderer.block.model.ModelResourceLocation getModelResourceLocation(@javax.annotation.Nonnull net.minecraft.block.state.IBlockState state) {
                    return new net.minecraft.client.renderer.block.model.ModelResourceLocation(GTRawOresTags.MOD_ID + ":raw_ore_block", "normal");
                }
            });
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void registerItems(RegistryEvent.Register<Item> event) {
        initBlacklist();
        
        for (Material material : GregTechAPI.materialManager.getRegisteredMaterials()) {
            if (!material.hasProperty(PropertyKey.ORE)) continue;
            if (isBlacklisted(material)) continue;
            if (isDynaOresHandled(material)) continue;

            ItemRawOre rawOre = new ItemRawOre(material);
            event.getRegistry().register(rawOre);
            RAW_ORE_ITEMS.put(material, rawOre);
        }

        if (GTRawOresConfig.enableRawOreBlocks) {
            for (Map.Entry<Material, BlockRawOre> entry : RAW_ORE_BLOCKS.entrySet()) {
                Material material = entry.getKey();
                BlockRawOre block = entry.getValue();
                
                ItemRawOreBlock itemBlock = new ItemRawOreBlock(block);
                event.getRegistry().register(itemBlock);
                RAW_ORE_BLOCK_ITEMS.put(material, itemBlock);
            }
        }
    }

    public static void registerOreDict() {
        for (Map.Entry<Material, ItemRawOre> entry : RAW_ORE_ITEMS.entrySet()) {
            Material material = entry.getKey();
            ItemRawOre item = entry.getValue();
            
            String materialName = capitalize(material.toString());
            OreDictionary.registerOre("raw" + materialName, new ItemStack(item));
            OreDictionary.registerOre("oreRaw" + materialName, new ItemStack(item));
        }

        for (Map.Entry<Material, BlockRawOre> entry : RAW_ORE_BLOCKS.entrySet()) {
            Material material = entry.getKey();
            BlockRawOre block = entry.getValue();
            
            String materialName = capitalize(material.toString());
            OreDictionary.registerOre("blockRaw" + materialName, new ItemStack(block));
        }
    }

    public static void registerRecipes() {
        for (Map.Entry<Material, ItemRawOre> entry : RAW_ORE_ITEMS.entrySet()) {
            Material material = entry.getKey();
            ItemRawOre rawOre = entry.getValue();
            BlockRawOre rawOreBlock = RAW_ORE_BLOCKS.get(material);

            if (GTRawOresConfig.enableSmeltingRecipes) {
                ItemStack smeltResult = getSmeltResult(material);
                if (!smeltResult.isEmpty()) {
                    GameRegistry.addSmelting(rawOre, smeltResult, 0.7f);
                }
            }

            if (rawOreBlock != null) {
                GameRegistry.addShapedRecipe(
                    new net.minecraft.util.ResourceLocation(GTRawOresTags.MOD_ID, "compress_raw_" + material.toString()),
                    null,
                    new ItemStack(rawOreBlock),
                    "###", "###", "###",
                    '#', new ItemStack(rawOre)
                );

                GameRegistry.addShapelessRecipe(
                    new net.minecraft.util.ResourceLocation(GTRawOresTags.MOD_ID, "decompress_raw_" + material.toString()),
                    null,
                    new ItemStack(rawOre, 9),
                    net.minecraft.item.crafting.Ingredient.fromStacks(new ItemStack(rawOreBlock))
                );
            }
        }
    }

    private static ItemStack getSmeltResult(Material material) {
        OreProperty oreProp = material.getProperty(PropertyKey.ORE);
        if (oreProp == null) return ItemStack.EMPTY;

        Material directSmelt = oreProp.getDirectSmeltResult();
        if (directSmelt == null) directSmelt = material;

        if (directSmelt.hasProperty(PropertyKey.INGOT)) {
            return gregtech.api.unification.OreDictUnifier.get(
                gregtech.api.unification.ore.OrePrefix.ingot, directSmelt);
        }
        
        if (directSmelt.hasProperty(PropertyKey.GEM)) {
            return gregtech.api.unification.OreDictUnifier.get(
                gregtech.api.unification.ore.OrePrefix.gem, directSmelt);
        }
        
        return gregtech.api.unification.OreDictUnifier.get(
            gregtech.api.unification.ore.OrePrefix.dust, directSmelt);
    }

    public static ItemRawOre getRawOre(Material material) {
        return RAW_ORE_ITEMS.get(material);
    }

    public static BlockRawOre getRawOreBlock(Material material) {
        return RAW_ORE_BLOCKS.get(material);
    }

    public static Collection<ItemRawOre> getAllRawOres() {
        return RAW_ORE_ITEMS.values();
    }

    public static Collection<BlockRawOre> getAllRawOreBlocks() {
        return RAW_ORE_BLOCKS.values();
    }

    public static Collection<ItemRawOreBlock> getAllRawOreBlockItems() {
        return RAW_ORE_BLOCK_ITEMS.values();
    }

    public static ItemStack getTabIcon() {
        if (!RAW_ORE_ITEMS.isEmpty()) {
            return new ItemStack(RAW_ORE_ITEMS.values().iterator().next());
        }
        return ItemStack.EMPTY;
    }

    private static String capitalize(String str) {
        if (str == null || str.isEmpty()) return str;
        return Character.toUpperCase(str.charAt(0)) + str.substring(1);
    }
}
