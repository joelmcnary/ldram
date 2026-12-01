/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.l4p;

import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.ldram.common.ldraw.graphics.ThreeDPoint;
import org.ldram.l4p.api.L4PConfig;
import org.ldram.l4p.camera.AutoCameraCalculator;
import org.ldram.l4p.camera.L3GlobeMath;
import org.ldram.l4p.model.BoundingBox;

public class CameraAndGlobeTest {

	@Test
	public void testGlobeCoordinatesMatchL3PReference() {
		// Verified directly against AddRemove-000.pov lines 3960 and 4067-4075:
		// L3ModelBBoxCenter = <-32.046,-11.5185,10>, Radius = 268.78
		ThreeDPoint center = new ThreeDPoint(-32.046, -11.5185, 10.0);
		double r = 268.78;

		ThreeDPoint light1 = L3GlobeMath.globeToCartesian(center, 45.0, 0.0, r);
		Assertions.assertEquals(-32.046, light1.getX(), 0.02);
		Assertions.assertEquals(-201.574, light1.getY(), 0.02);
		Assertions.assertEquals(-180.056, light1.getZ(), 0.02);

		ThreeDPoint light2 = L3GlobeMath.globeToCartesian(center, 30.0, 120.0, r);
		Assertions.assertEquals(169.539, light2.getX(), 0.02);
		Assertions.assertEquals(-145.908, light2.getY(), 0.02);
		Assertions.assertEquals(126.385, light2.getZ(), 0.02);

		ThreeDPoint light3 = L3GlobeMath.globeToCartesian(center, 60.0, -120.0, r);
		Assertions.assertEquals(-148.431, light3.getX(), 0.02);
		Assertions.assertEquals(-244.289, light3.getY(), 0.02);
		Assertions.assertEquals(77.1949, light3.getZ(), 0.02);
	}

	@Test
	public void testAutoCameraFrustumFitsAllCornersTightly() {
		L4PConfig config = new L4PConfig();
		config.setCameraLatitude(30.0);
		config.setCameraLongitude(-30.0);
		config.setCameraRadius(0.0);
		config.setCameraAngle(67.3801);
		config.setCameraAspectRatio(1.777);

		BoundingBox box = new BoundingBox(-190, -63.037, -30, 125.908, 40, 50);
		AutoCameraCalculator.ComputedCamera cam = AutoCameraCalculator.compute(config, box, List.of(box));

		Assertions.assertTrue(cam.isAutoCalculated());
		Assertions.assertTrue(cam.getRadius() > 100.0);

		// Verify every corner of the bounding box lies inside the perspective
		// viewing frustum
		ThreeDPoint loc = cam.getLocation();
		ThreeDPoint forward = normalize(sub(cam.getLookAt(), loc));
		ThreeDPoint up = normalize(cam.getVerticalAxis());
		ThreeDPoint right = normalize(cross(up, forward));

		double tanH = Math.tan(Math.toRadians(config.getCameraAngle() / 2.0));
		double tanV = tanH / config.getCameraAspectRatio();

		double maxAbsRatioH = 0.0;
		double maxAbsRatioV = 0.0;
		for (ThreeDPoint corner : box.getCorners()) {
			ThreeDPoint rel = sub(corner, loc);
			double z = dot(rel, forward);
			double x = dot(rel, right);
			double y = dot(rel, up);
			Assertions.assertTrue(z > 0.0, "Corner must be in front of camera");
			double ratioH = Math.abs(x) / (z * tanH);
			double ratioV = Math.abs(y) / (z * tanV);
			Assertions.assertTrue(ratioH <= 1.0 + 1e-6, "Horizontal frustum overflow: " + ratioH);
			Assertions.assertTrue(ratioV <= 1.0 + 1e-6, "Vertical frustum overflow: " + ratioV);
			maxAbsRatioH = Math.max(maxAbsRatioH, ratioH);
			maxAbsRatioV = Math.max(maxAbsRatioV, ratioV);
		}
		// At least one axis must be tightly fitted (touching frustum boundary at
		// ~1.0)
		Assertions.assertTrue(Math.max(maxAbsRatioH, maxAbsRatioV) > 0.999);
	}

	@Test
	public void testExplicitGlobeRadiusAndCartesianCamera() {
		BoundingBox box = new BoundingBox(-20, -20, -20, 20, 20, 20);

		L4PConfig globeCfg = new L4PConfig();
		globeCfg.setCameraLatitude(0.0);
		globeCfg.setCameraLongitude(0.0);
		globeCfg.setCameraRadius(150.0);
		AutoCameraCalculator.ComputedCamera globeCam = AutoCameraCalculator.compute(globeCfg, box, List.of(box));
		Assertions.assertFalse(globeCam.isAutoCalculated());
		Assertions.assertEquals(150.0, globeCam.getRadius(), 1e-6);
		Assertions.assertEquals(0.0, globeCam.getLocation().getX(), 1e-6);
		Assertions.assertEquals(0.0, globeCam.getLocation().getY(), 1e-6);
		Assertions.assertEquals(-150.0, globeCam.getLocation().getZ(), 1e-6);

		L4PConfig cartCfg = new L4PConfig();
		cartCfg.setCameraMode(L4PConfig.CameraMode.CARTESIAN);
		cartCfg.setCameraLocation(new ThreeDPoint(10, -50, -100));
		cartCfg.setCameraLookAt(new ThreeDPoint(5, 5, 5));
		AutoCameraCalculator.ComputedCamera cartCam = AutoCameraCalculator.compute(cartCfg, box, List.of(box));
		Assertions.assertFalse(cartCam.isAutoCalculated());
		Assertions.assertTrue(cartCam.isCustomLookAt());
		Assertions.assertEquals(10.0, cartCam.getLocation().getX(), 1e-6);
		Assertions.assertEquals(5.0, cartCam.getLookAt().getY(), 1e-6);
	}

	private static ThreeDPoint sub(ThreeDPoint a, ThreeDPoint b) {
		return new ThreeDPoint(a.getX() - b.getX(), a.getY() - b.getY(), a.getZ() - b.getZ());
	}

	private static double dot(ThreeDPoint a, ThreeDPoint b) {
		return a.getX() * b.getX() + a.getY() * b.getY() + a.getZ() * b.getZ();
	}

	private static ThreeDPoint cross(ThreeDPoint a, ThreeDPoint b) {
		return new ThreeDPoint(a.getY() * b.getZ() - a.getZ() * b.getY(),
				a.getZ() * b.getX() - a.getX() * b.getZ(), a.getX() * b.getY() - a.getY() * b.getX());
	}

	private static ThreeDPoint normalize(ThreeDPoint v) {
		double len = Math.sqrt(dot(v, v));
		return new ThreeDPoint(v.getX() / len, v.getY() / len, v.getZ() / len);
	}

}
