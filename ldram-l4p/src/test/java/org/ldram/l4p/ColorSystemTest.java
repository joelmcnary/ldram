/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.l4p;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.ldram.l4p.color.ColorExpressionParser;
import org.ldram.l4p.color.ColorFinish;
import org.ldram.l4p.color.ColorRegistry;
import org.ldram.l4p.color.LDrawColor;
import org.ldram.l4p.color.RgbColor;

public class ColorSystemTest {

	@Test
	public void testBuiltInDefaultsAndDirectColors() {
		ColorRegistry registry = new ColorRegistry();

		LDrawColor red = registry.resolve(4);
		Assertions.assertEquals("Red", red.getName());
		Assertions.assertEquals(ColorFinish.OPAQUE, red.getFinish());
		Assertions.assertFalse(red.isTransparent());

		LDrawColor transClear = registry.resolve(47);
		Assertions.assertTrue(transClear.isTransparent());
		Assertions.assertEquals(ColorFinish.TRANSPARENT, transClear.getFinish());

		LDrawColor chromeGold = registry.resolve(334);
		Assertions.assertEquals(ColorFinish.CHROME, chromeGold.getFinish());

		// 24-bit opaque direct color: 0x02FF8040
		LDrawColor directOpaque = registry.resolve(0x02FF8040);
		Assertions.assertEquals(255, directOpaque.getRed());
		Assertions.assertEquals(128, directOpaque.getGreen());
		Assertions.assertEquals(64, directOpaque.getBlue());
		Assertions.assertFalse(directOpaque.isTransparent());

		// 24-bit transparent direct color: 0x0300AAFF
		LDrawColor directTrans = registry.resolve(0x0300AAFF);
		Assertions.assertEquals(0, directTrans.getRed());
		Assertions.assertEquals(170, directTrans.getGreen());
		Assertions.assertEquals(255, directTrans.getBlue());
		Assertions.assertTrue(directTrans.isTransparent());

		// LDLite 0x04 averaged opaque, 0x05 transparent, 0x07 invisible
		LDrawColor ldliteAvg = registry.resolve(0x04F0000F);
		Assertions.assertEquals(127, ldliteAvg.getRed());
		Assertions.assertEquals(0, ldliteAvg.getGreen());
		Assertions.assertEquals(127, ldliteAvg.getBlue());
		Assertions.assertEquals(ColorFinish.OPAQUE, ldliteAvg.getFinish());

		LDrawColor ldliteInv = registry.resolve(0x07123456);
		Assertions.assertEquals(ColorFinish.INVISIBLE, ldliteInv.getFinish());

		// Classic dither color (e.g. 256 + 16*4 + 14 = 334 is registered chrome,
		// test 300 = 256 + 16*2 + 12)
		LDrawColor dither = registry.resolve(300);
		Assertions.assertEquals("Dither_300", dither.getName());
		Assertions.assertEquals(ColorFinish.OPAQUE, dither.getFinish());
	}

	@Test
	public void testLdConfigLoadingAndColorTable(@TempDir Path tempDir) throws IOException {
		File ldConfig = tempDir.resolve("ldconfig.ldr").toFile();
		String content = String.join("\n",
				"0 LDraw.org Configuration File",
				"0 !COLOUR Custom_Blue      CODE   1   VALUE #0055BF   EDGE #333333",
				"0 !COLOUR Trans_Aqua       CODE  33   VALUE #0020A0   EDGE #000B38   ALPHA 128",
				"0 !COLOUR Chrome_Test      CODE 600   VALUE #E0E0E0   EDGE #333333   CHROME",
				"0 !COLOUR Rubber_Test      CODE 601   VALUE #212121   EDGE #595959   RUBBER",
				"0 !COLOUR Pearl_Test       CODE 602   VALUE #AA7F2E   EDGE #333333   PEARLESCENT",
				"0 !COLOUR Glow_Test        CODE 603   VALUE #D4D5C9   EDGE #333333   LUMINANCE 15");
		Files.writeString(ldConfig.toPath(), content, StandardCharsets.UTF_8);

		ColorRegistry registry = new ColorRegistry();
		registry.loadLdConfig(ldConfig);

		LDrawColor customBlue = registry.resolve(1);
		Assertions.assertEquals("Custom_Blue", customBlue.getName());
		Assertions.assertEquals(0x00, customBlue.getRed());
		Assertions.assertEquals(0x55, customBlue.getGreen());
		Assertions.assertEquals(0xBF, customBlue.getBlue());
		Assertions.assertEquals(LDrawColor.Source.LDCONFIG, customBlue.getSource());

		Assertions.assertEquals(ColorFinish.CHROME, registry.resolve(600).getFinish());
		Assertions.assertEquals(ColorFinish.RUBBER, registry.resolve(601).getFinish());
		Assertions.assertEquals(ColorFinish.PEARLESCENT, registry.resolve(602).getFinish());
		Assertions.assertEquals(15, registry.resolve(603).getLuminance());

		String table = registry.formatColorTable();
		Assertions.assertTrue(table.contains("Custom_Blue"));
		Assertions.assertTrue(table.contains("CHROME"));
		Assertions.assertTrue(table.contains("ALPHA 128"));
	}

	@Test
	public void testColorExpressionParser() {
		ColorRegistry registry = new ColorRegistry();

		RgbColor pov = ColorExpressionParser.parseToRgb("0.3,0.8,1", registry);
		Assertions.assertEquals(0.3, pov.getR(), 1e-6);
		Assertions.assertEquals(0.8, pov.getG(), 1e-6);
		Assertions.assertEquals(1.0, pov.getB(), 1e-6);

		RgbColor hex = ColorExpressionParser.parseToRgb("#FF8000", registry);
		Assertions.assertEquals(1.0, hex.getR(), 1e-3);
		Assertions.assertEquals(128.0 / 255.0, hex.getG(), 1e-3);
		Assertions.assertEquals(0.0, hex.getB(), 1e-3);

		RgbColor named = ColorExpressionParser.parseToRgb("yellow", registry);
		Assertions.assertEquals(registry.resolve(14).toRgbColor().getR(), named.getR(), 1e-6);

		Assertions.assertEquals(14, ColorExpressionParser.parseToLDrawColorCode("14", registry));
		Assertions.assertEquals(0x02112233, ColorExpressionParser.parseToLDrawColorCode("#112233", registry));
		Assertions.assertEquals(0x02AABBCC, ColorExpressionParser.parseToLDrawColorCode("0x02AABBCC", registry));
	}

}
