package com.cleanroommc.gtrawores.item;

import com.cleanroommc.gtrawores.GTRawOres;
import com.cleanroommc.gtrawores.GTRawOresTags;
import gregtech.api.unification.material.Material;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class ItemRawOre extends Item {

    private final Material material;

    public ItemRawOre(Material material) {
        this.material = material;
        setRegistryName(GTRawOresTags.MOD_ID, "raw_" + material.toString());
        setTranslationKey(GTRawOresTags.MOD_ID + ".raw_ore." + material.toString());
        setCreativeTab(GTRawOres.CREATIVE_TAB);
    }

    public Material getMaterial() {
        return material;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public String getItemStackDisplayName(ItemStack stack) {
        String materialName = material.getLocalizedName();
        return I18n.format("item." + GTRawOresTags.MOD_ID + ".raw_ore.name", materialName);
    }
}
