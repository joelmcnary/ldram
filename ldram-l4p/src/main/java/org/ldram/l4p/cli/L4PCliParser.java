/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.l4p.cli;

import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import org.ldram.common.ldraw.graphics.ThreeDPoint;
import org.ldram.l4p.api.L4PConfig;
import org.ldram.l4p.camera.LightSpec;

public final class L4PCliParser {

	private L4PCliParser() {
	}

	public static L4PConfig parse(String[] args) {
		return parse(Arrays.asList(args));
	}

	public static L4PConfig parse(List<String> args) {
		L4PConfig config = new L4PConfig();
		config.setRawCommandLine(String.join(" ", args));
		applyOptions(config, args, true);
		return config;
	}

	public static void applyOptions(L4PConfig config, List<String> args, boolean acceptPositionalFiles) {
		for (String rawArg : args) {
			if (rawArg == null || rawArg.isBlank()) {
				continue;
			}
			String arg = rawArg.trim();
			if (!arg.startsWith("-") || arg.length() == 1) {
				if (acceptPositionalFiles) {
					if (config.getInputPath() == null) {
						config.setInputPath(arg);
					} else if (config.getOutputPath() == null) {
						config.setOutputPath(arg);
					} else {
						throw new IllegalArgumentException("Unexpected positional argument: " + arg);
					}
				}
				continue;
			}
			parseSwitch(config, arg);
		}
	}

	public static void applyOptionString(L4PConfig config, String optionFragment) {
		if (optionFragment == null || optionFragment.isBlank()) {
			return;
		}
		String[] tokens = optionFragment.trim().split("\\s+");
		applyOptions(config, Arrays.asList(tokens), false);
	}

