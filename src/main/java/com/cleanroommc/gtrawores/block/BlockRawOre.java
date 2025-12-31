package com.cleanroommc.gtrawores.block;

import com.cleanroommc.gtrawores.GTRawOres;
import com.cleanroommc.gtrawores.GTRawOresTags;
import gregtech.api.unification.material.Material;
import gregtech.api.unification.material.properties.PropertyKey;
import gregtech.api.unification.material.properties.OreProperty;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;

public class BlockRawOre extends Block {

    private final Material material;

    public BlockRawOre(Material material) {
        super(net.minecraft.block.material.Material.ROCK);
        this.material = material;
        setRegistryName(GTRawOresTags.MOD_ID, "raw_" + material.toString() + "_block");
        setTranslationKey(GTRawOresTags.MOD_ID + ".raw_ore_block." + material.toString());
        setCreativeTab(GTRawOres.CREATIVE_TAB);
        
        int harvestLevel = getHarvestLevelFromMaterial(material);
        float hardness = 3.0F + harvestLevel * 1.0F;
        
        setHardness(hardness);
        setResistance(hardness * 1.5F);
        setSoundType(SoundType.STONE);
        setHarvestLevel("pickaxe", harvestLevel);
    }
    
    private static int getHarvestLevelFromMaterial(Material material) {
        OreProperty oreProp = material.getProperty(PropertyKey.ORE);
        if (oreProp != null) {
            int byproductCount = oreProp.getOreByProducts().size();
            return byproductCount == 0 ? 1 : Math.min(byproductCount, 3);
        }
        if (material.getBlastTemperature() > 0) {
            if (material.getBlastTemperature() >= 2700) return 3;
            if (material.getBlastTemperature() >= 1700) return 2;
            return 1;
        }
        return 1;
    }

    public Material getMaterial() {
        return material;
    }
}
