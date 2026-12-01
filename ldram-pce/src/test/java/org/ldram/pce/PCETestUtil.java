/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.pce;

import org.ldram.common.ldraw.graphics.RotationData;
import org.ldram.common.ldraw.graphics.ScaleData;
import org.ldram.common.ldraw.graphics.ThreeDPoint;
import org.ldram.common.ldraw.graphics.TransformationData;
import org.ldram.pce.scene.Actor;

public class PCETestUtil {

	public static void assertPosition(Actor cameraPosition,
			ThreeDPoint expectedPosition, long frameNum) {
		TransformationData xData = cameraPosition.dataAt(frameNum);
		ThreeDPoint actualPosition = xData.getPosition();

		CommonsTestUtil.assertPosition(actualPosition, expectedPosition);
	}

	public static void assertRotation(Actor nc,
			RotationData expectedRotation, long frameNum) {
		TransformationData xData = nc.dataAt(frameNum);
		RotationData actualRotation = xData.getRotation();

		CommonsTestUtil.assertRotation(actualRotation, expectedRotation);
	}

	public static void assertScaling(Actor nc, ScaleData expectedScale,
			long frameNum) {
		TransformationData xData = nc.dataAt(frameNum);
		ScaleData actualScale = xData.getScale();

		CommonsTestUtil.assertScale(actualScale, expectedScale);

	}

	public static void assertTransformation(Actor nc,
			TransformationData expectedTransformation, long frameNum) {
		TransformationData actualTransformation = nc.dataAt(frameNum);
		CommonsTestUtil.assertTransformation(actualTransformation, expectedTransformation);
	}

}
