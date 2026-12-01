/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.l4p.camera;

import org.ldram.common.ldraw.graphics.ThreeDPoint;

import lombok.Getter;

@Getter
public class LightSpec {

	public enum LightKind {
		GLOBE, CARTESIAN
	}

	private final LightKind kind;
	private final double latitude;
	private final double longitude;
	private final double radius;
	private final ThreeDPoint position;
	private final String colorSpec;

	public static LightSpec globe(double latitude, double longitude, double radius, String colorSpec) {
		return new LightSpec(LightKind.GLOBE, latitude, longitude, radius, null, colorSpec);
	}

	public static LightSpec cartesian(double x, double y, double z, String colorSpec) {
		return new LightSpec(LightKind.CARTESIAN, 0.0, 0.0, 0.0, new ThreeDPoint(x, y, z), colorSpec);
	}

	private LightSpec(LightKind kind, double latitude, double longitude, double radius, ThreeDPoint position,
			String colorSpec) {
		this.kind = kind;
		this.latitude = latitude;
		this.longitude = longitude;
		this.radius = radius;
		this.position = position;
		this.colorSpec = colorSpec;
	}

}
