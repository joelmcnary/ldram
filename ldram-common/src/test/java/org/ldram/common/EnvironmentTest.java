/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.common;

import java.io.File;
import java.io.IOException;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.ldram.common.util.Environment;

public class EnvironmentTest {

	@BeforeEach
	public void resetEnvironment() {
		Environment.reset();
	}

	@Test
	public void ensureValueReadFromSystemProperties() {
		// Given a value set as a System Property
		String expectedValue = "TestValue";
		String key = "ldram.commons.test";
		System.setProperty(key, expectedValue);

		// When the value is read from the Environment
		String value = Environment.getProperty(key);

		// Then the value set in the System Propertie is returned
		Assertions.assertTrue(expectedValue.equals(value));

		// Cleanup
		System.getProperties().remove(key);
	}

	@Test
	public void ensureValueReadFromApplicationProperties() {
		// Given a value set in the application.properties
		String key = "ldram.test.key";
		String expectedValue = "Value From application.properties";

		// And the value is not set in the System Properties
		System.getProperties().remove(key);

		// When the value is read from the Environment
		String value = Environment.getProperty(key);

		// Then the value set in the System Propertie is returned
		Assertions.assertTrue(expectedValue.equals(value));
	}

	@Test
	public void ensureSystemPropertiesOverridesApplicationProperties() {
		// Given a value set in the application.properties
		String key = "ldram.test.key";
		// And the same key is set in the system properties
		String expectedValue = "Value From System.properties";
		System.setProperty(key, expectedValue);

		// When the value is read from the Environment
		String value = Environment.getProperty(key);

		// Then the value set in the System Properties is returned
		Assertions.assertTrue(expectedValue.equals(value));

		// Cleanup
		System.getProperties().remove(key);
	}

	@Test
	public void testApplicationPropertiesOverride() throws IOException {
		// Given a value set in the application.properties
		String key = "ldram.test.key";

		// And an application.properties override file is specified which contains
		// the value
		String expectedValue = "Value From application-override.properties";

		File dir = TestUtil.createTestDir("./testApplicationPropertiesOverride");
		File overrideFile = TestUtil.copyTestDataResourceToDir("application-override.properties", dir);
		System.setProperty(Environment.APPLICATION_PROPERTIES_LOCATION, overrideFile.getCanonicalPath());

		// And the value is not set in the System Properties
		System.getProperties().remove(key);

		// When the value is read from the Environment
		String value = Environment.getProperty(key);

		// Then the value set in the override file is returned
		Assertions.assertTrue(expectedValue.equals(value));

		// Cleanup
		TestUtil.deleteDir(dir);
		System.getProperties().remove(Environment.APPLICATION_PROPERTIES_LOCATION);
	}

	@Test
	public void testApplicationPropertiesOverrideWithBlank() throws IOException {
		// Given a value set in the application.properties
		String key = "ldram.test.key2";

		// And an application.properties override file is specified which does not
		// contains the value
		File dir = TestUtil.createTestDir("./testApplicationPropertiesOverride");
		File overrideFile = TestUtil.copyTestDataResourceToDir("application-override.properties", dir);
		System.setProperty(Environment.APPLICATION_PROPERTIES_LOCATION, overrideFile.getCanonicalPath());

		// And the value is not set in the System Properties
		System.getProperties().remove(key);

		// When the value is read from the Environment
		String value = Environment.getProperty(key);

		// Then the value set in the override file is returned
		Assertions.assertTrue(null == value);

		// Cleanup
		TestUtil.deleteDir(dir);
		System.getProperties().remove(Environment.APPLICATION_PROPERTIES_LOCATION);
	}

	@Test
	public void testApplicationPropertiesOverlay() throws IOException {
		// Given two values set in the application.properties
		String key = "ldram.test.key";
		String key2 = "ldram.test.key2";

		String expectedValue = "Value From application-override.properties";
		String expectedValue2 = "Test Key 2 Value";

		// And an application.properties overlay file is specified which does not
		// contains one key
		// But not the other
		File dir = TestUtil.createTestDir("./testApplicationPropertiesOverride");
		File overrideFile = TestUtil.copyTestDataResourceToDir("application-override.properties", dir);
		System.setProperty(Environment.APPLICATION_PROPERTIES_OVERLAY, overrideFile.getCanonicalPath());

		// And the values are not set in the System Properties
		System.getProperties().remove(key);
		System.getProperties().remove(key2);

		// When the values are read from the Environment
		String value = Environment.getProperty(key);
		String value2 = Environment.getProperty(key2);

		// Then the value set in the override file is returned
		Assertions.assertTrue(expectedValue.equals(value));
		Assertions.assertTrue(expectedValue2.equals(value2));

		// Cleanup
		TestUtil.deleteDir(dir);
		System.getProperties().remove(Environment.APPLICATION_PROPERTIES_OVERLAY);
	}

