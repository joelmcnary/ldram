/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.l4p;

import java.io.File;
import java.io.IOException;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.ldram.l4p.api.L4PConfig;
import org.ldram.l4p.api.L4PConverter;
import org.ldram.l4p.api.L4PResult;
import org.ldram.l4p.cli.L4PCliParser;

public class LgeoIntegrationTest {

	private Path createLDrawAndLgeoFixtures(Path root) throws IOException {
		Path ldrawDir = Files.createDirectories(root.resolve("ldraw"));
		Path pDir = Files.createDirectories(ldrawDir.resolve("P"));
		Path partsDir = Files.createDirectories(ldrawDir.resolve("PARTS"));

		Files.writeString(ldrawDir.resolve("ldconfig.ldr"), String.join("\n",
				"0 !COLOUR Red         CODE  4  VALUE #C91A09  EDGE #333333",
				"0 !COLOUR Yellow      CODE 14  VALUE #FAC80A  EDGE #333333",
				"0 !COLOUR Trans_Blue  CODE 33  VALUE #0020A0  EDGE #000B38  ALPHA 128"), StandardCharsets.UTF_8);

		Files.writeString(pDir.resolve("stud.dat"),
				"0 Stud\n0 !LDRAW_ORG Primitive\n3 16 0 0 0 6 0 0 0 -4 0\n", StandardCharsets.UTF_8);

		Files.writeString(partsDir.resolve("3005.dat"), String.join("\n",
				"0 Brick 1 x 1",
				"0 !LDRAW_ORG Part",
				"4 16 -10 0 -10 10 0 -10 10 24 -10 -10 24 -10",
				"1 16 0 0 0 1 0 0 0 1 0 0 0 1 stud.dat"), StandardCharsets.UTF_8);

		Files.writeString(partsDir.resolve("9999.dat"), String.join("\n",
				"0 Unmapped Part With Stud",
				"0 !LDRAW_ORG Part",
				"4 16 -10 0 -10 10 0 -10 10 8 -10 -10 8 -10",
				"1 16 0 0 0 1 0 0 0 1 0 0 0 1 stud.dat"), StandardCharsets.UTF_8);

		Path lgeoDir = Files.createDirectories(root.resolve("lgeo"));
		Files.writeString(lgeoDir.resolve("lg_elements.lst"), String.join("\n",
				"; LGEO element catalog",
				"3005  lg_3005  C  Brick 1 x 1"), StandardCharsets.UTF_8);
		Files.writeString(lgeoDir.resolve("ar_elements.lst"), String.join("\n",
				"; Anton Raves element catalog",
				"3005  ar_3005  R  Brick 1 x 1 AR"), StandardCharsets.UTF_8);
		Files.writeString(lgeoDir.resolve("lg_colors.lst"), String.join("\n",
				"; LGEO color catalog",
				"4   lg_red",
				"33  lg_clear_blue T"), StandardCharsets.UTF_8);

		return root;
	}

	@Test
	public void testLgeoSubstitutionClearVariantAndLgeoPrimitives(@TempDir Path tempDir) throws IOException {
		Path fixtures = createLDrawAndLgeoFixtures(tempDir);
		File model = tempDir.resolve("lgeo_scene.ldr").toFile();
		Files.writeString(model.toPath(), String.join("\n",
				"0 LGEO Test",
				"1 4 0 0 0 1 0 0 0 1 0 0 0 1 3005.dat",
				"1 33 20 0 0 1 0 0 0 1 0 0 0 1 3005.dat",
				"1 14 40 0 0 1 0 0 0 1 0 0 0 1 9999.dat"), StandardCharsets.UTF_8);

		L4PConfig config = L4PCliParser.parse(new String[] {
					model.getAbsolutePath(),
					"-ldd=" + fixtures.resolve("ldraw").toAbsolutePath(),
					"-lgd=" + fixtures.resolve("lgeo").toAbsolutePath(),
					"-lgeo" });
		L4PConverter converter = new L4PConverter();
		StringWriter sw = new StringWriter();
		L4PResult res = converter.convert(config, sw);

		Assertions.assertTrue(res.isSuccess());
		String pov = sw.toString();

		// LGEO includes & colors
		Assertions.assertTrue(pov.contains("#include \"lg_defs.inc\""));
		Assertions.assertTrue(pov.contains("#include \"lg_color.inc\""));
		Assertions.assertTrue(pov.contains("texture { lg_red }"));
		Assertions.assertTrue(pov.contains("texture { lg_clear_blue }"));

		// LGEO part 3005 + clear variant + transparent anti-coincidence seam
		Assertions.assertTrue(pov.contains("#include \"lg_3005.inc\""));
		Assertions.assertTrue(pov.contains("object { lg_3005 }"));
		Assertions.assertTrue(pov.contains("object { lg_3005_clear }"));
		Assertions.assertTrue(pov.contains("_3005_dot_dat_clear"));
		Assertions.assertTrue(pov.contains("L3SWT"));

		// Non-LGEO part 9999 falls back cleanly and uses lg_knob for stud.dat
		Assertions.assertTrue(pov.contains("object { lg_knob }"));
		Assertions.assertTrue(pov.contains("// LGEO Parts:"));
	}

