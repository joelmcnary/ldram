/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.pce;

import java.io.File;
import java.io.IOException;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.ldram.common.ldraw.graphics.RotationData;
import org.ldram.common.ldraw.graphics.ThreeDPoint;
import org.ldram.common.ldraw.graphics.TransformationData;
import org.ldram.grammar.ParseException;
import org.ldram.pce.camera.CameraCommands;
import org.ldram.pce.camera.CameraGlobePosition;
import org.ldram.pce.camera.CameraLookAt;
import org.ldram.pce.camera.CameraPosition;
import org.ldram.pce.exception.InterpreterRuntimeException;
import org.ldram.pce.functions.RotateFunction;
import org.ldram.pce.functions.ShiftFunction;
import org.ldram.pce.handlers.LDRAMTopLevelHandler;
import org.ldram.pce.scene.Scene;
import org.ldram.pce.semantics.Context;
import org.ldram.pce.semantics.ProcessingData;

public class CameraTest {

	@Test
	public void testCameraLookAt() {
		// Given a scene
		Scene scene = new Scene();

		// When the CAMERA_LOOKAT is set to 40, -40, 40
		CameraLookAt cla = (CameraLookAt) scene.getActor(Scene.CAMERA_LOOKAT, 0);
		ThreeDPoint lookAt = new ThreeDPoint(40, -40, 40);
		TransformationData data = new TransformationData(lookAt, null, null);
		cla.setDataAt(0, data);

		// Then the camera commands are "-cc0.0,0.0,0.0 -cla40.0,-40.0,40.0 -cra0"
		CameraCommands cameraCommands = scene.getCameraCommands(0L);
		String cameraParams = cameraCommands.toString();
		System.out.println(cameraParams);
		Assertions.assertTrue("-cc0.0,0.0,0.0 -cla40.0,-40.0,40.0 -cra0.0".equals(cameraParams));
	}

	@Test
	public void testCameraPosition() {
		// Given a scene
		Scene scene = new Scene();

		// When the CAMERA_POSITION is set to 40, -40, 40
		CameraPosition cla = (CameraPosition) scene.getActor(Scene.CAMERA, 0);
		ThreeDPoint cameraPoistion = new ThreeDPoint(40, -40, 40);
		TransformationData data = new TransformationData(cameraPoistion, null, null);
		cla.setDataAt(0, data);

		// Then the camera commands are "-cc40.0,-40.0,40.0 -cla0.0,0.0,0.0 -cra0"
		CameraCommands cameraCommands = scene.getCameraCommands(0L);
		String cameraParams = cameraCommands.toString();
		System.out.println(cameraParams);
		Assertions.assertTrue("-cc40.0,-40.0,40.0 -cla0.0,0.0,0.0 -cra0.0".equals(cameraParams));
	}

	@Test
	public void testCameraGlobePosition() {
		// Given a scene
		Scene scene = new Scene();

		// When the CAMERA_GLOBE_POSITION is set to 87, 32, 0
		CameraGlobePosition cla = (CameraGlobePosition) scene.getActor(Scene.CAMERA_GLOBE, 0);
		RotationData cameraGlobePosition = new RotationData(87, 32, 0);
		TransformationData data = new TransformationData(null, cameraGlobePosition, null);
		cla.setDataAt(0, data);

		// Then the camera commands are -cg87.0,32.0,0.0 -cra0.0
		CameraCommands cameraCommands = scene.getCameraCommands(0L);
		String cameraParams = cameraCommands.toString();
		System.out.println(cameraParams);
		Assertions.assertTrue("-cg87.0,32.0,0.0 -cra0.0".equals(cameraParams));
	}

