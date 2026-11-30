package dev.radioheads.airwaves.datagen.recipe.airwaves;

import dev.radioheads.airwaves.Airwaves;
import dev.radioheads.airwaves.api.datagen.FoilApplicationRecipeGen;
import dev.radioheads.airwaves.registry.AirwaveItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Items;

import java.util.concurrent.CompletableFuture;

public final class AirwaveFoilApplicationGen extends FoilApplicationRecipeGen {
    public AirwaveFoilApplicationGen(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, Airwaves.MOD_ID);
    }

    GeneratedRecipe
            GRASS_BLOCK = create("grass_block", b -> b
            .require(Items.DIRT)
            .require(AirwaveItems.MOSS_FOIL)
            .output(Items.GRASS_BLOCK)
            .duration(1)
            ),
            MOSS_BLOCK = create("moss_block", b -> b
                    .require(Items.GRASS_BLOCK)
                    .require(AirwaveItems.MOSS_FOIL)
                    .output(Items.MOSS_BLOCK)
                    .duration(1)
            );
}
