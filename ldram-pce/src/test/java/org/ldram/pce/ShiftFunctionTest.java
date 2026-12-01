/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.pce;

import org.junit.jupiter.api.Test;
import org.ldram.common.ldraw.graphics.ThreeDPoint;
import org.ldram.common.ldraw.graphics.TransformationData;
import org.ldram.pce.functions.ShiftFunction;
import org.ldram.pce.scene.Actor;

public class ShiftFunctionTest {

	@Test
	public void testShiftComponentToRelativePosition() {
		// Given a component at position 50, 50, 70
		Actor nc = new Actor();
		ThreeDPoint position = new ThreeDPoint(50.0, 50.0, 70.0);
		long startFrame = 0L;
		nc.setDataAt(startFrame, new TransformationData(position, null, null));

		// When the component is shifted to a position 10, 0, -20 relative to its
		// current position
		// over a period of 10 frames
		ThreeDPoint relativeDestination = new ThreeDPoint(10.0, 0.0, -20.0);
		long numFrames = 10L;
		boolean isAbsolute = false;
		ShiftFunction shift = new ShiftFunction(0, nc, relativeDestination, numFrames, isAbsolute);

		for (long frameNum = startFrame; frameNum < startFrame + numFrames; frameNum++) {
			shift.runTransformation(frameNum);
		}

		// Then the component is at position {position} at {frame number}
		// |position |frame number|
		// |---------|------------|
		// |55,50,60 | 4 |
		// |57,50,56 | 6 |
		// |60,50,50 | 9 |

		PCETestUtil.assertPosition(nc, new ThreeDPoint(55.0, 50.0, 60.0), 4L);
		PCETestUtil.assertPosition(nc, new ThreeDPoint(57.0, 50.0, 56.0), 6L);
		PCETestUtil.assertPosition(nc, new ThreeDPoint(60.0, 50.0, 50.0), 9L);
	}

	@Test
	public void testShiftComponentToAbsolutePosition() {
		// Given a component at position 50, 50, 70
		Actor nc = new Actor();
		ThreeDPoint position = new ThreeDPoint(50.0, 50.0, 70.0);
		long startFrame = 0L;
		nc.setDataAt(startFrame, new TransformationData(position, null, null));

		// When the component is shifted to the absolute position 10, 0, -20
		// over a period of 10 frames
		ThreeDPoint absoluteDestination = new ThreeDPoint(10.0, 0.0, -20.0);
		long numFrames = 10L;
		boolean isAbsolute = true;
		ShiftFunction shift = new ShiftFunction(0, nc, absoluteDestination, numFrames, isAbsolute);

		for (long frameNum = startFrame; frameNum < startFrame + numFrames; frameNum++) {
			shift.runTransformation(frameNum);
		}

		// Then the component is at position {position} at {frame number}
		// |position |frame number|
		// |---------|------------|
		// |30,25,25 | 4 |
		// |22,15, 7 | 6 |
		// |10,0,-20 | 9 |

		PCETestUtil.assertPosition(nc, new ThreeDPoint(30.0, 25.0, 25.0), 4L);
		PCETestUtil.assertPosition(nc, new ThreeDPoint(22.0, 15.0, 7.0), 6L);
		PCETestUtil.assertPosition(nc, new ThreeDPoint(10.0, 0.0, -20.0), 9L);
	}
}
