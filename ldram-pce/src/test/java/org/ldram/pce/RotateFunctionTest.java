/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.pce;

import org.junit.jupiter.api.Test;
import org.ldram.common.ldraw.graphics.RotationData;
import org.ldram.common.ldraw.graphics.TransformationData;
import org.ldram.pce.functions.RotateFunction;
import org.ldram.pce.scene.Actor;

public class RotateFunctionTest {

	@Test
	public void testRotateComponentToRelativeOrientation() {
		// Given a component oriented at a 50, -40, 60 pitch/yaw/roll
		RotationData rotDat = new RotationData(50.0, -40.0, 60.0);
		Actor nc = new Actor();
		long startFrame = 0L;
		nc.setDataAt(startFrame, new TransformationData(null, rotDat, null));

		// When the object is rotated 360, 0, -20 relative to its
		// current orientation over a period of 10 frames
		RotationData relativeRotation = new RotationData(360.0, 0.0, -20.0);
		long numFrames = 10L;
		boolean isAbsolute = false;
		RotateFunction rotate = new RotateFunction(0, nc, relativeRotation, numFrames, isAbsolute);

		for (long frameNum = startFrame; frameNum < startFrame + numFrames; frameNum++) {
			rotate.runTransformation(frameNum);
		}

		// Then the object is at orientation {orientation} at {frame number}
		// |orientation |frame number|
		// |------------|------------|
		// | 230,-40,50 | 4 |
		// | 302,-40,46 | 6 |
		// | 410,-40,40 | 9 |

		PCETestUtil.assertRotation(nc, new RotationData(230.0, -40.0, 50.0), 4L);
		PCETestUtil.assertRotation(nc, new RotationData(302.0, -40.0, 46.0), 6L);
		PCETestUtil.assertRotation(nc, new RotationData(410.0, -40.0, 40.0), 9L);
	}

	@Test
	public void testRotateComponentToAbsoluteOrientation() {
		// Given a component oriented at a 50, -40, 60 pitch/yaw/roll
		RotationData rotDat = new RotationData(50.0, -40.0, 60.0);
		Actor nc = new Actor();
		long startFrame = 0L;
		nc.setDataAt(startFrame, new TransformationData(null, rotDat, null));

		// When the object is rotated to an absolute orientation of 360, 0, -20
		// over a period of 10 frames
		RotationData relativeRotation = new RotationData(360.0, 0.0, -20.0);
		long numFrames = 10L;
		boolean isAbsolute = true;
		RotateFunction rotate = new RotateFunction(0, nc, relativeRotation, numFrames, isAbsolute);

		for (long frameNum = startFrame; frameNum < startFrame + numFrames; frameNum++) {
			rotate.runTransformation(frameNum);
		}

		// Then the object is at orientation {orientation} at {frame number}
		// |orientation |frame number|
		// |------------|------------|
		// |205,-20, 20 | 4 |
		// |267,-12, 4 | 6 |
		// |360, 0,-20 | 9 |

		PCETestUtil.assertRotation(nc, new RotationData(205.0, -20.0, 20.0), 4L);
		PCETestUtil.assertRotation(nc, new RotationData(267.0, -12.0, 4.0), 6L);
		PCETestUtil.assertRotation(nc, new RotationData(360.0, 0.0, -20.0), 9L);
	}
}
