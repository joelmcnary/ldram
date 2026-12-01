/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.common;

import java.io.File;
import java.io.IOException;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.ldram.common.ldraw.file.Comment;
import org.ldram.common.ldraw.file.LDrawFile;
import org.ldram.common.ldraw.file.LDrawFileLine;
import org.ldram.common.ldraw.file.ProjectFile;
import org.ldram.common.ldraw.file.Quadrilateral;
import org.ldram.common.ldraw.file.SubFileReference;
import org.ldram.common.ldraw.graphics.ThreeDPoint;
import org.ldram.common.ldraw.graphics.TransformationMatrix;
import org.ldram.common.ldraw.util.LDrawFileReader;
import org.ldram.common.ldraw.util.LDrawLineType;

public class LDrawFileReaderTest {

	@Test
	public void testDatFileRead() throws IOException {
		// Given a .dat file
		File dir = TestUtil.createTestDir("./testDatFileRead");
		File datFile = TestUtil.copyTestDataResourceToDir("6023.dat", dir);

		// When the file is read
		LDrawFile file = LDrawFileReader.readFile(datFile);

		// Then a LDrawFile is created with the data reflected in the file
		List<LDrawFileLine> fileLines = file.getFileLineList();

		Assertions.assertTrue(fileLines != null && fileLines.size() == 139);
		LDrawFileLine thirdLine = fileLines.get(2);
		LDrawFileLine seventeenthLine = fileLines.get(16);
		LDrawFileLine lastLine = fileLines.get(138);

		Assertions.assertTrue(thirdLine != null && thirdLine.isComment());
		Assertions.assertTrue("Author:".equals(((Comment) thirdLine).getComment()));

		Assertions.assertTrue(
				seventeenthLine != null && seventeenthLine.getLineType().equals(LDrawLineType.QUADRILATERAL));
		Quadrilateral ref = (Quadrilateral) seventeenthLine;
		Assertions.assertTrue(14 == ref.getColor());

		ThreeDPoint point1 = ref.getPoint1();
		ThreeDPoint point2 = ref.getPoint2();
		ThreeDPoint point3 = ref.getPoint3();
		ThreeDPoint point4 = ref.getPoint4();

		CommonsTestUtil.assertPosition(point1, new ThreeDPoint(5.06883, 5.26757, 0.00000));
		CommonsTestUtil.assertPosition(point2, new ThreeDPoint(5.06883, 5.26757, -8.00000));
		CommonsTestUtil.assertPosition(point3, new ThreeDPoint(7.30927, -0.08102, -8.00000));
		CommonsTestUtil.assertPosition(point4, new ThreeDPoint(7.30927, -0.08102, 0.00000));

		Assertions.assertTrue(lastLine != null && lastLine.isComment());
		Assertions.assertTrue(StringUtils.isBlank(((Comment) lastLine).getComment()));

		// Cleanup
		TestUtil.deleteDir(dir);

	}

	@Test
	public void testLdrFileRead() throws IOException {
		// Given a .ldr file
		File dir = TestUtil.createTestDir("./testLdrFileRead");
		File ldrFile = TestUtil.copyTestDataResourceToDir("SilentJet.ldr", dir);

		// When the file is read
		LDrawFile file = LDrawFileReader.readFile(ldrFile);

		// Then a LDrawFile is created with the data reflected in the file
		List<LDrawFileLine> fileLines = file.getFileLineList();
		Assertions.assertTrue(fileLines != null && fileLines.size() == 51);
		LDrawFileLine thirdLine = fileLines.get(2);
		LDrawFileLine seventeenthLine = fileLines.get(16);
		LDrawFileLine lastLine = fileLines.get(50);

		Assertions.assertTrue(thirdLine != null && thirdLine.isComment());
		Assertions.assertTrue("Author: MLCad".equals(((Comment) thirdLine).getComment()));

		Assertions.assertTrue(
				seventeenthLine != null && seventeenthLine.getLineType().equals(LDrawLineType.SUB_FILE_REFERENCE));
		SubFileReference ref = (SubFileReference) seventeenthLine;
		Assertions.assertTrue("3032.dat".equals(ref.getSubFileName()));
		Assertions.assertTrue(ref.getColor() == 0);
		TransformationMatrix matrix = ref.getTransformationMatrix();
		Assertions.assertNotNull(matrix);
		Assertions.assertTrue(matrix.getOrigin().getX() == -10);
		Assertions.assertTrue(matrix.getOrigin().getY() == -16);
		Assertions.assertTrue(matrix.getOrigin().getZ() == 150);
		Assertions.assertTrue(matrix.getMatrix().getEntry(0, 0) == 1.0);
		Assertions.assertTrue(matrix.getMatrix().getEntry(0, 1) == 0.0);
		Assertions.assertTrue(matrix.getMatrix().getEntry(0, 2) == 0.0);
		Assertions.assertTrue(matrix.getMatrix().getEntry(1, 0) == 0.0);
		Assertions.assertTrue(matrix.getMatrix().getEntry(1, 1) == 1.0);
		Assertions.assertTrue(matrix.getMatrix().getEntry(1, 2) == 0.0);
		Assertions.assertTrue(matrix.getMatrix().getEntry(2, 0) == 0.0);
		Assertions.assertTrue(matrix.getMatrix().getEntry(2, 1) == 0.0);
		Assertions.assertTrue(matrix.getMatrix().getEntry(2, 2) == 1.0);

		Assertions.assertTrue(lastLine != null && lastLine.isComment());
		Assertions.assertTrue(StringUtils.isBlank(((Comment) lastLine).getComment()));

		// Cleanup
		TestUtil.deleteDir(dir);
	}

	@Test
	public void testMpdFileRead() throws IOException {
		// Given a .mpd file
		File dir = TestUtil.createTestDir("./testMpdFileRead");
		File mpdFile = TestUtil.copyTestDataResourceToDir("SolarPowerTransporter.mpd", dir);

		// When the file is read
		ProjectFile projectFile = LDrawFileReader.readProjectFile(mpdFile);

		// Then a ProjectFile is created with the data reflected in the file
		List<LDrawFile> subFiles = projectFile.getSubFiles();
		Assertions.assertTrue(subFiles != null && subFiles.size() == 8);

		Assertions.assertTrue(projectFile.containsFile("SolarPowerTransporter.ldr"));
		Assertions.assertTrue(projectFile.containsFile("CommandCenter.ldr"));
		Assertions.assertTrue(projectFile.containsFile("Connector.ldr"));
		Assertions.assertTrue(projectFile.containsFile("TrailerPostTop.ldr"));
		Assertions.assertTrue(projectFile.containsFile("SPTTire.ldr"));
		Assertions.assertTrue(projectFile.containsFile("TopWing.ldr"));
		Assertions.assertTrue(projectFile.containsFile("DriveCar.ldr"));
		Assertions.assertTrue(projectFile.containsFile("DriveCarHose.ldr"));

		// Cleanup
		TestUtil.deleteDir(dir);

	}

}
