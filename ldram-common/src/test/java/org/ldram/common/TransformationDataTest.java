/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.common;

import org.apache.commons.math3.linear.Array2DRowRealMatrix;
import org.apache.commons.math3.linear.RealMatrix;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.ldram.common.ldraw.graphics.RotationData;
import org.ldram.common.ldraw.graphics.ScaleData;
import org.ldram.common.ldraw.graphics.ThreeDPoint;
import org.ldram.common.ldraw.graphics.TransformationData;
import org.ldram.common.ldraw.graphics.TransformationMatrix;

public class TransformationDataTest {

	@Test
	public void testRotationDataCopy() {
		// Given a rotation of 0 degress of pitch, 90 degrees of yaw, and 0
		// degrees of roll
		RotationData rotation = new RotationData();
		rotation.setPitch(0.0);
		rotation.setYaw(90.0);
		rotation.setRoll(0.0);

		// When the Rotation data is copied
		RotationData newRotation = rotation.createCopy();

		// Then the new Data object matches the old
		CommonsTestUtil.assertRotation(newRotation, rotation);
	}

	@Test
	public void testThreeDPointCopy() {
		// Given a point at 8, -17, 56
		ThreeDPoint point = new ThreeDPoint();
		point.setX(8.0);
		point.setY(-17.0);
		point.setZ(56.0);

		// When the point is copied
		ThreeDPoint newPoint = point.createCopy();

		// Then the new Data object matches the old
		CommonsTestUtil.assertPosition(newPoint, point);
	}

	@Test
	public void testScaleCopy() {
		// Given a scale of 4, 5, 6
		ScaleData scale = new ScaleData();
		scale.setXScale(4.0);
		scale.setYScale(5.0);
		scale.setZScale(6.0);

		// When the point is copied
		ScaleData newScale = scale.createCopy();

		// Then the new Data object matches the old
		CommonsTestUtil.assertScale(newScale, scale);
	}

	@Test
	public void testRotationNormalization() {
		// Given a rotation of 360 degress of pitch, 455 degrees of yaw, and -1567
		// degrees of roll
		RotationData rotation = new RotationData();
		rotation.setPitch(360.0);
		rotation.setYaw(455.0);
		rotation.setRoll(-1567.0);

		// When the Rotation data is normalized
		rotation.normalize();

		// Then the rotation data is 0 degress of pitch, 95 degrees of yaw, and
		// -127
		// degrees of roll
		RotationData expectedRotation = new RotationData();
		expectedRotation.setPitch(0.0);
		expectedRotation.setYaw(95.0);
		expectedRotation.setRoll(-127.0);

		CommonsTestUtil.assertRotation(rotation, expectedRotation);
	}

	@Test
	public void testScaleReportsChangeEffectNoChangeX() {
		// Given a scale of 1, 4, 6
		ScaleData scale = new ScaleData();
		scale.setXScale(1.0);
		scale.setYScale(4.0);
		scale.setZScale(6.0);

		// When the Scale reports whether if affects x, y, and z scale
		boolean affectsX = scale.changeX();
		boolean affectsY = scale.changeY();
		boolean affectsZ = scale.changeZ();

		// Then the X Scale is reported as being not affected
		Assertions.assertFalse(affectsX);

		// And the Y scale is reported as being affected
		Assertions.assertTrue(affectsY);

		// And the Z scale is reported as being affected
		Assertions.assertTrue(affectsZ);
	}

	@Test
	public void testScaleReportsChangeEffectNoChangeY() {
		// Given a scale of 4, 1, 6
		ScaleData scale = new ScaleData();
		scale.setXScale(4.0);
		scale.setYScale(1.0);
		scale.setZScale(6.0);

		// When the Scale reports whether if affects x, y, and z scale
		boolean affectsX = scale.changeX();
		boolean affectsY = scale.changeY();
		boolean affectsZ = scale.changeZ();

		// Then the X Scale is reported as being affected
		Assertions.assertTrue(affectsX);

		// And the Y scale is reported as being not affected
		Assertions.assertFalse(affectsY);

		// And the Z scale is reported as being affected
		Assertions.assertTrue(affectsZ);
	}

