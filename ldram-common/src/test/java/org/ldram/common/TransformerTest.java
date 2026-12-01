/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.common;

import java.io.File;
import java.io.IOException;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.ldram.common.ldraw.file.LDrawFile;
import org.ldram.common.ldraw.file.LDrawFileLine;
import org.ldram.common.ldraw.file.ProjectFile;
import org.ldram.common.ldraw.file.Quadrilateral;
import org.ldram.common.ldraw.file.Triangle;
import org.ldram.common.ldraw.graphics.RotationData;
import org.ldram.common.ldraw.graphics.ScaleData;
import org.ldram.common.ldraw.graphics.ThreeDPoint;
import org.ldram.common.ldraw.graphics.TransformationData;
import org.ldram.common.ldraw.graphics.Transformer;
import org.ldram.common.ldraw.util.LDrawFileReader;
import org.ldram.common.ldraw.util.LDrawFileWriter;
import org.ldram.common.ldraw.util.LDrawLineType;

public class TransformerTest {

	@Test
	public void testMirrorX() throws IOException {
		// Given an input mpd file with a single referenced sub-model
		// Given a .dat file
		File dir = TestUtil.createTestDir("./testMirrorX");
		File mpdFile = TestUtil.copyTestDataResourceToDir("mirrortest.mpd", dir);
		ProjectFile projFile = LDrawFileReader.readProjectFile(mpdFile);

		// When the submodel is mirrored along the X axis
		LDrawFile primaryFile = projFile.getFile("mirrortest.ldr");
		for (LDrawFileLine fileLine : primaryFile.getFileLineList()) {
			if (fileLine.getLineType().equals(LDrawLineType.SUB_FILE_REFERENCE)) {
				Transformer.mirrorX(fileLine);
			}
		}

		// And the file is saved
		File outputFile = TestUtil.relativeFile(dir, "mirrortest-x.mpd");
		LDrawFileWriter.writeFile(projFile, outputFile);

		// Then the resulting file matches the expected output
		File expectedFile = TestUtil.copyTestDataResourceToDir("mirrortest-x-expected.mpd", dir);
		Assertions.assertTrue(TestUtil.areFilesEqual(outputFile, expectedFile));

		// Clean up
		TestUtil.deleteDir(dir);
	}

	@Test
	public void testMirrorY() throws IOException {
		// Given an input mpd file with a single referenced sub-model
		// Given a .dat file
		File dir = TestUtil.createTestDir("./testMirrorY");
		File mpdFile = TestUtil.copyTestDataResourceToDir("mirrortest.mpd", dir);
		ProjectFile projFile = LDrawFileReader.readProjectFile(mpdFile);

		// When the submodel is mirrored along the y axis
		LDrawFile primaryFile = projFile.getFile("mirrortest.ldr");
		for (LDrawFileLine fileLine : primaryFile.getFileLineList()) {
			if (fileLine.getLineType().equals(LDrawLineType.SUB_FILE_REFERENCE)) {
				Transformer.mirrorY(fileLine);
			}
		}

		// And the file is saved
		File outputFile = TestUtil.relativeFile(dir, "mirrortest-y.mpd");
		LDrawFileWriter.writeFile(projFile, outputFile);

		// Then the resulting file matches the expected output
		File expectedFile = TestUtil.copyTestDataResourceToDir("mirrortest-y-expected.mpd", dir);
		Assertions.assertTrue(TestUtil.areFilesEqual(outputFile, expectedFile));

		// Clean up
		TestUtil.deleteDir(dir);
	}

	@Test
	public void testMirrorZ() throws IOException {
		// Given an input mpd file with a single referenced sub-model
		// Given a .dat file
		File dir = TestUtil.createTestDir("./testMirrorZ");
		File mpdFile = TestUtil.copyTestDataResourceToDir("mirrortest.mpd", dir);
		ProjectFile projFile = LDrawFileReader.readProjectFile(mpdFile);

		// When the submodel is mirrored along the z axis
		LDrawFile primaryFile = projFile.getFile("mirrortest.ldr");
		for (LDrawFileLine fileLine : primaryFile.getFileLineList()) {
			if (fileLine.getLineType().equals(LDrawLineType.SUB_FILE_REFERENCE)) {
				Transformer.mirrorZ(fileLine);
			}
		}

		// And the file is saved
		File outputFile = TestUtil.relativeFile(dir, "mirrortest-z.mpd");
		LDrawFileWriter.writeFile(projFile, outputFile);

		// Then the resulting file matches the expected output
		File expectedFile = TestUtil.copyTestDataResourceToDir("mirrortest-z-expected.mpd", dir);
		Assertions.assertTrue(TestUtil.areFilesEqual(outputFile, expectedFile));

		// Clean up
		TestUtil.deleteDir(dir);
	}

