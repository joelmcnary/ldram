/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2010 Joel McNary
 */
package org.ldram.pce.camera;

import org.ldram.common.ldraw.graphics.RotationData;
import org.ldram.common.ldraw.graphics.ThreeDPoint;
import org.ldram.common.ldraw.util.LDrawFileWriter;

import lombok.Getter;
import lombok.Setter;

/**
 * Camera Commands is the integrated data object for positioning the camera.
 * LDARM scenes do not have direct access to the CameraCommands object; instead,
 * they interact with it through the derived CAMERA_GLOBE, CAMERA, and
 * CAMERA_LOOKAT objects. CAMERA_LOOKAT indicates the focus point of the camera;
 * it is used both by CAMERA positioning and CAMERA_GLOBE. CAMERA positions the
 * camera at a particular x,y,z co-ordinate, while CAMERA_GLOBE positions the
 * camera at a latitude/longitude/roll rotation data, with the origin on the
 * CAMERA_LOOKAT
 * 
 * You can ROTATE the CAMERA_GLOBE, CAMERA, and CAMERA_LOOKAT; rotating PITCH on
 * CAMERA_GLOBE rotates Latitude, rotating YAW rotates longitude For CAMERA and
 * CAMERA_LOOKAT rotating one affects the position of the other (rotating camera
 * sets the lookat position and vice-versa; for example, rotating the look at by
 * 360 degrees would cause the camera to circle around the lookat); Rotating
 * ROLL for both CAMERA_GLOBE and CAMERA rotates the camera roll; it rotates the
 * CAMERA_LOOKAT roll oppositely. you can TRANSLATE the CAMERA_GLOBE, CAMERA,
 * and CAMERA_LOOKAT. For CAMERA and CAMERA_LOOKAT this works as expected,
 * moving the respective point and adjusting either the camera's position or the
 * direction it is looking at. For CAMERA_GLOBE, TRANSLATE only looks at the X
 * motion; this sets the globe radius percentage (see l3p.exe help for
 * description)
 *
 * Mixing CAMERA and CAMERA_GLOBE in the same scene can cause unsettling and
 * perhaps unexpected effects; do not do this. SCALE is ignored TRANSFORM
 * functions would work in the same way as ROTATE and TRANSLATE; only relevent
 * portions of the TransformationData are used. For CAMERA_LOOKAT and CAMERA,
 * passing a value for rotation will affect the position of the other. You can
 * pass null for position or rotation (or scale, but that is ignored anyway) to
 * not change the value of that particular parameter
 */
@Getter
@Setter
public class CameraCommands {

	private static final String CAMERA_GLOBE_POSITION_OPTION = "-cg";
	private static final String CAMERA_POSITION_OPTION = "-cc";
	private static final String CAMERA_LOOK_AT_OPTION = "-cla";
	private static final String CAMERA_ROLL_ANGLE = "-cra";

	private ThreeDPoint cameraPosition;
	private ThreeDPoint lookAt;
	private RotationData globePosition;
	private Double globeRadius;
	private boolean globular;

	public CameraCommands() {
		cameraPosition = new ThreeDPoint();
		lookAt = new ThreeDPoint();

		globePosition = new RotationData(45, 45, 0.0);
		globeRadius = Double.valueOf(0.0);
		globular = true;
	}

	public CameraCommands(CameraCommands that) {
		if (that != null) {
			this.cameraPosition = that.cameraPosition == null ? null : new ThreeDPoint(that.cameraPosition);
			this.lookAt = that.lookAt == null ? null : new ThreeDPoint(that.lookAt);
			this.globePosition = that.globePosition == null ? null : new RotationData(that.globePosition);
			this.globeRadius = that.globeRadius;
			this.globular = that.globular;
		} else {
			cameraPosition = new ThreeDPoint();
			lookAt = new ThreeDPoint();
			globePosition = new RotationData(45, 45, 0.0);
			globeRadius = Double.valueOf(0.0);
			globular = true;
		}
	}

	public String toString() {
		return String.join(" ", this.getCameraOptions());
	}

	public String[] getCameraOptions() {
		if (globular) {
			return this.getCameraGlobeOptions();
		} else {
			return this.getCameraPositionOptions();
		}
	}