	@Test
	public void testScaleReportsChangeEffectNoChangeZ() {
		// Given a scale of 4, 6, 1
		ScaleData scale = new ScaleData();
		scale.setXScale(4.0);
		scale.setYScale(6.0);
		scale.setZScale(1.0);

		// When the Scale reports whether if affects x, y, and z scale
		boolean affectsX = scale.changeX();
		boolean affectsY = scale.changeY();
		boolean affectsZ = scale.changeZ();

		// Then the X Scale is reported as being affected
		Assertions.assertTrue(affectsX);

		// And the Y scale is reported as being affected
		Assertions.assertTrue(affectsY);

		// And the Z scale is reported as being not affected
		Assertions.assertFalse(affectsZ);
	}

	@Test
	public void testRotationReportsChangeEffectNoChangePitch() {
		// Given a rotation of 360 degress of pitch, 455 degrees of yaw, and -1567
		// degrees of roll
		RotationData rotation = new RotationData();
		rotation.setPitch(360.0);
		rotation.setYaw(455.0);
		rotation.setRoll(-1567.0);

		// When the Rotation reports whether if affects pitch, yaw, and roll
		boolean affectsPitch = rotation.changePitch();
		boolean affectsYaw = rotation.changeYaw();
		boolean affectsRoll = rotation.changeRoll();

		// Then the pitch is reported as being not affected
		Assertions.assertFalse(affectsPitch);

		// And the yaw is reported as being affected
		Assertions.assertTrue(affectsYaw);

		// And the roll is reported as being affected
		Assertions.assertTrue(affectsRoll);
	}

	@Test
	public void testRotationReportsChangeEffectNoChangeYaw() {
		// Given a rotation of 240 degress of pitch, 720 degrees of yaw, and -1567
		// degrees of roll
		RotationData rotation = new RotationData();
		rotation.setPitch(240.0);
		rotation.setYaw(720.0);
		rotation.setRoll(-1567.0);

		// When the Rotation reports whether if affects pitch, yaw, and roll
		boolean affectsPitch = rotation.changePitch();
		boolean affectsYaw = rotation.changeYaw();
		boolean affectsRoll = rotation.changeRoll();

		// Then the pitch is reported as being affected
		Assertions.assertTrue(affectsPitch);

		// And the yaw is reported as being not affected
		Assertions.assertFalse(affectsYaw);

		// And the roll is reported as being affected
		Assertions.assertTrue(affectsRoll);
	}

	@Test
	public void testRotationReportsChangeEffectNoChangeRoll() {
		// Given a rotation of 27 degress of pitch, 455 degrees of yaw, and 0
		// degrees of roll
		RotationData rotation = new RotationData();
		rotation.setPitch(27.0);
		rotation.setYaw(455.0);
		rotation.setRoll(0.0);

		// When the Rotation reports whether if affects pitch, yaw, and roll
		boolean affectsPitch = rotation.changePitch();
		boolean affectsYaw = rotation.changeYaw();
		boolean affectsRoll = rotation.changeRoll();

		// Then the pitch is reported as being affected
		Assertions.assertTrue(affectsPitch);

		// And the yaw is reported as being affected
		Assertions.assertTrue(affectsYaw);

		// And the roll is reported as being not affected
		Assertions.assertFalse(affectsRoll);
	}

	@Test
	public void testNewTransformationData() {
		// Given no transformation data
		// When a new TrnasformationData object is created
		TransformationData data = new TransformationData();

		// Then the data is located at the origin with no yaw, pitch, or roll and
		// at 100% scale
		CommonsTestUtil.assertPosition(data.getPosition(), new ThreeDPoint(0.0, 0.0, 0.0));
		CommonsTestUtil.assertRotation(data.getRotation(), new RotationData(0.0, 0.0, 0.0));
		CommonsTestUtil.assertScale(data.getScale(), new ScaleData(1.0, 1.0, 1.0));
	}

