/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.desktop;

import org.ldram.common.ldraw.graphics.ThreeDPoint;
import org.ldram.common.ldraw.graphics.Transformer;

public class CameraBlocker {

	private static final ThreeDPoint ul = new ThreeDPoint(-90, -680, -160);
	private static final ThreeDPoint ur = new ThreeDPoint(90, -680, -160);
	private static final ThreeDPoint lr = new ThreeDPoint(90, 0, -160);
	private static final double w = 1920.0;
	private static final double h = 1080.0;
	private static final double caDeg = 67.380;

	public static void main(String[] args) {
		CameraBlocker blocker = new CameraBlocker();
		blocker.blockShot(ul, ur, lr, w, h, caDeg);
		System.out.println("Camera Position: " + blocker.cameraPosition);
		System.out.println("Camera LookAt: " + blocker.cameraLookAt);
	}

	private ThreeDPoint cameraLookAt;
	private ThreeDPoint cameraPosition;

	private void blockShot(ThreeDPoint upperLeft, ThreeDPoint upperRight, ThreeDPoint lowerRight, double imageWidth,
			double imageHeight, double cameraAngle) {
		cameraLookAt = midPoint(upperLeft, lowerRight);

		ThreeDPoint v1 = delta(cameraLookAt, lowerRight);
		ThreeDPoint v2 = delta(cameraLookAt, upperRight);

		System.out.println("v1: " + v1);
		System.out.println("v1: " + v2);

		ThreeDPoint crossProduct = crossProduct(v1, v2);
		System.out.println("crossProduct: " + crossProduct);

		double crossProductMagnitude = distanceBetweenPoints(crossProduct, new ThreeDPoint(0, 0, 0));
		System.out.println("crossProductMagnitude: " + crossProductMagnitude);

		double blockedWidth = distanceBetweenPoints(upperLeft, upperRight);
		System.out.println("blockedWidth: " + blockedWidth);
		double blockedHeight = distanceBetweenPoints(upperRight, lowerRight);
		System.out.println("blockedHeight: " + blockedHeight);

		double blockedAspectRatio = blockedWidth / blockedHeight;
		System.out.println("blockedAspectRatio: " + blockedAspectRatio);
		double cameraAspectRatio = imageWidth / imageHeight;
		System.out.println("cameraAspectRatio: " + cameraAspectRatio);

		if (blockedAspectRatio < cameraAspectRatio) {
			blockedWidth = (imageWidth * blockedHeight) / imageHeight;
			System.out.println("blockedWidth Changed to: " + blockedWidth);
		}

		double magnitude = (blockedWidth / 2) / (Transformer.tanDegres(cameraAngle / 2));
		System.out.println("magnitude: " + magnitude);

		double cpX = (crossProduct.getX() / crossProductMagnitude) * magnitude;
		double cpY = (crossProduct.getY() / crossProductMagnitude) * magnitude;
		double cpZ = (crossProduct.getZ() / crossProductMagnitude) * magnitude;

		cameraPosition = new ThreeDPoint(cpX, cpY, cpZ);
		Transformer.applyDelta(cameraPosition, cameraLookAt);

	}

	private double distanceBetweenPoints(ThreeDPoint p1, ThreeDPoint p2) {
		ThreeDPoint deltas = delta(p1, p2);
		double x = deltas.getX();
		double y = deltas.getY();
		double z = deltas.getZ();

		double sumOfSquares = (x * x) + (y * y) + (z * z);
		double distance = Math.sqrt(sumOfSquares);
		return distance;
	}

	private ThreeDPoint crossProduct(ThreeDPoint v1, ThreeDPoint v2) {
		double x = v1.getY() * v2.getZ() - v1.getZ() * v2.getY();
		double y = v1.getZ() * v2.getX() - v1.getX() * v2.getZ();
		double z = v1.getX() * v2.getY() - v1.getY() * v2.getX();

		return new ThreeDPoint(x, y, z);
	}

	private ThreeDPoint midPoint(ThreeDPoint p1,
			ThreeDPoint p2) {
		return new ThreeDPoint(midPoint(p1.getX(), p2.getX()),
				midPoint(p1.getY(), p2.getY()),
				midPoint(p1.getZ(), p2.getZ()));
	}

	private ThreeDPoint delta(ThreeDPoint p1,
			ThreeDPoint p2) {
		return new ThreeDPoint(delta(p1.getX(), p2.getX()),
				delta(p1.getY(), p2.getY()),
				delta(p1.getZ(), p2.getZ()));

	}

	private double midPoint(double z1, double z2) {
		return (z1 + z2) / 2.0;
	}

	private double delta(double z1, double z2) {
		return z2 - z1;
	}

}
