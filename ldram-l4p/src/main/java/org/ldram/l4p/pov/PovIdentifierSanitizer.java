/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.l4p.pov;

import java.util.Locale;
import java.util.Set;

public final class PovIdentifierSanitizer {

	private static final Set<String> RESERVED_KEYWORDS = Set.of("abs", "acos", "acosh", "all", "ambient", "angle",
			"area_light", "asin", "asinh", "atan", "atan2", "atanh", "background", "bicubic_patch", "blob", "blue",
			"box", "camera", "ceil", "checker", "clipped_by", "clock", "color", "colour", "cone", "cos", "cosh", "csg",
			"cubic", "cylinder", "declare", "default", "degrees", "difference", "diffuse", "direction", "disc", "else",
			"end", "false", "filter", "finish", "floor", "fog", "global_settings", "green", "height_field", "hollow",
			"if", "ifdef", "ifndef", "image_height", "image_width", "include", "interior", "intersection", "inverse",
			"ior", "julia_fractal", "lathe", "light_source", "local", "location", "log", "look_at", "macro", "material",
			"matrix", "max", "merge", "mesh", "mesh2", "metallic", "min", "mod", "no", "no_shadow", "normal", "object",
			"off", "on", "open", "orthographic", "phong", "phong_size", "pigment", "plane", "polygon", "pow", "prism",
			"quadric", "quartic", "radians", "red", "reflection", "refraction", "rgb", "rgbf", "rgbt", "right",
			"rotate", "roughness", "scale", "shadowless", "sin", "sinh", "sky", "sky_sphere", "smooth_triangle", "sor",
			"specular", "sphere", "sqrt", "superellipsoid", "switch", "tan", "tanh", "text", "texture", "torus",
			"translate", "transmit", "triangle", "true", "undef", "union", "up", "vaxis_rotate", "version", "while",
			"x", "y", "yes", "z");

	private PovIdentifierSanitizer() {
	}

	public static String sanitize(String ldrawFileName) {
		if (ldrawFileName == null || ldrawFileName.isBlank()) {
			return "_unnamed";
		}
		String trimmed = ldrawFileName.trim();
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < trimmed.length(); i++) {
			char c = trimmed.charAt(i);
			if (c == '.') {
				sb.append("_dot_");
			} else if (c == '-') {
				sb.append("_dash_");
			} else if (c == '\\' || c == '/') {
				sb.append("_");
			} else if (Character.isLetterOrDigit(c) || c == '_') {
				sb.append(c);
			} else {
				sb.append('_');
			}
		}
		String result = sb.toString();
		if (result.isEmpty() || Character.isDigit(result.charAt(0))
				|| RESERVED_KEYWORDS.contains(result.toLowerCase(Locale.ROOT))) {
			result = "_" + result;
		}
		return result;
	}

}
