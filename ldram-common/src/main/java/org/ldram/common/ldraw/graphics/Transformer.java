/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2008 Joel McNary
 */
package org.ldram.common.ldraw.graphics;

import java.lang.reflect.Method;
import java.util.List;

import org.apache.commons.math3.linear.RealMatrix;
import org.ldram.common.ldraw.file.LDrawFileLine;
import org.ldram.common.ldraw.file.Line;
import org.ldram.common.ldraw.file.OptionalLine;
import org.ldram.common.ldraw.file.Quadrilateral;
import org.ldram.common.ldraw.file.SubFileReference;
import org.ldram.common.ldraw.file.Triangle;
import org.ldram.common.ldraw.util.LDrawLineType;
import org.ldram.common.ldraw.util.MathFunctions;

public class Transformer {

	public static void transform(LDrawFileLine fileLine, TransformationMatrix m) {
		Class<?> transformationClass = fileLine.getClass();
		// cannot transform comments
		if (fileLine.getLineType() == LDrawLineType.COMMENT) {
			return;
		}
		// Use reflection to find the method to call.
		// For now, probablky overkill to use a factory-type pattern to create
		// individual
		// transformation objects based on the line type;

		String methodName = "transformFileLine";
		Class<?>[] paramTypes = new Class[] { transformationClass, TransformationMatrix.class };
		Class<Transformer> thisClass = Transformer.class;
		Method method = null;
		try {
			method = thisClass.getMethod(methodName, paramTypes);
		} catch (Exception e) {
			throw new IllegalArgumentException("Unknown FileLine class: " + transformationClass.getName(), e);
		}
		try {
			method.invoke(null, new Object[] { fileLine, m });
		} catch (Exception e) {
			throw new RuntimeException("Unable to perform transformation: ", e);
		}
	}

	public static void shiftX(LDrawFileLine fileLine, double xAmount) {
		Transformer.shift(fileLine, new ThreeDPoint(xAmount, 0.0, 0.0));
	}

	public static void shiftY(LDrawFileLine fileLine, double yAmount) {
		Transformer.shift(fileLine, new ThreeDPoint(0.0, yAmount, 0.0));
	}

	public static void shiftZ(LDrawFileLine fileLine, double zAmount) {
		Transformer.shift(fileLine, new ThreeDPoint(0.0, 0.0, zAmount));
	}

	public static void shift(LDrawFileLine fileLine, ThreeDPoint relativePoint) {
		TransformationMatrix m = Transformer.getShiftMatrix(relativePoint);
		Transformer.transform(fileLine, m);
	}

	public static TransformationMatrix getShiftMatrix(ThreeDPoint relativePoint) {
		return new TransformationMatrix(relativePoint,
				1.0, 0.0, 0.0,
				0.0, 1.0, 0.0,
				0.0, 0.0, 1.0);
	}

	public static void rotateX(LDrawFileLine fileLine, double theta) {
		TransformationMatrix m = Transformer.getRotateXMatrix(theta);
		Transformer.transform(fileLine, m);
	}

	public static TransformationMatrix getRotateXMatrix(double theta) {
		double cosTheta = Transformer.cosDegres(theta);
		double sinTheta = Transformer.sinDegres(theta);
		return new TransformationMatrix(new ThreeDPoint(),
				1.0, 0.0, 0.0,
				0.0, cosTheta, sinTheta,
				0.0, -sinTheta, cosTheta);
	}

	public static void rotateY(LDrawFileLine fileLine, double theta) {
		TransformationMatrix m = Transformer.getRotateYMatrix(theta);
		Transformer.transform(fileLine, m);
	}

	public static TransformationMatrix getRotateYMatrix(double theta) {
		double cosTheta = Transformer.cosDegres(theta);
		double sinTheta = Transformer.sinDegres(theta);
		return new TransformationMatrix(new ThreeDPoint(),
				cosTheta, 0.0, sinTheta,
				0.0, 1.0, 0.0,
				-sinTheta, 0.0, cosTheta);
	}

	public static void rotateZ(LDrawFileLine fileLine, double theta) {
		TransformationMatrix m = Transformer.getRotateZMatrix(theta);
		Transformer.transform(fileLine, m);
	}

	public static TransformationMatrix getRotateZMatrix(double theta) {
		double cosTheta = Transformer.cosDegres(theta);
		double sinTheta = Transformer.sinDegres(theta);
		return new TransformationMatrix(new ThreeDPoint(),
				cosTheta, -sinTheta, 0.0,
				sinTheta, cosTheta, 0.0,
				0.0, 0.0, 1.0);
	}

	public static void transformFileLine(Line fileLine, TransformationMatrix m) {
		fileLine.setPoint1(m.transform(fileLine.getPoint1()));
		fileLine.setPoint2(m.transform(fileLine.getPoint2()));
	}

	public static void transformFileLine(SubFileReference fileLine, TransformationMatrix m) {
		TransformationMatrix lm = fileLine.getTransformationMatrix();
		TransformationMatrix newM = Transformer.transform(lm, m);
		fileLine.setTransformationMatrix(newM);
	}

