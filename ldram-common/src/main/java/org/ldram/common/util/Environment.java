/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.common.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class Environment {

	public static final String APPLICATION_PROPERTIES_OVERLAY = "application.properties.overlay";
	public static final String APPLICATION_PROPERTIES_LOCATION = "application.properties.location";
	private static Properties environment;

	public static Properties getEnvironment() {
		if (environment == null) {
			Environment.loadEnvironment();
		}
		return environment;
	}

	/**
	 * If an application.properties.location is set, then use that *instead of*
	 * the default application.properties. Otherwise, load the default
	 * application.properties If application.properties.overlay is set, then use
	 * that to append/overwite to the loaded properties (this will override any
	 * values specified in the root application.properties)
	 **/
	private synchronized static void loadEnvironment() {
		if (environment == null) {
			environment = new Properties();
			String applicationPropertiesLocation = System
					.getProperty(APPLICATION_PROPERTIES_LOCATION);
			boolean loaded = false;
			if (applicationPropertiesLocation != null) {
				try (InputStream in = new FileInputStream(
						new File(applicationPropertiesLocation))) {
					environment.load(in);
					loaded = true;
				} catch (IOException e) {
					log.error(
							"Unable to load specified environment ({}).  Resorting to default properties ",
							applicationPropertiesLocation);
					log.error("Caused by: ", e);
				}
			}
			if (!loaded) {
				try (InputStream resource = Environment.class
						.getResourceAsStream("/application.properties")) {
					if (resource != null) {
						environment.load(resource);
					}
				} catch (IOException e) {
					log.error(
							"Unable to load default environment (application.properties) ",
							e);
				}
			}

			String applicationPropertiesOverlay = System
					.getProperty(APPLICATION_PROPERTIES_OVERLAY);
			if (applicationPropertiesOverlay != null) {
				try {
					try (InputStream in = new FileInputStream(
							new File(applicationPropertiesOverlay))) {
						environment.load(in);
					}
				} catch (IOException e) {
					log.error(
							"Unable to load specified environment overlay ({}).  Resorting to default properties ",
							applicationPropertiesOverlay);
					log.error("Caused by: ", e);
				}
			}
		}
	}

	/**
	 * Reads a property from the environment. See getProperty(String, String) for
	 * detailed Explaination of value lookup.
	 * 
	 * @param key
	 * @return
	 */
	public static String getProperty(String key) {
		return Environment.getProperty(key, null);
	}

	/**
	 * Reads a property from the environment with a default value. Will first
	 * look for a specified System Property with the key name If that is not
	 * found, it will look for a System Envionment Variable with the key name
	 * converted to screaming snake (All caps, spaces and dots become
	 * underscores). If still not found, looks in the loaded
	 * application.properties (See loadEnvironment for how the
	 * application.properties is loaded). If still not found, the default value
	 * is returned.
	 * 
	 * @param key
	 * @return
	 */
	public static String getProperty(String key, String defaultValue) {
		String retVal = System.getProperty(key);
		if (retVal != null) {
			return retVal;
		}

		String envKey = Environment.createEnvKey(key);
		retVal = System.getenv(envKey);
		if (retVal != null) {
			return retVal;
		}

		return Environment.getEnvironment().getProperty(key, defaultValue);
	}

	private static String createEnvKey(String key) {
		return key.toUpperCase().replaceAll("[ \\.]", "_");
	}

	/**
	 * Returns a Boolean object based on the specified key Note that if the key
	 * is not found, false will be returned.
	 * 
	 * @param key
	 * @return
	 */
	public static boolean getBooleanProperty(String key) {
		return Environment.getBooleanObjectProperty(key).booleanValue();
	}

	/**
	 * Returns a Boolean object based on the specified key Note that if the key
	 * is not found, false will be returned.
	 * 
	 * @param key
	 * @return
	 */
	public static Boolean getBooleanObjectProperty(String key) {
		return Environment.getBooleanObjectProperty(key, "false");
	}

	/**
	 * Returns a Boolean object based on the specified key Note that if the key
	 * is not found, and the default value is null, then null will be returned.
	 * This enables tri-state logic (true/false/undefined)
	 * 
	 * @param key
	 * @return
	 */
	public static Boolean getBooleanObjectProperty(String key, String defaultValue) {
		String value = Environment.getProperty(key, defaultValue);
		return value == null ? null : Boolean.parseBoolean(value);
	}

	/**
	 * returns a long primitive based on the specified Key. Note that if the key
	 * is not found, 0 will be returned.
	 * 
	 * @param key
	 * @param defaultValue
	 * @return
	 */
	public static long getLongProperty(String key) {
		return Environment.getLongObjectProperty(key).longValue();
	}

	/**
	 * returns a Long object based on the specified Key. Note that if the key is
	 * not found, 0 will be returned.
	 * 
	 * @param key
	 * @param defaultValue
	 * @return
	 */
	public static Long getLongObjectProperty(String key) {
		return Environment.getLongObjectProperty(key, "0");
	}

	/**
	 * returns a Long object based on the specified Key. Note that if the key is
	 * not found, and the default value is null, then null will be returned.
	 * 
	 * @param key
	 * @param defaultValue
	 * @return
	 */
	public static Long getLongObjectProperty(String key, String defaultValue) {
		String value = Environment.getProperty(key, defaultValue);
		return value == null ? null : Long.valueOf(value);
	}

	/**
	 * returns a int primitive based on the specified Key. Note that if the key
	 * is not found, 0 will be returned.
	 * 
	 * @param key
	 * @param defaultValue
	 * @return
	 */
	public static int getIntProperty(String key) {
		return Environment.getIntegerObjectProperty(key).intValue();
	}

	/**
	 * returns a Long object based on the specified Key. Note that if the key is
	 * not found, 0 will be returned.
	 * 
	 * @param key
	 * @param defaultValue
	 * @return
	 */
	public static Integer getIntegerObjectProperty(String key) {
		return Environment.getIntegerObjectProperty(key, "0");
	}

	/**
	 * returns a Long object based on the specified Key. Note that if the key is
	 * not found, and the default value is null, then null will be returned.
	 * 
	 * @param key
	 * @param defaultValue
	 * @return
	 */
	public static Integer getIntegerObjectProperty(String key, String defaultValue) {
		String value = Environment.getProperty(key, defaultValue);
		return value == null ? null : Integer.valueOf(value);
	}

	/**
	 * Resets the environment, forcing a reload of properties
	 */
	public static void reset() {
		environment = null;
	}
}
