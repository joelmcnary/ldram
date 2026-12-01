/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.l4p;

import java.io.File;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.ldram.l4p.api.L4PConfig;
import org.ldram.l4p.camera.LightSpec;
import org.ldram.l4p.cli.L4PCliParser;

public class L4PCliParserTest {

	@Test
	public void testDefaultValues() {
		L4PConfig cfg = L4PCliParser.parse(new String[] { "model.ldr" });
		Assertions.assertEquals("model.ldr", cfg.getInputPath());
		Assertions.assertNull(cfg.getOutputPath());
		Assertions.assertEquals(L4PConfig.CameraMode.GLOBE, cfg.getCameraMode());
		Assertions.assertEquals(30.0, cfg.getCameraLatitude(), 1e-6);
		Assertions.assertEquals(45.0, cfg.getCameraLongitude(), 1e-6);
		Assertions.assertEquals(0.0, cfg.getCameraRadius(), 1e-6);
		Assertions.assertEquals(67.3801, cfg.getCameraAngle(), 1e-6);
		Assertions.assertEquals(4.0 / 3.0, cfg.getCameraAspectRatio(), 1e-6);
		Assertions.assertEquals(0.5, cfg.getSeamWidth(), 1e-6);
		Assertions.assertEquals(2, cfg.getQuality());
		Assertions.assertTrue(cfg.isStudsEnabled());
		Assertions.assertFalse(cfg.isBumpsEnabled());
		Assertions.assertTrue(cfg.isPrimitiveSubstitution());
		Assertions.assertFalse(cfg.isOverwrite());
	}

	@Test
	public void testCameraAndLightSwitches() {
		L4PConfig cfg = L4PCliParser.parse(new String[] { "in.mpd", "out.pov", "-cg30,-45,-15", "-ca50", "-car1.777",
					"-cra12.5", "-csky0,-1,0", "-co250", "-csa6", "-csl", "-lg45,0,0", "-lg30,120,500,0.8,0.8,1.0",
					"-lc10,20,30,14", "-ld", "-lsl", "-o" });

		Assertions.assertEquals("in.mpd", cfg.getInputPath());
		Assertions.assertEquals("out.pov", cfg.getOutputPath());
		Assertions.assertEquals(30.0, cfg.getCameraLatitude(), 1e-6);
		Assertions.assertEquals(-45.0, cfg.getCameraLongitude(), 1e-6);
		Assertions.assertEquals(0.0, cfg.getCameraRadius(), 1e-6);
		Assertions.assertEquals(15.0, cfg.getCameraPercentBack(), 1e-6);
		Assertions.assertEquals(50.0, cfg.getCameraAngle(), 1e-6);
		Assertions.assertEquals(1.777, cfg.getCameraAspectRatio(), 1e-6);
		Assertions.assertEquals(12.5, cfg.getCameraRollAngle(), 1e-6);
		Assertions.assertTrue(cfg.isOrthographic());
		Assertions.assertEquals(250.0, cfg.getOrthoScale(), 1e-6);
		Assertions.assertEquals(6.0, cfg.getStereoAngle(), 1e-6);
		Assertions.assertEquals(L4PConfig.StereoMode.LEFT, cfg.getStereoMode());
		Assertions.assertEquals(3, cfg.getLights().size());
		Assertions.assertEquals(LightSpec.LightKind.GLOBE, cfg.getLights().get(0).getKind());
		Assertions.assertEquals("0.8,0.8,1.0", cfg.getLights().get(1).getColorSpec());
		Assertions.assertEquals(LightSpec.LightKind.CARTESIAN, cfg.getLights().get(2).getKind());
		Assertions.assertEquals("14", cfg.getLights().get(2).getColorSpec());
		Assertions.assertTrue(cfg.isIncludeDefaultLights());
		Assertions.assertTrue(cfg.isShadowlessLights());
		Assertions.assertTrue(cfg.isOverwrite());
	}

