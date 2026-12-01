/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.l4p.api;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import org.ldram.common.ldraw.graphics.ThreeDPoint;
import org.ldram.l4p.camera.LightSpec;
import org.ldram.l4p.lgeo.LgeoLibraryKind;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class L4PConfig {

	public enum CameraMode {
		GLOBE, CARTESIAN, SUPPRESS, INCLUDE
	}

	public enum StereoMode {
		NORMAL, LEFT, RIGHT
	}

	public enum FloorType {
		NONE, GREY, WHITE, CHECKERED, COLOR
	}

	public enum StepClockMode {
		NONE, ALL, MODEL_ONLY
	}

	public enum PovVersionMode {
		POV_3_1, POV_3_7
	}

	public enum RadiosityPreset {
		NONE, FAST, NORMAL, HIGH
	}

	// Input / Output & Environment
	private String inputPath;
	private String outputPath;
	private File ldrawDir;
	private String ldConfigPath;
	private boolean disableLdConfig;
	private boolean overwrite;

	// Camera
	private CameraMode cameraMode = CameraMode.GLOBE;
	private double cameraLatitude = 30.0;
	private double cameraLongitude = 45.0;
	private double cameraRadius = 0.0;
	private ThreeDPoint cameraLocation;
	private ThreeDPoint cameraLookAt;
	private double cameraAngle = 67.3801;
	private double cameraAspectRatio = 4.0 / 3.0;
	private double cameraRollAngle = 0.0;
	private ThreeDPoint cameraSky = new ThreeDPoint(0.0, -1.0, 0.0);
	private double cameraPercentBack = 0.0;
	private boolean orthographic;
	private Double orthoScale;
	private double stereoAngle = 5.0;
	private StereoMode stereoMode = StereoMode.NORMAL;
	private String cameraIncludeFile;

	// Lights
	private List<LightSpec> lights = new ArrayList<>();
	private boolean includeDefaultLights;
	private boolean shadowlessLights;
	private boolean lightsSuppressed;
	private String lightsIncludeFile;

	// Background & Floor
	private boolean backgroundEnabled;
	private String backgroundColorSpec;
	private FloorType floorType = FloorType.NONE;
	private String floorColorSpec;

	// Geometry, Quality & Materials
	private double seamWidth = 0.5;
	private int quality = 2;
	private boolean studsEnabled = true;
	private boolean bumpsEnabled;
	private String defaultPartColorSpec = "7";
	private boolean primitiveSubstitution = true;
	private boolean excludeNonPov;

	// Animation, Includes & MegaPOV
	private StepClockMode stepClockMode = StepClockMode.NONE;
	private String megaPovVersion;
	private String includeBeginningFile;
	private String includeEndFile;

	// Diagnostics & Utility Modes
	private boolean checkOnly;
	private int warningLevel = 1;
	private Double coplanarAngle;
	private boolean printPrimitives;
	private boolean printColors;
	private boolean stdoutRedirect;
	private boolean launchPovRequested;
	private boolean updateCheckRequested;

	// Phase 2: LGEO & Anton Raves
	private boolean lgeoRequested;
	private boolean antonRavesRequested;
	private boolean noLgeoColors;
	private boolean noLgeoFinishes;
	private File lgeoDir;
	private List<LgeoLibraryKind> lgeoLibraryOrder = new ArrayList<>();

	// Phase 2: Modern POV-Ray 3.7/3.8 Output & LDRAM Extensions
	private PovVersionMode povVersionMode = PovVersionMode.POV_3_1;
	private boolean useMesh2;
	private RadiosityPreset radiosityPreset = RadiosityPreset.NONE;
	private boolean areaLights;
	private String hdriSkyFile;
	private boolean actorAlphaEnabled = true;

	// Original commandline string for header comment
	private String rawCommandLine;

	public double getEffectiveCoplanarAngle() {
		if (coplanarAngle != null) {
			return coplanarAngle.doubleValue();
		}
		return checkOnly ? 1.0 : 3.0;
	}

	public void addLight(LightSpec light) {
		this.lights.add(light);
	}

	public void addLgeoLibrary(LgeoLibraryKind kind) {
		if (kind == LgeoLibraryKind.LGEO) {
			this.lgeoRequested = true;
		} else if (kind == LgeoLibraryKind.ANTON_RAVES) {
			this.antonRavesRequested = true;
		}
		if (!this.lgeoLibraryOrder.contains(kind)) {
			this.lgeoLibraryOrder.add(kind);
		}
	}

	public List<LgeoLibraryKind> getEffectiveLgeoLibraryOrder() {
		List<LgeoLibraryKind> order = new ArrayList<>(this.lgeoLibraryOrder);
		if (this.lgeoRequested && !order.contains(LgeoLibraryKind.LGEO)) {
			order.add(LgeoLibraryKind.LGEO);
		}
		if (this.antonRavesRequested && !order.contains(LgeoLibraryKind.ANTON_RAVES)) {
			order.add(LgeoLibraryKind.ANTON_RAVES);
		}
		return order;
	}

	public boolean isLgeoOrArEnabled() {
		return this.lgeoRequested || this.antonRavesRequested || !this.lgeoLibraryOrder.isEmpty();
	}

	public boolean isModernPovMode() {
		return this.povVersionMode == PovVersionMode.POV_3_7;
	}

}
