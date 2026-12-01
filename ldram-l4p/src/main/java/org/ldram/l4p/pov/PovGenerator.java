/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.l4p.pov;

import java.io.IOException;
import java.io.Writer;

import org.ldram.l4p.api.L4PConfig;
import org.ldram.l4p.api.L4PExtensionHook;
import org.ldram.l4p.camera.AutoCameraCalculator;
import org.ldram.l4p.model.LoadedScene;

public final class PovGenerator {

	private PovGenerator() {
	}

	public static void generate(LoadedScene scene, L4PConfig config, L4PExtensionHook hook, Writer out)
			throws IOException {
		L4PExtensionHook effectiveHook = hook == null ? L4PExtensionHook.NO_OP : hook;

		PovSceneWriter.writeHeader(scene, config, out);

		effectiveHook.beforeDefines(scene, config, out);
		PovMaterialWriter.writeDefines(config, out);
		effectiveHook.afterDefines(scene, config, out);

		PovSceneWriter.writeIncludeSection("AtBeginning", config.getIncludeBeginningFile(), out);
		PovMaterialWriter.writeLgeoIncludes(scene, config, out);

		PovMaterialWriter.writeFinishesAndMacros(config, out);
		PovMaterialWriter.writeUsedColors(scene, config, effectiveHook, out);

		PovGeometryWriter.writeAllDocuments(scene, config, effectiveHook, out);

		PovSceneWriter.writeModelData(scene, out);
		PovSceneWriter.writeFloor(config, scene.getColorRegistry(), out);
		PovSceneWriter.writeBackground(config, scene.getColorRegistry(), out);

		AutoCameraCalculator.ComputedCamera cam = AutoCameraCalculator.compute(config, scene.getModelBoundingBox(),
				scene.getCameraCalcBoxes());
		PovSceneWriter.writeCamera(scene, config, cam, out);
		PovSceneWriter.writeLights(scene, config, cam, out);

		PovSceneWriter.writeModelObject(scene, config, out);
		effectiveHook.afterModelObject(scene, config, out);

		PovSceneWriter.writeStatistics(scene, out);
		PovSceneWriter.writeIncludeSection("AtEnd", config.getIncludeEndFile(), out);
		PovSceneWriter.writeEnd(out);
		out.flush();
	}

}