	private static void parseSwitch(L4PConfig config, String arg) {
		String body = arg.substring(1);
		String lower = body.toLowerCase(Locale.ROOT);

		// Multi-character specific switches (longest prefixes first)
		if (lower.equals("stdout")) {
			config.setStdoutRedirect(true);
		} else if (lower.equals("check")) {
			config.setCheckOnly(true);
		} else if (lower.equals("studs0")) {
			config.setStudsEnabled(false);
		} else if (lower.equals("studs1")) {
			config.setStudsEnabled(true);
		} else if (lower.equals("lgeo")) {
			config.setLgeoRequested(true);
		} else if (lower.equals("ar")) {
			config.setAntonRavesRequested(true);
		} else if (lower.equals("nolgcf")) {
			config.setNoLgeoColors(true);
			config.setNoLgeoFinishes(true);
		} else if (lower.equals("nolgc")) {
			config.setNoLgeoColors(true);
		} else if (lower.startsWith("lgd")) {
			String dir = stripOptionalEquals(body.substring(3));
			if (!dir.isEmpty()) {
				config.setLgeoDir(new File(dir));
			}
		} else if (lower.startsWith("ldd")) {
			String dir = stripOptionalEquals(body.substring(3));
			if (!dir.isEmpty()) {
				config.setLdrawDir(new File(dir));
			}
		} else if (lower.equals("noldc")) {
			config.setDisableLdConfig(true);
			config.setLdConfigPath(null);
		} else if (lower.equals("nop")) {
			config.setPrimitiveSubstitution(false);
		} else if (lower.equals("ns")) {
			config.setStudsEnabled(false);
		} else if (lower.equals("nc")) {
			config.setCameraMode(L4PConfig.CameraMode.SUPPRESS);
			config.setCameraIncludeFile(null);
		} else if (lower.equals("nl")) {
			config.setLightsSuppressed(true);
			config.setLightsIncludeFile(null);
		} else if (lower.startsWith("ldc")) {
			String path = stripOptionalEquals(body.substring(3));
			if (path.isEmpty()) {
				config.setDisableLdConfig(true);
				config.setLdConfigPath(null);
			} else {
				config.setDisableLdConfig(false);
				config.setLdConfigPath(path);
			}
		} else if (lower.equals("enp")) {
			config.setExcludeNonPov(true);
		} else if (lower.equals("scm")) {
			config.setStepClockMode(L4PConfig.StepClockMode.MODEL_ONLY);
		} else if (lower.equals("sc")) {
			config.setStepClockMode(L4PConfig.StepClockMode.ALL);
		} else if (lower.equals("pp")) {
			config.setPrintPrimitives(true);
		} else if (lower.equals("pc")) {
			config.setPrintColors(true);
		} else if (lower.equals("pov")) {
			config.setLaunchPovRequested(true);
		} else if (lower.equals("upd")) {
			config.setUpdateCheckRequested(true);
		} else if (lower.startsWith("csky")) {
			config.setCameraSky(parseThreeDPoint(stripOptionalEquals(body.substring(4)), arg));
		} else if (lower.startsWith("cpct")) {
			String val = stripOptionalEquals(body.substring(4));
			config.setCameraPercentBack(val.isEmpty() ? 0.0 : Double.parseDouble(val));
		} else if (lower.startsWith("car")) {
			config.setCameraAspectRatio(Double.parseDouble(stripOptionalEquals(body.substring(3))));
		} else if (lower.startsWith("cra")) {
			config.setCameraRollAngle(Double.parseDouble(stripOptionalEquals(body.substring(3))));
		} else if (lower.startsWith("cla")) {
			config.setCameraLookAt(parseThreeDPoint(stripOptionalEquals(body.substring(3)), arg));
		} else if (lower.startsWith("csa")) {
			config.setStereoAngle(Double.parseDouble(stripOptionalEquals(body.substring(3))));
		} else if (lower.equals("csl")) {
			config.setStereoMode(L4PConfig.StereoMode.LEFT);
		} else if (lower.equals("csr")) {
			config.setStereoMode(L4PConfig.StereoMode.RIGHT);
		} else if (lower.startsWith("cpa")) {
			config.setCoplanarAngle(Double.valueOf(Double.parseDouble(stripOptionalEquals(body.substring(3)))));
		} else if (lower.startsWith("cg")) {
			parseCameraGlobe(config, stripOptionalEquals(body.substring(2)), arg);
		} else if (lower.startsWith("cc")) {
			config.setCameraMode(L4PConfig.CameraMode.CARTESIAN);
			config.setCameraLocation(parseThreeDPoint(stripOptionalEquals(body.substring(2)), arg));
		} else if (lower.startsWith("ca")) {
			config.setCameraAngle(Double.parseDouble(stripOptionalEquals(body.substring(2))));
		} else if (lower.startsWith("co")) {
			config.setOrthographic(true);
			String val = stripOptionalEquals(body.substring(2));
			if (!val.isEmpty()) {
				config.setOrthoScale(Double.valueOf(Double.parseDouble(val)));
			}
		} else if (lower.startsWith("lsl")) {
			config.setShadowlessLights(true);
		} else if (lower.startsWith("lg")) {
			parseLightGlobe(config, stripOptionalEquals(body.substring(2)), arg);
		} else if (lower.startsWith("lc")) {
			parseLightCartesian(config, stripOptionalEquals(body.substring(2)), arg);
		} else if (lower.equals("ld")) {
			config.setIncludeDefaultLights(true);
		} else if (lower.startsWith("sw")) {
			config.setSeamWidth(Double.parseDouble(stripOptionalEquals(body.substring(2))));
		} else if (lower.startsWith("bu")) {
			String val = stripOptionalEquals(body.substring(2));
			if (val.isEmpty() || "1".equals(val)) {
				config.setBumpsEnabled(true);
			} else if ("0".equals(val)) {
				config.setBumpsEnabled(false);
			} else {
				throw new IllegalArgumentException("Invalid bumps option: " + arg);
			}
		} else if (lower.startsWith("ib")) {
			config.setIncludeBeginningFile(stripOptionalEquals(body.substring(2)));
		} else if (lower.startsWith("ie")) {
			config.setIncludeEndFile(stripOptionalEquals(body.substring(2)));
		} else if (lower.startsWith("ic")) {
			String file = stripOptionalEquals(body.substring(2));
			if (file.isEmpty()) {
				config.setCameraMode(L4PConfig.CameraMode.SUPPRESS);
				config.setCameraIncludeFile(null);
			} else {
				config.setCameraMode(L4PConfig.CameraMode.INCLUDE);
				config.setCameraIncludeFile(file);
			}
		} else if (lower.startsWith("il")) {
			String file = stripOptionalEquals(body.substring(2));
			if (file.isEmpty()) {
				config.setLightsSuppressed(true);
				config.setLightsIncludeFile(null);
			} else {
				config.setLightsSuppressed(false);
				config.setLightsIncludeFile(file);
			}
		} else if (lower.startsWith("mp")) {
			config.setMegaPovVersion(stripOptionalEquals(body.substring(2)));
		} else if (lower.startsWith("q")) {
			int q = Integer.parseInt(stripOptionalEquals(body.substring(1)));
			if (q < 0 || q > 4) {
				throw new IllegalArgumentException("Quality level must be 0..4: " + arg);
			}
			config.setQuality(q);
		} else if (lower.startsWith("b")) {
			config.setBackgroundEnabled(true);
			String col = stripOptionalEquals(body.substring(1));
			config.setBackgroundColorSpec(col.isEmpty() ? "0.3,0.8,1" : col);
		} else if (lower.startsWith("f")) {
			parseFloorOption(config, stripOptionalEquals(body.substring(1)));
		} else if (lower.startsWith("c")) {
			config.setDefaultPartColorSpec(stripOptionalEquals(body.substring(1)));
		} else if (lower.equals("p")) {
			config.setPrimitiveSubstitution(false);
		} else if (lower.equals("o")) {
			config.setOverwrite(true);
		} else if (lower.startsWith("w")) {
			String val = stripOptionalEquals(body.substring(1));
			config.setWarningLevel(val.isEmpty() ? 1 : Integer.parseInt(val));
		} else {
			throw new IllegalArgumentException("Unknown L4P/L3P option: " + arg);
		}
	}

