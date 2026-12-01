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
import org.ldram.l4p.config.LDrawIniLoader;
import org.ldram.l4p.config.SearchDir;
import org.ldram.l4p.config.SearchPathResolver;

public class SearchPathResolverTest {

	@Test
	public void testCaseInsensitiveLookupAndLdConfigResolution(@TempDir Path tempDir) throws IOException {
		Path pDir = Files.createDirectories(tempDir.resolve("P"));
		Path partsDir = Files.createDirectories(tempDir.resolve("PARTS"));
		Path subpartsDir = Files.createDirectories(partsDir.resolve("s"));
		Path modelsDir = Files.createDirectories(tempDir.resolve("MODELS"));

		Files.writeString(tempDir.resolve("ldconfig.ldr"), "0 !COLOUR Red CODE 4 VALUE #C91A09 EDGE #333333\n",
				StandardCharsets.UTF_8);
		Files.writeString(pDir.resolve("stud.dat"), "0 Stud\n", StandardCharsets.UTF_8);
		Files.writeString(partsDir.resolve("3005.dat"), "0 Brick 1 x 1\n", StandardCharsets.UTF_8);
		Files.writeString(subpartsDir.resolve("3005s01.dat"), "0 Subpart\n", StandardCharsets.UTF_8);
		Files.writeString(modelsDir.resolve("car.ldr"), "0 Car\n", StandardCharsets.UTF_8);

		SearchPathResolver resolver = new SearchPathResolver(tempDir.toFile(), modelsDir.toFile());

		Assertions.assertNotNull(resolver.resolveLdConfigFile(null, false));
		Assertions.assertNull(resolver.resolveLdConfigFile(null, true));

		SearchPathResolver.ResolvedFile prim = resolver.resolveExternalFile("STUD.DAT");
		Assertions.assertNotNull(prim);
		Assertions.assertTrue(prim.getSearchDir().isDefaultPrimitive());

		SearchPathResolver.ResolvedFile part = resolver.resolveExternalFile("3005.DAT");
		Assertions.assertNotNull(part);
		Assertions.assertTrue(part.getSearchDir().isDefaultPart());

		SearchPathResolver.ResolvedFile subpart = resolver.resolveExternalFile("S\\3005S01.DAT");
		Assertions.assertNotNull(subpart);
		Assertions.assertEquals("3005s01.dat", subpart.getFile().getCanonicalFile().getName());

		File input = resolver.resolveInputModelFile("car");
		Assertions.assertTrue(input.isFile());
		Assertions.assertEquals("car.ldr", input.getName());
	}

	@Test
	public void testLDrawIniParsingAndFlags(@TempDir Path tempDir) throws IOException {
		File iniFile = tempDir.resolve("LDraw.ini").toFile();
		String iniContent = String.join("\n",
				"[LDraw]",
				"BaseDirectory=" + tempDir.toAbsolutePath(),
				"[LDrawSearch]",
				"1=<MODELDIR>",
				"2=<HIDE><DEFPRIM><LDRAWDIR>\\P",
				"3=<SKIP><LDRAWDIR>\\UNOFFICIAL",
				"4=<DEFPART><LDRAWDIR>\\PARTS");
		Files.writeString(iniFile.toPath(), iniContent, StandardCharsets.UTF_8);

		LDrawIniLoader loader = LDrawIniLoader.parseIniFile(iniFile);
		Assertions.assertEquals(tempDir.toAbsolutePath().toString(), loader.getBaseDirectory());
		Assertions.assertEquals(4, loader.getSearchDirEntries().size());

		SearchDir primDir = SearchPathResolver.parseSearchDirEntry("<HIDE><DEFPRIM><LDRAWDIR>\\P", tempDir.toFile(),
				tempDir.toFile());
		Assertions.assertNotNull(primDir);
		Assertions.assertTrue(primDir.isHide());
		Assertions.assertTrue(primDir.isDefaultPrimitive());
		Assertions.assertFalse(primDir.isSkip());
		Assertions.assertEquals(0x09, primDir.getFlagsMask());

		SearchDir skipDir = SearchPathResolver.parseSearchDirEntry("<SKIP><LDRAWDIR>\\UNOFFICIAL", tempDir.toFile(),
				tempDir.toFile());
		Assertions.assertNotNull(skipDir);
		Assertions.assertTrue(skipDir.isSkip());
	}

}
