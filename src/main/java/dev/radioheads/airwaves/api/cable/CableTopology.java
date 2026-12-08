package dev.radioheads.airwaves.api.cable;

import dev.radioheads.airwaves.integration.sable.blocks.CableNodeSable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import java.util.*;
import java.util.function.Function;

public final class CableTopology {
    private static final int MAX_NODES = 512;

    private CableTopology() {}

    public static void propagate(Level level, Function<BlockPos, CableNode> nodes, Collection<BlockPos> touched) {
        Set<BlockPos> done = new HashSet<>();
        for (BlockPos start : touched) {
            if (done.contains(start)) {
                continue;
            }
            Set<BlockPos> component = component(nodes, start);
            done.addAll(component);

            LineType line = lineOf(nodes, component);
            Map<BlockPos, LineSide> sides = sides(level, nodes, component);

            for (BlockPos pos : component) {
                CableNode node = nodes.apply(pos);
                if (node != null) {
                    node.lineChanged(line, sides.getOrDefault(pos, LineSide.NONE));
                }
            }
        }
    }

    static Set<BlockPos> component(Function<BlockPos, CableNode> nodes, BlockPos start) {
        Set<BlockPos> seen = new HashSet<>(Set.of(start));
        Deque<BlockPos> queue = new ArrayDeque<>(List.of(start));
        while (!queue.isEmpty() && seen.size() < MAX_NODES) {
            CableNode node = nodes.apply(queue.poll());
            if (node == null) {
                continue;
            }
            for (CableLink link : node.links().all()) {
                if (seen.add(link.other())) {
                    queue.add(link.other());
                }
            }
        }
        return seen;
    }

    static LineType lineOf(Function<BlockPos, CableNode> nodes, Collection<BlockPos> component) {
        LineType line = LineType.NONE;
        for (BlockPos pos : component) {
            CableNode node = nodes.apply(pos);
            LineType own = node == null ? LineType.NONE : node.line();
            if (own == LineType.TELEPHONE) {
                return own;
            }
            if (own == LineType.RADIO) {
                line = own;
            }
        }
        return line;
    }

    private record Reach(BlockPos pos, double length, LineSide side) {}

    static Map<BlockPos, LineSide> sides(Level level, Function<BlockPos, CableNode> nodes, Collection<BlockPos> component) {
        PriorityQueue<Reach> queue = new PriorityQueue<>(Comparator.comparingDouble(Reach::length).thenComparingInt(reach -> reach.side().ordinal()));

        for (BlockPos pos : component) {
            CableNode node = nodes.apply(pos);
            if (node == null || node.line() != LineType.TELEPHONE) {
                continue;
            }
            for (CableLink link : node.links().all()) {
                CableNode other = nodes.apply(link.other());
                if (other != null && other.line() == LineType.NONE && link.flow() != CableLink.Flow.BOTH) {
                    LineSide side = link.flow() == CableLink.Flow.OUT ? LineSide.TX : LineSide.RX;
                    queue.add(new Reach(link.other(), length(level, node, other), side));
                }
            }
        }

        Map<BlockPos, LineSide> found = new HashMap<>();
        while (!queue.isEmpty()) {
            Reach reach = queue.poll();
            if (found.putIfAbsent(reach.pos(), reach.side()) != null) {
                continue;
            }
            CableNode node = nodes.apply(reach.pos());
            if (node == null) {
                continue;
            }
            for (CableLink link : node.links().all()) {
                CableNode other = nodes.apply(link.other());
                if (other != null && other.line() == LineType.NONE && !found.containsKey(link.other())) {
                    queue.add(new Reach(link.other(), reach.length() + length(level, node, other), reach.side()));
                }
            }
        }
        return found;
    }

    private static double length(Level level, CableNode a, CableNode b) {
        return CableNodeSable.toGlobal(level, a, a.anchor())
                .distanceTo(CableNodeSable.toGlobal(level, b, b.anchor()));
    }
}