	private static void parseCameraGlobe(L4PConfig config, String spec, String rawArg) {
		String[] parts = spec.split(",");
		if (parts.length < 2 || parts.length > 3) {
			throw new IllegalArgumentException("Invalid camera globe option: " + rawArg);
		}
		config.setCameraMode(L4PConfig.CameraMode.GLOBE);
		config.setCameraLatitude(Double.parseDouble(parts[0].trim()));
		config.setCameraLongitude(Double.parseDouble(parts[1].trim()));
		if (parts.length == 3) {
			double r = Double.parseDouble(parts[2].trim());
			if (r < 0.0) {
				config.setCameraRadius(0.0);
				config.setCameraPercentBack(-r);
			} else {
				config.setCameraRadius(r);
			}
		} else {
			config.setCameraRadius(0.0);
		}
	}

	private static void parseLightGlobe(L4PConfig config, String spec, String rawArg) {
		String[] parts = spec.split(",", 4);
		if (parts.length < 2) {
			throw new IllegalArgumentException("Invalid light globe option: " + rawArg);
		}
		double lat = Double.parseDouble(parts[0].trim());
		double lon = Double.parseDouble(parts[1].trim());
		double rad = parts.length >= 3 && !parts[2].trim().isEmpty() ? Double.parseDouble(parts[2].trim()) : 0.0;
		String colorSpec = parts.length == 4 ? parts[3].trim() : null;
		config.addLight(LightSpec.globe(lat, lon, rad, colorSpec));
	}

	private static void parseLightCartesian(L4PConfig config, String spec, String rawArg) {
		String[] parts = spec.split(",", 4);
		if (parts.length < 3) {
			throw new IllegalArgumentException("Invalid light coordinate option: " + rawArg);
		}
		double x = Double.parseDouble(parts[0].trim());
		double y = Double.parseDouble(parts[1].trim());
		double z = Double.parseDouble(parts[2].trim());
		String colorSpec = parts.length == 4 ? parts[3].trim() : null;
		config.addLight(LightSpec.cartesian(x, y, z, colorSpec));
	}

	private static void parseFloorOption(L4PConfig config, String val) {
		if (val.isEmpty() || "g".equalsIgnoreCase(val)) {
			config.setFloorType(L4PConfig.FloorType.GREY);
			config.setFloorColorSpec(null);
		} else if ("w".equalsIgnoreCase(val)) {
			config.setFloorType(L4PConfig.FloorType.WHITE);
			config.setFloorColorSpec(null);
		} else if ("c".equalsIgnoreCase(val)) {
			config.setFloorType(L4PConfig.FloorType.CHECKERED);
			config.setFloorColorSpec(null);
		} else {
			config.setFloorType(L4PConfig.FloorType.COLOR);
			config.setFloorColorSpec(val);
		}
	}

	private static ThreeDPoint parseThreeDPoint(String spec, String rawArg) {
		String[] parts = spec.split(",");
		if (parts.length != 3) {
			throw new IllegalArgumentException("Expected x,y,z coordinates in option: " + rawArg);
		}
		return new ThreeDPoint(Double.parseDouble(parts[0].trim()), Double.parseDouble(parts[1].trim()),
				Double.parseDouble(parts[2].trim()));
	}

	private static String stripOptionalEquals(String s) {
		if (s.startsWith("=")) {
			return s.substring(1).trim();
		}
		return s.trim();
	}

}
