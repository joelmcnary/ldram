/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.pce;

import java.io.File;
import java.io.IOException;
import java.util.Map;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.ldram.common.ldraw.graphics.RotationData;
import org.ldram.common.ldraw.graphics.ScaleData;
import org.ldram.common.ldraw.graphics.ThreeDPoint;
import org.ldram.common.ldraw.graphics.TransformationData;
import org.ldram.grammar.ParseException;
import org.ldram.pce.exception.InterpreterRuntimeException;
import org.ldram.pce.handlers.LDRAMTopLevelHandler;
import org.ldram.pce.scene.Actor;
import org.ldram.pce.scene.Scene;
import org.ldram.pce.semantics.Context;
import org.ldram.pce.semantics.ProcessingData;

public class LdramInterpretationTest {

	@Test
	public void testShiftFile() throws IOException, InterpreterRuntimeException, ParseException {
		// Given the Shift.ldram file
		File dir = TestUtil.createTestDir("testShiftFile");
		File shiftLdram = TestUtil.copyTestDataResourceToDir("Shift.ldram", dir);
		// And the twobricks.mpd file
		TestUtil.copyTestDataResourceToDir("twobricks.mpd", dir);

		// When a scene is constructed from the files
		ProcessingData data = new ProcessingData();
		data.setScript(shiftLdram);
		Context context = new Context(data);
		LDRAMTopLevelHandler parser = new LDRAMTopLevelHandler(context);
		parser.interpretFile(data.getScript());
		new PositionCalculationEngine().createFrames(data);

		// The the scene as 750 frames
		Assertions.assertTrue(750 == data.getEndFrame());

		// And one root object named SCENE, brick1 and brick2 in the scene
		Scene scene = data.getScene();
		Assertions.assertNotNull(scene);
		Map<String, Actor> components = scene.getRootComponents(0);

		System.out.println(components);

		Assertions.assertEquals(1, components.size());
		Assertions.assertTrue(components.containsKey("SCENE"));

		// And the scene contains two component, brick1 and brick 2
		Actor sceneComponent = components.get("SCENE");
		components = sceneComponent.getSubComponents(0);

		Assertions.assertEquals(2, components.size());

		Assertions.assertTrue(components.containsKey("brick1"));
		Assertions.assertTrue(components.containsKey("brick2"));

		// And the object {object} has the position {position} at frame{}
		// |object|position|orientation|scale|frame|
		// |------|--------|-----------|-----|-----|
		// |brick1|-70,40,-50|0,0,0|1,1,1|0|
		// |brick1|-70,40,-50|0,0,0|1,1,1|49|
		// |brick1|-70,40,-50|0,0,0|1,1,1|249|
		// |brick1|-70,40,-50|0,0,0|1,1,1|499|
		// |brick1|-70,40,-50|0,0,0|1,1,1|749|
		// |brick2|10,40,-50|0,0,0|1,1,1|0|
		// |brick2|10,40,-50|0,0,0|1,1,1|49|
		// |brick2|10,13.33,-50|0,0,0|1,1,1|249|
		// |brick2|-70,5.33,-50|0,0,0|1,1,1|499|
		// |brick2|-70,16,-50|0,0,0|1,1,1|749|

		Actor brick1 = components.get("brick1");

		PCETestUtil.assertTransformation(brick1,
				new TransformationData(
						new ThreeDPoint(-70.0, 40.0, -50.0),
						new RotationData(0.0, 0.0, 0.0),
						new ScaleData(1.0, 1.0, 1.0)),
				0L);
		PCETestUtil.assertTransformation(brick1,
				new TransformationData(
						new ThreeDPoint(-70.0, 40.0, -50.0),
						new RotationData(0.0, 0.0, 0.0),
						new ScaleData(1.0, 1.0, 1.0)),
				49L);
		PCETestUtil.assertTransformation(brick1,
				new TransformationData(
						new ThreeDPoint(-70.0, 40.0, -50.0),
						new RotationData(0.0, 0.0, 0.0),
						new ScaleData(1.0, 1.0, 1.0)),
				249L);
		PCETestUtil.assertTransformation(brick1,
				new TransformationData(
						new ThreeDPoint(-70.0, 40.0, -50.0),
						new RotationData(0.0, 0.0, 0.0),
						new ScaleData(1.0, 1.0, 1.0)),
				499L);
		PCETestUtil.assertTransformation(brick1,
				new TransformationData(
						new ThreeDPoint(-70.0, 40.0, -50.0),
						new RotationData(0.0, 0.0, 0.0),
						new ScaleData(1.0, 1.0, 1.0)),
				749L);

		Actor brick2 = components.get("brick2");

		PCETestUtil.assertTransformation(brick2,
				new TransformationData(
						new ThreeDPoint(10.0, 40.0, -50.0),
						new RotationData(0.0, 0.0, 0.0),
						new ScaleData(1.0, 1.0, 1.0)),
				0L);
		PCETestUtil.assertTransformation(brick2,
				new TransformationData(
						new ThreeDPoint(10.0, 40.0, -50.0),
						new RotationData(0.0, 0.0, 0.0),
						new ScaleData(1.0, 1.0, 1.0)),
				50L);
		PCETestUtil.assertTransformation(brick2,
				new TransformationData(
						new ThreeDPoint(10.0, (13.0 + (1.0 / 3.0)), -50.0),
						new RotationData(0.0, 0.0, 0.0),
						new ScaleData(1.0, 1.0, 1.0)),
				249L);
		PCETestUtil.assertTransformation(brick2,
				new TransformationData(
						new ThreeDPoint(-70.0, (5.0 + (1.0 / 3.0)), -50.0),
						new RotationData(0.0, 0.0, 0.0),
						new ScaleData(1.0, 1.0, 1.0)),
				499L);
		PCETestUtil.assertTransformation(brick2,
				new TransformationData(
						new ThreeDPoint(-70.0, 16.0, -50.0),
						new RotationData(0.0, 0.0, 0.0),
						new ScaleData(1.0, 1.0, 1.0)),
				749L);

		// CleanUp
		TestUtil.deleteDir(dir);
	}

