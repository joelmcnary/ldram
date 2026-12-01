/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.common;

import java.io.File;
import java.io.IOException;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.ldram.common.util.CommonDirectoryManager;

public class CommonDirectoryManagerTest {

	@Test
	public void testFileDereferencing() throws IOException {
		// Given a mapped test location
		System.setProperty("directory.test.location", "\\test");

		// And a File path referencing the test directory
		String fileReference = "${test}\\File1.png";

		// When the file path reference is dereferenced
		File file = CommonDirectoryManager.getDereferencedFile(fileReference);

		// Then the File location is under the test location
		File expectedFile = new File("\\test\\File1.png").getCanonicalFile();

		Assertions.assertEquals(expectedFile, file);

		// Cleanup
		System.getProperties().remove("directory.test.location");
		CommonDirectoryManager.reset();
	}

	@Test
	public void testDirectoryDereferencing() throws IOException {
		// Given a mapped test location
		System.setProperty("directory.test.location", "\\test");

		// And a File path referencing the test directory directly
		String fileReference = "${test}";

		// When the file path reference is dereferenced
		File file = CommonDirectoryManager.getDereferencedFile(fileReference);

		// Then the File location is under the test location
		File expectedFile = new File("\\test").getCanonicalFile();

		Assertions.assertEquals(expectedFile, file);

		// Cleanup
		System.getProperties().remove("directory.test.location");
		CommonDirectoryManager.reset();
	}

	@Test
	public void testDirectoryDereferencingWithTrailingSeparator() throws IOException {
		// Given a mapped test location
		System.setProperty("directory.test.location", "\\test");

		// And a File path referencing the test directory directly
		String fileReference = "${test}" + File.separator;

		// When the file path reference is dereferenced
		File file = CommonDirectoryManager.getDereferencedFile(fileReference);

		// Then the File location is under the test location
		File expectedFile = new File("\\test").getCanonicalFile();

		Assertions.assertEquals(expectedFile, file);

		// Cleanup
		System.getProperties().remove("directory.test.location");
		CommonDirectoryManager.reset();
	}

	@Test
	public void testFileReferencing() throws IOException {
		// Given a mapped test location
		System.setProperty("directory.test.location", new File("\\test").getCanonicalPath());

		// And a file in that location
		File aFile = new File("\\test\\File1.png");

		// When a reference is made for the file
		String fileReference = CommonDirectoryManager.getReferenceForFile(aFile);

		// Then the refernce includes the key in the test location
		String expectedFileReference = "${test}/File1.png";

		Assertions.assertEquals(expectedFileReference, fileReference);

		// Cleanup
		System.getProperties().remove("directory.test.location");
		CommonDirectoryManager.reset();

	}

	@Test
	public void testDirectoryReferencingWithTrailingSeparator() throws IOException {
		// Given a mapped test location
		System.setProperty("directory.test.location", new File("\\test").getCanonicalPath());

		// And a file in that location
		File aFile = new File("\\test\\");

		// When a reference is made for the file
		String fileReference = CommonDirectoryManager.getReferenceForFile(aFile);

		// Then the refernce includes the key in the test location
		String expectedFileReference = "${test}";

		Assertions.assertEquals(expectedFileReference, fileReference);

		// Cleanup
		System.getProperties().remove("directory.test.location");
		CommonDirectoryManager.reset();

	}

	@Test
	public void testDirectoryReferencing() throws IOException {
		// Given a mapped test location
		System.setProperty("directory.test.location", new File("\\test").getCanonicalPath());

		// And a file in that location
		File aFile = new File("\\test");

		// When a reference is made for the file
		String fileReference = CommonDirectoryManager.getReferenceForFile(aFile);

		// Then the refernce includes the key in the test location
		String expectedFileReference = "${test}";

		Assertions.assertEquals(expectedFileReference, fileReference);

		// Cleanup
		System.getProperties().remove("directory.test.location");
		CommonDirectoryManager.reset();

	}

	@Test
	public void testFileGreedyReferencing() throws IOException {
		// Given a mapped test location
		System.setProperty("directory.test.location", new File("\\test").getCanonicalPath());

		// And a mapped test location underneath the first location
		System.setProperty("directory.ldram.location", new File("\\test\\ldram").getCanonicalPath());

		// And a file in that location
		File aFile = new File("\\test\\ldram\\File1.png");

		// When a reference is made for the file
		String fileReference = CommonDirectoryManager.getReferenceForFile(aFile);

		// Then the refernce includes the key in the deepest location
		String expectedFileReference = "${ldram}/File1.png";

		Assertions.assertEquals(expectedFileReference, fileReference);

		// Cleanup
		System.getProperties().remove("directory.test.location");
		System.getProperties().remove("directory.ldram.location");
		CommonDirectoryManager.reset();
	}

}
