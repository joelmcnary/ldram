/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.l4p.cli;

import java.io.File;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.ldram.common.ldraw.graphics.ThreeDPoint;
import org.ldram.l4p.api.L4PConfig;
import org.ldram.l4p.camera.LightSpec;
import org.ldram.l4p.lgeo.LgeoLibraryKind;

import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.ITypeConverter;
import picocli.CommandLine.Model.OptionSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.ParseResult;

/**
 * Picocli-backed parser for L4P / L3P v1.4 command-line options. Supports both
 * classic L3P attached option syntax (e.g., {@code -cg30,-45,0}, {@code -q3},
 * {@code -fg}, {@code -sw0.5}) and standard Picocli {@code =}/space-separated
 * syntax (e.g., {@code -cg=30,-45,0}, {@code -q 3}).
 */
public final class L4PCliParser {

	static class ThreeDPointConverter implements ITypeConverter<ThreeDPoint> {
		@Override
		public ThreeDPoint convert(String value) {
			String[] parts = value.split(",");
			if (parts.length != 3) {
				throw new CommandLine.TypeConversionException("Expected x,y,z coordinates: " + value);
			}
			return new ThreeDPoint(Double.parseDouble(parts[0].trim()), Double.parseDouble(parts[1].trim()),
					Double.parseDouble(parts[2].trim()));
		}
	}

	@Command(name = "l4p", mixinStandardHelpOptions = false, description = "L4P v1.0 - LDraw to POV-Ray Converter (L3P v1.4 compatible)")
	static class L4PCliSpec {

		// Help
		@Option(names = { "-h", "--help", "-?",
					"/?" }, usageHelp = true, description = "Show this help message and exit.")
		boolean helpRequested;

		// Input / Output & Environment
		@Option(names = "-o", description = "Overwrite existing output file.")
		boolean overwrite;

		@Option(names = "-ldd", paramLabel = "<dir>", description = "LDraw library directory (overrides LDRAWDIR).")
		File ldrawDir;

		@Option(names = "-ldc", arity = "0..1", fallbackValue = "", paramLabel = "<file>", description = "Custom ldconfig.ldr path, or empty to disable.")
		String ldConfigPath;

		@Option(names = "-noldc", description = "Disable loading ldconfig.ldr.")
		boolean disableLdConfig;

		// Camera
		@Option(names = "-cg", paramLabel = "<lat,lon[,r]>", description = "Camera globe coordinates (default 30,45,0).")
		String cameraGlobe;

		@Option(names = "-cc", paramLabel = "<x,y,z>", description = "Camera Cartesian location.")
		ThreeDPoint cameraLocation;

		@Option(names = "-cla", paramLabel = "<x,y,z>", description = "Camera look_at point.")
		ThreeDPoint cameraLookAt;

		@Option(names = "-ca", paramLabel = "<angle>", description = "Horizontal viewing angle in degrees (default 67.3801).")
		Double cameraAngle;

		@Option(names = "-car", paramLabel = "<ratio>", description = "Camera aspect ratio (default 1.3333).")
		Double cameraAspectRatio;

		@Option(names = "-cra", paramLabel = "<angle>", description = "Camera roll angle in degrees.")
		Double cameraRollAngle;

		@Option(names = "-csky", paramLabel = "<x,y,z>", description = "Camera sky vector (default 0,-1,0).")
		ThreeDPoint cameraSky;

		@Option(names = "-cpct", arity = "0..1", fallbackValue = "", paramLabel = "<pct>", description = "Camera percentage back.")
		String cameraPercentBack;

		@Option(names = "-co", arity = "0..1", fallbackValue = "", paramLabel = "[scale]", description = "Orthographic camera (with optional scale).")
		String orthographic;

		@Option(names = "-csa", paramLabel = "<deg>", description = "Stereo camera angle in degrees (default 5).")
		Double stereoAngle;

		@Option(names = "-csl", description = "Stereo left-eye view.")
		boolean stereoLeft;