	@Test
	public void testScaleFile() throws IOException, InterpreterRuntimeException, ParseException {
		// Given the Scale.ldram file
		File dir = TestUtil.createTestDir("testScaleFile");
		File shiftLdram = TestUtil.copyTestDataResourceToDir("Scale.ldram", dir);
		// And the twobricks.mpd file
		TestUtil.copyTestDataResourceToDir("twobricks.mpd", dir);

		// When a scene is constructed from the files
		ProcessingData data = new ProcessingData();
		data.setScript(shiftLdram);
		Context context = new Context(data);
		LDRAMTopLevelHandler parser = new LDRAMTopLevelHandler(context);
		parser.interpretFile(data.getScript());
		new PositionCalculationEngine().createFrames(data);

		// The the scene as 750 frames
		Assertions.assertTrue(750 == data.getEndFrame());

		// And one root object named SCENE, brick1 and brick2 in the scene
		Scene scene = data.getScene();
		Assertions.assertNotNull(scene);
		Map<String, Actor> components = scene.getRootComponents(0);

		System.out.println(components);

		Assertions.assertEquals(1, components.size());
		Assertions.assertTrue(components.containsKey("SCENE"));

		// And the scene contains two component, brick1 and brick 2
		Actor sceneComponent = components.get("SCENE");
		components = sceneComponent.getSubComponents(0);

		Assertions.assertEquals(2, components.size());

		Assertions.assertTrue(components.containsKey("brick1"));
		Assertions.assertTrue(components.containsKey("brick2"));

		// And the object {object} has the position {position} at frame{}
		// |object|position|orientation|scale|frame|
		// |------|--------|-----------|-----|-----|
		// |brick1|-70,40,-50|0,0,0|1,1,1|0|
		// |brick1|-70,40,-50|0,0,0|1,1,1|49|
		// |brick1|-70,40,-50|0,0,0|1,1,1|249|
		// |brick1|-70,40,-50|0,0,0|1,1,1|359|
		// |brick1|-70,40,-50|0,0,0|1,1,1|499|
		// |brick1|-70,40,-50|0,0,0|1,1,1|749|
		// |brick2|10,40,-50|0,0,0|1,1,1|0|
		// |brick2|10,40,-50|0,0,0|1,1,1|49|
		// |brick2|10,13.33,-50|0,0,0|1,1,1|249|
		// |brick2|10,13.33,-50|0,0,0|1,1,1|359|
		// |brick2|-70,5.33,-50|0,0,0|1,1,1|499|
		// |brick2|-70,16,-50|0,0,0|1,1,1|749|

		Actor brick1 = components.get("brick1");

		PCETestUtil.assertTransformation(brick1,
				new TransformationData(
						new ThreeDPoint(-70.0, 40.0, -50.0),
						new RotationData(0.0, 0.0, 0.0),
						new ScaleData(1.0, 1.0, 1.0)),
				0L);
		PCETestUtil.assertTransformation(brick1,
				new TransformationData(
						new ThreeDPoint(-70.0, 40.0, -50.0),
						new RotationData(0.0, 0.0, 0.0),
						new ScaleData(1.0, 1.0, 1.0)),
				49L);
		PCETestUtil.assertTransformation(brick1,
				new TransformationData(
						new ThreeDPoint(-70.0, 40.0, -50.0),
						new RotationData(0.0, 0.0, 0.0),
						new ScaleData(1.0, 1.0, 1.0)),
				249L);
		PCETestUtil.assertTransformation(brick1,
				new TransformationData(
						new ThreeDPoint(-70.0, 40.0, -50.0),
						new RotationData(0.0, 0.0, 0.0),
						new ScaleData(1.0, 1.0, 1.0)),
				359L);
		PCETestUtil.assertTransformation(brick1,
				new TransformationData(
						new ThreeDPoint(-70.0, 40.0, -50.0),
						new RotationData(0.0, 0.0, 0.0),
						new ScaleData(1.0, 1.0, 1.0)),
				499L);
		PCETestUtil.assertTransformation(brick1,
				new TransformationData(
						new ThreeDPoint(-70.0, 40.0, -50.0),
						new RotationData(0.0, 0.0, 0.0),
						new ScaleData(1.0, 1.0, 1.0)),
				749L);

		Actor brick2 = components.get("brick2");

		PCETestUtil.assertTransformation(brick2,
				new TransformationData(
						new ThreeDPoint(10.0, 40.0, -50.0),
						new RotationData(0.0, 0.0, 0.0),
						new ScaleData(1.0, 1.0, 1.0)),
				0L);
		PCETestUtil.assertTransformation(brick2,
				new TransformationData(
						new ThreeDPoint(10.0, 40.0, -50.0),
						new RotationData(0.0, 0.0, 0.0),
						new ScaleData(1.0, 1.0, 1.0)),
				50L);
		PCETestUtil.assertTransformation(brick2,
				new TransformationData(
						new ThreeDPoint(10.0, (-13.0 - (1.0 / 3.0)), -50.0),
						new RotationData(0.0, 0.0, 0.0),
						new ScaleData(1.0, 1.0, 1.0)),
				249L);
		PCETestUtil.assertTransformation(brick2,
				new TransformationData(
						new ThreeDPoint(-22.0, -40.0, -50.0),
						new RotationData(0.0, -108.0, 0.0),
						new ScaleData(1.8, 1.8, 1.8)),
				359L);
		PCETestUtil.assertTransformation(brick2,
				new TransformationData(
						new ThreeDPoint(-70.0, (-21.0 - (1.0 / 3.0)), -50.0),
						new RotationData(0.0, -270.0, 0.0),
						new ScaleData(1.0, 1.0, 1.0)),
				499L);
		PCETestUtil.assertTransformation(brick2,
				new TransformationData(
						new ThreeDPoint(-70.0, 16.0, -50.0),
						new RotationData(0.0, -270.0, 0.0),
						new ScaleData(1.0, 1.0, 1.0)),
				749L);

		// CleanUp
		TestUtil.deleteDir(dir);
	}

