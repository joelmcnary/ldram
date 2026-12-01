/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.l4p;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.io.StringWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.ldram.l4p.api.L4PConfig;
import org.ldram.l4p.api.L4PConverter;
import org.ldram.l4p.api.L4PExtensionHook;
import org.ldram.l4p.api.L4PResult;
import org.ldram.l4p.cli.L4PCliParser;
import org.ldram.l4p.cli.L4PMain;
import org.ldram.l4p.library.LDrawLibraryCache;
import org.ldram.l4p.model.LoadedScene;

public class L4PConverterEndToEndTest {

	private Path createSyntheticLDrawLibrary(Path root) throws IOException {
		Path pDir = Files.createDirectories(root.resolve("P"));
		Path partsDir = Files.createDirectories(root.resolve("PARTS"));

		Files.writeString(root.resolve("ldconfig.ldr"), String.join("\n",
				"0 LDraw.org Configuration File",
				"0 !COLOUR Black       CODE  0  VALUE #1B2A34  EDGE #808080",
				"0 !COLOUR Red         CODE  4  VALUE #C91A09  EDGE #333333",
				"0 !COLOUR Light_Grey  CODE  7  VALUE #8A928D  EDGE #333333",
				"0 !COLOUR Yellow      CODE 14  VALUE #FAC80A  EDGE #333333",
				"0 !COLOUR Trans_Blue  CODE 33  VALUE #0020A0  EDGE #000B38  ALPHA 128"), StandardCharsets.UTF_8);

		Files.writeString(pDir.resolve("stud.dat"), String.join("\n",
				"0 Stud",
				"0 Name: stud.dat",
				"0 !LDRAW_ORG Primitive",
				"3 16 0 0 0 6 0 0 0 -4 0"), StandardCharsets.UTF_8);

		Files.writeString(pDir.resolve("box5.dat"), String.join("\n",
				"0 Box with 5 Faces",
				"0 Name: box5.dat",
				"0 !LDRAW_ORG Primitive",
				"4 16 -1 0 -1  1 0 -1  1 0 1  -1 0 1",
				"4 16 -1 0 -1  1 0 -1  1 1 -1  -1 1 -1",
				"4 16  1 0 -1  1 0  1  1 1  1   1 1 -1",
				"4 16  1 0  1 -1 0  1 -1 1  1   1 1  1",
				"4 16 -1 0  1 -1 0 -1 -1 1 -1  -1 1  1"), StandardCharsets.UTF_8);

		Files.writeString(partsDir.resolve("3005.dat"), String.join("\n",
				"0 Brick 1 x 1",
				"0 Name: 3005.dat",
				"0 Author: James Jessiman",
				"0 !LDRAW_ORG Part",
				"1 16 0 0 0 10 0 0 0 24 0 0 0 10 box5.dat",
				"1 16 0 0 0 1 0 0 0 1 0 0 0 1 stud.dat"), StandardCharsets.UTF_8);

		return root;
	}