		@Option(names = "-csr", description = "Stereo right-eye view.")
		boolean stereoRight;

		@Option(names = "-nc", description = "Suppress default camera.")
		boolean suppressCamera;

		@Option(names = "-ic", arity = "0..1", fallbackValue = "", paramLabel = "[file]", description = "Suppress camera or include camera file.")
		String cameraInclude;

		// Lights
		@Option(names = "-lg", paramLabel = "<lat,lon[,r][,col]>", description = "Light globe position (repeatable).")
		List<String> globeLights;

		@Option(names = "-lc", paramLabel = "<x,y,z[,col]>", description = "Light Cartesian position (repeatable).")
		List<String> cartesianLights;

		@Option(names = "-ld", description = "Include default lights in addition to custom lights.")
		boolean includeDefaultLights;

		@Option(names = "-lsl", description = "Make lights shadowless.")
		boolean shadowlessLights;

		@Option(names = "-nl", description = "Suppress lights.")
		boolean suppressLights;

		@Option(names = "-il", arity = "0..1", fallbackValue = "", paramLabel = "[file]", description = "Suppress lights or include lights file.")
		String lightsInclude;

		// Background & Floor
		@Option(names = "-b", arity = "0..1", fallbackValue = "", paramLabel = "[color]", description = "Background color.")
		String backgroundColor;

		@Option(names = "-f", arity = "0..1", fallbackValue = "", paramLabel = "[g|w|c|col]", description = "Floor plane (-f/-fg grey, -fw white, -fc checkered, -f<col>).")
		String floorOption;

		// Geometry, Quality & Materials
		@Option(names = "-sw", paramLabel = "<width>", description = "Seam width in LDU (default 0.5).")
		Double seamWidth;

		@Option(names = "-q", paramLabel = "<0..4>", description = "Quality level 0..4 (default 2).")
		Integer quality;

		@Option(names = "-bu", arity = "0..1", fallbackValue = "", paramLabel = "[0|1]", description = "Enable or disable subtle surface bumps.")
		String bumps;

		@Option(names = { "-studs0", "-ns" }, description = "Disable studs.")
		boolean disableStuds;

		@Option(names = "-studs1", description = "Enable studs.")
		boolean enableStuds;

		@Option(names = "-c", paramLabel = "<color>", description = "Default color for color 16.")
		String defaultPartColor;

		@Option(names = { "-p", "-nop" }, description = "Disable POV primitive substitution.")
		boolean disablePrimitiveSubstitution;

		@Option(names = "-enp", description = "Exclude non-POV blocks (0 L3P IFNOTPOV).")
		boolean excludeNonPov;

		// Animation, Includes & MegaPOV
		@Option(names = "-sc", description = "Enable StepClock animation in model and submodels.")
		boolean stepClockAll;

		@Option(names = "-scm", description = "Enable StepClock animation in main model only.")
		boolean stepClockModelOnly;

		@Option(names = "-ib", paramLabel = "<file>", description = "Include file at beginning.")
		String includeBeginningFile;

		@Option(names = "-ie", paramLabel = "<file>", description = "Include file at end.")
		String includeEndFile;

		@Option(names = "-mp", paramLabel = "<ver>", description = "Emit MegaPOV version header.")
		String megaPovVersion;

		// Diagnostics & Utility Modes
		@Option(names = "-check", description = "Check model without generating .pov.")
		boolean checkOnly;

		@Option(names = "-w", arity = "0..1", fallbackValue = "", paramLabel = "[level]", description = "Warning level (default 1).")
		String warningLevel;

		@Option(names = "-cpa", paramLabel = "<deg>", description = "Coplanar quad warning angle threshold in degrees.")
		Double coplanarAngle;

		@Option(names = "-pp", description = "Print supported primitives (or check P/ with -check).")
		boolean printPrimitives;

		@Option(names = "-pc", description = "Print color table.")
		boolean printColors;

		@Option(names = "-stdout", description = "Redirect informational/error messages to stdout.")
		boolean stdoutRedirect;

