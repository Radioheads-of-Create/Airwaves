package dev.radioheads.airwaves.registry;

import dev.radioheads.airwaves.Airwaves;
import dev.radioheads.airwaves.api.content.item.FoilItem;
import dev.radioheads.airwaves.api.foil.FoilType;
import dev.radioheads.airwaves.api.registry.foil.FoilTypeEntry;
import dev.radioheads.airwaves.api.util.ColorUtil;

import java.util.function.Supplier;

public final class AirwaveFoilTypes {
    private AirwaveFoilTypes() {}

    public static final FoilTypeEntry
            MOSS = register("moss", ColorUtil.rgb(124, 156, 30)),
            CREATIVE = register("creative", ColorUtil.rgb(128, 0, 128)),
            COPPER = register("copper", ColorUtil.rgb(184, 115, 51)),
            GOLD = register("gold", ColorUtil.rgb(255, 215, 0)),
            SILVER = register("silver", ColorUtil.rgb(192, 192, 192));

    private static <T extends FoilItem> FoilTypeEntry register(String name, int color) {
        return Airwaves.registrate().foilType(name, () -> new FoilType(color)).register();
    }

    public static Supplier<FoilType> get(String name) {
        return switch (name.toLowerCase()) {
            case "moss" -> MOSS;
            case "creative" -> CREATIVE;
            case "copper" -> COPPER;
            case "gold" -> GOLD;
            case "silver" -> SILVER;
            default -> null;
        };
    }

    public static void init() {}
}
