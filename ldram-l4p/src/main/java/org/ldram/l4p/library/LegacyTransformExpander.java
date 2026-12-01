/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.l4p.library;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

import org.apache.commons.math3.linear.Array2DRowRealMatrix;
import org.apache.commons.math3.linear.RealMatrix;
import org.ldram.common.ldraw.file.LDrawFile;
import org.ldram.common.ldraw.file.LDrawFileLine;
import org.ldram.common.ldraw.file.Quadrilateral;
import org.ldram.common.ldraw.file.SubFileReference;
import org.ldram.common.ldraw.file.Triangle;
import org.ldram.common.ldraw.file.extensions.LegacyTransformLine;
import org.ldram.common.ldraw.graphics.ThreeDPoint;
import org.ldram.common.ldraw.graphics.TransformationMatrix;

/**
 * Expands legacy Paul Gyugyi / LDAO meta-commands (0 TRANSLATE, 0 ROTATE, 0
 * SCALE, 0 TRANSFORM) into concrete LDraw line transformations.
 */
public final class LegacyTransformExpander {

	private LegacyTransformExpander() {
	}

	public static boolean hasLegacyTransforms(LDrawFile file) {
		for (LDrawFileLine line : file.getFileLineList()) {
			if (line instanceof LegacyTransformLine) {
				return true;
			}
		}
		return false;
	}

	public static LDrawFile expand(LDrawFile source) {
		if (!hasLegacyTransforms(source)) {
			return source;
		}
		LDrawFile expanded = new LDrawFile();
		expanded.setFileName(source.getFileName());
		Deque<RealMatrix> stack = new ArrayDeque<>();
		List<LDrawFileLine> out = new ArrayList<>();

		for (LDrawFileLine line : source.getFileLineList()) {
			if (line instanceof LegacyTransformLine) {
				LegacyTransformLine meta = (LegacyTransformLine) line;
				if (meta.isEnd()) {
					if (!stack.isEmpty()) {
						stack.pop();
					}
				} else {
					RealMatrix delta = buildMatrix(meta);
					if (delta != null) {
						RealMatrix top = stack.isEmpty() ? identity() : stack.peek();
						stack.push(top.multiply(delta));
					}
				}
				out.add(line);
			} else if (stack.isEmpty()) {
				out.add(line);
			} else {
				RealMatrix current = stack.peek();
				TransformationMatrix tm = new TransformationMatrix(current);
				if (line instanceof SubFileReference) {
					SubFileReference copy = ((SubFileReference) line).createCopy();
					RealMatrix combined = current.multiply(copy.getTransformationMatrix().getMatrixWithTranslate());
					copy.setTransformationMatrix(new TransformationMatrix(combined));
					out.add(copy);
				} else if (line instanceof Triangle) {
					Triangle copy = ((Triangle) line).createCopy();
					copy.setPoint1(tm.transform(copy.getPoint1()));
					copy.setPoint2(tm.transform(copy.getPoint2()));
					copy.setPoint3(tm.transform(copy.getPoint3()));
					out.add(copy);
				} else if (line instanceof Quadrilateral) {
					Quadrilateral copy = ((Quadrilateral) line).createCopy();
					copy.setPoint1(tm.transform(copy.getPoint1()));
					copy.setPoint2(tm.transform(copy.getPoint2()));
					copy.setPoint3(tm.transform(copy.getPoint3()));
					copy.setPoint4(tm.transform(copy.getPoint4()));
					out.add(copy);
				} else {
					out.add(line);
				}
			}
		}
		expanded.addAllToFileLineList(out);
		return expanded;
	}

	private static RealMatrix buildMatrix(LegacyTransformLine meta) {
		List<String> args = meta.getArguments();
		try {
			switch (meta.getKind()) {
			case TRANSLATE:
				if (args.size() >= 3) {
					double tx = Double.parseDouble(args.get(0));
					double ty = Double.parseDouble(args.get(1));
					double tz = Double.parseDouble(args.get(2));
					return new Array2DRowRealMatrix(new double[][] { { 1, 0, 0, tx }, { 0, 1, 0, ty },
								{ 0, 0, 1, tz }, { 0, 0, 0, 1 } });
				}
				return null;
			case SCALE:
				if (args.size() == 1) {
					double s = Double.parseDouble(args.get(0));
					return new Array2DRowRealMatrix(
							new double[][] { { s, 0, 0, 0 }, { 0, s, 0, 0 }, { 0, 0, s, 0 }, { 0, 0, 0, 1 } });
				} else if (args.size() >= 3) {
					double sx = Double.parseDouble(args.get(0));
					double sy = Double.parseDouble(args.get(1));
					double sz = Double.parseDouble(args.get(2));
					return new Array2DRowRealMatrix(
							new double[][] { { sx, 0, 0, 0 }, { 0, sy, 0, 0 }, { 0, 0, sz, 0 }, { 0, 0, 0, 1 } });
				}
				return null;
			case ROTATE:
				if (args.size() >= 4) {
					double angleDeg = Double.parseDouble(args.get(0));
					double ax = Double.parseDouble(args.get(1));
					double ay = Double.parseDouble(args.get(2));
					double az = Double.parseDouble(args.get(3));
					return axisAngleMatrix(angleDeg, ax, ay, az);
				}
				return null;
			case TRANSFORM:
				if (args.size() >= 12) {
					double x = Double.parseDouble(args.get(0));
					double y = Double.parseDouble(args.get(1));
					double z = Double.parseDouble(args.get(2));
					double a = Double.parseDouble(args.get(3));
					double b = Double.parseDouble(args.get(4));
					double c = Double.parseDouble(args.get(5));
					double d = Double.parseDouble(args.get(6));
					double e = Double.parseDouble(args.get(7));
					double f = Double.parseDouble(args.get(8));
					double g = Double.parseDouble(args.get(9));
					double h = Double.parseDouble(args.get(10));
					double i = Double.parseDouble(args.get(11));
					return new TransformationMatrix(new ThreeDPoint(x, y, z), a, b, c, d, e, f, g, h, i)
							.getMatrixWithTranslate();
				}
				return null;
			default:
				return null;
			}
		} catch (NumberFormatException nfe) {
			return null;
		}
	}

	private static RealMatrix axisAngleMatrix(double angleDeg, double ax, double ay, double az) {
		double len = Math.sqrt(ax * ax + ay * ay + az * az);
		if (len < 1e-12) {
			return identity();
		}
		double ux = ax / len;
		double uy = ay / len;
		double uz = az / len;
		double rad = Math.toRadians(angleDeg);
		double c = Math.cos(rad);
		double s = Math.sin(rad);
		double t = 1.0 - c;
		return new Array2DRowRealMatrix(
				new double[][] { { t * ux * ux + c, t * ux * uy - s * uz, t * ux * uz + s * uy, 0 },
							{ t * ux * uy + s * uz, t * uy * uy + c, t * uy * uz - s * ux, 0 },
							{ t * ux * uz - s * uy, t * uy * uz + s * ux, t * uz * uz + c, 0 }, { 0, 0, 0, 1 } });
	}

	private static RealMatrix identity() {
		return new Array2DRowRealMatrix(
				new double[][] { { 1, 0, 0, 0 }, { 0, 1, 0, 0 }, { 0, 0, 1, 0 }, { 0, 0, 0, 1 } });
	}

}
