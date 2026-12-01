/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2003-2005 Joel McNary
 */
package org.ldram.common.ldraw.util;

/**
 * MathFunctions provides rounding and other functions that the java.lang.Math
 * class does not.
 */
public class MathFunctions {

	/**
	 * roundToPosition takes a double and rounds it.
	 *
	 * @param aValue aValue: the double to round
	 * @param aPosition int: the position to which to round. Specify this as a
	 *           power of 10.
	 *
	 * @return double the Rounded number
	 */
	public static double roundToPosition(double aValue, int aPosition) {
		boolean isMultiply = false;
		boolean isNegative = false;

		if (aPosition <= 0) {
			isMultiply = true;
			aPosition = -aPosition;
		}
		if (aValue < 0.0) {
			isNegative = true;
			aValue = -aValue;
		}

		for (int index = 0; index < aPosition; index++) {
			if (isMultiply == true) {
				aValue *= 10;
			} else {
				aValue /= 10;
			}
		}

		long tempLong = java.lang.Math.round(aValue);
		StringBuffer aBuffer = new StringBuffer();
		aBuffer.append(tempLong);

		if (isMultiply) {
			if (aPosition <= aBuffer.length()) {
				aBuffer.insert(aBuffer.length() - aPosition, ".");
			} else {
				int count = aPosition - aBuffer.length();

				for (int index = 0; index < count; index++) {
					aBuffer.insert(0, "0");
				}

				aBuffer.insert(0, ".");
			}
		} else {
			for (int index = 0; index < aPosition; index++) {
				aBuffer.append("0");
			}
		}
		if (isNegative) {
			aBuffer.insert(0, "-");
		}

		aValue = java.lang.Double.parseDouble(aBuffer.toString());

		return aValue;
	}
}
