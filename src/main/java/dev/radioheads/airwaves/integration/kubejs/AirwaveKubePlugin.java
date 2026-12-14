package dev.radioheads.airwaves.integration.kubejs;

import dev.latvian.mods.kubejs.error.KubeRuntimeException;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.recipe.schema.RecipeFactoryRegistry;
import dev.radioheads.airwaves.Airwaves;
import dev.radioheads.airwaves.integration.IntegratedMods;
import dev.radioheads.airwaves.integration.kubejs.recipes.AirwavesKubeRecipe;
import net.minecraft.resources.ResourceLocation;

public class AirwaveKubePlugin implements KubeJSPlugin {
    public static final ResourceLocation PROCESSING_RECIPE_FACTORY = Airwaves.asResource("processing");

    @Override
    public void init() {
        if (!IntegratedMods.KUBE_CREATE.isLoaded()) {
            throw new KubeRuntimeException("Airwaves requires KubeJS Create for KubeJS support!");
        }
    }

    @Override
    public void registerRecipeFactories(RecipeFactoryRegistry registry) {
        registry.register(PROCESSING_RECIPE_FACTORY, AirwavesKubeRecipe.class, AirwavesKubeRecipe::new);
    }
}
