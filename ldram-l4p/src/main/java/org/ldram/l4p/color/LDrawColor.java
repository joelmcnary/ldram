/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.l4p.color;

import lombok.EqualsAndHashCode;
import lombok.Getter;

@Getter
@EqualsAndHashCode
public class LDrawColor {

	public enum Source {
		LDCONFIG, DEFAULT, DIRECT, CUSTOM
	}

	private final int code;
	private final String name;
	private final int red;
	private final int green;
	private final int blue;
	private final int alpha;
	private final int luminance;
	private final String edgeSpec;
	private final ColorFinish finish;
	private final Source source;

	public LDrawColor(int code, String name, int red, int green, int blue, int alpha, int luminance, String edgeSpec,
			ColorFinish finish, Source source) {
		this.code = code;
		this.name = name;
		this.red = clamp(red);
		this.green = clamp(green);
		this.blue = clamp(blue);
		this.alpha = clamp(alpha);
		this.luminance = clamp(luminance);
		this.edgeSpec = edgeSpec == null ? "0" : edgeSpec;
		this.finish = finish == null ? (this.alpha < 255 ? ColorFinish.TRANSPARENT : ColorFinish.OPAQUE) : finish;
		this.source = source == null ? Source.DEFAULT : source;
	}

	private static int clamp(int v) {
		return Math.max(0, Math.min(255, v));
	}

	public boolean isTransparent() {
		return alpha < 255 || finish == ColorFinish.TRANSPARENT;
	}

	public boolean isInvisible() {
		return finish == ColorFinish.INVISIBLE;
	}

	public RgbColor toRgbColor() {
		return RgbColor.fromBytes(red, green, blue);
	}

	public String getPovSuffix() {
		if (code >= 0x02000000) {
			return String.format("0x%08X", code);
		}
		return Integer.toString(code);
	}

	public String getPovIdentifierSuffix() {
		if (code >= 0x02000000) {
			return String.format("x%08X", code);
		}
		return Integer.toString(code);
	}

	public String getHexValue() {
		return String.format("#%02X%02X%02X", red, green, blue);
	}

}
