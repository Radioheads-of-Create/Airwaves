package dev.radioheads.airwaves.mixins;

import dev.radioheads.airwaves.core.ServerLevelAirwave;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin implements ServerLevelAirwave {
}
