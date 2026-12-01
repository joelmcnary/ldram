/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.pce;

import org.junit.jupiter.api.Test;
import org.ldram.common.ldraw.graphics.ScaleData;
import org.ldram.common.ldraw.graphics.TransformationData;
import org.ldram.pce.functions.ScaleFunction;
import org.ldram.pce.scene.Actor;

public class ScaleFunctionTest {

	@Test
	public void testScaleComponentToRelativeSize() {
		// Given a component with scaled to 2, 1, 5
		Actor nc = new Actor();
		ScaleData scale = new ScaleData(2.0, 1.0, 5.0);
		long startFrame = 0L;
		nc.setDataAt(startFrame, new TransformationData(null, null, scale));

		// When the component is scaled to a size .5, 1, .2 relative to its
		// current size over a period of 10 frames
		ScaleData relativeSize = new ScaleData(.5, 1.0, .2);
		long numFrames = 10L;
		boolean isAbsolute = false;
		ScaleFunction scaleFunc = new ScaleFunction(0, nc, relativeSize, numFrames, isAbsolute);

		for (long frameNum = startFrame; frameNum < startFrame + numFrames; frameNum++) {
			scaleFunc.runTransformation(frameNum);
		}

		// Then the component is at size {scale} at {frame number}
		// |scale |frame number|
		// |---------|------------|
		// |1.5,1,3 | 4 |
		// |1.3,1,2.2 | 6 |
		// |1,1,1 | 9 |

		PCETestUtil.assertScaling(nc, new ScaleData(1.5, 1.0, 3), 4L);
		PCETestUtil.assertScaling(nc, new ScaleData(1.3, 1.0, 2.2), 6L);
		PCETestUtil.assertScaling(nc, new ScaleData(1.0, 1.0, 1.0), 9L);
	}

	@Test
	public void testShiftComponentToAbsolutePosition() {
		// Given a component with scaled to 2, 1, 5
		Actor nc = new Actor();
		ScaleData scale = new ScaleData(2.0, 1.0, 5.0);
		long startFrame = 0L;
		nc.setDataAt(startFrame, new TransformationData(null, null, scale));

		// When the component is scaled to te absolute size 1, 1, 1
		// over a period of 10 frames
		ScaleData absoluteSize = new ScaleData(1.0, 1.0, 1.0);
		long numFrames = 10L;
		boolean isAbsolute = true;
		ScaleFunction scaleFunc = new ScaleFunction(0, nc, absoluteSize, numFrames, isAbsolute);

		for (long frameNum = startFrame; frameNum < startFrame + numFrames; frameNum++) {
			scaleFunc.runTransformation(frameNum);
		}

		// Then the component is at size {scale} at {frame number}
		// |scale |frame number|
		// |---------|------------|
		// |1.5,1,3 | 4 |
		// |1.3,1,2.2 | 6 |
		// |1,1,1 | 9 |

		PCETestUtil.assertScaling(nc, new ScaleData(1.5, 1.0, 3), 4L);
		PCETestUtil.assertScaling(nc, new ScaleData(1.3, 1.0, 2.2), 6L);
		PCETestUtil.assertScaling(nc, new ScaleData(1.0, 1.0, 1.0), 9L);

	}
}