	@Test
	public void readBooleanPrimitiveValue() {
		// Given a value set to true as a System Property
		String expectedValue = "true";
		String key = "ldram.commons.test";
		System.setProperty(key, expectedValue);

		// When the value is read from the Environment
		boolean value = Environment.getBooleanProperty(key);

		// Then the value set in the System Propertie is returned
		Assertions.assertTrue(value);

		// Cleanup
		System.getProperties().remove(key);
	}

	@Test
	public void readBooleanPrimitiveFalseValue() {
		// Given a value set to true as a System Property
		String expectedValue = "falsey";
		String key = "ldram.commons.test";
		System.setProperty(key, expectedValue);

		// When the value is read from the Environment
		boolean value = Environment.getBooleanProperty(key);

		// Then the value set in the System Propertie is returned
		Assertions.assertFalse(value);

		// Cleanup
		System.getProperties().remove(key);
	}

	@Test
	public void readBooleanPrimitiveDoesNotExistValue() {
		// Given a value set to true as a System Property
		String key = "ldram.commons.test";
		System.getProperties().remove(key);

		// When the value is read from the Environment
		boolean value = Environment.getBooleanProperty(key);

		// Then the value set in the System Propertie is returned
		Assertions.assertFalse(value);

		// Cleanup
		System.getProperties().remove(key);
	}

	@Test
	public void readBooleanObjectDoesNotExistValue() {
		// Given a value set to true as a System Property
		String key = "ldram.commons.test";
		System.getProperties().remove(key);

		// When the value is read from the Environment
		Boolean value = Environment.getBooleanObjectProperty(key, null);

		// Then the value set in the System Propertie is returned
		Assertions.assertNull(value);

		// Cleanup
		System.getProperties().remove(key);
	}

	@Test
	public void readLongPrimitiveValue() {
		// Given a value set to true as a System Property
		String expectedValue = "1234567890";
		String key = "ldram.commons.test";
		System.setProperty(key, expectedValue);

		// When the value is read from the Environment
		long value = Environment.getLongProperty(key);

		// Then the value set in the System Propertie is returned
		Assertions.assertTrue(1234567890L == value);

		// Cleanup
		System.getProperties().remove(key);
	}

	@Test
	public void readLongPrimitiveNotExistValue() {
		// Given a value set to true as a System Property
		String key = "ldram.commons.test";
		System.getProperties().remove(key);

		// When the value is read from the Environment
		long value = Environment.getLongProperty(key);

		// Then the value set in the System Propertie is returned
		Assertions.assertTrue(0L == value);

		// Cleanup
		System.getProperties().remove(key);
	}

	@Test
	public void readLongObjectNotExistValue() {
		// Given a value set to true as a System Property
		String key = "ldram.commons.test";
		System.getProperties().remove(key);

		// When the value is read from the Environment
		Long value = Environment.getLongObjectProperty(key, null);

		// Then the value set in the System Propertie is returned
		Assertions.assertNull(value);

		// Cleanup
		System.getProperties().remove(key);
	}

	@Test
	public void readIntegerPrimitiveValue() {
		// Given a value set to true as a System Property
		String expectedValue = "123456";
		String key = "ldram.commons.test";
		System.setProperty(key, expectedValue);

		// When the value is read from the Environment
		int value = Environment.getIntProperty(key);

		// Then the value set in the System Propertie is returned
		Assertions.assertTrue(123456 == value);

		// Cleanup
		System.getProperties().remove(key);
	}

	@Test
	public void readIntegerPrimitiveNotExistValue() {
		// Given a value set to true as a System Property
		String key = "ldram.commons.test";
		System.getProperties().remove(key);

		// When the value is read from the Environment
		int value = Environment.getIntProperty(key);

		// Then the value set in the System Propertie is returned
		Assertions.assertTrue(0 == value);

		// Cleanup
		System.getProperties().remove(key);
	}

	@Test
	public void readIntegerObjectNotExistValue() {
		// Given a value set to true as a System Property
		String key = "ldram.commons.test";
		System.getProperties().remove(key);

		// When the value is read from the Environment
		Integer value = Environment.getIntegerObjectProperty(key, null);

		// Then the value set in the System Propertie is returned
		Assertions.assertNull(value);

		// Cleanup
		System.getProperties().remove(key);
	}

}
