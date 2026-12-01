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
import org.ldram.common.ldraw.file.LDrawFile;
import org.ldram.common.ldraw.file.ProjectFile;
import org.ldram.common.ldraw.file.SubFileReference;
import org.ldram.common.ldraw.graphics.ThreeDPoint;
import org.ldram.common.ldraw.graphics.TransformationMatrix;
import org.ldram.common.ldraw.util.LDrawLineType;
import org.ldram.l4p.api.CompositeExtensionHook;
import org.ldram.l4p.api.CustomOverrideRegistry;
import org.ldram.l4p.api.L4PConfig;
import org.ldram.l4p.api.L4PConverter;
import org.ldram.l4p.api.L4PResult;
import org.ldram.l4p.cli.L4PCliParser;
import org.ldram.l4p.library.LDrawLibraryCache;

public class Phase2FeaturesTest {

	private Path createSyntheticLDrawLib(Path root) throws IOException {
		Path pDir = Files.createDirectories(root.resolve("P"));
		Path partsDir = Files.createDirectories(root.resolve("PARTS"));

		Files.writeString(root.resolve("ldconfig.ldr"), String.join("\n",
				"0 !COLOUR Red         CODE  4  VALUE #C91A09  EDGE #333333",
				"0 !COLOUR Yellow      CODE 14  VALUE #FAC80A  EDGE #333333",
				"0 !COLOUR Glow_White  CODE 21  VALUE #E0FFB0  EDGE #333333  LUMINANCE 20"), StandardCharsets.UTF_8);

		Files.writeString(pDir.resolve("stud.dat"),
				"0 Stud\n0 !LDRAW_ORG Primitive\n3 16 0 0 0 6 0 0 0 -4 0\n", StandardCharsets.UTF_8);

		Files.writeString(partsDir.resolve("3005.dat"), String.join("\n",
				"0 Brick 1 x 1",
				"0 !LDRAW_ORG Part",
				"4 16 -10 0 -10 10 0 -10 10 0 10 -10 0 10",
				"4 16 -10 0 -10 10 0 -10 10 24 -10 -10 24 -10",
				"1 16 0 0 0 1 0 0 0 1 0 0 0 1 stud.dat"), StandardCharsets.UTF_8);

		return root;
	}

	@Test
	public void testModernPov37Mesh2RadiosityAreaLightsAndHdri(@TempDir Path tempDir) throws IOException {
		Path ldrawDir = createSyntheticLDrawLib(tempDir.resolve("ldraw"));
		File model = tempDir.resolve("modern.ldr").toFile();
		Files.writeString(model.toPath(), String.join("\n",
				"0 Modern POV 3.7 Test",
				"1 4 0 0 0 1 0 0 0 1 0 0 0 1 3005.dat",
				"1 21 20 0 0 1 0 0 0 1 0 0 0 1 3005.dat"), StandardCharsets.UTF_8);

		L4PConfig config = L4PCliParser.parse(new String[] {
					model.getAbsolutePath(),
					"-ldd=" + ldrawDir.toAbsolutePath(),
					"--pov37", "--mesh2", "--radiosity=high", "--area-lights", "--hdri=studio.hdr", "-fg" });

		L4PConverter converter = new L4PConverter();
		StringWriter sw = new StringWriter();
		L4PResult res = converter.convert(config, sw);

		Assertions.assertTrue(res.isSuccess());
		String pov = sw.toString();

		Assertions.assertTrue(pov.contains("#version 3.7;"));
		Assertions.assertTrue(pov.contains("assumed_gamma 1.0"));
		Assertions.assertTrue(pov.contains("radiosity {"));
		Assertions.assertTrue(pov.contains("count 250"));
		Assertions.assertTrue(pov.contains("srgb <r/255,g/255,b/255>"));
		Assertions.assertTrue(pov.contains("emission 0.0784"));
		Assertions.assertTrue(pov.contains("mesh2 {"));
		Assertions.assertTrue(pov.contains("vertex_vectors {"));
		Assertions.assertTrue(pov.contains("face_indices {"));
		Assertions.assertTrue(pov.contains("area_light "));
		Assertions.assertTrue(pov.contains("sky_sphere {"));
		Assertions.assertTrue(pov.contains("image_map { hdr \"studio.hdr\""));
	}