	@Test
	public void testModuleFile() throws IOException, InterpreterRuntimeException, ParseException {
		// Given the Module.ldram file
		File dir = TestUtil.createTestDir("testModuleFile");
		File shiftLdram = TestUtil.copyTestDataResourceToDir("Module.ldram", dir);
		// And the twobricks.mpd file
		TestUtil.copyTestDataResourceToDir("twobricks.mpd", dir);
		// And the TestModule.mpd file
		TestUtil.copyTestDataResourceToDir("TestModule.ldram", dir);

		// When a scene is constructed from the files
		ProcessingData data = new ProcessingData();
		data.setScript(shiftLdram);
		Context context = new Context(data);
		LDRAMTopLevelHandler parser = new LDRAMTopLevelHandler(context);
		parser.interpretFile(data.getScript());
		new PositionCalculationEngine().createFrames(data);

		// The the scene has 750 frames
		Assertions.assertTrue(750 == data.getEndFrame());

		// And one root object named SCENE, brick1 and brick2 in the scene
		Scene scene = data.getScene();
		Assertions.assertNotNull(scene);
		Map<String, Actor> components = scene.getRootComponents(0);

		System.out.println(components);

		Assertions.assertEquals(1, components.size());
		Assertions.assertTrue(components.containsKey("SCENE"));

		// And the scene contains two component, brick1 and brick 2
		Actor sceneComponent = components.get("SCENE");
		components = sceneComponent.getSubComponents(0);

		Assertions.assertEquals(2, components.size());

		Assertions.assertTrue(components.containsKey("brick1"));
		Assertions.assertTrue(components.containsKey("brick2"));

		// And the object {object} has the position {position} at frame{}
		// |object|position|orientation|scale|frame|
		// |------|--------|-----------|-----|-----|
		// |brick1|-70,40,-50|0,0,0|1,1,1|0|
		// |brick1|-70,40,-50|0,0,0|1,1,1|49|
		// |brick1|-70,40,-50|0,0,0|1,1,1|249|
		// |brick1|-70,40,-50|0,0,0|1,1,1|359|
		// |brick1|-70,40,-50|0,0,0|1,1,1|499|
		// |brick1|-70,40,-50|0,0,0|1,1,1|749|
		// |brick2|10,40,-50|0,0,0|1,1,1|0|
		// |brick2|10,40,-50|0,0,0|1,1,1|49|
		// |brick2|10,13.33,-50|0,0,0|1,1,1|249|
		// |brick2|10,13.33,-50|0,0,0|1,1,1|359|
		// |brick2|-70,5.33,-50|0,0,0|1,1,1|499|
		// |brick2|-70,16,-50|0,0,0|1,1,1|749|

		Actor brick1 = components.get("brick1");

		PCETestUtil.assertTransformation(brick1,
				new TransformationData(
						new ThreeDPoint(-70.0, 40.0, -50.0),
						new RotationData(0.0, 0.0, 0.0),
						new ScaleData(1.0, 1.0, 1.0)),
				0L);
		PCETestUtil.assertTransformation(brick1,
				new TransformationData(
						new ThreeDPoint(-70.0, 40.0, -50.0),
						new RotationData(0.0, 0.0, 0.0),
						new ScaleData(1.0, 1.0, 1.0)),
				49L);
		PCETestUtil.assertTransformation(brick1,
				new TransformationData(
						new ThreeDPoint(-70.0, 40.0, -50.0),
						new RotationData(0.0, 0.0, 0.0),
						new ScaleData(1.0, 1.0, 1.0)),
				249L);
		PCETestUtil.assertTransformation(brick1,
				new TransformationData(
						new ThreeDPoint(-70.0, 40.0, -50.0),
						new RotationData(0.0, 0.0, 0.0),
						new ScaleData(1.0, 1.0, 1.0)),
				359L);
		PCETestUtil.assertTransformation(brick1,
				new TransformationData(
						new ThreeDPoint(-70.0, 40.0, -50.0),
						new RotationData(0.0, 0.0, 0.0),
						new ScaleData(1.0, 1.0, 1.0)),
				499L);
		PCETestUtil.assertTransformation(brick1,
				new TransformationData(
						new ThreeDPoint(-70.0, 40.0, -50.0),
						new RotationData(0.0, 0.0, 0.0),
						new ScaleData(1.0, 1.0, 1.0)),
				749L);

		Actor brick2 = components.get("brick2");

		PCETestUtil.assertTransformation(brick2,
				new TransformationData(
						new ThreeDPoint(10.0, 40.0, -50.0),
						new RotationData(0.0, 0.0, 0.0),
						new ScaleData(1.0, 1.0, 1.0)),
				0L);
		PCETestUtil.assertTransformation(brick2,
				new TransformationData(
						new ThreeDPoint(10.0, 40.0, -50.0),
						new RotationData(0.0, 0.0, 0.0),
						new ScaleData(1.0, 1.0, 1.0)),
				50L);
		PCETestUtil.assertTransformation(brick2,
				new TransformationData(
						new ThreeDPoint(10.0, (13.0 + (1.0 / 3.0)), -50.0),
						new RotationData(0.0, 0.0, 0.0),
						new ScaleData(1.0, 1.0, 1.0)),
				249L);
		PCETestUtil.assertTransformation(brick2,
				new TransformationData(
						new ThreeDPoint(-66.314, 0.0, -50.0),
						new RotationData(0.0, -108.0, 288.0),
						new ScaleData(1.0, 1.0, 1.0)),
				359L);
		PCETestUtil.assertTransformation(brick2,
				new TransformationData(
						new ThreeDPoint(-70.0, (5.0 + (1.0 / 3.0)), -50.0),
						new RotationData(0.0, -270.0, 720.0),
						new ScaleData(1.0, 1.0, 1.0)),
				499L);
		PCETestUtil.assertTransformation(brick2,
				new TransformationData(
						new ThreeDPoint(-70.0, 16.0, -50.0),
						new RotationData(0.0, -270.0, 720.0),
						new ScaleData(1.0, 1.0, 1.0)),
				749L);

		// CleanUp
		TestUtil.deleteDir(dir);
	}
}
