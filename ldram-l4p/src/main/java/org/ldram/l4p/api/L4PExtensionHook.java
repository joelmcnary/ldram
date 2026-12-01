/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.l4p.api;

import java.io.IOException;
import java.io.Writer;

import org.ldram.l4p.model.LDrawDocument;
import org.ldram.l4p.model.LoadedScene;

/**
 * Extension hook interface providing clean Phase 2 seams (e.g., LGEO part/color
 * overrides, per-actor ALPHA fading, custom shaders, and POV-Ray 3.7/3.8 SDL
 * emission) without altering the Phase 1 conversion pipeline.
 */
public interface L4PExtensionHook {

	L4PExtensionHook NO_OP = new L4PExtensionHook() {
	};

	default void beforeDefines(LoadedScene scene, L4PConfig config, Writer out) throws IOException {
	}

	default void afterDefines(LoadedScene scene, L4PConfig config, Writer out) throws IOException {
	}

	default String resolvePartOverride(LDrawDocument document, LoadedScene scene, L4PConfig config) {
		return null;
	}

	default void afterModelObject(LoadedScene scene, L4PConfig config, Writer out) throws IOException {
	}

}