	private String[] getCameraPositionOptions() {
		String lookAtString = lookAt == null ? "0,0,0" : this.formatPoint(lookAt);
		String positionString = this.formatPoint(cameraPosition);
		String rollAngle = LDrawFileWriter.doubleToPlaces(globePosition.getRoll(), 5);
		return new String[] {
					CAMERA_POSITION_OPTION + positionString,
					CAMERA_LOOK_AT_OPTION + lookAtString,
					CAMERA_ROLL_ANGLE + rollAngle
		};
	}

	private String formatPoint(ThreeDPoint point) {
		return LDrawFileWriter.doubleToPlaces(point.getX(), 5) + "," +
				LDrawFileWriter.doubleToPlaces(point.getY(), 5) + "," +
				LDrawFileWriter.doubleToPlaces(point.getZ(), 5);
	}

	private String[] getCameraGlobeOptions() {
		String latitude = LDrawFileWriter.doubleToPlaces(globePosition.getPitch(), 5);
		String longitude = LDrawFileWriter.doubleToPlaces(globePosition.getYaw(), 5);
		String rollAngle = LDrawFileWriter.doubleToPlaces(globePosition.getRoll(), 5);
		String radius = globeRadius == null ? "0" : LDrawFileWriter.doubleToPlaces(globeRadius, 5);
		return new String[] {
					CAMERA_GLOBE_POSITION_OPTION + latitude + "," + longitude + "," + radius,
					CAMERA_ROLL_ANGLE + rollAngle
		};
	}

	public ThreeDPoint getRelativePoint(double radius, ThreeDPoint origin, RotationData globeCoordinates) {
		ThreeDPoint relativeToOrigin = this.getPointFromOrigin(radius, globeCoordinates);
		return new ThreeDPoint(
				relativeToOrigin.getX() + origin.getX(),
				relativeToOrigin.getY() + origin.getY(),
				relativeToOrigin.getZ() + origin.getZ());
	}

	public RotationData getGlobeCoordinates(ThreeDPoint pointInQuestion, ThreeDPoint origin) {
		ThreeDPoint deltaPoint = this.getDeltaPoint(pointInQuestion, origin);
		double yaw = 0.0;
		if (deltaPoint.getX() == 0) {
			yaw = deltaPoint.getZ() > 0 ? 90.0 : 270.0;
		} else {
			// Use atan2 to get 4-quadrant degrees; regular atan is only a
			// 2-quadrant function
			yaw = Math.atan2(deltaPoint.getZ(), deltaPoint.getX());
			yaw = Math.toDegrees(yaw);
		}

		double xzDistance = Math.sqrt(Math.pow(deltaPoint.getX(), 2) + Math.pow(deltaPoint.getZ(), 2));
		double pitch = 0.0;
		if (xzDistance == 0) {
			pitch = deltaPoint.getY() < 0 ? 90 : 270;
		} else {
			pitch = Math.atan(deltaPoint.getY() / xzDistance);
			pitch = Math.toDegrees(pitch);
		}
		return new RotationData(pitch * -1, yaw + 90, this.getGlobePosition().getRoll());
	}

	public ThreeDPoint getPointFromOrigin(double radius, RotationData globeCoordinates) {
		double pitchRadians = Math.toRadians(-1 * (globeCoordinates.getPitch()));
		double y = Math.sin(pitchRadians) * radius;
		double xzDistance = Math.cos(pitchRadians) * radius;

		double yawRadians = Math.toRadians((globeCoordinates.getYaw() - 90));
		double x = Math.cos(yawRadians) * xzDistance;
		double z = Math.sin(yawRadians) * xzDistance;

		return new ThreeDPoint(x, y, z);
	}

	public double getRadius() {
		return this.getRadius(cameraPosition, lookAt);
	}

	private double getRadius(ThreeDPoint point1,
			ThreeDPoint point2) {
		return this.getRadius(this.getDeltaPoint(point1, point2));
	}

	private double getRadius(ThreeDPoint deltaPoint) {
		double sum = Math.pow(deltaPoint.getX(), 2) + Math.pow(deltaPoint.getY(), 2) + Math.pow(deltaPoint.getZ(), 2);
		return Math.sqrt(sum);
	}

	private ThreeDPoint getDeltaPoint(ThreeDPoint point1, ThreeDPoint point2) {
		double dx = point1.getX() - point2.getX();
		double dy = point1.getY() - point2.getY();
		double dz = point1.getZ() - point2.getZ();

		return new ThreeDPoint(dx, dy, dz);
	}
}
