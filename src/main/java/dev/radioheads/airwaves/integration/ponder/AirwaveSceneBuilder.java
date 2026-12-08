package dev.radioheads.airwaves.integration.ponder;

import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import dev.radioheads.airwaves.api.cable.CableLink;
import dev.radioheads.airwaves.api.cable.CableNode;
import dev.radioheads.airwaves.api.cable.CableTopology;
import dev.radioheads.airwaves.api.cable.CableType;
import dev.radioheads.airwaves.api.cable.Cables;
import dev.radioheads.airwaves.registry.AirwaveCableTypes;
import net.createmod.ponder.api.level.PonderLevel;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class AirwaveSceneBuilder extends CreateSceneBuilder {
    private final AirwaveWorldInstructions airwaveInstructions;

    public AirwaveSceneBuilder(SceneBuilder baseSceneBuilder) {
        super(baseSceneBuilder);
        airwaveInstructions = new AirwaveWorldInstructions();
    }

    public AirwaveWorldInstructions instructions() {
        return airwaveInstructions;
    }

    public class AirwaveWorldInstructions extends WorldInstructions {
        public void connectCables(BlockPos posA, BlockPos posB) {
            addInstruction(scene -> {
                PonderLevel world = scene.getWorld();
                CableNode a = Cables.node(world, posA);
                CableNode b = Cables.node(world, posB);
                if (a == null || b == null) {
                    return;
                }

                CableType type = AirwaveCableTypes.COPPER.get();
                a.links().add(posB, type, CableLink.Flow.OUT);
                b.links().add(posA, type, CableLink.Flow.IN);

                CableTopology.propagate(world, p -> Cables.node(world, p), List.of(posA, posB));

                a.cablesChanged();
                b.cablesChanged();
            });
        }

        public void connectCables(Vec3 pos, Vec3 otherPos) {
            connectCables(BlockPos.containing(pos), BlockPos.containing(otherPos));
        }
    }
}