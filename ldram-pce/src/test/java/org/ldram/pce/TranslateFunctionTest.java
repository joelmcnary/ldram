/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.pce;

import org.junit.jupiter.api.Test;
import org.ldram.common.ldraw.graphics.RotationData;
import org.ldram.common.ldraw.graphics.ScaleData;
import org.ldram.common.ldraw.graphics.ThreeDPoint;
import org.ldram.common.ldraw.graphics.TransformationData;
import org.ldram.pce.functions.TranslateFunction;
import org.ldram.pce.scene.Actor;

public class TranslateFunctionTest {

	@Test
	public void testTranslateComponentToRelativeTranslation() {
		// Given a component at position 50, 50, 70
		// and oriented at a 50, -40, 60 pitch/yaw/roll
		// and scaled to 2, 1, 5
		ThreeDPoint position = new ThreeDPoint(50.0, 50.0, 70.0);
		RotationData rotDat = new RotationData(50.0, -40.0, 60.0);
		ScaleData scale = new ScaleData(2.0, 1.0, 5.0);
		Actor nc = new Actor();
		long startFrame = 0L;
		nc.setDataAt(startFrame, new TransformationData(position, rotDat, scale));

		// When the component is shifted to a position 10, 0, -20 relative to its
		// current position
		// And rotated 360, 0, -20 relative to its current orientation
		// And scaled to a size .5, 1, .2 relative to its current scale
		// over a period of 10 frames
		ThreeDPoint relativeDestination = new ThreeDPoint(10.0, 0.0, -20.0);
		RotationData relativeRotation = new RotationData(360.0, 0.0, -20.0);
		ScaleData relativeSize = new ScaleData(.5, 1.0, .2);
		TransformationData relativeData = new TransformationData(relativeDestination, relativeRotation, relativeSize);
		long numFrames = 10L;
		boolean isAbsolute = false;
		TranslateFunction translate = new TranslateFunction(0, nc, relativeData, numFrames, isAbsolute);

		for (long frameNum = startFrame; frameNum < startFrame + numFrames; frameNum++) {
			translate.runTransformation(frameNum);
		}

		// Then the object is at position {position}, orientation {orientation},
		// and size {scale} at {frame number}
		// |position |orientation | scale |frame number|
		// |---------|------------|----------|------------|
		// |55,50,60 | 230,-40,50 |1.5,1,3 | 4 |
		// |57,50,56 | 302,-40,46 |1.3,1,2.2 | 6 |
		// |60,50,50 | 410,-40,40 |1,1,1 | 9 |

		PCETestUtil.assertTransformation(nc,
				new TransformationData(
						new ThreeDPoint(55.0, 50.0, 60.0),
						new RotationData(230.0, -40.0, 50.0),
						new ScaleData(1.5, 1.0, 3)),
				4L);
		PCETestUtil.assertTransformation(nc,
				new TransformationData(
						new ThreeDPoint(57.0, 50.0, 56.0),
						new RotationData(302.0, -40.0, 46.0),
						new ScaleData(1.3, 1.0, 2.2)),
				6L);
		PCETestUtil.assertTransformation(nc,
				new TransformationData(
						new ThreeDPoint(60.0, 50.0, 50.0),
						new RotationData(410.0, -40.0, 40.0),
						new ScaleData(1.0, 1.0, 1.0)),
				9L);
	}

	@Test
	public void testTranslateComponentToAbsoluteTranslation() {
		// Given a component at position 50, 50, 70
		// and oriented at a 50, -40, 60 pitch/yaw/roll
		// and scaled to 2, 1, 5
		ThreeDPoint position = new ThreeDPoint(50.0, 50.0, 70.0);
		RotationData rotDat = new RotationData(50.0, -40.0, 60.0);
		ScaleData scale = new ScaleData(2.0, 1.0, 5.0);
		Actor nc = new Actor();
		long startFrame = 0L;
		nc.setDataAt(startFrame, new TransformationData(position, rotDat, scale));

		// When the component is shifted to the absolute position 10, 0, -20
		// And is rotated to an absolute orientation of 360, 0, -20
		// And is scaled to te absolute size 1, 1, 1
		// over a period of 10 frames
		ThreeDPoint absoluteDestination = new ThreeDPoint(10.0, 0.0, -20.0);
		RotationData absoluteRotation = new RotationData(360.0, 0.0, -20.0);
		ScaleData absoluteSize = new ScaleData(1.0, 1.0, 1.0);
		TransformationData absoluteData = new TransformationData(absoluteDestination, absoluteRotation, absoluteSize);
		long numFrames = 10L;
		boolean isAbsolute = true;
		TranslateFunction translate = new TranslateFunction(0, nc, absoluteData, numFrames, isAbsolute);

		for (long frameNum = startFrame; frameNum < startFrame + numFrames; frameNum++) {
			translate.runTransformation(frameNum);
		}

		// Then the object is at position {position}, orientation {orientation},
		// and size {scale} at {frame number}
		// |position |orientation | scale |frame number|
		// |---------|------------|----------|------------|
		// |30,25,25 | 205,-20,20 |1.5,1,3 | 4 |
		// |22,15,7 | 267,-12,4 |1.3,1,2.2 | 6 |
		// |10,0,-20 | 360, 0,-20 |1,1,1 | 9 |

		PCETestUtil.assertTransformation(nc,
				new TransformationData(
						new ThreeDPoint(30.0, 25.0, 25.0),
						new RotationData(205.0, -20.0, 20.0),
						new ScaleData(1.5, 1.0, 3)),
				4L);
		PCETestUtil.assertTransformation(nc,
				new TransformationData(
						new ThreeDPoint(22.0, 15.0, 7.0),
						new RotationData(267.0, -12.0, 4.0),
						new ScaleData(1.3, 1.0, 2.2)),
				6L);
		PCETestUtil.assertTransformation(nc,
				new TransformationData(
						new ThreeDPoint(10.0, 0.0, -20.0),
						new RotationData(360.0, 0.0, -20.0),
						new ScaleData(1.0, 1.0, 1.0)),
				9L);
	}
}