	@Test
	public void testApplyScaleDelta() {
		// Given a Scale of 2x, 4y, and 9z
		ScaleData scale = new ScaleData(2.0, 4.0, 9.0);

		// And a scale of .25x, .5y and 2/3z
		ScaleData relativeScale = new ScaleData(.25, .5, (2.0 / 3.0));

		// When the second scale is applied to the first scale
		Transformer.applyDelta(scale, relativeScale);

		// The the original scale as a value of $(.5, 2.0, 6.0)
		ScaleData expectedResult = new ScaleData(0.5, 2.0, 6.0);
		CommonsTestUtil.assertScale(scale, expectedResult);
	}

	@Test
	public void testApplyShiftDelta() {
		// Given a ThreeDPoint of 2,4,9
		ThreeDPoint origin = new ThreeDPoint(2.0, 4.0, 9.0);

		// And a shift of 5, -6, 17
		ThreeDPoint shift = new ThreeDPoint(5, -6, 17);

		// When the shift is applied to the origin
		Transformer.applyDelta(origin, shift);

		// The the origin is now at 7.0, -2.0, 26
		ThreeDPoint expectedResult = new ThreeDPoint(7.0, -2.0, 26.0);
		CommonsTestUtil.assertPosition(origin, expectedResult);
	}

	@Test
	public void testApplyRotationDelta() {
		// Given a rotation of 10 degress of pitch, -45 degrees or yaw, and 45
		// degrees of roll
		RotationData rotDat = new RotationData(-10.0, -45.0, 45.0);

		// And a rotation of 380 degrees of pitch, 20 degrees of yaw, and -90
		// degrees of roll
		RotationData relativeRotation = new RotationData(380.0, 20.0, -90.0);

		// When the second rotation is applied to the first rotation
		Transformer.applyDelta(rotDat, relativeRotation);

		// The the original rotation has a value of @(370.0, -25.0, -45.0)
		RotationData expectedResult = new RotationData(370.0, -25.0, -45.0);
		CommonsTestUtil.assertRotation(rotDat, expectedResult);
	}

	@Test
	public void testQuadrilateralTransformation() {
		// Given a rotation of 0 degress of pitch, 90 degrees of yaw, and 0
		// degrees of roll
		RotationData rotDat = new RotationData(0.0, 90.0, 0.0);
		TransformationData data = new TransformationData();
		data.setRotation(rotDat);

		// And a quadrilateral with points {6,0,0}, {0,0,-6}, {-6,0,0}, {0,0,6}
		Quadrilateral quad = new Quadrilateral();
		ThreeDPoint p1 = new ThreeDPoint(6.0, 0, 0.0);
		ThreeDPoint p2 = new ThreeDPoint(0.0, 0, -6.0);
		ThreeDPoint p3 = new ThreeDPoint(-6.0, 0, 0.0);
		ThreeDPoint p4 = new ThreeDPoint(0.0, 0, 6.0);

		quad.setPoint1(p1);
		quad.setPoint2(p2);
		quad.setPoint3(p3);
		quad.setPoint4(p4);

		// When the rotation is applied to the quadrilateral
		Transformer.transformFileLine(quad, data.getTransformation());

		// Then the points of the quadrilateral have been rotated 90 degrees
		CommonsTestUtil.assertPosition(quad.getPoint1(), new ThreeDPoint(0.0, 0.0, -6.0));
		CommonsTestUtil.assertPosition(quad.getPoint2(), new ThreeDPoint(-6.0, 0.0, 0.0));
		CommonsTestUtil.assertPosition(quad.getPoint3(), new ThreeDPoint(0.0, 0.0, 6.0));
		CommonsTestUtil.assertPosition(quad.getPoint4(), new ThreeDPoint(6.0, 0.0, 0.0));
	}

	@Test
	public void testTriangleTransformation() {
		// Given a rotation of 0 degress of pitch, 0 degrees of yaw, and -90
		// degrees of roll
		RotationData rotDat = new RotationData(0.0, 0.0, -90.0);
		TransformationData data = new TransformationData();
		data.setRotation(rotDat);

		// And a triangle with points {6,0,0}, {0,6,0}, {-6,0,0}
		Triangle triangle = new Triangle();
		ThreeDPoint p1 = new ThreeDPoint(0.0, 6.0, 0.0);
		ThreeDPoint p2 = new ThreeDPoint(6.0, -6.0, 0.0);
		ThreeDPoint p3 = new ThreeDPoint(-6.0, -6.0, 0.0);

		triangle.setPoint1(p1);
		triangle.setPoint2(p2);
		triangle.setPoint3(p3);

		// When the rotation is applied to the quadrilateral
		Transformer.transformFileLine(triangle, data.getTransformation());

		// Then the points of the quadrilateral have been rotated 90 degrees
		CommonsTestUtil.assertPosition(triangle.getPoint1(), new ThreeDPoint(6.0, 0.0, 0.0));
		CommonsTestUtil.assertPosition(triangle.getPoint2(), new ThreeDPoint(-6.0, -6.0, 0.0));
		CommonsTestUtil.assertPosition(triangle.getPoint3(), new ThreeDPoint(-6.0, 6.0, 0.0));
	}

}
