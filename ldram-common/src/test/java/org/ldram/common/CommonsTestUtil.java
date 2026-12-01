/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.common;

import java.io.File;
import java.io.IOException;
import java.util.Map;

import org.apache.commons.math3.linear.RealMatrix;
import org.apache.commons.math3.linear.RealVector;
import org.apache.commons.math3.util.Precision;
import org.junit.jupiter.api.Assertions;
import org.ldram.common.jobmonitor.DirectoryJobMonitor;
import org.ldram.common.jobmonitor.JobHandler;
import org.ldram.common.jobmonitor.JobMonitor;
import org.ldram.common.ldraw.graphics.RotationData;
import org.ldram.common.ldraw.graphics.ScaleData;
import org.ldram.common.ldraw.graphics.ThreeDPoint;
import org.ldram.common.ldraw.graphics.TransformationData;
import org.ldram.common.ldraw.graphics.TransformationMatrix;

import com.fasterxml.jackson.databind.ObjectMapper;

public class CommonsTestUtil {

	public static final String TEST_INSTRUCTIONS_EXTENSION = ".test.json";
	public static final long MONITOR_THREAD_SLEEP_TIME = 1000L;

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

	public static void assertTransformationMatrix(TransformationMatrix matrix, TransformationMatrix expectedMatrix) {
		if (matrix == null && expectedMatrix == null) {
			return;
		}
		if (matrix == null || expectedMatrix == null) {
			Assertions.fail("Expected scale data to be " + (expectedMatrix != null ? "not " : "") + "null.");
		}

		CommonsTestUtil.assertMatrix(matrix.getMatrixWithTranslate(), expectedMatrix.getMatrixWithTranslate());
	}

	public static TestInstructions getDirectoryInstructions() {
		TestInstructions directoryInstructions = new TestInstructions();
		directoryInstructions.put("test", "value");
		directoryInstructions.put("goes", "here");
		return directoryInstructions;
	}

	public static class ListenerRunnable<T, Q extends JobHandler<T>> implements Runnable {
		private JobMonitor<T, Q> monitor;

		public ListenerRunnable(JobMonitor<T, Q> monitor) {
			this.monitor = monitor;
		}

		@Override
		public void run() {
			monitor.monitorForJob();
		}
	}

	public static <T, Q extends JobHandler<T>> Thread getProcessThread(JobMonitor<T, Q> monitor) {
		return new Thread(new ListenerRunnable<T, Q>(monitor));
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
		Assertions.assertTrue(Precision.equals(d1, d2, .0001), message + "(" + d1 + ") vs (" + d2 + ")");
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

	public static File writeInstructionsToFile(
			Map<String, Object> instructionsSet, File parentDir, String fileName) throws IOException {
		File instructionsFile = new File(parentDir, fileName);

		ObjectMapper mapper = new ObjectMapper();
		mapper.writeValue(instructionsFile, instructionsSet);

		return instructionsFile;
	}

	public static DirectoryJobMonitor<TestInstructions, TestDirectoryJobHandler> getDirectoryMonitor(File dir)
			throws IOException {
		return new DirectoryJobMonitor<TestInstructions, TestDirectoryJobHandler>(dir.getCanonicalPath(),
				CommonsTestUtil.MONITOR_THREAD_SLEEP_TIME,
				1,
				CommonsTestUtil.TEST_INSTRUCTIONS_EXTENSION,
				new TestDirectoryJobHandler(),
				TestInstructions.class);
	}
}
