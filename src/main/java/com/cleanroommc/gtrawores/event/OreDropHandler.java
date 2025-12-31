package com.cleanroommc.gtrawores.event;

import com.cleanroommc.gtrawores.GTRawOresConfig;
import com.cleanroommc.gtrawores.GTRawOresTags;
import com.cleanroommc.gtrawores.RawOreHandler;
import com.cleanroommc.gtrawores.item.ItemRawOre;
import gregtech.api.GregTechAPI;
import gregtech.api.unification.OreDictUnifier;
import gregtech.api.unification.material.Material;
import gregtech.api.unification.ore.OrePrefix;
import gregtech.api.unification.stack.MaterialStack;
import gregtech.common.blocks.BlockOre;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.oredict.OreDictionary;

import java.util.Iterator;
import java.util.List;
import java.util.Random;

@Mod.EventBusSubscriber(modid = GTRawOresTags.MOD_ID)
public class OreDropHandler {

    private static final Random RANDOM = new Random();

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onBlockHarvest(BlockEvent.HarvestDropsEvent event) {
        if (!GTRawOresConfig.enableRawOreDrops) return;
        if (event.isSilkTouching()) return;
        if (event.getWorld().isRemote) return;

        IBlockState state = event.getState();
        Block block = state.getBlock();
        
        Material material = null;
        
        if (block instanceof BlockOre) {
            material = ((BlockOre) block).material;
        } else {
            material = getMaterialFromOreDict(block, state);
        }
        
        if (material == null) return;
        
        if (RawOreHandler.isBlacklisted(material)) return;
        
        ItemRawOre rawOre = RawOreHandler.getRawOre(material);
        if (rawOre == null) return;

        List<ItemStack> drops = event.getDrops();
        Iterator<ItemStack> iterator = drops.iterator();
        while (iterator.hasNext()) {
            ItemStack drop = iterator.next();
            if (isOreDrop(drop, material)) {
                iterator.remove();
            }
        }

        int baseAmount = GTRawOresConfig.baseDropAmount;
        int fortuneLevel = event.getFortuneLevel();
        int dropAmount = calculateFortuneDrops(baseAmount, fortuneLevel, RANDOM);

        drops.add(new ItemStack(rawOre, dropAmount));
    }
    
    private static Material getMaterialFromOreDict(Block block, IBlockState state) {
        ItemStack blockStack = new ItemStack(block, 1, block.getMetaFromState(state));
        if (blockStack.isEmpty()) return null;
        
        int[] oreIds = OreDictionary.getOreIDs(blockStack);
        for (int oreId : oreIds) {
            String oreName = OreDictionary.getOreName(oreId);
            if (oreName.startsWith("ore")) {
                String matName = oreName.substring(3).toLowerCase();
                for (Material mat : GregTechAPI.materialManager.getRegisteredMaterials()) {
                    if (mat.toString().equalsIgnoreCase(matName)) {
                        return mat;
                    }
                }
            }
        }
        return null;
    }

    private static boolean isOreDrop(ItemStack stack, Material material) {
        if (stack.isEmpty()) return false;
        
        MaterialStack matStack = OreDictUnifier.getMaterial(stack);
        if (matStack != null && matStack.material == material) {
            OrePrefix prefix = OreDictUnifier.getPrefix(stack);
            if (prefix != null && prefix.name().startsWith("ore")) {
                return true;
            }
        }
        
        int[] oreIds = OreDictionary.getOreIDs(stack);
        for (int oreId : oreIds) {
            String oreName = OreDictionary.getOreName(oreId);
            if (oreName.startsWith("ore")) {
                String matName = oreName.substring(3).toLowerCase();
                if (material.toString().equalsIgnoreCase(matName)) {
                    return true;
                }
            }
        }
        
        return false;
    }

    private static int calculateFortuneDrops(int base, int fortune, Random rand) {
        if (!GTRawOresConfig.enableFortune || fortune <= 0) {
            return base;
        }

        int bonus = rand.nextInt(fortune + 2) - 1;
        if (bonus < 0) {
            bonus = 0;
        }

        return base * (bonus + 1);
    }
}
