package com.cleanroommc.gtrawores.recipe;

import com.cleanroommc.gtrawores.GTRawOresConfig;
import com.cleanroommc.gtrawores.RawOreHandler;
import com.cleanroommc.gtrawores.item.ItemRawOre;
import gregtech.api.recipes.RecipeBuilder;
import gregtech.api.recipes.RecipeMaps;
import gregtech.api.unification.OreDictUnifier;
import gregtech.api.unification.material.Material;
import gregtech.api.unification.material.properties.OreProperty;
import gregtech.api.unification.material.properties.PropertyKey;
import gregtech.api.unification.ore.OrePrefix;
import net.minecraft.item.ItemStack;

public class GTRawOreRecipes {

    public static void registerGTRecipes() {
        if (!GTRawOresConfig.enableGTRecipes) return;

        for (ItemRawOre rawOre : RawOreHandler.getAllRawOres()) {
            Material material = rawOre.getMaterial();
            OreProperty oreProp = material.getProperty(PropertyKey.ORE);
            if (oreProp == null) continue;

            ItemStack rawOreStack = new ItemStack(rawOre);
            ItemStack crushedStack = OreDictUnifier.get(OrePrefix.crushed, material);
            if (crushedStack.isEmpty()) continue;

            int oreMultiplier = oreProp.getOreMultiplier();

            Material byproductMaterial = getOreByProduct(oreProp, material);
            ItemStack byproductStack = ItemStack.EMPTY;
            if (byproductMaterial != null) {
                byproductStack = OreDictUnifier.get(OrePrefix.gem, byproductMaterial);
                if (byproductStack.isEmpty()) {
                    byproductStack = OreDictUnifier.get(OrePrefix.dust, byproductMaterial);
                }
            }

            try {
                RecipeBuilder<?> maceratorBuilder = RecipeMaps.MACERATOR_RECIPES.recipeBuilder()
                    .input(rawOre)
                    .outputs(new ItemStack(crushedStack.getItem(), 2 * oreMultiplier, crushedStack.getMetadata()))
                    .duration(200)
                    .EUt(12);
                
                if (!byproductStack.isEmpty()) {
                    maceratorBuilder.chancedOutput(byproductStack.copy(), 1400, 850);
                }
                
                maceratorBuilder.buildAndRegister();

                RecipeBuilder<?> forgeHammerBuilder = RecipeMaps.FORGE_HAMMER_RECIPES.recipeBuilder()
                    .input(rawOre)
                    .outputs(new ItemStack(crushedStack.getItem(), oreMultiplier, crushedStack.getMetadata()))
                    .duration(10)
                    .EUt(16);
                
                forgeHammerBuilder.buildAndRegister();
            } catch (Exception e) {
            }
        }
    }

    private static Material getOreByProduct(OreProperty oreProp, Material defaultMaterial) {
        if (oreProp.getOreByProducts().isEmpty()) {
            return defaultMaterial;
        }
        return oreProp.getOreByProducts().get(0);
    }
}