	@Test
	public void testTransformationMatrixTranslateToData() {
		// Given a matrix data [[0 0 1 -40][0 1 0 -56][-1 0 0 140][0 0 0 1]]
		double[][] matrixData = new double[][] {
					new double[] { 0.0, 0.0, 1.0, -40.0 },
					new double[] { 0.0, 1.0, 0.0, -56.0 },
					new double[] { -1.0, 0.0, 0.0, 140.0 },
					new double[] { 0.0, 0.0, 0.0, 1.0 },
		};

		// When a Transformation MAtrix object is created based on the matrix data
		TransformationMatrix matrix = new TransformationMatrix(matrixData);

		// When a Transformation Data object is creates based on the matrix
		TransformationData data = new TransformationData(matrix);

		// Then the data is located at -40, -56, 140
		CommonsTestUtil.assertPosition(data.getPosition(), new ThreeDPoint(-40.0, -56.0, 140.0));

		// And the rotation is 0 degress of pitch, 90 degrees of yaw, and 0
		// degrees of roll
		CommonsTestUtil.assertRotation(data.getRotation(), new RotationData(0.0, 90.0, 0.0));

		// And the scale is 1, 1, 1
		CommonsTestUtil.assertScale(data.getScale(), new ScaleData(1.0, 1.0, 1.0));
	}

	@Test
	public void testTransformation3x4MatrixTranslateToData() {
		// Given a matrix data [[0 0 1 -40][0 1 0 -56][-1 0 0 140]]
		double[][] matrixData = new double[][] {
					new double[] { 0.0, 0.0, 1.0, -40.0 },
					new double[] { 0.0, 1.0, 0.0, -56.0 },
					new double[] { -1.0, 0.0, 0.0, 140.0 },
		};

		// When a Transformation MAtrix object is created based on the matrix data
		TransformationMatrix matrix = new TransformationMatrix(matrixData);

		// When a Transformation Data object is creates based on the matrix
		TransformationData data = new TransformationData(matrix);

		// Then the data is located at -40, -56, 140
		CommonsTestUtil.assertPosition(data.getPosition(), new ThreeDPoint(-40.0, -56.0, 140.0));

		// And the rotation is 0 degress of pitch, 90 degrees of yaw, and 0
		// degrees of roll
		CommonsTestUtil.assertRotation(data.getRotation(), new RotationData(0.0, 90.0, 0.0));

		// And the scale is 1, 1, 1
		CommonsTestUtil.assertScale(data.getScale(), new ScaleData(1.0, 1.0, 1.0));
	}

	@Test
	public void testTransformation3x3MatrixTranslateToData() {
		// Given a matrix data [[0 0 1][0 1 0][-1 0 0]]
		double[][] matrixData = new double[][] {
					new double[] { 0.0, 0.0, 1.0 },
					new double[] { 0.0, 1.0, 0.0 },
					new double[] { -1.0, 0.0, 0.0 },
		};

		// When a Transformation MAtrix object is created based on the matrix data
		TransformationMatrix matrix = new TransformationMatrix(matrixData);

		// When a Transformation Data object is creates based on the matrix
		TransformationData data = new TransformationData(matrix);

		// Then the data is located at 0, 0, 0
		CommonsTestUtil.assertPosition(data.getPosition(), new ThreeDPoint(0.0, 0.0, 0.0));

		// And the rotation is 0 degress of pitch, 90 degrees of yaw, and 0
		// degrees of roll
		CommonsTestUtil.assertRotation(data.getRotation(), new RotationData(0.0, 90.0, 0.0));

		// And the scale is 1, 1, 1
		CommonsTestUtil.assertScale(data.getScale(), new ScaleData(1.0, 1.0, 1.0));
	}