	@Test
	public void testLgeoVsAntonRavesOptionOrderPrecedence(@TempDir Path tempDir) throws IOException {
		Path fixtures = createLDrawAndLgeoFixtures(tempDir);
		File model = tempDir.resolve("prec.ldr").toFile();
		Files.writeString(model.toPath(), "0 Prec\n1 4 0 0 0 1 0 0 0 1 0 0 0 1 3005.dat\n", StandardCharsets.UTF_8);

		L4PConverter converter = new L4PConverter();

		// -lgeo before -ar => lg_3005 wins
		L4PConfig lgeoFirst = L4PCliParser.parse(new String[] {
					model.getAbsolutePath(),
					"-ldd=" + fixtures.resolve("ldraw").toAbsolutePath(),
					"-lgd=" + fixtures.resolve("lgeo").toAbsolutePath(),
					"-lgeo", "-ar" });
		StringWriter sw1 = new StringWriter();
		converter.convert(lgeoFirst, sw1);
		Assertions.assertTrue(sw1.toString().contains("#include \"lg_3005.inc\""));

		// -ar before -lgeo => ar_3005 wins
		L4PConfig arFirst = L4PCliParser.parse(new String[] {
					model.getAbsolutePath(),
					"-ldd=" + fixtures.resolve("ldraw").toAbsolutePath(),
					"-lgd=" + fixtures.resolve("lgeo").toAbsolutePath(),
					"-ar", "-lgeo" });
		StringWriter sw2 = new StringWriter();
		converter.convert(arFirst, sw2);
		Assertions.assertTrue(sw2.toString().contains("#include \"ar_3005.inc\""));
	}

	@Test
	public void testNoLgeoColorsAndNoLgeoFinishes(@TempDir Path tempDir) throws IOException {
		Path fixtures = createLDrawAndLgeoFixtures(tempDir);
		File model = tempDir.resolve("nolgc.ldr").toFile();
		Files.writeString(model.toPath(), "0 NoLGC\n1 4 0 0 0 1 0 0 0 1 0 0 0 1 3005.dat\n", StandardCharsets.UTF_8);

		L4PConverter converter = new L4PConverter();

		// -nolgc: LDraw RGB colors + lg_finish, no lg_color.inc
		L4PConfig nolgc = L4PCliParser.parse(new String[] {
					model.getAbsolutePath(),
					"-ldd=" + fixtures.resolve("ldraw").toAbsolutePath(),
					"-lgd=" + fixtures.resolve("lgeo").toAbsolutePath(),
					"-lgeo", "-nolgc" });
		StringWriter sw1 = new StringWriter();
		converter.convert(nolgc, sw1);
		String pov1 = sw1.toString();
		Assertions.assertFalse(pov1.contains("#include \"lg_color.inc\""));
		Assertions.assertTrue(pov1.contains("finish { lg_finish }"));
		Assertions.assertTrue(pov1.contains("#include \"lg_3005.inc\""));

		// -nolgcf: LDraw RGB colors + standard L3P finishes, still uses
		// lg_3005.inc
		L4PConfig nolgcf = L4PCliParser.parse(new String[] {
					model.getAbsolutePath(),
					"-ldd=" + fixtures.resolve("ldraw").toAbsolutePath(),
					"-lgd=" + fixtures.resolve("lgeo").toAbsolutePath(),
					"-lgeo", "-nolgcf" });
		StringWriter sw2 = new StringWriter();
		converter.convert(nolgcf, sw2);
		String pov2 = sw2.toString();
		Assertions.assertFalse(pov2.contains("#include \"lg_color.inc\""));
		Assertions.assertTrue(pov2.contains("L3TextureOpaqueRGB(201,26,9)"));
		Assertions.assertTrue(pov2.contains("#include \"lg_3005.inc\""));
	}

}