		@Option(names = "-pov", description = "Legacy POV-Ray GUI launch switch (informational in L4P).")
		boolean launchPovRequested;

		@Option(names = "-upd", description = "Legacy update check switch (informational in L4P).")
		boolean updateCheckRequested;

		// Phase 2: LGEO & Anton Raves Switches
		@Option(names = "-lgeo", description = "Enable LGEO part and color library.")
		boolean lgeoRequested;

		@Option(names = "-ar", description = "Enable Anton Raves part library.")
		boolean antonRavesRequested;

		@Option(names = "-nolgc", description = "Use LDraw colors with LGEO finishes.")
		boolean noLgeoColors;

		@Option(names = "-nolgcf", description = "Use LDraw colors and L3P finishes with LGEO geometry.")
		boolean noLgeoColorsAndFinishes;

		@Option(names = "-lgd", paramLabel = "<dir>", description = "LGEO library directory (overrides LGEODIR).")
		File lgeoDir;

		// Phase 2: Modern POV-Ray 3.7/3.8 & LDRAM Extensions
		@Option(names = { "-pov37", "--pov37" }, description = "Emit modern POV-Ray 3.7+ SDL (srgb, assumed_gamma 1.0).")
		boolean pov37;

		@Option(names = "--pov-version", paramLabel = "<3.1|3.7>", description = "Select POV-Ray target compatibility mode (3.1 or 3.7).")
		String povVersion;

		@Option(names = { "-mesh2", "--mesh2" }, description = "Emit indexed mesh2 geometry instead of legacy mesh.")
		boolean useMesh2;

		@Option(names = { "-radiosity",
					"--radiosity" }, arity = "0..1", fallbackValue = "normal", paramLabel = "[fast|normal|high]", description = "Enable POV-Ray radiosity preset (implies POV 3.7 mode).")
		String radiosity;

		@Option(names = { "-area-lights", "--area-lights" }, description = "Emit soft area_light light sources.")
		boolean areaLights;

		@Option(names = { "-hdri",
					"--hdri" }, paramLabel = "<file>", description = "Emit HDRI spherical sky_sphere environment map.")
		String hdriSkyFile;

		@Option(names = "--no-actor-alpha", description = "Disable per-actor LDRAM ALPHA fading.")
		boolean disableActorAlpha;

		@Parameters(arity = "0..2", paramLabel = "FILE", description = "Input LDraw file and optional output .pov file.")
		List<String> positionalFiles;
	}

	private L4PCliParser() {
	}

	private static CommandLine createCommandLine(L4PCliSpec spec) {
		CommandLine cmd = new CommandLine(spec);
		cmd.setOptionsCaseInsensitive(true);
		cmd.setPosixClusteredShortOptionsAllowed(false);
		cmd.registerConverter(ThreeDPoint.class, new ThreeDPointConverter());
		return cmd;
	}

	public static boolean isHelpRequested(String[] args) {
		if (args == null || args.length == 0) {
			return true;
		}
		for (String arg : args) {
			if ("-h".equalsIgnoreCase(arg) || "--help".equalsIgnoreCase(arg) || "-?".equals(arg)
					|| "/?".equals(arg)) {
				return true;
			}
		}
		return false;
	}

