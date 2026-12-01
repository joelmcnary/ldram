/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2026 Joel McNary
 */
package org.ldram.common;

import java.io.File;
import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.ldram.common.ldraw.file.LDrawFile;
import org.ldram.common.ldraw.file.LDrawFileLine;
import org.ldram.common.ldraw.file.ProjectFile;
import org.ldram.common.ldraw.file.SubFileReference;
import org.ldram.common.ldraw.file.Triangle;
import org.ldram.common.ldraw.file.extensions.BfcLine;
import org.ldram.common.ldraw.file.extensions.ColourMetaLine;
import org.ldram.common.ldraw.file.extensions.L3pMetaLine;
import org.ldram.common.ldraw.file.extensions.LDrawOrgLine;
import org.ldram.common.ldraw.file.extensions.LegacyTransformLine;
import org.ldram.common.ldraw.file.extensions.StepLine;
import org.ldram.common.ldraw.util.LDrawFileReader;
import org.ldram.common.ldraw.util.LDrawParseResult;

public class LDrawLibraryParsingTest {

	@Test
	public void testHexAndDirectColorParsing() {
		LDrawFileLine triLine = LDrawFileReader.parseLine("3 0x02FFCC99 0 0 0 10 0 0 0 10 0");
		Assertions.assertInstanceOf(Triangle.class, triLine);
		Triangle tri = (Triangle) triLine;
		Assertions.assertEquals(0x02FFCC99, tri.getColor());
		Assertions.assertTrue(tri.isHexColorFormat());
		Assertions.assertTrue(tri.getLine().startsWith("3 0x02FFCC99 "));

		LDrawFileLine refLine = LDrawFileReader.parseLine("1 0X03112233 0 0 0 1 0 0 0 1 0 0 0 1 3001.dat");
		Assertions.assertInstanceOf(SubFileReference.class, refLine);
		SubFileReference ref = (SubFileReference) refLine;
		Assertions.assertEquals(0x03112233, ref.getColor());
	}

	@Test
	public void testCaseInsensitiveAndPathNormalizedProjectLookup() throws IOException {
		String mpd = "   0 file \"Main Model.ldr\"\n"
				+ "1 4 0 0 0 1 0 0 0 1 0 0 0 1 s\\Sub Part.ldr\n"
				+ "0 NOFILE\n"
				+ "0 FILE S/sub part.ldr\n"
				+ "3 16 0 0 0 10 0 0 0 10 0\n"
				+ "0 NOFILE\n";

		LDrawParseResult<ProjectFile> result = LDrawFileReader.readProjectFileTolerant(new StringReader(mpd),
				"test.mpd");
		Assertions.assertFalse(result.hasErrors());
		ProjectFile project = result.getValue();
		Assertions.assertEquals(2, project.getSubFiles().size());
		Assertions.assertEquals("Main Model.ldr", project.getMainFile().getFileName());
		Assertions.assertTrue(project.containsFile("s\\Sub Part.ldr"));
		Assertions.assertTrue(project.containsFile("S/SUB PART.LDR"));
		Assertions.assertNotNull(project.getFile("s/sub part.ldr"));
	}

	@Test
	public void testStandardLDrawAndL3pMetaExtensions() {
		LDrawFileLine orgLine = LDrawFileReader.parseLine("0 !LDRAW_ORG Part UPDATE 2020-01");
		Assertions.assertInstanceOf(LDrawOrgLine.class, orgLine);
		Assertions.assertTrue(((LDrawOrgLine) orgLine).isPartType());

		LDrawFileLine colourLine = LDrawFileReader
				.parseLine("0 !COLOUR Trans_Blue CODE 33 VALUE #0020A0 EDGE #002266 ALPHA 128");
		Assertions.assertInstanceOf(ColourMetaLine.class, colourLine);
		ColourMetaLine colour = (ColourMetaLine) colourLine;
		Assertions.assertEquals("Trans_Blue", colour.getColorName());
		Assertions.assertEquals(33, colour.getCode());
		Assertions.assertEquals("#0020A0", colour.getValueHex());
		Assertions.assertEquals(Integer.valueOf(128), colour.getAlpha());

		LDrawFileLine stepLine = LDrawFileReader.parseLine("0 STEP");
		Assertions.assertInstanceOf(StepLine.class, stepLine);

		LDrawFileLine bfcLine = LDrawFileReader.parseLine("0 BFC INVERTNEXT");
		Assertions.assertInstanceOf(BfcLine.class, bfcLine);
		Assertions.assertTrue(((BfcLine) bfcLine).isInvertNext());

		LDrawFileLine transformLine = LDrawFileReader.parseLine("0 ROTATE 45 0 1 0");
		Assertions.assertInstanceOf(LegacyTransformLine.class, transformLine);
		Assertions.assertEquals(LegacyTransformLine.TransformKind.ROTATE,
				((LegacyTransformLine) transformLine).getKind());

		LDrawFileLine ifPov = LDrawFileReader.parseLine("0 L3P IFPOV");
		Assertions.assertInstanceOf(L3pMetaLine.class, ifPov);
		Assertions.assertEquals(L3pMetaLine.Directive.IFPOV, ((L3pMetaLine) ifPov).getDirective());

		LDrawFileLine camOff = LDrawFileReader.parseLine("0 L3P CAMERA_CALC OFF");
		Assertions.assertInstanceOf(L3pMetaLine.class, camOff);
		Assertions.assertEquals(L3pMetaLine.Directive.CAMERA_CALC_OFF, ((L3pMetaLine) camOff).getDirective());
	}

	@Test
	public void testTolerantPreambleAndMalformedLineDiagnostics() throws IOException {
		String text = "From: user@example.com\n"
				+ "Subject: My Model\n"
				+ "0 Brick Test\n"
				+ "01 4 0 0 0 1 0 0 0 1 0 0 0 1 3001.dat\n"
				+ "1 4 0 0 0 1 0 0 0 1 0 0 0 1 \"spaced part.dat\"\n";

		LDrawParseResult<LDrawFile> result = LDrawFileReader.readFileTolerant(new StringReader(text), "mail.ldr");
		Assertions.assertEquals(1, result.getIssues().size());
		Assertions.assertEquals(4, result.getIssues().get(0).getLineNumber());
		LDrawFile file = result.getValue();
		Assertions.assertEquals(2, file.getFileLineList().size());
		SubFileReference ref = (SubFileReference) file.getFileLineList().get(1);
		Assertions.assertEquals("spaced part.dat", ref.getSubFileName());
		Assertions.assertEquals(5, ref.getSourceLineNumber());
	}

	@Test
	public void testIso88591Fallback() throws IOException {
		File dir = TestUtil.createTestDir("./testIso88591Fallback");
		File file = new File(dir, "legacy.dat");
		Files.write(file.toPath(), "0 Part by Fredrik Gl\u00F6ckner\n3 16 0 0 0 1 0 0 0 1 0\n"
				.getBytes(StandardCharsets.ISO_8859_1));

		LDrawParseResult<LDrawFile> result = LDrawFileReader.readFileTolerant(file);
		Assertions.assertTrue(result.getIssues().isEmpty());
		Assertions.assertEquals(2, result.getValue().getFileLineList().size());

		TestUtil.deleteDir(dir);
	}

}