	@Test
	public void testFullMpdConversionAndBookmarks(@TempDir Path tempDir) throws IOException {
		Path ldrawLib = createSyntheticLDrawLibrary(tempDir.resolve("ldraw"));
		File mpdFile = tempDir.resolve("scene.mpd").toFile();
		String mpdContent = String.join("\n",
				"0 FILE main.ldr",
				"0 Test Scene",
				"0 Author: Joel",
				"1 4 0 0 0 1 0 0 0 1 0 0 0 1 3005.dat",
				"1 33 20 0 0 1 0 0 0 1 0 0 0 1 sub.ldr",
				"0 STEP",
				"1 14 -20 0 0 1 0 0 0 1 0 0 0 1 3005.dat",
				"0 NOFILE",
				"0 FILE sub.ldr",
				"0 Subassembly",
				"1 16 0 0 0 1 0 0 0 1 0 0 0 1 3005.dat",
				"0 NOFILE");
		Files.writeString(mpdFile.toPath(), mpdContent, StandardCharsets.UTF_8);

		File povOut = tempDir.resolve("scene.pov").toFile();
		L4PConfig config = L4PCliParser.parse(new String[] { mpdFile.getAbsolutePath(), povOut.getAbsolutePath(),
					"-ldd=" + ldrawLib.toAbsolutePath(), "-cg30,-30,0", "-fg", "-b0.3,0.8,1", "-sw0.5", "-q3", "-bu",
					"-car1.777", "-sc", "-o" });

		LDrawLibraryCache cache = new LDrawLibraryCache();
		L4PConverter converter = new L4PConverter(cache);
		L4PResult result = converter.convert(config);

		Assertions.assertTrue(result.isSuccess());
		Assertions.assertTrue(povOut.isFile());

		String pov = Files.readString(povOut.toPath(), StandardCharsets.UTF_8);

		// Verify standard L3P v1.4 bookmarks & sections
		Assertions.assertTrue(pov.contains("#if (version < 3.1)"));
		Assertions.assertTrue(pov.contains("//// Defines"));
		Assertions.assertTrue(pov.contains("#declare L3Quality = 3;"));
		Assertions.assertTrue(pov.contains("#declare L3Bumps = 1;"));
		Assertions.assertTrue(pov.contains("#declare L3Logo = union {"));
		Assertions.assertTrue(pov.contains("//// Finishes"));
		Assertions.assertTrue(pov.contains("//// Macros"));
		Assertions.assertTrue(pov.contains("//// Color 4 Red (from ldconfig.ldr)"));
		Assertions.assertTrue(pov.contains("//// Color 33 Trans_Blue (from ldconfig.ldr)"));
		Assertions.assertTrue(pov.contains("L3TextureTransparentRGBA(0,32,160,128)"));
		Assertions.assertTrue(pov.contains("L3MaterialT(L3Texture33)"));
		Assertions.assertTrue(pov.contains("//// Primitive stud.dat"));
		Assertions.assertTrue(pov.contains("//// Primitive box5.dat"));
		Assertions.assertTrue(pov.contains("//// Part 3005.dat"));
		Assertions.assertTrue(pov.contains("#if (L3Quality = 0) box {"));
		Assertions.assertTrue(pov.contains("#if (L3Studs)"));
		Assertions.assertTrue(pov.contains("//// Submodel sub.ldr"));
		Assertions.assertTrue(pov.contains("//// Model scene.mpd"));
		Assertions.assertTrue(pov.contains("#if (clock >= 0)"));
		Assertions.assertTrue(pov.contains("#if (clock >= 1)"));
		Assertions.assertTrue(pov.contains("//// ModelData"));
		Assertions.assertTrue(pov.contains("//// Floor"));
		Assertions.assertTrue(pov.contains("//// Background"));
		Assertions.assertTrue(pov.contains("//// Camera"));
		Assertions.assertTrue(pov.contains("//// Lights"));
		Assertions.assertTrue(pov.contains("//// ModelObject scene.mpd"));
		Assertions.assertTrue(pov.contains("//// Statistics"));
		Assertions.assertTrue(pov.contains("//// End"));
		// Working orthographic block without L3P's broken #error
		Assertions.assertFalse(pov.contains("doesn't work yet"));

		// Verify cache was populated and reused on second run
		Assertions.assertTrue(cache.getCachedFileCount() >= 2);
		StringWriter secondOut = new StringWriter();
		L4PResult secondRes = converter.convert(config, secondOut);
		Assertions.assertTrue(secondRes.isSuccess());
		Assertions.assertTrue(secondOut.toString().contains("//// End"));

		// Verify overwrite protection when -o is false
		config.setOverwrite(false);
		Assertions.assertThrows(IOException.class, () -> converter.convert(config));
	}

	@Test
	public void testConditionalPovBlocksEmbeddedLightsAndOrthographic(@TempDir Path tempDir) throws IOException {
		Path ldrawLib = createSyntheticLDrawLibrary(tempDir.resolve("ldraw"));
		File ldrFile = tempDir.resolve("cond.ldr").toFile();
		String content = String.join("\n",
				"0 Conditional and Light Test",
				"0 L3P IFPOV",
				"0 sphere { <0,-50,0>, 5 }",
				"0 L3P ELSEPOV",
				"1 4 0 0 0 1 0 0 0 1 0 0 0 1 3005.dat",
				"0 L3P ENDPOV",
				"1 14 10 -40 -20 1 0 0 0 1 0 0 0 1 light.dat");
		Files.writeString(ldrFile.toPath(), content, StandardCharsets.UTF_8);

		L4PConfig config = L4PCliParser.parse(new String[] { ldrFile.getAbsolutePath(),
					"-ldd=" + ldrawLib.toAbsolutePath(), "-enp", "-co", "-ibbegin.inc", "-ieend.inc", "-mp1.21" });
		L4PConverter converter = new L4PConverter();
		StringWriter sw = new StringWriter();
		L4PResult result = converter.convert(config, sw);

		Assertions.assertTrue(result.isSuccess());
		String pov = sw.toString();
		Assertions.assertTrue(pov.contains("#version unofficial MegaPov 1.21;"));
		Assertions.assertTrue(pov.contains("#include \"begin.inc\""));
		Assertions.assertTrue(pov.contains("#include \"end.inc\""));
		Assertions.assertTrue(pov.contains("sphere { <0,-50,0>, 5 }"));
		Assertions.assertTrue(pov.contains("light_source { <10,-40,-20>"));
		Assertions.assertTrue(pov.contains("#declare L3Orthographic = 1;"));
		// Embedded light suppresses default 3 lights unless -ld is specified
		Assertions.assertFalse(pov.contains("//// Lights"));
		// With -enp, the ELSEPOV (IFNOTPOV) 3005.dat is excluded from the object
		// body
		Assertions.assertFalse(pov.contains("object {\n\t\t_3005_dot_dat"));
	}

