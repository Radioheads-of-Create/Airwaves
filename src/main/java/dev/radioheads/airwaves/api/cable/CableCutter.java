package dev.radioheads.airwaves.api.cable;

import dev.radioheads.airwaves.api.content.item.CableItem;
import dev.radioheads.airwaves.api.item.ICutCables;
import dev.radioheads.airwaves.integration.sable.blocks.CableNodeSable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

public final class CableCutter {
    // Extra reach for latency
    public static final double SLACK = 1.5;

    public static boolean holding(Player player) {
        for (InteractionHand hand : InteractionHand.values()) {
            if (player.getItemInHand(hand).getItem() instanceof ICutCables) {
                return true;
            }
        }
        return false;
    }

    public static boolean cut(ServerPlayer player, BlockPos from, BlockPos to) {
        Level level = player.level();
        CableNode a = Cables.node(level, from);
        CableNode b = Cables.node(level, to);
        if (!holding(player) || (a == null && b == null)) {
            return false;
        }
        Vec3 fromAnchor = a != null ? CableNodeSable.toGlobal(level, a, a.anchor()) : Vec3.atCenterOf(from);
        Vec3 toAnchor = b != null ? CableNodeSable.toGlobal(level, b, b.anchor()) : Vec3.atCenterOf(to);
        if (CableAim.distance(player.getEyePosition(), fromAnchor, toAnchor) > player.blockInteractionRange() + SLACK) {
            return false;
        }

        Optional<ItemStack> spools = Cables.cut(level, from, to);
        if (spools.isEmpty()) {
            return false;
        }
        player.getInventory().placeItemBackInInventory(spools.get());
        player.containerMenu.broadcastChanges();
        player.displayClientMessage(CableItem.hint("cut"), true);
        player.playSound(SoundEvents.SHEEP_SHEAR);
        return true;
    }
}