	@Test
	public void testCartesianCameraAndSuppressionAndIncludes() {
		L4PConfig cfg = L4PCliParser.parse(new String[] { "a.ldr", "-cc100,-200,-300", "-cla1,2,3", "-ibstart.inc",
					"-ieend.inc", "-ilmy_lights.inc", "-mp1.21", "-sc", "-enp" });

		Assertions.assertEquals(L4PConfig.CameraMode.CARTESIAN, cfg.getCameraMode());
		Assertions.assertEquals(100.0, cfg.getCameraLocation().getX(), 1e-6);
		Assertions.assertEquals(-200.0, cfg.getCameraLocation().getY(), 1e-6);
		Assertions.assertEquals(-300.0, cfg.getCameraLocation().getZ(), 1e-6);
		Assertions.assertEquals(1.0, cfg.getCameraLookAt().getX(), 1e-6);
		Assertions.assertEquals("start.inc", cfg.getIncludeBeginningFile());
		Assertions.assertEquals("end.inc", cfg.getIncludeEndFile());
		Assertions.assertEquals("my_lights.inc", cfg.getLightsIncludeFile());
		Assertions.assertFalse(cfg.isLightsSuppressed());
		Assertions.assertEquals("1.21", cfg.getMegaPovVersion());
		Assertions.assertEquals(L4PConfig.StepClockMode.ALL, cfg.getStepClockMode());
		Assertions.assertTrue(cfg.isExcludeNonPov());

		L4PConfig suppressed = L4PCliParser.parse(new String[] { "a.ldr", "-nc", "-nl", "-ns", "-nop", "-noldc" });
		Assertions.assertEquals(L4PConfig.CameraMode.SUPPRESS, suppressed.getCameraMode());
		Assertions.assertTrue(suppressed.isLightsSuppressed());
		Assertions.assertFalse(suppressed.isStudsEnabled());
		Assertions.assertFalse(suppressed.isPrimitiveSubstitution());
		Assertions.assertTrue(suppressed.isDisableLdConfig());
	}

	@Test
	public void testFloorBackgroundQualityAndPhase2Switches() {
		L4PConfig cfg = L4PCliParser.parse(new String[] { "a.ldr", "-fc", "-b0.3,0.8,1", "-sw0.25", "-q4", "-bu",
					"-c14", "-ldd=/tmp/ldraw", "-lgeo", "-ar", "-nolgcf", "-lgd=/tmp/lgeo", "-check", "-w2", "-cpa1.5",
					"-stdout" });

		Assertions.assertEquals(L4PConfig.FloorType.CHECKERED, cfg.getFloorType());
		Assertions.assertTrue(cfg.isBackgroundEnabled());
		Assertions.assertEquals("0.3,0.8,1", cfg.getBackgroundColorSpec());
		Assertions.assertEquals(0.25, cfg.getSeamWidth(), 1e-6);
		Assertions.assertEquals(4, cfg.getQuality());
		Assertions.assertTrue(cfg.isBumpsEnabled());
		Assertions.assertEquals("14", cfg.getDefaultPartColorSpec());
		Assertions.assertEquals(new File("/tmp/ldraw"), cfg.getLdrawDir());
		Assertions.assertTrue(cfg.isLgeoRequested());
		Assertions.assertTrue(cfg.isAntonRavesRequested());
		Assertions.assertTrue(cfg.isNoLgeoColors());
		Assertions.assertTrue(cfg.isNoLgeoFinishes());
		Assertions.assertEquals(new File("/tmp/lgeo"), cfg.getLgeoDir());
		Assertions.assertTrue(cfg.isCheckOnly());
		Assertions.assertEquals(2, cfg.getWarningLevel());
		Assertions.assertEquals(1.5, cfg.getEffectiveCoplanarAngle(), 1e-6);
		Assertions.assertTrue(cfg.isStdoutRedirect());
	}

	@Test
	public void testApplyOptionStringAndErrors() {
		L4PConfig cfg = new L4PConfig();
		L4PCliParser.applyOptionString(cfg, "-cg30.0,-30.0,0.0 -cra10.0");
		Assertions.assertEquals(30.0, cfg.getCameraLatitude(), 1e-6);
		Assertions.assertEquals(-30.0, cfg.getCameraLongitude(), 1e-6);
		Assertions.assertEquals(10.0, cfg.getCameraRollAngle(), 1e-6);

		Assertions.assertThrows(IllegalArgumentException.class,
				() -> L4PCliParser.parse(new String[] { "a.ldr", "-q5" }));
		Assertions.assertThrows(IllegalArgumentException.class,
				() -> L4PCliParser.parse(new String[] { "a.ldr", "-unknownflag" }));
	}

	@Test
	public void testPicocliSpaceSeparatedEqualsAndCaseInsensitiveSyntax() {
		L4PConfig cfg = L4PCliParser.parse(new String[] { "-CG", "30,-45,0", "-q", "3", "-sw=0.25", "-b", "-f",
					"-LGEO", "scene.mpd", "scene.pov" });

		Assertions.assertEquals("scene.mpd", cfg.getInputPath());
		Assertions.assertEquals("scene.pov", cfg.getOutputPath());
		Assertions.assertEquals(30.0, cfg.getCameraLatitude(), 1e-6);
		Assertions.assertEquals(-45.0, cfg.getCameraLongitude(), 1e-6);
		Assertions.assertEquals(3, cfg.getQuality());
		Assertions.assertEquals(0.25, cfg.getSeamWidth(), 1e-6);
		Assertions.assertTrue(cfg.isBackgroundEnabled());
		Assertions.assertEquals("0.3,0.8,1", cfg.getBackgroundColorSpec());
		Assertions.assertEquals(L4PConfig.FloorType.GREY, cfg.getFloorType());
		Assertions.assertTrue(cfg.isLgeoRequested());
	}

}