	@Test
	public void testTransformation3x3MatrixWithOriginTranslateToData() {
		// Given a matrix data [[0 0 1][0 1 0][-1 0 0]]
		double[][] matrixData = new double[][] {
					new double[] { 0.0, 0.0, 1.0 },
					new double[] { 0.0, 1.0, 0.0 },
					new double[] { -1.0, 0.0, 0.0 },
		};

		// And the origin point (8, 17, -56)
		ThreeDPoint origin = new ThreeDPoint(8, 17, -56);

		// When a Transformation MAtrix object is created based on the matrix data
		// and origin
		TransformationMatrix matrix = new TransformationMatrix(origin, matrixData);

		// When a Transformation Data object is creates based on the matrix
		TransformationData data = new TransformationData(matrix);

		// Then the data is located at 8, 17, -56
		CommonsTestUtil.assertPosition(data.getPosition(), new ThreeDPoint(8.0, 17.0, -56.0));

		// And the rotation is 0 degress of pitch, 90 degrees of yaw, and 0
		// degrees of roll
		CommonsTestUtil.assertRotation(data.getRotation(), new RotationData(0.0, 90.0, 0.0));

		// And the scale is 1, 1, 1
		CommonsTestUtil.assertScale(data.getScale(), new ScaleData(1.0, 1.0, 1.0));
	}

	@Test
	public void testMatrixBuilding() {
		// Given a point at 8, -17, 56
		ThreeDPoint point = new ThreeDPoint();
		point.setX(8.0);
		point.setY(-17.0);
		point.setZ(56.0);

		// And the rotation is 0 degress of pitch, 90 degrees of yaw, and 0
		// degrees of roll
		RotationData rotation = new RotationData();
		rotation.setPitch(0.0);
		rotation.setYaw(90.0);
		rotation.setRoll(0.0);

		// And a scale of 1, 1, 1
		ScaleData scale = new ScaleData();
		scale.setXScale(1.0);
		scale.setYScale(1.0);
		scale.setZScale(1.0);

		// When a TransformationData object is build from the point, rotation, and
		// scale
		TransformationData data = new TransformationData();
		data.setPosition(point);
		data.setRotation(rotation);
		data.setScale(scale);

		// And A transformation Matrix is build from the transformation data
		TransformationMatrix matrix = data.getTransformation();

		// Then the transformation matrix data (with translate) equals [[0 0 1
		// -8][0 1 0 -17][-1 0 0 56][0 0 0 1]]
		double[][] expectedData = new double[][] {
					new double[] { 0.0, 0.0, 1.0, 8.0 },
					new double[] { 0.0, 1.0, 0.0, -17.0 },
					new double[] { -1.0, 0.0, 0.0, 56.0 },
					new double[] { 0.0, 0.0, 0.0, 1.0 },
		};
		RealMatrix expectedMatrix = new Array2DRowRealMatrix(expectedData);
		RealMatrix actualMatrix = matrix.getMatrixWithTranslate();

		System.out.println(expectedMatrix);
		System.out.println(actualMatrix);

		CommonsTestUtil.assertMatrix(actualMatrix, expectedMatrix);
	}

	@Test
	public void testSimplePointTranslation() {
		// Given a point at 8, -17, 56
		ThreeDPoint point = new ThreeDPoint();
		point.setX(8.0);
		point.setY(-17.0);
		point.setZ(56.0);

		// And a second point at 4, 5, 6
		ThreeDPoint point2 = new ThreeDPoint();
		point2.setX(4.0);
		point2.setY(5.0);
		point2.setZ(6.0);

		// And the rotation is 0 degress of pitch, 0 degrees of yaw, and 0
		// degrees of roll
		RotationData rotation = new RotationData();
		rotation.setPitch(0.0);
		rotation.setYaw(0.0);
		rotation.setRoll(0.0);

		// And a scale of 1, 1, 1
		ScaleData scale = new ScaleData();
		scale.setXScale(1.0);
		scale.setYScale(1.0);
		scale.setZScale(1.0);

		// When a TransformationData object is build from the point, rotation, and
		// scale
		TransformationData data = new TransformationData();
		data.setPosition(point);
		data.setRotation(rotation);
		data.setScale(scale);

		// And a Transformation Matrix is derived from the data
		TransformationMatrix matrix = data.getTransformation();

		// And the transformation matrix is used to transform the second point
		ThreeDPoint result = matrix.transform(point2);

		// Then the result is the point 12, -12, 62
		ThreeDPoint expectedResult = new ThreeDPoint(12, -12, 62);
		CommonsTestUtil.assertPosition(result, expectedResult);
	}
}
