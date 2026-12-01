/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.l4p.color;

import java.io.File;
import java.io.IOException;
import java.util.Collection;
import java.util.Collections;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

import org.ldram.common.ldraw.file.LDrawFile;
import org.ldram.common.ldraw.file.LDrawFileLine;
import org.ldram.common.ldraw.file.extensions.ColourMetaLine;
import org.ldram.common.ldraw.util.LDrawFileReader;
import org.ldram.common.ldraw.util.LDrawParseResult;

public class ColorRegistry {

	private final Map<Integer, LDrawColor> colorsByCode = new ConcurrentHashMap<>();
	private final Map<String, LDrawColor> colorsByName = new ConcurrentHashMap<>();
	private File loadedLdConfigFile;

	public ColorRegistry() {
		registerDefaultColors();
	}

	private void registerDefaultColors() {
		// Standard LDraw 0-15 + extended L3P legacy defaults
		registerDefault(0, "Black", 33, 33, 33, 255, "8", ColorFinish.OPAQUE);
		registerDefault(1, "Blue", 0, 51, 178, 255, "0", ColorFinish.OPAQUE);
		registerDefault(2, "Green", 0, 140, 20, 255, "0", ColorFinish.OPAQUE);
		registerDefault(3, "Dark_Turquoise", 0, 153, 159, 255, "0", ColorFinish.OPAQUE);
		registerDefault(4, "Red", 196, 0, 38, 255, "0", ColorFinish.OPAQUE);
		registerDefault(5, "Dark_Pink", 200, 112, 160, 255, "0", ColorFinish.OPAQUE);
		registerDefault(6, "Brown", 88, 57, 39, 255, "0", ColorFinish.OPAQUE);
		registerDefault(7, "Light_Grey", 155, 154, 155, 255, "0", ColorFinish.OPAQUE);
		registerDefault(8, "Dark_Grey", 109, 110, 92, 255, "0", ColorFinish.OPAQUE);
		registerDefault(9, "Light_Blue", 180, 210, 227, 255, "0", ColorFinish.OPAQUE);
		registerDefault(10, "Bright_Green", 75, 159, 74, 255, "0", ColorFinish.OPAQUE);
		registerDefault(11, "Light_Turquoise", 85, 165, 175, 255, "0", ColorFinish.OPAQUE);
		registerDefault(12, "Salmon", 242, 112, 94, 255, "0", ColorFinish.OPAQUE);
		registerDefault(13, "Pink", 252, 151, 172, 255, "0", ColorFinish.OPAQUE);
		registerDefault(14, "Yellow", 242, 205, 55, 255, "0", ColorFinish.OPAQUE);
		registerDefault(15, "White", 244, 244, 244, 255, "0", ColorFinish.OPAQUE);

		// Extended solid colors
		registerDefault(17, "Light_Green", 194, 218, 184, 255, "0", ColorFinish.OPAQUE);
		registerDefault(18, "Light_Yellow", 251, 230, 150, 255, "0", ColorFinish.OPAQUE);
		registerDefault(19, "Tan", 228, 205, 158, 255, "0", ColorFinish.OPAQUE);
		registerDefault(20, "Light_Violet", 201, 202, 226, 255, "0", ColorFinish.OPAQUE);
		registerDefault(21, "Glow_In_Dark_Opaque", 224, 255, 176, 255, "0", ColorFinish.OPAQUE);
		registerDefault(22, "Purple", 129, 0, 123, 255, "0", ColorFinish.OPAQUE);
		registerDefault(23, "Dark_Blue_Violet", 32, 50, 176, 255, "0", ColorFinish.OPAQUE);
		registerDefault(25, "Orange", 254, 138, 24, 255, "0", ColorFinish.OPAQUE);
		registerDefault(26, "Magenta", 146, 57, 120, 255, "0", ColorFinish.OPAQUE);
		registerDefault(27, "Lime", 187, 233, 11, 255, "0", ColorFinish.OPAQUE);
		registerDefault(28, "Dark_Tan", 149, 138, 115, 255, "0", ColorFinish.OPAQUE);

		// Transparent colors 32-47, 57
		registerDefault(32, "Trans_Black_IR_Lens", 77, 77, 77, 128, "0", ColorFinish.TRANSPARENT);
		registerDefault(33, "Trans_Dark_Blue", 0, 32, 160, 128, "0", ColorFinish.TRANSPARENT);
		registerDefault(34, "Trans_Green", 35, 120, 65, 128, "0", ColorFinish.TRANSPARENT);
		registerDefault(35, "Trans_Bright_Green", 86, 230, 70, 128, "0", ColorFinish.TRANSPARENT);
		registerDefault(36, "Trans_Red", 201, 26, 9, 128, "0", ColorFinish.TRANSPARENT);
		registerDefault(37, "Trans_Dark_Pink", 223, 102, 149, 128, "0", ColorFinish.TRANSPARENT);
		registerDefault(38, "Trans_Neon_Orange", 255, 128, 13, 128, "0", ColorFinish.TRANSPARENT);
		registerDefault(39, "Trans_Very_Light_Blue", 193, 223, 240, 128, "0", ColorFinish.TRANSPARENT);
		registerDefault(40, "Trans_Black", 99, 95, 82, 128, "0", ColorFinish.TRANSPARENT);
		registerDefault(41, "Trans_Medium_Cyan", 85, 154, 183, 128, "0", ColorFinish.TRANSPARENT);
		registerDefault(42, "Trans_Neon_Green", 192, 255, 0, 128, "0", ColorFinish.TRANSPARENT);
		registerDefault(43, "Trans_Light_Blue", 174, 233, 239, 128, "0", ColorFinish.TRANSPARENT);
		registerDefault(44, "Trans_Light_Purple", 150, 112, 159, 128, "0", ColorFinish.TRANSPARENT);
		registerDefault(45, "Trans_Pink", 252, 151, 172, 128, "0", ColorFinish.TRANSPARENT);
		registerDefault(46, "Trans_Yellow", 245, 205, 47, 128, "0", ColorFinish.TRANSPARENT);
		registerDefault(47, "Trans_Clear", 252, 252, 252, 128, "0", ColorFinish.TRANSPARENT);
		registerDefault(57, "Trans_Orange", 240, 143, 28, 128, "0", ColorFinish.TRANSPARENT);

		// Common modern & rubber / chrome defaults
		registerDefault(70, "Reddish_Brown", 88, 42, 18, 255, "0", ColorFinish.OPAQUE);
		registerDefault(71, "Light_Bluish_Gray", 160, 165, 169, 255, "0", ColorFinish.OPAQUE);
		registerDefault(72, "Dark_Bluish_Gray", 108, 110, 104, 255, "0", ColorFinish.OPAQUE);
		registerDefault(256, "Rubber_Black", 33, 33, 33, 255, "8", ColorFinish.RUBBER);
		registerDefault(334, "Chrome_Gold", 187, 165, 61, 255, "0", ColorFinish.CHROME);
		registerDefault(375, "Rubber_Light_Grey", 193, 194, 193, 255, "0", ColorFinish.RUBBER);
		registerDefault(383, "Chrome_Silver", 224, 224, 224, 255, "0", ColorFinish.CHROME);
	}

