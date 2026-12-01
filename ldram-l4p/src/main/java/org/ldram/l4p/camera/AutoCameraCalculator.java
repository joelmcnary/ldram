/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.l4p.camera;

import java.util.List;

import org.ldram.common.ldraw.graphics.ThreeDPoint;
import org.ldram.l4p.api.L4PConfig;
import org.ldram.l4p.model.BoundingBox;

import lombok.Getter;

public final class AutoCameraCalculator {

	@Getter
	public static class ComputedCamera {
		private final ThreeDPoint location;
		private final ThreeDPoint lookAt;
		private final double radius;
		private final ThreeDPoint verticalAxis;
		private final double orthoScale;
		private final boolean autoCalculated;
		private final boolean customLookAt;

		public ComputedCamera(ThreeDPoint location, ThreeDPoint lookAt, double radius, ThreeDPoint verticalAxis,
				double orthoScale, boolean autoCalculated, boolean customLookAt) {
			this.location = location;
			this.lookAt = lookAt;
			this.radius = radius;
			this.verticalAxis = verticalAxis;
			this.orthoScale = orthoScale;
			this.autoCalculated = autoCalculated;
			this.customLookAt = customLookAt;
		}
	}

	private AutoCameraCalculator() {
	}

	public static ComputedCamera compute(L4PConfig config, BoundingBox modelBBox, List<BoundingBox> cameraCalcBoxes) {
		ThreeDPoint bboxCenter = modelBBox.getCenter();
		ThreeDPoint sky = normalizeOrDefault(config.getCameraSky(), new ThreeDPoint(0, -1, 0));

		if (config.getCameraMode() == L4PConfig.CameraMode.CARTESIAN && config.getCameraLocation() != null) {
			ThreeDPoint loc = config.getCameraLocation();
			boolean customLookAt = config.getCameraLookAt() != null;
			ThreeDPoint lookAt = customLookAt ? config.getCameraLookAt() : bboxCenter;
			double radius = Math.max(1.0, L3GlobeMath.distance(loc, lookAt));
			ThreeDPoint forward = normalizeOrDefault(sub(lookAt, loc), new ThreeDPoint(0, 0, 1));
			ThreeDPoint up = computeUpAxis(forward, sky, config.getCameraRollAngle());
			double orthoScale = config.getOrthoScale() != null ? config.getOrthoScale().doubleValue()
					: computeOrthoWidth(modelBBox, forward, up, config.getCameraAspectRatio());
			return new ComputedCamera(loc, lookAt, radius, up, orthoScale, false, customLookAt);
		}

		// Globe mode
		ThreeDPoint dirToCam = L3GlobeMath.globeDirectionUnit(config.getCameraLatitude(), config.getCameraLongitude());
		ThreeDPoint forward = new ThreeDPoint(-dirToCam.getX(), -dirToCam.getY(), -dirToCam.getZ());
		ThreeDPoint right = computeRightAxis(forward, sky);
		ThreeDPoint up0 = normalizeOrDefault(cross(forward, right), new ThreeDPoint(0, -1, 0));

		// Apply camera roll angle
		double rollRad = Math.toRadians(config.getCameraRollAngle());
		double cosR = Math.cos(rollRad);
		double sinR = Math.sin(rollRad);
		ThreeDPoint camRight = add(scale(right, cosR), scale(up0, sinR));
		ThreeDPoint camUp = add(scale(right, -sinR), scale(up0, cosR));

		if (config.getCameraRadius() > 0.0) {
			boolean customLookAt = config.getCameraLookAt() != null;
			ThreeDPoint lookAt = customLookAt ? config.getCameraLookAt() : bboxCenter;
			ThreeDPoint loc = L3GlobeMath.globeToCartesian(lookAt, config.getCameraLatitude(),
					config.getCameraLongitude(), config.getCameraRadius());
			double orthoScale = config.getOrthoScale() != null ? config.getOrthoScale().doubleValue()
					: computeOrthoWidth(modelBBox, forward, camUp, config.getCameraAspectRatio());
			return new ComputedCamera(loc, lookAt, config.getCameraRadius(), camUp, orthoScale, false, customLookAt);
		}

		// Automatic closest-fit viewing frustum solver
		double tanH = Math.tan(Math.toRadians(config.getCameraAngle() / 2.0));
		double tanV = tanH / config.getCameraAspectRatio();

		double maxR = Double.NEGATIVE_INFINITY;
		double maxL = Double.NEGATIVE_INFINITY;
		double maxT = Double.NEGATIVE_INFINITY;
		double maxB = Double.NEGATIVE_INFINITY;
		double minZ = Double.POSITIVE_INFINITY;
		double maxZ = Double.NEGATIVE_INFINITY;
		double minX = Double.POSITIVE_INFINITY;
		double maxX = Double.NEGATIVE_INFINITY;
		double minY = Double.POSITIVE_INFINITY;
		double maxY = Double.NEGATIVE_INFINITY;

		List<BoundingBox> boxesToFit = (cameraCalcBoxes == null || cameraCalcBoxes.isEmpty())
				? List.of(modelBBox)
				: cameraCalcBoxes;

		boolean anyCorner = false;
		for (BoundingBox box : boxesToFit) {
			if (box == null || box.isEmpty()) {
				continue;
			}
			for (ThreeDPoint p : box.getCorners()) {
				anyCorner = true;
				double px = dot(p, camRight);
				double py = dot(p, camUp);
				double pz = dot(p, forward);

				maxR = Math.max(maxR, px - tanH * pz);
				maxL = Math.max(maxL, -px - tanH * pz);
				maxT = Math.max(maxT, py - tanV * pz);
				maxB = Math.max(maxB, -py - tanV * pz);

				minZ = Math.min(minZ, pz);
				maxZ = Math.max(maxZ, pz);
				minX = Math.min(minX, px);
				maxX = Math.max(maxX, px);
				minY = Math.min(minY, py);
				maxY = Math.max(maxY, py);
			}
		}

		if (!anyCorner) {
			ThreeDPoint loc = L3GlobeMath.globeToCartesian(bboxCenter, config.getCameraLatitude(),
					config.getCameraLongitude(), 100.0);
			return new ComputedCamera(loc, bboxCenter, 100.0, camUp, 100.0, true, false);
		}

		double czH = -(maxR + maxL) / (2.0 * tanH);
		double czV = -(maxT + maxB) / (2.0 * tanV);
		double cz = Math.min(czH, czV);
		double cx = (maxR - maxL) / 2.0;
		double cy = (maxT - maxB) / 2.0;

		double midZ = (minZ + maxZ) / 2.0;
		double radius = Math.max(1.0, midZ - cz);

		ThreeDPoint location = add(add(scale(camRight, cx), scale(camUp, cy)), scale(forward, cz));
		ThreeDPoint lookAt = add(add(scale(camRight, cx), scale(camUp, cy)), scale(forward, midZ));

		double orthoWidth = Math.max(maxX - minX, (maxY - minY) * config.getCameraAspectRatio());
		double orthoScale = config.getOrthoScale() != null ? config.getOrthoScale().doubleValue()
				: Math.max(1.0, orthoWidth);

		return new ComputedCamera(location, lookAt, radius, camUp, orthoScale, true, false);
	}