	@Test
	public void testPerActorAlphaFadingSingleSubmodelAndMultiLine(@TempDir Path tempDir) throws IOException {
		Path ldrawDir = createSyntheticLDrawLib(tempDir.resolve("ldraw"));
		File mpd = tempDir.resolve("fade.mpd").toFile();
		String content = String.join("\n",
				"0 FILE main.ldr",
				"0 Alpha Fade Test",
				"0 LDRAM NAME SolidBrick RELATIVE_MATRIX 0 0 0 1 0 0 0 1 0 0 0 1 ALPHA 255",
				"1 4 0 0 0 1 0 0 0 1 0 0 0 1 3005.dat",
				"0 LDRAM NAME HalfBrick RELATIVE_MATRIX 20 0 0 1 0 0 0 1 0 0 0 1 ALPHA 128",
				"1 4 20 0 0 1 0 0 0 1 0 0 0 1 3005.dat",
				"0 LDRAM NAME FadedHero RELATIVE_MATRIX 40 0 0 1 0 0 0 1 0 0 0 1 ALPHA 100",
				"1 0 40 0 0 1 0 0 0 1 0 0 0 1 hero.ldr",
				"0 LDRAM NAME GhostGroup START ALPHA 64",
				"1 14 60 0 0 1 0 0 0 1 0 0 0 1 3005.dat",
				"0 LDRAM NAME InvisibleBrick RELATIVE_MATRIX 80 0 0 1 0 0 0 1 0 0 0 1 ALPHA 0",
				"1 14 80 0 0 1 0 0 0 1 0 0 0 1 3005.dat",
				"0 LDRAM END",
				"0 NOFILE",
				"0 FILE hero.ldr",
				"0 Hero Submodel",
				"1 14 0 0 0 1 0 0 0 1 0 0 0 1 3005.dat",
				"0 NOFILE");
		Files.writeString(mpd.toPath(), content, StandardCharsets.UTF_8);

		L4PConfig config = L4PCliParser.parse(new String[] {
					mpd.getAbsolutePath(), "-ldd=" + ldrawDir.toAbsolutePath() });
		L4PConverter converter = new L4PConverter();
		StringWriter sw = new StringWriter();
		L4PResult res = converter.convert(config, sw);

		Assertions.assertTrue(res.isSuccess());
		String pov = sw.toString();

		// Alpha macro & color variants declared
		Assertions.assertTrue(pov.contains("#macro L3TextureAlphaRGB(r,g,b,a)"));
		Assertions.assertTrue(pov.contains("#declare L3Color4_a128 = L3MaterialT(L3Texture4_a128)"));
		Assertions.assertTrue(pov.contains("#declare L3Color14_a100 = L3MaterialT(L3Texture14_a100)"));
		Assertions.assertTrue(pov.contains("#declare L3Color14_a64 = L3MaterialT(L3Texture14_a64)"));

		// Faded single part, faded submodel variant, and skipped ALPHA 0 geometry
		Assertions.assertTrue(pov.contains("material { L3Color4_a128 }"));
		Assertions.assertTrue(pov.contains("//// Submodel hero.ldr (ALPHA 100)"));
		Assertions.assertTrue(pov.contains("#declare hero_dot_ldr_a100 ="));
		Assertions.assertTrue(pov.contains("hero_dot_ldr_a100"));
		Assertions.assertTrue(pov.contains("material { L3Color14_a64 }"));
		Assertions.assertTrue(pov.contains("Skipped invisible actor geometry (ALPHA 0)"));
	}

	@Test
	public void testInMemoryProjectFileConversionWithoutDiskMpd(@TempDir Path tempDir) throws IOException {
		Path ldrawDir = createSyntheticLDrawLib(tempDir.resolve("ldraw"));

		LDrawFile mainFile = new LDrawFile();
		mainFile.setFileName("inmem.ldr");
		SubFileReference ref = new SubFileReference();
		ref.setLineType(LDrawLineType.SUB_FILE_REFERENCE);
		ref.setColor(4);
		ref.setSubFileName("3005.dat");
		ref.setTransformationMatrix(new TransformationMatrix(new ThreeDPoint(10, 0, -5), 1, 0, 0, 0, 1, 0, 0, 0, 1));
		mainFile.addToFileLineList(ref);

		ProjectFile project = new ProjectFile();
		project.addFile(mainFile);

		L4PConfig config = new L4PConfig();
		config.setLdrawDir(ldrawDir.toFile());
		config.setFloorType(L4PConfig.FloorType.GREY);

		L4PConverter converter = new L4PConverter();
		StringWriter sw = new StringWriter();
		L4PResult res = converter.convert(project, "inmem.mpd", config, sw);

		Assertions.assertTrue(res.isSuccess());
		String pov = sw.toString();
		Assertions.assertTrue(pov.contains("//// Part 3005.dat"));
		Assertions.assertTrue(pov.contains("//// ModelObject inmem.mpd"));
		Assertions.assertTrue(pov.contains("matrix <1,0,0,0,1,0,0,0,1,10,0,-5>"));
	}

	@Test
	public void testCustomOverrideRegistryAndCompositeHook(@TempDir Path tempDir) throws IOException {
		Path ldrawDir = createSyntheticLDrawLib(tempDir.resolve("ldraw"));
		File model = tempDir.resolve("custom.ldr").toFile();
		Files.writeString(model.toPath(), "0 Custom\n1 4 0 0 0 1 0 0 0 1 0 0 0 1 3005.dat\n", StandardCharsets.UTF_8);

		CustomOverrideRegistry partRegistry = new CustomOverrideRegistry()
				.registerPartOverride("3005.dat", "superellipsoid { <0.1, 0.1> scale <10, 12, 10> }")
				.addBeforeDefinesSnippet("// Custom Preamble");
		CustomOverrideRegistry shaderRegistry = new CustomOverrideRegistry()
				.registerMaterialOverride(4, "material { texture { pigment { color rgb <1,0,0> } finish { metallic } } }")
				.addAfterModelSnippet("// Custom Postscript");

		CompositeExtensionHook composite = new CompositeExtensionHook(partRegistry, shaderRegistry);
		L4PConverter converter = new L4PConverter(new LDrawLibraryCache(), composite);

		L4PConfig config = L4PCliParser.parse(new String[] {
					model.getAbsolutePath(), "-ldd=" + ldrawDir.toAbsolutePath() });
		StringWriter sw = new StringWriter();
		L4PResult res = converter.convert(config, sw);

		Assertions.assertTrue(res.isSuccess());
		String pov = sw.toString();
		Assertions.assertTrue(pov.contains("// Custom Preamble"));
		Assertions.assertTrue(pov.contains("superellipsoid { <0.1, 0.1> scale <10, 12, 10> }"));
		Assertions.assertTrue(pov.contains("(custom override)"));
		Assertions.assertTrue(pov.contains("finish { metallic }"));
		Assertions.assertTrue(pov.contains("// Custom Postscript"));
	}

}