	private void registerDefault(int code, String name, int r, int g, int b, int alpha, String edge,
			ColorFinish finish) {
		LDrawColor color = new LDrawColor(code, name, r, g, b, alpha, 0, edge, finish, LDrawColor.Source.DEFAULT);
		register(color);
	}

	public void register(LDrawColor color) {
		colorsByCode.put(color.getCode(), color);
		if (color.getName() != null && !color.getName().isEmpty()) {
			colorsByName.put(color.getName().toLowerCase(Locale.ROOT), color);
		}
	}

	public void loadLdConfig(File ldConfigFile) throws IOException {
		if (ldConfigFile == null || !ldConfigFile.isFile()) {
			return;
		}
		LDrawParseResult<LDrawFile> result = LDrawFileReader.readFileTolerant(ldConfigFile);
		LDrawFile file = result.getValue();
		for (LDrawFileLine line : file.getFileLineList()) {
			if (line instanceof ColourMetaLine) {
				ColourMetaLine meta = (ColourMetaLine) line;
				if (meta.getValueHex() != null && meta.getValueHex().startsWith("#")
						&& meta.getValueHex().length() == 7) {
					int r = Integer.parseInt(meta.getValueHex().substring(1, 3), 16);
					int g = Integer.parseInt(meta.getValueHex().substring(3, 5), 16);
					int b = Integer.parseInt(meta.getValueHex().substring(5, 7), 16);
					int alpha = meta.getAlpha() == null ? 255 : meta.getAlpha().intValue();
					int lum = meta.getLuminance() == null ? 0 : meta.getLuminance().intValue();
					ColorFinish finish = mapFinish(meta.getFinishType(), alpha);
					register(new LDrawColor(meta.getCode(), meta.getColorName(), r, g, b, alpha, lum,
							meta.getEdgeSpec(), finish, LDrawColor.Source.LDCONFIG));
				}
			}
		}
		this.loadedLdConfigFile = ldConfigFile;
	}

	private static ColorFinish mapFinish(String finishType, int alpha) {
		if (finishType != null) {
			switch (finishType.toUpperCase(Locale.ROOT)) {
			case "CHROME":
				return ColorFinish.CHROME;
			case "PEARLESCENT":
				return ColorFinish.PEARLESCENT;
			case "RUBBER":
				return ColorFinish.RUBBER;
			case "MATTE_METALLIC":
				return ColorFinish.MATTE_METALLIC;
			case "METAL":
				return ColorFinish.METAL;
			default:
				break;
			}
		}
		return alpha < 255 ? ColorFinish.TRANSPARENT : ColorFinish.OPAQUE;
	}

	public File getLoadedLdConfigFile() {
		return loadedLdConfigFile;
	}

