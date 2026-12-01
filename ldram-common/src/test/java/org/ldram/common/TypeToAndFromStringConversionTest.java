/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.common;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.ldram.common.ldraw.graphics.ThreeDPoint;

public class TypeToAndFromStringConversionTest {

	@Test
	public void convertStringToThreeDPoint() {
		// Given a String of "!{5, -8.0, 34}"
		String str = "!{5, -8.0, 34}";

		// When a ThreeDPoint is created from the string
		ThreeDPoint point = ThreeDPoint.fromString(str);

		// Then the ThreeDPoint is 5. -8.0, 34
		ThreeDPoint expectdValue = new ThreeDPoint(5.0, -8.0, 34);
		CommonsTestUtil.assertPosition(point, expectdValue);

	}

	@Test
	public void convertThreeDPointToString() {
		// Given a ThreeDPoint of "!{5, -8.0, 34}"
		ThreeDPoint point = new ThreeDPoint(5.0, -8.0, 34);

		// When String value is taken from the point
		String str = point.toString();

		// Then the String is "!{5.0, -8.0, 34.0}"
		System.out.println(str);
		Assertions.assertTrue("!{5.0, -8.0, 34.0}".equals(str));
	}

}