	public static void transformFileLine(Triangle fileLine, TransformationMatrix m) {
		fileLine.setPoint1(m.transform(fileLine.getPoint1()));
		fileLine.setPoint2(m.transform(fileLine.getPoint2()));
		fileLine.setPoint3(m.transform(fileLine.getPoint3()));
	}

	public static void transformFileLine(Quadrilateral fileLine, TransformationMatrix m) {
		fileLine.setPoint1(m.transform(fileLine.getPoint1()));
		fileLine.setPoint2(m.transform(fileLine.getPoint2()));
		fileLine.setPoint3(m.transform(fileLine.getPoint3()));
		fileLine.setPoint4(m.transform(fileLine.getPoint4()));
	}

	public static void transformFileLine(OptionalLine fileLine, TransformationMatrix m) {
		fileLine.setPoint1(m.transform(fileLine.getPoint1()));
		fileLine.setPoint2(m.transform(fileLine.getPoint2()));
		fileLine.setControlPoint1(m.transform(fileLine.getControlPoint1()));
		fileLine.setControlPoint2(m.transform(fileLine.getControlPoint2()));
	}

	public static double cosDegres(double degrees) {
		return Math.cos(Math.toRadians(degrees));
	}

	public static double sinDegres(double degrees) {
		return Math.sin(Math.toRadians(degrees));
	}

	public static double tanDegres(double degrees) {
		return Math.tan(Math.toRadians(degrees));
	}

	public static void mirrorX(LDrawFileLine line) {
		Transformer.mirrorX(line, 0.0);
	}

	public static void mirrorY(LDrawFileLine line) {
		Transformer.mirrorY(line, 0.0);
	}

	public static void mirrorZ(LDrawFileLine line) {
		Transformer.mirrorZ(line, 0.0);
	}

	public static void mirrorX(LDrawFileLine line, double offset) {
		TransformationMatrix m = new TransformationMatrix(new ThreeDPoint(), -1, 0, 0, 0, 1, 0, 0, 0, 1);
		Transformer.shiftTransformUnshift(line, offset, m);
	}

	public static void mirrorY(LDrawFileLine line, double offset) {
		TransformationMatrix m = new TransformationMatrix(new ThreeDPoint(), 1, 0, 0, 0, -1, 0, 0, 0, 1);
		Transformer.shiftTransformUnshift(line, offset, m);
	}

	public static void mirrorZ(LDrawFileLine line, double offset) {
		TransformationMatrix m = new TransformationMatrix(new ThreeDPoint(), 1, 0, 0, 0, 1, 0, 0, 0, -1);
		Transformer.shiftTransformUnshift(line, offset, m);
	}

	public static void shiftTransformUnshift(LDrawFileLine line, double offset,
			TransformationMatrix m) {
		Transformer.shiftX(line, offset);
		Transformer.transform(line, m);
		Transformer.shiftX(line, -offset);
	}

	public static void applyDelta(TransformationData origin, TransformationData delta) {
		if (delta.getPosition() != null) {
			Transformer.applyDelta(origin.getPosition(), delta.getPosition());
		}
		if (delta.getRotation() != null) {
			Transformer.applyDelta(origin.getRotation(), delta.getRotation());
		}
		if (delta.getScale() != null) {
			Transformer.applyDelta(origin.getScale(), delta.getScale());
		}
	}

	public static void applyDelta(ScaleData origin, ScaleData delta) {
		origin.setXScale(MathFunctions.roundToPosition(origin.getXScale() * delta.getXScale(), -5));
		origin.setYScale(MathFunctions.roundToPosition(origin.getYScale() * delta.getYScale(), -5));
		origin.setZScale(MathFunctions.roundToPosition(origin.getZScale() * delta.getZScale(), -5));
	}

	public static void applyDelta(ThreeDPoint origin, ThreeDPoint delta) {
		origin.setX(MathFunctions.roundToPosition(origin.getX() + delta.getX(), -5));
		origin.setY(MathFunctions.roundToPosition(origin.getY() + delta.getY(), -5));
		origin.setZ(MathFunctions.roundToPosition(origin.getZ() + delta.getZ(), -5));
	}

	public static void applyDelta(RotationData origin, RotationData delta) {
		origin.setPitch(MathFunctions.roundToPosition(origin.getPitch() + delta.getPitch(), -5));
		origin.setYaw(MathFunctions.roundToPosition(origin.getYaw() + delta.getYaw(), -5));
		origin.setRoll(MathFunctions.roundToPosition(origin.getRoll() + delta.getRoll(), -5));
	}

	public static TransformationMatrix transform(TransformationMatrix matrixAt,
			TransformationMatrix m) {
		ThreeDPoint origin = matrixAt.getOrigin();
		origin = m.transform(origin);
		RealMatrix result = m.getMatrix().multiply(matrixAt.getMatrix());
		TransformationMatrix newM = new TransformationMatrix(origin, result);
		return newM;
	}

	public static TransformationMatrix multiplyMatricies(
			List<TransformationMatrix> matrixList) {
		RealMatrix result = new TransformationMatrix().getMatrixWithTranslate();
		for (TransformationMatrix matrix : matrixList) {
			result = result.multiply(matrix.getMatrixWithTranslate());
		}
		return new TransformationMatrix(result);
	}
}
