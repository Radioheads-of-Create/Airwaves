package dev.radioheads.airwaves.content.item;

import dev.radioheads.airwaves.api.item.ICutCables;
import net.minecraft.world.item.Item;

// Cuts the aimed cable
public class CableCutterItem extends Item implements ICutCables {
    public CableCutterItem(Properties properties) {
        super(properties);
    }
}
