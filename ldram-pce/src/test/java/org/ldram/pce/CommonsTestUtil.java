/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.pce;

import org.apache.commons.math3.linear.RealMatrix;
import org.apache.commons.math3.linear.RealVector;
import org.apache.commons.math3.util.Precision;
import org.junit.jupiter.api.Assertions;
import org.ldram.common.ldraw.graphics.RotationData;
import org.ldram.common.ldraw.graphics.ScaleData;
import org.ldram.common.ldraw.graphics.ThreeDPoint;
import org.ldram.common.ldraw.graphics.TransformationData;

public class CommonsTestUtil {

	public static void assertMatrix(RealMatrix matrix, RealMatrix expectedMatrix) {
		if (matrix == null && expectedMatrix == null) {
			return;
		}
		if (matrix == null || expectedMatrix == null) {
			Assertions.fail("Expected scale data to be " + (expectedMatrix != null ? "not " : "") + "null.");
		}

		Assertions.assertTrue(matrix.getColumnDimension() == expectedMatrix.getColumnDimension(), "Columns");
		Assertions.assertTrue(matrix.getRowDimension() == expectedMatrix.getRowDimension(), "Rows");

		for (int index = 0; index < expectedMatrix.getRowDimension(); index++) {
			RealVector vector = matrix.getRowVector(index);
			RealVector expectedVector = matrix.getRowVector(index);

			for (int vIndex = 0; vIndex < expectedVector.getDimension(); vIndex++) {
				CommonsTestUtil.assertDoubleEquals("cell (" + index + "," + vIndex + ")", vector.getEntry(vIndex),
						expectedVector.getEntry(vIndex));
			}
		}

	}

	public static void assertScale(ScaleData scale, ScaleData expectedScale) {
		if (scale == null && expectedScale == null) {
			return;
		}
		if (scale == null || expectedScale == null) {
			Assertions.fail("Expected scale data to be " + (expectedScale != null ? "not " : "") + "null.");
		}
		System.out.println("Companing " + expectedScale.toString() + " to actual " + scale.toString());
		CommonsTestUtil.assertDoubleEquals("Scale X", scale.getXScale(), expectedScale.getXScale());
		CommonsTestUtil.assertDoubleEquals("Scale Y", scale.getYScale(), expectedScale.getYScale());
		CommonsTestUtil.assertDoubleEquals("Scale Z", scale.getZScale(), expectedScale.getZScale());

	}

	public static void assertDoubleEquals(String message, double d1,
			double d2) {
		System.out.println("Comparing: " + message + " " + d1 + " " + d2);
		Assertions.assertTrue(Precision.equals(d1, d2, .001), message + "(" + d1 + ") vs (" + d2 + ")");
	}

	public static void assertRotation(RotationData rotation,
			RotationData expectedRotation) {
		if (rotation == null && expectedRotation == null) {
			return;
		}
		if (rotation == null || expectedRotation == null) {
			Assertions.fail("Expected rotation data to be " + (expectedRotation != null ? "not " : "") + "null.");
		}
		System.out.println("Comparing " + rotation.toString() + " to " + expectedRotation.toString());
		CommonsTestUtil.assertDoubleEquals("Pitch", rotation.getPitch(), expectedRotation.getPitch());
		CommonsTestUtil.assertDoubleEquals("Yaw", rotation.getYaw(), expectedRotation.getYaw());
		CommonsTestUtil.assertDoubleEquals("Roll", rotation.getRoll(), expectedRotation.getRoll());
	}

	public static void assertPosition(ThreeDPoint position, ThreeDPoint expectedPosition) {
		if (position == null && expectedPosition == null) {
			return;
		}
		if (position == null || expectedPosition == null) {
			Assertions.fail("Expected position data to be " + (expectedPosition != null ? "not " : "") + "null.");
		}
		System.out.println("Comparing " + position.toString() + " to " + expectedPosition.toString());
		CommonsTestUtil.assertDoubleEquals("Position X", position.getX(), expectedPosition.getX());
		CommonsTestUtil.assertDoubleEquals("Position Y", position.getY(), expectedPosition.getY());
		CommonsTestUtil.assertDoubleEquals("Position Z", position.getZ(), expectedPosition.getZ());
	}

	public static void assertTransformation(
			TransformationData actualTransformation,
			TransformationData expectedTransformation) {
		CommonsTestUtil.assertPosition(actualTransformation.getPosition(), expectedTransformation.getPosition());
		CommonsTestUtil.assertRotation(actualTransformation.getRotation(), expectedTransformation.getRotation());
		CommonsTestUtil.assertScale(actualTransformation.getScale(), expectedTransformation.getScale());
	}

}