	@Test
	public void testShiftCameraToRelativePosition() {
		// Given a Scene with a camera at 50, 50, 70
		Scene scene = new Scene();
		CameraPosition cameraPosition = (CameraPosition) scene.getActor(Scene.CAMERA, 0);
		ThreeDPoint position = new ThreeDPoint(50.0, 50.0, 70.0);
		long startFrame = 0L;
		cameraPosition.setDataAt(startFrame, new TransformationData(position, null, null));

		// When the camera is shifted to a position 10, 0, -20 relative to its
		// current position over a period of 10 frames
		ThreeDPoint relativeDestination = new ThreeDPoint(10.0, 0.0, -20.0);
		long numFrames = 10L;
		boolean isAbsolute = false;
		ShiftFunction shift = new ShiftFunction(0, cameraPosition, relativeDestination, numFrames, isAbsolute);

		for (long frameNum = startFrame; frameNum < startFrame + numFrames; frameNum++) {
			shift.runTransformation(frameNum);
		}

		// Then the camera is at position {position} at {frame number}
		// |position |frame number|
		// |---------|------------|
		// |55,50,60 | 4 |
		// |57,50,56 | 6 |
		// |60,50,50 | 9 |

		PCETestUtil.assertPosition(cameraPosition, new ThreeDPoint(55.0, 50.0, 60.0), 4L);
		PCETestUtil.assertPosition(cameraPosition, new ThreeDPoint(57.0, 50.0, 56.0), 6L);
		PCETestUtil.assertPosition(cameraPosition, new ThreeDPoint(60.0, 50.0, 50.0), 9L);
	}

	@Test
	public void testShiftCameraToAbsolutePosition() {
		// Given a Scene with a camera at 50, 50, 70
		Scene scene = new Scene();
		CameraPosition cameraPosition = (CameraPosition) scene.getActor(Scene.CAMERA, 0);
		ThreeDPoint position = new ThreeDPoint(50.0, 50.0, 70.0);
		long startFrame = 0L;
		cameraPosition.setDataAt(startFrame, new TransformationData(position, null, null));

		// When the camera is shifted to the absolute position 10, 0, -20 over a
		// period of 10 frames
		ThreeDPoint absoluteDestination = new ThreeDPoint(10.0, 0.0, -20.0);
		long numFrames = 10L;
		boolean isAbsolute = true;
		ShiftFunction shift = new ShiftFunction(0, cameraPosition, absoluteDestination, numFrames, isAbsolute);

		for (long frameNum = startFrame; frameNum < startFrame + numFrames; frameNum++) {
			shift.runTransformation(frameNum);
		}

		// Then the camera is at position {position} at {frame number}
		// |position |frame number|
		// |---------|------------|
		// |30,25,25 | 4 |
		// |22,15, 7 | 6 |
		// |10,0,-20 | 9 |

		PCETestUtil.assertPosition(cameraPosition, new ThreeDPoint(30.0, 25.0, 25.0), 4L);
		PCETestUtil.assertPosition(cameraPosition, new ThreeDPoint(22.0, 15.0, 7.0), 6L);
		PCETestUtil.assertPosition(cameraPosition, new ThreeDPoint(10.0, 0.0, -20.0), 9L);
	}

	@Test
	public void testRotateCameraLookat() {
		// Given a Scene with a camera at 280,-500,-320
		Scene scene = new Scene();
		CameraPosition cameraPosition = (CameraPosition) scene.getActor(Scene.CAMERA, 0);
		ThreeDPoint position = new ThreeDPoint(280.0, -500.0, -320.0);
		long startFrame = 0L;
		cameraPosition.setDataAt(startFrame, new TransformationData(position, null, null));

		// And the Camera looat at set to -380,0,150
		CameraLookAt cameraLookAt = (CameraLookAt) scene.getActor(Scene.CAMERA_LOOKAT, 0);
		position = new ThreeDPoint(-380.0, 0.0, 150.0);
		cameraLookAt.setDataAt(startFrame, new TransformationData(position, null, null));

		// When the camera is rotated -360 degrees over the XZ Plane (yaw)
		// over a period of 240 frames
		RotationData cameraRotation = new RotationData(0, -360, 0);
		long numFrames = 240L;
		boolean isAbsolute = false;
		RotateFunction rotate = new RotateFunction(0, cameraPosition, cameraRotation, numFrames, isAbsolute);

		for (long frameNum = startFrame; frameNum < startFrame + numFrames; frameNum++) {
			rotate.runTransformation(frameNum);
		}

		// Then the camera is at position {position} looking at {look_at} at
		// {frame number}
		// |position |look_at |frame number|
		// |---------|--------|------------|
		// |280.0, -500.0, -320.0 |750, 0, 340| 59 |
		// |280.0, -500.0, -320.0 |940.0, 0, -790| 119 |
		// |280.0, -500.0, -320.0 |-190,0,| 179 |

		PCETestUtil.assertPosition(cameraPosition, new ThreeDPoint(280.0, -500.0, -320.0), 59L);
		PCETestUtil.assertPosition(cameraPosition, new ThreeDPoint(280.0, -500.0, -320.0), 119L);
		PCETestUtil.assertPosition(cameraPosition, new ThreeDPoint(280.0, -500.0, -320.0), 179L);

		PCETestUtil.assertPosition(cameraLookAt, new ThreeDPoint(750.0, 0.0, 340.0), 59L);
		PCETestUtil.assertPosition(cameraLookAt, new ThreeDPoint(940.0, 0.0, -790.0), 119L);
		PCETestUtil.assertPosition(cameraLookAt, new ThreeDPoint(-190.0, 0.0, -980.0), 179L);

	}

