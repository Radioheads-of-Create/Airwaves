package dev.radioheads.airwaves.integration.ponder.scenes;

import dev.radioheads.airwaves.integration.ponder.AirwaveSceneBuilder;
import dev.radioheads.airwaves.integration.ponder.elements.RadioWaveOverlay;
import dev.radioheads.airwaves.registry.AirwaveItems;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.WorldSectionElement;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public class RadioScenes {
    public static void radio(SceneBuilder builder, SceneBuildingUtil util) {
        AirwaveSceneBuilder scene = new AirwaveSceneBuilder(builder);
        RadioWaveOverlay waves = new RadioWaveOverlay();
        scene.title("radio", "Radio");
        scene.configureBasePlate(0,0,9);
        scene.showBasePlate();

        scene.addInstruction(s -> s.addElement(waves));

        scene.idle(80);

        scene.addInstruction(s -> waves.setVisible(false));

    }

    public static void telephone(SceneBuilder builder, SceneBuildingUtil util) {
        AirwaveSceneBuilder scene = new AirwaveSceneBuilder(builder);
        AirwaveSceneBuilder.AirwaveWorldInstructions instructions = scene.instructions();

        scene.title("telephone", "Telephone");
        scene.configureBasePlate(0,0,5);
        scene.showBasePlate();

        Selection telephoneMiddle = util.select().fromTo(2,1,2,2,1,2);

        Selection telephoneOuter = util.select().fromTo(1,1,2,1,1,2)
                .add(util.select().fromTo(3,1,2,3,1,2));

        Selection insulator = util.select().fromTo(2,1,3,2,1,3);

        Vec3 telephoneMiddlePos = util.vector().topOf(util.grid().at(2,1,2));

        Vec3 telephoneOuterPos1 = util.vector().topOf(util.grid().at(1,1,2));

        Vec3 telephoneOuterPos2 = util.vector().topOf(util.grid().at(3,1,2));

        Vec3 insulatorPos = util.vector().topOf(util.grid().at(2,1,3));

        ElementLink<WorldSectionElement> middleElement = scene.world().showIndependentSection(telephoneMiddle, Direction.DOWN);

        scene.idle(40);

        scene.overlay().showText(50)
                .pointAt(telephoneMiddlePos)
                .colored(PonderPalette.BLUE)
                .placeNearTarget()
                .text("This is a telephone");

        scene.idle(60);

        scene.overlay().showText(50)
                .attachKeyFrame()
                .pointAt(telephoneMiddlePos)
                .colored(PonderPalette.BLUE)
                .placeNearTarget()
                .text("To use it, you need to do two things first...");

        scene.idle(60);

        scene.world().hideIndependentSection(middleElement, Direction.UP);

        ElementLink<WorldSectionElement> outerElement = scene.world().showIndependentSection(telephoneOuter, Direction.DOWN);

        ElementLink<WorldSectionElement> insulatorElement = scene.world().showIndependentSection(insulator, Direction.DOWN);

        scene.idle(40);

        scene.overlay().showText(50)
                .attachKeyFrame()
                .pointAt(telephoneOuterPos2)
                .colored(PonderPalette.BLUE)
                .placeNearTarget()
                .text("1. Right-click with an earpiece to attach it to the telephone");

        scene.idle(40);

        scene.overlay().showControls(telephoneOuterPos2, Pointing.DOWN, 20)
                .rightClick()
                .withItem(new ItemStack(AirwaveItems.TELEPHONE_EARPIECE.get()));
        scene.idle(30);

        scene.overlay().showControls(telephoneOuterPos1, Pointing.DOWN, 20)
                .rightClick()
                .withItem(new ItemStack(AirwaveItems.TELEPHONE_EARPIECE.get()));
        scene.idle(60);

        scene.overlay().showText(50)
                .attachKeyFrame()
                .pointAt(telephoneOuterPos2)
                .colored(PonderPalette.BLUE)
                .placeNearTarget()
                .text("2. Connect the telephone to a telephone network");

        scene.idle(70);

        scene.overlay().showControls(insulatorPos, Pointing.DOWN, 20)
                .rightClick()
                .withItem(new ItemStack(AirwaveItems.COPPER_CABLE_SPOOL.get()));

        scene.idle(30);

        scene.overlay().showControls(telephoneOuterPos1, Pointing.DOWN, 20)
                .rightClick()
                .withItem(new ItemStack(AirwaveItems.COPPER_CABLE_SPOOL.get()));

        instructions.connectCables(telephoneOuterPos1, insulatorPos);
        scene.idle(30);

        scene.overlay().showControls(insulatorPos, Pointing.DOWN, 20)
                .rightClick()
                .withItem(new ItemStack(AirwaveItems.COPPER_CABLE_SPOOL.get()));

        scene.idle(30);

        scene.overlay().showControls(telephoneOuterPos2, Pointing.DOWN, 20)
                .rightClick()
                .withItem(new ItemStack(AirwaveItems.COPPER_CABLE_SPOOL.get()));

        instructions.connectCables(telephoneOuterPos2, insulatorPos);
        scene.idle(30);

        scene.overlay().showText(50)
                .attachKeyFrame()
                .pointAt(telephoneOuterPos1)
                .colored(PonderPalette.BLUE)
                .placeNearTarget()
                .text("Now each telephone has a number you can call!");

        scene.idle(60);

        scene.overlay().showText(70)
                .attachKeyFrame()
                .pointAt(telephoneOuterPos2)
                .colored(PonderPalette.BLUE)
                .placeNearTarget()
                .text("You can view the number by hovering over the earpiece with your mouse in your inventory");

        scene.idle(70);

        scene.overlay().showText(30)
                .colored(PonderPalette.RED)
                .text("*RING, RING*");

        scene.idle(15);

        scene.overlay().showControls(telephoneOuterPos2, Pointing.DOWN, 20)
                .rightClick();

        scene.idle(5);

        scene.overlay().showText(40)
                .pointAt(telephoneOuterPos2)
                .colored(PonderPalette.BLUE)
                .placeNearTarget()
                .text("Hello?");
    }
}