	public static void printUsage(PrintWriter out) {
		CommandLine cmd = createCommandLine(new L4PCliSpec());
		cmd.usage(out);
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

	public static void applyOptionString(L4PConfig config, String optionFragment) {
		if (optionFragment == null || optionFragment.isBlank()) {
			return;
		}
		String[] tokens = optionFragment.trim().split("\\s+");
		applyOptions(config, Arrays.asList(tokens), false);
	}

	public static void applyOptions(L4PConfig config, List<String> args, boolean acceptPositionalFiles) {
		L4PCliSpec spec = new L4PCliSpec();
		CommandLine cmd = createCommandLine(spec);
		String[] normalized = normalizeAttachedL3PArgs(cmd, args);

		ParseResult parseResult;
		try {
			parseResult = cmd.parseArgs(normalized);
		} catch (CommandLine.ParameterException e) {
			throw new IllegalArgumentException(e.getMessage(), e);
		}

		applyParsedSpec(config, spec, parseResult, args, acceptPositionalFiles);
	}

	/**
	 * Introspects Picocli's registered {@link OptionSpec} names to normalize
	 * L3P's legacy separator-less attached switches (e.g., {@code -cg30,-45,0}
	 * -> {@code -cg=30,-45,0}, {@code -fg} -> {@code -f=g}, standalone
	 * optional-value {@code -b} -> {@code -b=}) before Picocli parses them.
	 */
	private static String[] normalizeAttachedL3PArgs(CommandLine cmd, List<String> rawArgs) {
		Map<String, OptionSpec> exactOptions = new HashMap<>();
		List<String> valueOptionNames = new ArrayList<>();

		for (OptionSpec opt : cmd.getCommandSpec().options()) {
			for (String name : opt.names()) {
				String lower = name.toLowerCase(Locale.ROOT);
				exactOptions.put(lower, opt);
				if (opt.arity().max() > 0) {
					valueOptionNames.add(lower);
				}
			}
		}
		// Match longest option prefix first (e.g., -car before -ca before -c)
		valueOptionNames.sort(Comparator.comparingInt(String::length).reversed());

		List<String> out = new ArrayList<>();
		for (String rawArg : rawArgs) {
			if (rawArg == null || rawArg.isBlank()) {
				continue;
			}
			String arg = rawArg.trim();
			if (!arg.startsWith("-") || arg.length() == 1 || arg.contains("=")) {
				out.add(arg);
				continue;
			}

			String lower = arg.toLowerCase(Locale.ROOT);
			OptionSpec exact = exactOptions.get(lower);
			if (exact != null) {
				// Standalone optional-value switch (e.g., -b, -f, -co, -bu, -ic,
				// -il, -ldc, -w, -cpct):
				// bind empty value so Picocli does not greedily consume a following
				// positional file.
				if (exact.arity().min() == 0 && exact.arity().max() == 1) {
					out.add(arg + "=");
				} else {
					out.add(arg);
				}
				continue;
			}

			String matchedPrefix = null;
			for (String prefix : valueOptionNames) {
				if (lower.startsWith(prefix) && arg.length() > prefix.length()) {
					matchedPrefix = prefix;
					break;
				}
			}

			if (matchedPrefix != null) {
				String value = arg.substring(matchedPrefix.length());
				out.add(matchedPrefix + "=" + value);
			} else {
				out.add(arg);
			}
		}
		return out.toArray(new String[0]);
	}

	private static void applyParsedSpec(L4PConfig config, L4PCliSpec spec, ParseResult parseResult,
			List<String> rawArgs, boolean acceptPositionalFiles) {
		if (acceptPositionalFiles && spec.positionalFiles != null) {
			for (String pos : spec.positionalFiles) {
				if (config.getInputPath() == null) {
					config.setInputPath(pos);
				} else if (config.getOutputPath() == null) {
					config.setOutputPath(pos);
				} else {
					throw new IllegalArgumentException("Unexpected positional argument: " + pos);
				}
			}
		}

		// Output & Environment
		if (spec.overwrite) {
			config.setOverwrite(true);
		}
		if (spec.ldrawDir != null) {
			config.setLdrawDir(spec.ldrawDir);
		}
		if (spec.disableLdConfig) {
			config.setDisableLdConfig(true);
			config.setLdConfigPath(null);
		}
		if (parseResult.hasMatchedOption("-ldc")) {
			String path = spec.ldConfigPath == null ? "" : spec.ldConfigPath.trim();
			if (path.isEmpty()) {
				config.setDisableLdConfig(true);
				config.setLdConfigPath(null);
			} else {
				config.setDisableLdConfig(false);
				config.setLdConfigPath(path);
			}
		}

		// Camera
		if (spec.cameraGlobe != null) {
			parseCameraGlobe(config, spec.cameraGlobe);
		}
		if (spec.cameraLocation != null) {
			config.setCameraMode(L4PConfig.CameraMode.CARTESIAN);
			config.setCameraLocation(spec.cameraLocation);
		}
		if (spec.cameraLookAt != null) {
			config.setCameraLookAt(spec.cameraLookAt);
		}
		if (spec.cameraAngle != null) {
			config.setCameraAngle(spec.cameraAngle.doubleValue());
		}
		if (spec.cameraAspectRatio != null) {
			config.setCameraAspectRatio(spec.cameraAspectRatio.doubleValue());
		}
		if (spec.cameraRollAngle != null) {
			config.setCameraRollAngle(spec.cameraRollAngle.doubleValue());
		}
		if (spec.cameraSky != null) {
			config.setCameraSky(spec.cameraSky);
		}
		if (parseResult.hasMatchedOption("-cpct")) {
			String val = spec.cameraPercentBack == null ? "" : spec.cameraPercentBack.trim();
			config.setCameraPercentBack(val.isEmpty() ? 0.0 : parseDouble(val, "-cpct"));
		}
		if (parseResult.hasMatchedOption("-co")) {
			config.setOrthographic(true);
			String val = spec.orthographic == null ? "" : spec.orthographic.trim();
			if (!val.isEmpty()) {
				config.setOrthoScale(Double.valueOf(parseDouble(val, "-co")));
			}
		}
		if (spec.stereoAngle != null) {
			config.setStereoAngle(spec.stereoAngle.doubleValue());
		}
		if (spec.stereoLeft) {
			config.setStereoMode(L4PConfig.StereoMode.LEFT);
		}
		if (spec.stereoRight) {
			config.setStereoMode(L4PConfig.StereoMode.RIGHT);
		}
		if (spec.suppressCamera) {
			config.setCameraMode(L4PConfig.CameraMode.SUPPRESS);
			config.setCameraIncludeFile(null);
		}
		if (parseResult.hasMatchedOption("-ic")) {
			String file = spec.cameraInclude == null ? "" : spec.cameraInclude.trim();
			if (file.isEmpty()) {
				config.setCameraMode(L4PConfig.CameraMode.SUPPRESS);
				config.setCameraIncludeFile(null);
			} else {
				config.setCameraMode(L4PConfig.CameraMode.INCLUDE);
				config.setCameraIncludeFile(file);
			}
		}

		// Lights
		if (spec.globeLights != null) {
			for (String lg : spec.globeLights) {
				parseLightGlobe(config, lg);
			}
		}
		if (spec.cartesianLights != null) {
			for (String lc : spec.cartesianLights) {
				parseLightCartesian(config, lc);
			}
		}
		if (spec.includeDefaultLights) {
			config.setIncludeDefaultLights(true);
		}
		if (spec.shadowlessLights) {
			config.setShadowlessLights(true);
		}
		if (spec.suppressLights) {
			config.setLightsSuppressed(true);
			config.setLightsIncludeFile(null);
		}
		if (parseResult.hasMatchedOption("-il")) {
			String file = spec.lightsInclude == null ? "" : spec.lightsInclude.trim();
			if (file.isEmpty()) {
				config.setLightsSuppressed(true);
				config.setLightsIncludeFile(null);
			} else {
				config.setLightsSuppressed(false);
				config.setLightsIncludeFile(file);
			}
		}

		// Background & Floor
		if (parseResult.hasMatchedOption("-b")) {
			config.setBackgroundEnabled(true);
			String col = spec.backgroundColor == null ? "" : spec.backgroundColor.trim();
			config.setBackgroundColorSpec(col.isEmpty() ? "0.3,0.8,1" : col);
		}
		if (parseResult.hasMatchedOption("-f")) {
			parseFloorOption(config, spec.floorOption == null ? "" : spec.floorOption.trim());
		}

		// Geometry, Quality & Materials
		if (spec.seamWidth != null) {
			config.setSeamWidth(spec.seamWidth.doubleValue());
		}
		if (spec.quality != null) {
			int q = spec.quality.intValue();
			if (q < 0 || q > 4) {
				throw new IllegalArgumentException("Quality level must be 0..4: -q" + q);
			}
			config.setQuality(q);
		}
		if (parseResult.hasMatchedOption("-bu")) {
			String val = spec.bumps == null ? "" : spec.bumps.trim();
			if (val.isEmpty() || "1".equals(val)) {
				config.setBumpsEnabled(true);
			} else if ("0".equals(val)) {
				config.setBumpsEnabled(false);
			} else {
				throw new IllegalArgumentException("Invalid bumps option: -bu" + val);
			}
		}
		if (spec.disableStuds) {
			config.setStudsEnabled(false);
		}
		if (spec.enableStuds) {
			config.setStudsEnabled(true);
		}
		if (spec.defaultPartColor != null) {
			config.setDefaultPartColorSpec(spec.defaultPartColor.trim());
		}
		if (spec.disablePrimitiveSubstitution) {
			config.setPrimitiveSubstitution(false);
		}
		if (spec.excludeNonPov) {
			config.setExcludeNonPov(true);
		}

		// Animation, Includes & MegaPOV
		if (spec.stepClockAll) {
			config.setStepClockMode(L4PConfig.StepClockMode.ALL);
		}
		if (spec.stepClockModelOnly) {
			config.setStepClockMode(L4PConfig.StepClockMode.MODEL_ONLY);
		}
		if (spec.includeBeginningFile != null) {
			config.setIncludeBeginningFile(spec.includeBeginningFile.trim());
		}
		if (spec.includeEndFile != null) {
			config.setIncludeEndFile(spec.includeEndFile.trim());
		}
		if (spec.megaPovVersion != null) {
			config.setMegaPovVersion(spec.megaPovVersion.trim());
		}

		// Diagnostics & Utility
		if (spec.checkOnly) {
			config.setCheckOnly(true);
		}
		if (parseResult.hasMatchedOption("-w")) {
			String val = spec.warningLevel == null ? "" : spec.warningLevel.trim();
			config.setWarningLevel(val.isEmpty() ? 1 : parseInt(val, "-w"));
		}
		if (spec.coplanarAngle != null) {
			config.setCoplanarAngle(spec.coplanarAngle);
		}
		if (spec.printPrimitives) {
			config.setPrintPrimitives(true);
		}
		if (spec.printColors) {
			config.setPrintColors(true);
		}
		if (spec.stdoutRedirect) {
			config.setStdoutRedirect(true);
		}
		if (spec.launchPovRequested) {
			config.setLaunchPovRequested(true);
		}
		if (spec.updateCheckRequested) {
			config.setUpdateCheckRequested(true);
		}

		// Phase 2: LGEO & Anton Raves (preserve option order for precedence)
		if (spec.lgeoRequested || spec.antonRavesRequested) {
			for (String raw : rawArgs) {
				if (raw == null) {
					continue;
				}
				String t = raw.trim().toLowerCase(Locale.ROOT);
				if ("-lgeo".equals(t)) {
					config.addLgeoLibrary(LgeoLibraryKind.LGEO);
				} else if ("-ar".equals(t)) {
					config.addLgeoLibrary(LgeoLibraryKind.ANTON_RAVES);
				}
			}
			if (spec.lgeoRequested) {
				config.addLgeoLibrary(LgeoLibraryKind.LGEO);
			}
			if (spec.antonRavesRequested) {
				config.addLgeoLibrary(LgeoLibraryKind.ANTON_RAVES);
			}
		}
		if (spec.noLgeoColors) {
			config.setNoLgeoColors(true);
		}
		if (spec.noLgeoColorsAndFinishes) {
			config.setNoLgeoColors(true);
			config.setNoLgeoFinishes(true);
		}
		if (spec.lgeoDir != null) {
			config.setLgeoDir(spec.lgeoDir);
		}

		// Phase 2: Modern POV-Ray 3.7/3.8 & LDRAM Extensions
		if (spec.pov37) {
			config.setPovVersionMode(L4PConfig.PovVersionMode.POV_3_7);
		}
		if (spec.povVersion != null) {
			String v = spec.povVersion.trim();
			if ("3.7".equals(v) || "3.8".equals(v)) {
				config.setPovVersionMode(L4PConfig.PovVersionMode.POV_3_7);
			} else if ("3.1".equals(v)) {
				config.setPovVersionMode(L4PConfig.PovVersionMode.POV_3_1);
			} else {
				throw new IllegalArgumentException("Unsupported --pov-version (expected 3.1 or 3.7): " + v);
			}
		}
		if (spec.useMesh2) {
			config.setUseMesh2(true);
		}
		if (parseResult.hasMatchedOption("--radiosity") || parseResult.hasMatchedOption("-radiosity")) {
			config.setPovVersionMode(L4PConfig.PovVersionMode.POV_3_7);
			String preset = (spec.radiosity == null || spec.radiosity.isBlank()) ? "normal"
					: spec.radiosity.trim().toLowerCase(Locale.ROOT);
			switch (preset) {
			case "fast":
				config.setRadiosityPreset(L4PConfig.RadiosityPreset.FAST);
				break;
			case "high":
				config.setRadiosityPreset(L4PConfig.RadiosityPreset.HIGH);
				break;
			case "normal":
				config.setRadiosityPreset(L4PConfig.RadiosityPreset.NORMAL);
				break;
			default:
				throw new IllegalArgumentException("Invalid radiosity preset (fast|normal|high): " + preset);
			}
		}
		if (spec.areaLights) {
			config.setAreaLights(true);
		}
		if (spec.hdriSkyFile != null && !spec.hdriSkyFile.isBlank()) {
			config.setHdriSkyFile(spec.hdriSkyFile.trim());
		}
		if (spec.disableActorAlpha) {
			config.setActorAlphaEnabled(false);
		}
	}

	private static void parseCameraGlobe(L4PConfig config, String spec) {
		String[] parts = spec.split(",");
		if (parts.length < 2 || parts.length > 3) {
			throw new IllegalArgumentException("Invalid camera globe option: -cg" + spec);
		}
		config.setCameraMode(L4PConfig.CameraMode.GLOBE);
		config.setCameraLatitude(parseDouble(parts[0].trim(), "-cg"));
		config.setCameraLongitude(parseDouble(parts[1].trim(), "-cg"));
		if (parts.length == 3) {
			double r = parseDouble(parts[2].trim(), "-cg");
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

	private static void parseLightGlobe(L4PConfig config, String spec) {
		String[] parts = spec.split(",", 4);
		if (parts.length < 2) {
			throw new IllegalArgumentException("Invalid light globe option: -lg" + spec);
		}
		double lat = parseDouble(parts[0].trim(), "-lg");
		double lon = parseDouble(parts[1].trim(), "-lg");
		double rad = parts.length >= 3 && !parts[2].trim().isEmpty() ? parseDouble(parts[2].trim(), "-lg") : 0.0;
		String colorSpec = parts.length == 4 ? parts[3].trim() : null;
		config.addLight(LightSpec.globe(lat, lon, rad, colorSpec));
	}

	private static void parseLightCartesian(L4PConfig config, String spec) {
		String[] parts = spec.split(",", 4);
		if (parts.length < 3) {
			throw new IllegalArgumentException("Invalid light coordinate option: -lc" + spec);
		}
		double x = parseDouble(parts[0].trim(), "-lc");
		double y = parseDouble(parts[1].trim(), "-lc");
		double z = parseDouble(parts[2].trim(), "-lc");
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

	private static double parseDouble(String val, String optName) {
		try {
			return Double.parseDouble(val);
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException("Invalid numeric value for " + optName + ": " + val, e);
		}
	}

	private static int parseInt(String val, String optName) {
		try {
			return Integer.parseInt(val);
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException("Invalid integer value for " + optName + ": " + val, e);
		}
	}

}