	@Test
	public void testCheckModeDiagnosticsAndPhase2Warning(@TempDir Path tempDir) throws IOException {
		Path ldrawLib = createSyntheticLDrawLibrary(tempDir.resolve("ldraw"));
		File mpdFile = tempDir.resolve("broken.mpd").toFile();
		String content = String.join("\n",
				"0 FILE main.ldr",
				"1 4 0 0 0 1 0 0 0 1 0 0 0 1 cycle.ldr",
				"1 4 0 0 0 1 0 0 0 1 0 0 0 1 missing_part.dat",
				"2 16 0 0 0 10 0 0",
				"3 24 0 0 0 10 0 0 0 10 0",
				"3 4 0 0 0 10 0 0 0 10 0",
				"3 4 0 0 0 10 0 0 0 10 0",
				"4 4 0 0 0 10 0 0 10 0 10 0 8 10",
				"0 NOFILE",
				"0 FILE cycle.ldr",
				"1 16 0 0 0 1 0 0 0 1 0 0 0 1 main.ldr",
				"0 NOFILE");
		Files.writeString(mpdFile.toPath(), content, StandardCharsets.UTF_8);

		L4PConfig config = L4PCliParser.parse(new String[] { mpdFile.getAbsolutePath(),
					"-ldd=" + ldrawLib.toAbsolutePath(), "-check", "-lgeo" });
		L4PConverter converter = new L4PConverter();
		L4PResult result = converter.convert(config);

		Assertions.assertFalse(result.isSuccess());
		Assertions.assertTrue(result.getErrorCount() >= 2); // missing_part.dat +
																				// cycle
		Assertions.assertTrue(result.getWarningCount() >= 4); // -lgeo, dup line,
																				// color 16 on type
																				// 2, color 24 on
																				// type 3,
																				// non-coplanar quad
		Assertions.assertNotNull(result.getTextOutput());
		Assertions.assertTrue(result.getTextOutput().contains("missing_part.dat"));
		Assertions.assertTrue(result.getTextOutput().contains("lg_elements.lst"));
	}

	@Test
	public void testCliUtilityModesAndExtensionHook(@TempDir Path tempDir) throws IOException {
		ByteArrayOutputStream outBuf = new ByteArrayOutputStream();
		ByteArrayOutputStream errBuf = new ByteArrayOutputStream();

		int helpCode = L4PMain.execute(new String[] { "-h" }, new PrintStream(outBuf, true, StandardCharsets.UTF_8),
				new PrintStream(errBuf, true, StandardCharsets.UTF_8));
		Assertions.assertEquals(0, helpCode);
		Assertions.assertTrue(outBuf.toString(StandardCharsets.UTF_8).contains("L4P v1.0"));

		outBuf.reset();
		int ppCode = L4PMain.execute(new String[] { "-pp" }, new PrintStream(outBuf, true, StandardCharsets.UTF_8),
				new PrintStream(errBuf, true, StandardCharsets.UTF_8));
		Assertions.assertEquals(0, ppCode);
		Assertions.assertTrue(outBuf.toString(StandardCharsets.UTF_8).contains("stud.dat"));

		outBuf.reset();
		int pcCode = L4PMain.execute(new String[] { "-pc" }, new PrintStream(outBuf, true, StandardCharsets.UTF_8),
				new PrintStream(errBuf, true, StandardCharsets.UTF_8));
		Assertions.assertEquals(0, pcCode);
		Assertions.assertTrue(outBuf.toString(StandardCharsets.UTF_8).contains("0 !COLOUR"));

		// Verify Phase 2 extension hook invocation
		Path ldrawLib = createSyntheticLDrawLibrary(tempDir.resolve("ldraw"));
		File ldrFile = tempDir.resolve("hook.ldr").toFile();
		Files.writeString(ldrFile.toPath(), "0 Hook\n1 4 0 0 0 1 0 0 0 1 0 0 0 1 3005.dat\n", StandardCharsets.UTF_8);

		AtomicBoolean called = new AtomicBoolean(false);
		L4PExtensionHook hook = new L4PExtensionHook() {
			@Override
			public void afterDefines(LoadedScene scene, L4PConfig config, Writer out) throws IOException {
				called.set(true);
				out.write("// Phase 2 Hook Marker\n");
			}
		};
		L4PConverter converter = new L4PConverter(new LDrawLibraryCache(), hook);
		L4PConfig config = L4PCliParser.parse(new String[] { ldrFile.getAbsolutePath(),
					"-ldd=" + ldrawLib.toAbsolutePath() });
		StringWriter sw = new StringWriter();
		L4PResult res = converter.convert(config, sw);
		Assertions.assertTrue(res.isSuccess());
		Assertions.assertTrue(called.get());
		Assertions.assertTrue(sw.toString().contains("// Phase 2 Hook Marker"));
	}

}
