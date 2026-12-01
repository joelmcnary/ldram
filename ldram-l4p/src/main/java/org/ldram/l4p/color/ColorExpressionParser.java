/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.l4p.color;

import org.ldram.common.ldraw.file.LDrawColorFileLine;

public final class ColorExpressionParser {

	private ColorExpressionParser() {
	}

	public static RgbColor parseToRgb(String spec, ColorRegistry registry) {
		if (spec == null || spec.trim().isEmpty()) {
			throw new IllegalArgumentException("Color specification cannot be empty");
		}
		String trimmed = spec.trim();

		// 1. POV-Ray float triplet: <r>,<g>,<b> (with optional angle brackets)
		String noBrackets = trimmed;
		if (noBrackets.startsWith("<") && noBrackets.endsWith(">")) {
			noBrackets = noBrackets.substring(1, noBrackets.length() - 1).trim();
		}
		String[] parts = noBrackets.split(",");
		if (parts.length == 3) {
			double r = Double.parseDouble(parts[0].trim());
			double g = Double.parseDouble(parts[1].trim());
			double b = Double.parseDouble(parts[2].trim());
			return new RgbColor(r, g, b);
		}

		// 2. Web hex #RRGGBB
		if (trimmed.startsWith("#") && trimmed.length() == 7) {
			int r = Integer.parseInt(trimmed.substring(1, 3), 16);
			int g = Integer.parseInt(trimmed.substring(3, 5), 16);
			int b = Integer.parseInt(trimmed.substring(5, 7), 16);
			return RgbColor.fromBytes(r, g, b);
		}

		// 3. Direct hex or numeric LDraw color code
		if (LDrawColorFileLine.isHexColorToken(trimmed) || isInteger(trimmed)) {
			int code = LDrawColorFileLine.parseColorCode(trimmed);
			return registry.resolve(code).toRgbColor();
		}

		// 4. LDraw color name (case-insensitive)
		LDrawColor named = registry.resolveByName(trimmed);
		if (named != null) {
			return named.toRgbColor();
		}

		throw new IllegalArgumentException("Unrecognized color specification: " + spec);
	}

	public static int parseToLDrawColorCode(String spec, ColorRegistry registry) {
		if (spec == null || spec.trim().isEmpty()) {
			throw new IllegalArgumentException("Color specification cannot be empty");
		}
		String trimmed = spec.trim();
		if (LDrawColorFileLine.isHexColorToken(trimmed) || isInteger(trimmed)) {
			return LDrawColorFileLine.parseColorCode(trimmed);
		}
		if (trimmed.startsWith("#") && trimmed.length() == 7) {
			int rgb = Integer.parseInt(trimmed.substring(1), 16);
			return 0x02000000 | rgb;
		}
		String[] parts = trimmed.split(",");
		if (parts.length == 3) {
			RgbColor rgb = parseToRgb(trimmed, registry);
			return 0x02000000 | (rgb.getRedByte() << 16) | (rgb.getGreenByte() << 8) | rgb.getBlueByte();
		}
		LDrawColor named = registry.resolveByName(trimmed);
		if (named != null) {
			return named.getCode();
		}
		throw new IllegalArgumentException("Unrecognized LDraw color specification: " + spec);
	}

	private static boolean isInteger(String s) {
		if (s.isEmpty()) {
			return false;
		}
		int start = (s.charAt(0) == '-' || s.charAt(0) == '+') ? 1 : 0;
		if (start == s.length()) {
			return false;
		}
		for (int i = start; i < s.length(); i++) {
			if (!Character.isDigit(s.charAt(i))) {
				return false;
			}
		}
		return true;
	}

}
