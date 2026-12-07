package dev.radioheads.airwaves.integration;

import dev.radioheads.airwaves.api.util.Pair;
import net.neoforged.bus.api.IEventBus;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public final class IntegrationLoader {
    private static List<Pair<IntegratedMods, Consumer<IEventBus>>> integrations = new ArrayList<>();
    private static boolean constructed = false;

    private static void add(IntegratedMods mod, Consumer<IEventBus> consumer) {
        integrations.add(Pair.of(mod, consumer));
    }

    private static void construct() {
        //TODO: the mods
    }

    public static void init(IEventBus bus) {
        if (constructed) {
            throw new IllegalStateException("IntegrationLoader has already been initialized.");
        }
        constructed = true;
        construct();
        for (var pair : integrations) {
            if (pair.left().isLoaded()) {
                pair.right().accept(bus);
            }
        }

        integrations.clear();
        integrations = null;
    }
}
