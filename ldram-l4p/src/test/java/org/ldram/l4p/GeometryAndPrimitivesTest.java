/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.l4p;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.ldram.common.ldraw.file.LDrawFile;
import org.ldram.common.ldraw.file.SubFileReference;
import org.ldram.common.ldraw.graphics.ThreeDPoint;
import org.ldram.common.ldraw.graphics.TransformationMatrix;
import org.ldram.common.ldraw.util.LDrawFileReader;
import org.ldram.l4p.geometry.CoplanarityChecker;
import org.ldram.l4p.geometry.PrimitiveCatalog;
import org.ldram.l4p.geometry.SeamCalculator;
import org.ldram.l4p.library.LegacyTransformExpander;
import org.ldram.l4p.model.BoundingBox;
import org.ldram.l4p.pov.PovGeometryWriter;
import org.ldram.l4p.pov.PovIdentifierSanitizer;

public class GeometryAndPrimitivesTest {

	@Test
	public void testLDrawToPovMatrixTransposeMatchesL3P() {
		// Matches AddRemove-000.pov line 609:
		// 1 0 -120 -8 10 0 0 -1 0 1 0 1 0 0 3710.dat
		// Expected POV: matrix <0,0,1,0,1,0,-1,0,0,-120,-8,10>
		TransformationMatrix tm = new TransformationMatrix(new ThreeDPoint(-120, -8, 10), 0, 0, -1, 0, 1, 0, 1, 0, 0);
		String pov = PovGeometryWriter.formatPovMatrix(tm);
		Assertions.assertEquals("matrix <0,0,1,0,1,0,-1,0,0,-120,-8,10>", pov);
	}

	@Test
	public void testSeamCalculatorMatchesL3PFormula() {
		// 3005.dat (1x1 brick): x in [-10,10] (size 20), y in [-4,24] (size 28,
		// center 10), z in [-10,10] (size 20)
		// Expected matches AddRemove-000.pov line 542:
		// matrix <1-L3SW/20,0,0,0,1-L3SW/28,0,0,0,1-L3SW/20,0,L3SW/2.8,0>
		BoundingBox brick1x1 = new BoundingBox(-10, -4, -10, 10, 24, 10);
		String opaqueSeam = SeamCalculator.buildSeamMatrixExpression(brick1x1, false);
		Assertions.assertEquals("matrix <1-L3SW/20,0,0,0,1-L3SW/28,0,0,0,1-L3SW/20,0,L3SW/2.8,0>", opaqueSeam);

		String transSeam = SeamCalculator.buildSeamMatrixExpression(brick1x1, true);
		Assertions.assertEquals("matrix <1-L3SWT/20,0,0,0,1-L3SWT/28,0,0,0,1-L3SWT/20,0,L3SWT/2.8,0>", transSeam);

		TransformationMatrix unit = new TransformationMatrix();
		Assertions.assertFalse(SeamCalculator.isExceptionallyScaled(unit));
		TransformationMatrix scaled = new TransformationMatrix(new ThreeDPoint(0, 0, 0), 2, 0, 0, 0, 1, 0, 0, 0, 1);
		Assertions.assertTrue(SeamCalculator.isExceptionallyScaled(scaled));
	}

	@Test
	public void testCoplanarityAndBowtieQuads() {
		ThreeDPoint p1 = new ThreeDPoint(0, 0, 0);
		ThreeDPoint p2 = new ThreeDPoint(10, 0, 0);
		ThreeDPoint p3 = new ThreeDPoint(10, 0, 10);
		ThreeDPoint p4 = new ThreeDPoint(0, 0, 10);
		Assertions.assertEquals(0.0, CoplanarityChecker.maxQuadNonPlanarityDegrees(p1, p2, p3, p4), 1e-6);

		ThreeDPoint bentP4 = new ThreeDPoint(0, 5, 10);
		Assertions.assertTrue(CoplanarityChecker.maxQuadNonPlanarityDegrees(p1, p2, p3, bentP4) > 20.0);

		// Bowtie quad: p1, p2, p4, p3 (edges cross)
		ThreeDPoint[][] tris = CoplanarityChecker.triangulateQuad(p1, p2, p4, p3);
		Assertions.assertEquals(2, tris.length);
		Assertions.assertFalse(CoplanarityChecker.isDegenerateTriangle(tris[0][0], tris[0][1], tris[0][2]));
		Assertions.assertFalse(CoplanarityChecker.isDegenerateTriangle(tris[1][0], tris[1][1], tris[1][2]));

		// Collinear triangle is degenerate
		Assertions.assertTrue(CoplanarityChecker.isDegenerateTriangle(new ThreeDPoint(0, 0, 0),
				new ThreeDPoint(5, 0, 0), new ThreeDPoint(10, 0, 0)));
	}