	public LDrawColor resolve(int colorCode) {
		LDrawColor existing = colorsByCode.get(colorCode);
		if (existing != null) {
			return existing;
		}
		// Extended 24-bit True Colors: 0x02RRGGBB (opaque), 0x03RRGGBB
		// (transparent)
		if (colorCode >= 0x02000000 && colorCode <= 0x03FFFFFF) {
			boolean transparent = (colorCode & 0x0F000000) == 0x03000000;
			int r = (colorCode >> 16) & 0xFF;
			int g = (colorCode >> 8) & 0xFF;
			int b = colorCode & 0xFF;
			return new LDrawColor(colorCode, String.format("#%08X", colorCode), r, g, b, transparent ? 128 : 255, 0,
					"0", transparent ? ColorFinish.TRANSPARENT : ColorFinish.OPAQUE, LDrawColor.Source.DIRECT);
		}
		// LDLite Direct Colors: 0x04000000 - 0x07FFFFFF
		if (colorCode >= 0x04000000 && colorCode <= 0x07FFFFFF) {
			int mode = (colorCode >> 24) & 0x0F;
			if (mode == 7) {
				return new LDrawColor(colorCode, String.format("#%08X", colorCode), 0, 0, 0, 0, 0, "0",
						ColorFinish.INVISIBLE, LDrawColor.Source.DIRECT);
			}
			int r1 = ((colorCode >> 20) & 0x0F) * 17;
			int g1 = ((colorCode >> 16) & 0x0F) * 17;
			int b1 = ((colorCode >> 12) & 0x0F) * 17;
			int r2 = ((colorCode >> 8) & 0x0F) * 17;
			int g2 = ((colorCode >> 4) & 0x0F) * 17;
			int b2 = (colorCode & 0x0F) * 17;
			if (mode == 4) {
				return new LDrawColor(colorCode, String.format("#%08X", colorCode), (r1 + r2) / 2, (g1 + g2) / 2,
						(b1 + b2) / 2, 255, 0, "0", ColorFinish.OPAQUE, LDrawColor.Source.DIRECT);
			} else if (mode == 5) {
				return new LDrawColor(colorCode, String.format("#%08X", colorCode), r1, g1, b1, 128, 0, "0",
						ColorFinish.TRANSPARENT, LDrawColor.Source.DIRECT);
			} else {
				return new LDrawColor(colorCode, String.format("#%08X", colorCode), r2, g2, b2, 128, 0, "0",
						ColorFinish.TRANSPARENT, LDrawColor.Source.DIRECT);
			}
		}
		// Classic LDraw dithered colors 256..511: 256 + 16*c1 + c2
		if (colorCode >= 256 && colorCode <= 511) {
			int c1Code = (colorCode - 256) / 16;
			int c2Code = (colorCode - 256) % 16;
			LDrawColor c1 = resolve(c1Code);
			LDrawColor c2 = resolve(c2Code);
			return new LDrawColor(colorCode, "Dither_" + colorCode, (c1.getRed() + c2.getRed()) / 2,
					(c1.getGreen() + c2.getGreen()) / 2, (c1.getBlue() + c2.getBlue()) / 2, 255, 0, "0",
					ColorFinish.OPAQUE, LDrawColor.Source.DIRECT);
		}
		// Fallback to neutral grey for unknown color code
		return new LDrawColor(colorCode, "Unknown_" + colorCode, 155, 155, 155, 255, 0, "0", ColorFinish.OPAQUE,
				LDrawColor.Source.DEFAULT);
	}

	public LDrawColor resolveByName(String name) {
		if (name == null) {
			return null;
		}
		return colorsByName.get(name.trim().toLowerCase(Locale.ROOT));
	}

	public boolean isKnownColor(int code) {
		if (colorsByCode.containsKey(code)) {
			return true;
		}
		if (code >= 256 && code <= 511) {
			return true;
		}
		return code >= 0x02000000 && code <= 0x07FFFFFF;
	}

	public Collection<LDrawColor> getAllRegisteredColors() {
		return Collections.unmodifiableCollection(new TreeMap<>(colorsByCode).values());
	}

	public String formatColorTable() {
		StringBuilder sb = new StringBuilder();
		for (LDrawColor c : getAllRegisteredColors()) {
			String name = c.getName() + (c.getSource() == LDrawColor.Source.DEFAULT ? "*" : "");
			sb.append(String.format(Locale.ROOT, "0 !COLOUR %-24s CODE %4d VALUE %s EDGE %8s", name, c.getCode(),
					c.getHexValue(), c.getEdgeSpec()));
			if (c.getAlpha() < 255) {
				sb.append(" ALPHA ").append(c.getAlpha());
			}
			if (c.getLuminance() > 0) {
				sb.append(" LUMINANCE ").append(c.getLuminance());
			}
			if (c.getFinish() != ColorFinish.OPAQUE && c.getFinish() != ColorFinish.TRANSPARENT) {
				sb.append(' ').append(c.getFinish().name());
			}
			sb.append(System.lineSeparator());
		}
		return sb.toString();
	}

}
