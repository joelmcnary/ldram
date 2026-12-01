/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2022 Joel McNary
 */
package org.ldram.common;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.ldram.common.util.Value;

public class ValueTest {

	@Test
	public void testBooleanStringValue() throws NumberFormatException, ClassNotFoundException {
		// Given a Value with the boolean set to "true"
		Value v1 = new Value();
		v1.setBooleanValue(true);

		// And a Value with boolean value set to "false"
		Value v2 = new Value();
		v2.setBooleanValue(false);

		// When the String value is obtained from each value
		String s1 = (String) v1.getValueAsClass("String");
		String s2 = (String) v2.getValueAsClass("java.lang.String");

		// Then the first string is qualt to "true"
		Assertions.assertTrue("true".equals(s1));

		// And the second value is qual to "false"
		Assertions.assertTrue("false".equals(s2));
	}

	@Test
	public void testStringBooleanValue() {
		// Given a Value with the String set to "true"
		Value v1 = new Value();
		v1.setStringValue("true");

		// And a Value with String value set to "false"
		Value v2 = new Value();
		v2.setStringValue("false");

		// When the boolean value is obtained from each value
		boolean b1 = v1.getBooleanValue();
		boolean b2 = v2.getBooleanValue();

		// Then the first boolean is equal to "true"
		Assertions.assertTrue(b1);

		// And the second boolean is equal to "false"
		Assertions.assertFalse(b2);
	}

	@Test
	public void testDateParsing() {
		// Given a Value with the String set to "06201976"
		Value v1 = new Value();
		v1.setStringValue("06201976");

		// When the date value is obtained from each value
		Calendar d1 = v1.getDateValue();

		// Then the date is equals to 20 June 1976
		Assertions.assertTrue(d1.get(Calendar.MONTH) == Calendar.JUNE);
		Assertions.assertTrue(d1.get(Calendar.DAY_OF_MONTH) == 20);
		Assertions.assertTrue(d1.get(Calendar.YEAR) == 1976);

	}

	@Test
	public void testDateParsingCentury() {
		// Given a Value with the String set to "06201976"
		Value v1 = new Value();
		v1.setStringValue("062076");

		// When the date value is obtained from each value
		Calendar d1 = v1.getDateValue();

		// Then the date is equals to 20 June 1976
		Assertions.assertTrue(d1.get(Calendar.MONTH) == Calendar.JUNE);
		Assertions.assertTrue(d1.get(Calendar.DAY_OF_MONTH) == 20);
		Assertions.assertTrue(d1.get(Calendar.YEAR) == 1976);

	}

	@Test
	public void testValueDateToString() {
		// Given a Value with the Date set to 20 June 1976
		Value v1 = new Value();
		Calendar cal = Calendar.getInstance();
		cal.set(1976, Calendar.JUNE, 20, 0, 0);
		v1.setDateValue(cal);

		// When the String value is obtained from the value
		String s1 = v1.getValueAsString(null);

		// Then the String is equal to "Jun 20, 1976"
		System.out.println(s1);

		Assertions.assertTrue("Jun 20, 1976".equals(s1));

	}

	@Test
	public void testCharValueConversions() throws ParseException {
		// Given a Value object
		Value v1 = new Value();

		// When the char value '2' is set to the value
		v1.setCharValue('2');

		// Then the boolea nvalue is false
		Assertions.assertFalse(v1.getBooleanValue());

		// And the int value is 2
		Assertions.assertEquals(2, v1.getIntValue());

		// And the String value is "2"
		Assertions.assertEquals("2", v1.getValueAsString(null));

		// And the date value is 1 February, 0001;
		SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd hh:mm:ss zz");
		java.util.Date aDate = v1.getDateValue().getTime();
		Assertions.assertEquals(format.parse("00010201 00:00:00 EST"), aDate);

		// And the file value is null;
		Assertions.assertNull(v1.getFileValue());

		// And that the Double value is 2.0
		Assertions.assertEquals(2.0, v1.getDoubleValue(), 0.000001);

		// And that the Object value is Character(2)
		Assertions.assertEquals(Character.valueOf('2'), v1.getObjectValue());

		// And the value fetched as a Character is Char(2)
		Assertions.assertEquals(Character.valueOf('2'), v1.getValueAs(Character.class));

		// And the value fetched as a String is "2"
		Assertions.assertEquals("2", v1.getValueAs(String.class));

		// And the value fetched as a Integer is "2"
		Assertions.assertEquals(Integer.valueOf(2), v1.getValueAs(Integer.class));

		// And the value fetched as a Double is "2"
		Assertions.assertEquals(Double.valueOf(2.0), v1.getValueAs(Double.class));

		// And the value fetched as a Big Decimal is "2"
		Assertions.assertEquals(new BigDecimal(2.0), v1.getValueAs(BigDecimal.class));

	}

}