	@Test
	public void testPrimitiveCatalogAndCheckDirectory(@TempDir Path tempDir) throws IOException {
		Assertions.assertTrue(PrimitiveCatalog.isStudPrimitive("stud.dat"));
		Assertions.assertTrue(PrimitiveCatalog.isStudPrimitive("48\\stud2.dat"));
		Assertions.assertFalse(PrimitiveCatalog.isStudPrimitive("4-4cyli.dat"));

		// Hi-res prefix stripping
		PrimitiveCatalog.PrimitiveEquivalent cyl = PrimitiveCatalog.lookup("48\\1-4cyli.dat");
		Assertions.assertNotNull(cyl);
		Assertions.assertEquals("1-4cyli.dat", cyl.getNormalizedName());
		Assertions.assertTrue(cyl.getPovCode().contains("cylinder"));

		// Parametric ring, cone, and torus
		PrimitiveCatalog.PrimitiveEquivalent ring = PrimitiveCatalog.lookup("1-4ring7.dat");
		Assertions.assertNotNull(ring);
		Assertions.assertTrue(ring.getPovCode().contains("disc { <0,0,0>, <0,1,0>, 8, 7"));

		PrimitiveCatalog.PrimitiveEquivalent cone = PrimitiveCatalog.lookup("2-4con3.dat");
		Assertions.assertNotNull(cone);
		Assertions.assertTrue(cone.getPovCode().contains("cone { <0,0,0>, 4, <0,1,0>, 3 open"));

		PrimitiveCatalog.PrimitiveEquivalent torus = PrimitiveCatalog.lookup("t04o6250.dat");
		Assertions.assertNotNull(torus);
		Assertions.assertTrue(torus.getPovCode().contains("1, 6250/9999"));

		// -pp -check scan
		Files.writeString(tempDir.resolve("stud.dat"), "0 Stud\n3 16 0 0 0 1 0 0 0 1 0\n", StandardCharsets.UTF_8);
		Files.writeString(tempDir.resolve("1-4edge.dat"), "0 Edge only\n2 24 0 0 0 1 0 0\n", StandardCharsets.UTF_8);
		Files.writeString(tempDir.resolve("custom.dat"), "0 Custom\n3 16 0 0 0 1 0 0 0 1 0\n", StandardCharsets.UTF_8);

		String report = PrimitiveCatalog.checkPrimitivesDirectory(tempDir.toFile());
		Assertions.assertTrue(report.contains("stud.dat") && report.contains("L3P"));
		Assertions.assertTrue(report.contains("1-4edge.dat") && report.contains("irrelevant"));
		Assertions.assertTrue(report.contains("Primitives in P: 3"));
	}

	@Test
	public void testLegacyTransformExpander() throws IOException {
		String ldraw = String.join("\n",
				"0 Legacy test",
				"0 TRANSLATE 10 20 30",
				"0 SCALE 2",
				"1 4 5 0 0 1 0 0 0 1 0 0 0 1 3005.dat",
				"0 SCALE END",
				"0 TRANSLATE END");
		LDrawFile parsed = LDrawFileReader.readFileTolerant(new java.io.StringReader(ldraw), "legacy.ldr").getValue();
		LDrawFile expanded = LegacyTransformExpander.expand(parsed);

		SubFileReference ref = expanded.getFileLineList().stream()
				.filter(l -> l instanceof SubFileReference)
				.map(l -> (SubFileReference) l)
				.findFirst()
				.orElseThrow();
		// Translate(10,20,30) * Scale(2) applied to (5,0,0) => (20,20,30)
		Assertions.assertEquals(20.0, ref.getTransformationMatrix().getOrigin().getX(), 1e-6);
		Assertions.assertEquals(20.0, ref.getTransformationMatrix().getOrigin().getY(), 1e-6);
		Assertions.assertEquals(30.0, ref.getTransformationMatrix().getOrigin().getZ(), 1e-6);
		Assertions.assertEquals(2.0, ref.getTransformationMatrix().getRotationScaleMatrix().getEntry(0, 0), 1e-6);
	}

	@Test
	public void testPovIdentifierSanitizer() {
		Assertions.assertEquals("_3005_dot_dat", PovIdentifierSanitizer.sanitize("3005.dat"));
		Assertions.assertEquals("AddRemove_dash_000_dot_mpd", PovIdentifierSanitizer.sanitize("AddRemove-000.mpd"));
		Assertions.assertEquals("_box", PovIdentifierSanitizer.sanitize("box"));
	}

}
