package com.cleanroommc.gtrawores.item;

import com.cleanroommc.gtrawores.GTRawOresTags;
import com.cleanroommc.gtrawores.block.BlockRawOre;
import gregtech.api.unification.material.Material;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class ItemRawOreBlock extends ItemBlock {

    private final BlockRawOre rawOreBlock;

    public ItemRawOreBlock(BlockRawOre block) {
        super(block);
        this.rawOreBlock = block;
        setRegistryName(GTRawOresTags.MOD_ID, "raw_" + block.getMaterial().toString() + "_block");
    }

    public Material getMaterial() {
        return rawOreBlock.getMaterial();
    }

    public BlockRawOre getRawOreBlock() {
        return rawOreBlock;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public String getItemStackDisplayName(ItemStack stack) {
        String materialName = rawOreBlock.getMaterial().getLocalizedName();
        return I18n.format("tile." + GTRawOresTags.MOD_ID + ".raw_ore_block.name", materialName);
    }
}
