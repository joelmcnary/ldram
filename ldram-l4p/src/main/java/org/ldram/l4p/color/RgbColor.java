/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.l4p.color;

import java.util.Locale;

import lombok.EqualsAndHashCode;
import lombok.Getter;

@Getter
@EqualsAndHashCode
public class RgbColor {

	private final double r;
	private final double g;
	private final double b;

	public RgbColor(double r, double g, double b) {
		this.r = r;
		this.g = g;
		this.b = b;
	}

	public static RgbColor fromBytes(int r, int g, int b) {
		return new RgbColor(r / 255.0, g / 255.0, b / 255.0);
	}

	public int getRedByte() {
		return clampByte((int) Math.round(r * 255.0));
	}

	public int getGreenByte() {
		return clampByte((int) Math.round(g * 255.0));
	}

	public int getBlueByte() {
		return clampByte((int) Math.round(b * 255.0));
	}

	private static int clampByte(int value) {
		return Math.max(0, Math.min(255, value));
	}

	public String toPovVector() {
		return "<" + formatComponent(r) + "," + formatComponent(g) + "," + formatComponent(b) + ">";
	}

	private static String formatComponent(double v) {
		if (Math.abs(v - Math.rint(v)) < 1e-6) {
			return Long.toString(Math.round(v));
		}
		String formatted = String.format(Locale.ROOT, "%.6f", v);
		int end = formatted.length();
		while (end > 0 && formatted.charAt(end - 1) == '0') {
			end--;
		}
		if (end > 0 && formatted.charAt(end - 1) == '.') {
			end--;
		}
		return formatted.substring(0, end);
	}

	@Override
	public String toString() {
		return toPovVector();
	}

}