	private static double computeOrthoWidth(BoundingBox box, ThreeDPoint forward, ThreeDPoint up, double aspectRatio) {
		if (box == null || box.isEmpty()) {
			return 100.0;
		}
		ThreeDPoint right = normalizeOrDefault(cross(up, forward), new ThreeDPoint(-1, 0, 0));
		double minX = Double.POSITIVE_INFINITY;
		double maxX = Double.NEGATIVE_INFINITY;
		double minY = Double.POSITIVE_INFINITY;
		double maxY = Double.NEGATIVE_INFINITY;
		for (ThreeDPoint p : box.getCorners()) {
			double px = dot(p, right);
			double py = dot(p, up);
			minX = Math.min(minX, px);
			maxX = Math.max(maxX, px);
			minY = Math.min(minY, py);
			maxY = Math.max(maxY, py);
		}
		return Math.max(1.0, Math.max(maxX - minX, (maxY - minY) * aspectRatio));
	}

	private static ThreeDPoint computeRightAxis(ThreeDPoint forward, ThreeDPoint sky) {
		ThreeDPoint r = cross(sky, forward);
		if (length(r) < 1e-6) {
			// Looking straight up or down: fall back to +Z or -Z as reference sky
			r = cross(new ThreeDPoint(0, 0, 1), forward);
		}
		return normalizeOrDefault(r, new ThreeDPoint(-1, 0, 0));
	}

	private static ThreeDPoint computeUpAxis(ThreeDPoint forward, ThreeDPoint sky, double rollDeg) {
		ThreeDPoint r = computeRightAxis(forward, sky);
		ThreeDPoint u0 = normalizeOrDefault(cross(forward, r), new ThreeDPoint(0, -1, 0));
		double rollRad = Math.toRadians(rollDeg);
		return add(scale(r, -Math.sin(rollRad)), scale(u0, Math.cos(rollRad)));
	}

	private static ThreeDPoint sub(ThreeDPoint a, ThreeDPoint b) {
		return new ThreeDPoint(a.getX() - b.getX(), a.getY() - b.getY(), a.getZ() - b.getZ());
	}

	private static ThreeDPoint add(ThreeDPoint a, ThreeDPoint b) {
		return new ThreeDPoint(a.getX() + b.getX(), a.getY() + b.getY(), a.getZ() + b.getZ());
	}

	private static ThreeDPoint scale(ThreeDPoint v, double s) {
		return new ThreeDPoint(v.getX() * s, v.getY() * s, v.getZ() * s);
	}

	private static double dot(ThreeDPoint a, ThreeDPoint b) {
		return a.getX() * b.getX() + a.getY() * b.getY() + a.getZ() * b.getZ();
	}

	private static ThreeDPoint cross(ThreeDPoint a, ThreeDPoint b) {
		return new ThreeDPoint(a.getY() * b.getZ() - a.getZ() * b.getY(),
				a.getZ() * b.getX() - a.getX() * b.getZ(), a.getX() * b.getY() - a.getY() * b.getX());
	}

	private static double length(ThreeDPoint v) {
		return Math.sqrt(dot(v, v));
	}

	private static ThreeDPoint normalizeOrDefault(ThreeDPoint v, ThreeDPoint fallback) {
		if (v == null) {
			return fallback;
		}
		double len = length(v);
		if (len < 1e-12) {
			return fallback;
		}
		return scale(v, 1.0 / len);
	}

}
