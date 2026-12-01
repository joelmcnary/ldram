/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.l4p.camera;

import org.ldram.common.ldraw.graphics.ThreeDPoint;

/**
 * L3 Globe spherical coordinate conversions in LDraw coordinate space (XZ floor
 * plane, -Y up, +Y down).
 */
public final class L3GlobeMath {

	private L3GlobeMath() {
	}

	/**
	 * Unit vector pointing from origin toward globe point (latitude, longitude).
	 * Latitude: +90 = -Y (over), -90 = +Y (under), 0 = equator. Longitude: 0 =
	 * -Z (front), +90 = +X (left/east), -90 = -X (right/west), 180 = +Z (back).
	 */
	public static ThreeDPoint globeDirectionUnit(double latitudeDeg, double longitudeDeg) {
		double latRad = Math.toRadians(latitudeDeg);
		double lonRad = Math.toRadians(longitudeDeg);
		double cosLat = Math.cos(latRad);
		double dx = cosLat * Math.sin(lonRad);
		double dy = -Math.sin(latRad);
		double dz = -cosLat * Math.cos(lonRad);
		return new ThreeDPoint(dx, dy, dz);
	}

	public static ThreeDPoint globeToCartesian(ThreeDPoint center, double latitudeDeg, double longitudeDeg,
			double radius) {
		ThreeDPoint dir = globeDirectionUnit(latitudeDeg, longitudeDeg);
		double cx = center == null ? 0.0 : center.getX();
		double cy = center == null ? 0.0 : center.getY();
		double cz = center == null ? 0.0 : center.getZ();
		return new ThreeDPoint(cx + radius * dir.getX(), cy + radius * dir.getY(), cz + radius * dir.getZ());
	}

	public static double distance(ThreeDPoint a, ThreeDPoint b) {
		double dx = a.getX() - b.getX();
		double dy = a.getY() - b.getY();
		double dz = a.getZ() - b.getZ();
		return Math.sqrt(dx * dx + dy * dy + dz * dz);
	}

}
