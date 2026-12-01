/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.l4p.api;

import java.io.IOException;
import java.io.Writer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.ldram.l4p.color.LDrawColor;
import org.ldram.l4p.model.LDrawDocument;
import org.ldram.l4p.model.LoadedScene;

/**
 * Composes multiple {@link L4PExtensionHook} instances in registration order.
 */
public class CompositeExtensionHook implements L4PExtensionHook {

	private final List<L4PExtensionHook> hooks;

	public CompositeExtensionHook(L4PExtensionHook... hooks) {
		this(Arrays.asList(hooks));
	}

	public CompositeExtensionHook(List<L4PExtensionHook> hooks) {
		List<L4PExtensionHook> filtered = new ArrayList<>();
		if (hooks != null) {
			for (L4PExtensionHook hook : hooks) {
				if (hook != null) {
					filtered.add(hook);
				}
			}
		}
		this.hooks = Collections.unmodifiableList(filtered);
	}

	@Override
	public void beforeDefines(LoadedScene scene, L4PConfig config, Writer out) throws IOException {
		for (L4PExtensionHook hook : hooks) {
			hook.beforeDefines(scene, config, out);
		}
	}

	@Override
	public void afterDefines(LoadedScene scene, L4PConfig config, Writer out) throws IOException {
		for (L4PExtensionHook hook : hooks) {
			hook.afterDefines(scene, config, out);
		}
	}

	@Override
	public String resolvePartOverride(LDrawDocument document, LoadedScene scene, L4PConfig config) {
		for (L4PExtensionHook hook : hooks) {
			String res = hook.resolvePartOverride(document, scene, config);
			if (res != null) {
				return res;
			}
		}
		return null;
	}

	@Override
	public String resolveMaterialOverride(LDrawColor color, L4PConfig config) {
		for (L4PExtensionHook hook : hooks) {
			String res = hook.resolveMaterialOverride(color, config);
			if (res != null) {
				return res;
			}
		}
		return null;
	}

	@Override
	public void afterModelObject(LoadedScene scene, L4PConfig config, Writer out) throws IOException {
		for (L4PExtensionHook hook : hooks) {
			hook.afterModelObject(scene, config, out);
		}
	}

}