	@Test
	public void testRotateCameraLookatReverseSpecificationOrder() {
		// Given a Scene with the Camera looat at set to -380,0,150
		Scene scene = new Scene();
		long startFrame = 0L;
		CameraLookAt cameraLookAt = (CameraLookAt) scene.getActor(Scene.CAMERA_LOOKAT, 0);
		ThreeDPoint position = new ThreeDPoint(-380.0, 0.0, 150.0);
		cameraLookAt.setDataAt(startFrame, new TransformationData(position, null, null));

		// And a camera at 280,-500,-320
		CameraPosition cameraPosition = (CameraPosition) scene.getActor(Scene.CAMERA, 0);
		position = new ThreeDPoint(280.0, -500.0, -320.0);
		cameraPosition.setDataAt(startFrame, new TransformationData(position, null, null));

		// When the camera is rotated -360 degrees over the XZ Plane (yaw)
		// over a period of 240 frames
		RotationData cameraRotation = new RotationData(0, -360, 0);
		long numFrames = 240L;
		boolean isAbsolute = false;
		RotateFunction rotate = new RotateFunction(0, cameraPosition, cameraRotation, numFrames, isAbsolute);

		for (long frameNum = startFrame; frameNum < startFrame + numFrames; frameNum++) {
			rotate.runTransformation(frameNum);
		}

		// Then the camera is at position {position} looking at {look_at} at
		// {frame number}
		// |position |look_at |frame number|
		// |---------|--------|------------|
		// |280.0, -500.0, -320.0 |750, 0, 340| 59 |
		// |280.0, -500.0, -320.0 |940.0, 0, -790| 119 |
		// |280.0, -500.0, -320.0 |-190,0,| 179 |

		PCETestUtil.assertPosition(cameraPosition, new ThreeDPoint(280.0, -500.0, -320.0), 59L);
		PCETestUtil.assertPosition(cameraPosition, new ThreeDPoint(280.0, -500.0, -320.0), 119L);
		PCETestUtil.assertPosition(cameraPosition, new ThreeDPoint(280.0, -500.0, -320.0), 179L);

		PCETestUtil.assertPosition(cameraLookAt, new ThreeDPoint(750.0, 0.0, 340.0), 59L);
		PCETestUtil.assertPosition(cameraLookAt, new ThreeDPoint(940.0, 0.0, -790.0), 119L);
		PCETestUtil.assertPosition(cameraLookAt, new ThreeDPoint(-190.0, 0.0, -980.0), 179L);

	}

	@Test
	public void testCameraCommandsInFile() throws IOException, ParseException, InterpreterRuntimeException {
		// Given the pitch.ldram file
		File dir = TestUtil.createTestDir("testCameraCommandsInFile");
		File shiftLdram = TestUtil.copyTestDataResourceToDir("pitch.ldram", dir);
		// And the plane.mpd file
		TestUtil.copyTestDataResourceToDir("plane.mpd", dir);

		// When a scene is constructed from the files
		ProcessingData data = new ProcessingData();
		data.setScript(shiftLdram);
		Context context = new Context(data);
		LDRAMTopLevelHandler parser = new LDRAMTopLevelHandler(context);
		parser.interpretFile(data.getScript());
		new PositionCalculationEngine().createFrames(data);

		// Then the camera commands are "-cc0.0,-0.0,-600.0 -cla0.0,0.0,0.0 -cra0"
		Scene scene = data.getScene();
		CameraCommands cameraCommands = scene.getCameraCommands(15L);
		String cameraParams = cameraCommands.toString();
		System.out.println(cameraParams);
		Assertions.assertEquals("-cc0.0,0.0,-600.0 -cla0.0,0.0,0.0 -cra0.0", cameraParams);

		// CleanUp
		TestUtil.deleteDir(dir);

	}

}
