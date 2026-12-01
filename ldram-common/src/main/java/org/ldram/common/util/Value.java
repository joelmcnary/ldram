/*
 * Part of the LDRAM suite of tools
 * Copyright (c) 2003-2005 Joel McNary
 */
package org.ldram.common.util;

import java.io.File;
import java.math.BigDecimal;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Calendar;
import java.util.Date;

/**
 * Value is a wrapper for any type of basic data -- primitive, String, Date, or
 * generic object.
 *
 * @author Joel
 */
public class Value {
	/**
	 * INTEGER is defined as 1
	 */
	public static final short INTEGER = 1;

	/**
	 * STRING is defined as 2
	 */
	public static final short STRING = 2;

	/**
	 * CHARACTER is defined as 3
	 */
	public static final short CHARACTER = 3;

	/**
	 * DOUBLE is defined as 4
	 */
	public static final short DOUBLE = 4;

	/**
	 * BOOLEAN is defined as 5
	 */
	public static final short BOOLEAN = 5;

	/**
	 * DATE is defined as 6
	 */
	public static final short DATE = 6;

	/**
	 * OBJECT is defined as 7
	 */
	public static final short OBJECT = 7;

	/**
	 * LONG is defined as 10
	 */
	public static final short LONG = 10;

	/**
	 * FILE is defined as 11
	 */
	public static final short FILE = 11;

	/**
	 * DIRECTORY is defined as 12
	 */
	public static final short DIRECTORY = 12;

	/**
	 * This indicates a default format type of "Currency"
	 */
	public static final String FORMAT_TYPE_CURRENCY = "Currency";

	/**
	 * This indicates a default format type of "Date"
	 */
	public static final String FORMAT_TYPE_DATE = "Date";

	/**
	 * This indicates a default format type of "Percentage"
	 */
	public static final String FORMAT_TYPE_PERCENTAGE = "Percentage";

	public static final String FORMAT_TYPE_PHONE = "Phone";

	public static final String FORMAT_TYPE_UNFORMAT_PHONE = "UnPhone";

	/**
	 * This is the default currency format
	 */
	private static final NumberFormat currencyFormat = NumberFormat
			.getCurrencyInstance();

	/**
	 * This is the default Date format
	 */
	private static final DateFormat dateFormat = DateFormat.getDateInstance();

	/**
	 * This is the default percentage format
	 */
	private static final NumberFormat percentageFormat = NumberFormat
			.getPercentInstance();

	/**
	 * This holds the date value of this object.
	 */
	protected Calendar dateValue;

	/**
	 * This is metadata that describes this Value object. In general, UIs can use
	 * this to store information on how to display the Value object.
	 */
	protected java.util.Map<String, Object> metaData = new java.util.HashMap<String, Object>();

	/**
	 * This holds the generic object value of this object.
	 */
	protected Object objectValue;

	/**
	 * This holds the string value of this object.
	 */
	protected String stringValue;

	// MEMBER VARIABLES

	/**
	 * This holds the boolean value of this object.
	 */
	protected boolean booleanValue;

	/**
	 * This holds the char value of this object.
	 */
	protected char charValue;

	/**
	 * This holds the double value of this object.
	 */
	protected double doubleValue;

	/**
	 * This holds the int value of this object.
	 */
	protected int intValue;

	/**
	 * This holds the long value of this object.
	 */
	protected long longValue;

	/**
	 * This defines what the current type of this object is.
	 */
	protected short currentType;

	/**
	 * This holds the file value of this object;
	 */
	protected File fileValue;

	// Static (helper) methods
	public static boolean getBooleanValue(Boolean aBoolean) {
		if (aBoolean == null) {
			return false;
		}

		return aBoolean.booleanValue();
	}

	/**
	 * setBooleanValue sets the value of the booleanValue member variable. It
	 * also sets the currentType to BOOLEAN.
	 *
	 * @param aBooleanValue the new value of the member variable.
	 */
	public void setBooleanValue(boolean aBooleanValue) {
		this.booleanValue = aBooleanValue;
		this.setCurrentType(Value.BOOLEAN);

		return;
	}

	// READ METHODS

	/**
	 * This method returns the boolean value member variable; or, if the current
	 * type is not a boolean, it takes the string value of the current type and
	 * return the boolean value of that.
	 *
	 * @return The boolean value of the object
	 */
	public boolean getBooleanValue() {
		if (this.getCurrentType() != BOOLEAN) {
			Boolean aBoolean = Boolean.valueOf(this.valueAsString());

			return aBoolean.booleanValue();
		}

		return booleanValue;
	}

	/**
	 * setCharValue sets the value of the charValue member variable. It also sets
	 * the currentType to CHARACTER.
	 *
	 * @param aCharValue the new value of the member variable.
	 */
	public void setCharValue(char aCharValue) {
		this.charValue = aCharValue;
		this.setCurrentType(Value.CHARACTER);

		return;
	}

	/**
	 * This method returns the charValue member variable
	 *
	 * @return the charValue member variable
	 */
	public char getCharValue() {
		return charValue;
	}

	/**
	 * setCurrentType sets the value of the currentType member variable.
	 *
	 * @param aCurrentType the new value of the member variable.
	 */
	public void setCurrentType(short aCurrentType) {
		this.currentType = aCurrentType;
	}

	/**
	 * This method returns the currentType member variable
	 *
	 * @return the currentType member variable
	 */
	public short getCurrentType() {
		return currentType;
	}

	/**
	 * setDateValue sets the value of the dateValue member variable. It also sets
	 * the currentType to DATE.
	 *
	 * @param aDateValue the new value of the member variable.
	 */
	public void setDateValue(Calendar aDateValue) {
		this.dateValue = aDateValue;
		this.setCurrentType(Value.DATE);
	}

	/**
	 * This method returns the dateValue member variable; of, if the currenty
	 * type is not a date, it takes the string value of the current type and
	 * translates that to a date.
	 *
	 * @return the dateValue member variable
	 */
	public Calendar getDateValue() {
		if (this.getCurrentType() != DATE) {
			String aString = this.valueAsString();

			java.text.DateFormat defaultFormat = DateFormat.getDateInstance();

			try {
				Date aDate = defaultFormat.parse(aString);
				Calendar aCalendar = Calendar.getInstance();
				aCalendar.setTime(aDate);

				return aCalendar;
			} catch (Exception e) {
				java.util.Calendar aDate = this.parseDateString(aString);

				return aDate;
			}
		}

		return dateValue;
	}

	/**
	 * setDoubleValue sets the value of the doubleValue member variable. It also
	 * sets the currentType to DOUBLE.
	 *
	 * @param aDoubleValue the new value of the member variable.
	 */
	public void setDoubleValue(double aDoubleValue) {
		this.doubleValue = aDoubleValue;
		this.setCurrentType(Value.DOUBLE);

		return;
	}

	/**
	 * This method returns the double value member variable; or, if the current
	 * type is not a double, it takes the string value of the current type and
	 * return the double value of that. If the conversion fails, it returns 0.0
	 *
	 * @return The double value of the object
	 */
	public double getDoubleValue() {
		if (this.getCurrentType() != DOUBLE) {
			Double aDouble;

			String aValue = this.valueAsString();

			if (aValue == null) {
				return 0.0;
			}

			try {
				aDouble = Double.valueOf(this.valueAsString());

				return aDouble.doubleValue();
			} catch (NumberFormatException e) {
				return 0.0;
			}
		}

		return doubleValue;
	}

	/**
	 * This method determines if one Value object is equal to another. Note that
	 * this is not an override of .equals()! Thus, aValue.equals(anotherValue)
	 * may not return the same result as aValue.isEqualTo(anotherValue). The
	 * reasons for this are that Value objects are designed to be exceedingly
	 * volatile and any implemetation other than the default for .hashCode()
	 * would result in a hashCode that changes frequently. Thus, .hashCode is not
	 * overridden and .equals() therefore cannot be.
	 * 
	 * <p>
	 * Two values are considered equal if their currentTypes match and if their
	 * values for that type also match.
	 * </p>
	 *
	 * @param anotherValue The value to compare against.
	 *
	 * @return Whether the two values are equals.
	 */
	public boolean isEqualTo(Value anotherValue) {
		if (anotherValue.getCurrentType() != this.getCurrentType()) {
			return false;
		}

		switch (this.getCurrentType()) {
		case INTEGER:

			if (this.getIntValue() == anotherValue.getIntValue()) {
				return true;
			} else {
				return false;
			}

		case LONG:

			if (this.getLongValue() == anotherValue.getLongValue()) {
				return true;
			} else {
				return false;
			}

		case STRING:

			if (this.getStringValue().equals(anotherValue.getStringValue())) {
				return true;
			} else {
				return false;
			}

		case CHARACTER:

			if (this.getCharValue() == anotherValue.getCharValue()) {
				return true;
			} else {
				return false;
			}

		case BOOLEAN:

			if (this.getBooleanValue() && anotherValue.getBooleanValue()) {
				return true;
			} else if (!this.getBooleanValue()
					&& !anotherValue.getBooleanValue()) {
				return true;
			} else {
				return false;
			}

		case DOUBLE:

			if (this.getDoubleValue() == anotherValue.getDoubleValue()) {
				return true;
			}

			return false;

		case DATE:

			if (this.getDateValue().equals(anotherValue.getDateValue())) {
				return true;
			}

			return false;

		default:
			return false;
		}
	}

	/**
	 * This method determines if one Value object is greater than another.
	 * 
	 * <p>
	 * A value is considered greater than another if their currentTypes match and
	 * if the value for this object is greater than the corresponsing value for
	 * that object.
	 * </p>
	 *
	 * @param anotherValue The value to compare against.
	 *
	 * @return Whether this value object is greater than the passed-in value
	 *         object..
	 */
	public boolean isGreaterThan(Value anotherValue) {
		if (anotherValue.getCurrentType() != this.getCurrentType()) {
			return false;
		}

		switch (this.getCurrentType()) {
		case INTEGER:

			if (this.getIntValue() > anotherValue.getIntValue()) {
				return true;
			} else {
				return false;
			}

		case LONG:

			if (this.getLongValue() > anotherValue.getLongValue()) {
				return true;
			} else {
				return false;
			}

		case STRING:

			if (this.getStringValue().compareTo(anotherValue.getStringValue()) > 0) {
				return true;
			} else {
				return false;
			}

		case CHARACTER:

			if (this.getCharValue() > anotherValue.getCharValue()) {
				return true;
			} else {
				return false;
			}

		case DOUBLE:

			if (this.getDoubleValue() > anotherValue.getDoubleValue()) {
				return true;
			}

			return false;

		case DATE:

			if (this.getDateValue().after(anotherValue.getDateValue())) {
				return true;
			}

			return false;

		default:
			return false;
		}
	}

	/**
	 * This method determines if one Value object is greater than or is equal to
	 * another. See isGreaterThan and isEqualTo for more details.
	 *
	 * @param anotherValue The value to compare against.
	 *
	 * @return Whether this value object is greater than or equal to the
	 *         passed-in value object..
	 */
	public boolean isGreaterThanOrEqualTo(Value anotherValue) {
		if (this.isGreaterThan(anotherValue) || this.isEqualTo(anotherValue)) {
			return true;
		}

		return false;
	}

	/**
	 * setIntValue sets the value of the intValue member variable. It also sets
	 * the currentType to INTEGER.
	 *
	 * @param aIntValue the new value of the member variable.
	 */
	public void setIntValue(int aIntValue) {
		this.intValue = aIntValue;
		this.setCurrentType(Value.INTEGER);

		return;
	}

	/**
	 * This method returns the int value member variable; or, if the current type
	 * is not a int, it takes the string value of the current type and return the
	 * int value of that. If the conversion fails, it returns 0
	 *
	 * @return The int value of the object
	 */
	public int getIntValue() {
		if (this.getCurrentType() != INTEGER) {
			Integer anInt;

			try {
				String aValue = this.valueAsString();
				anInt = Integer.valueOf(aValue);

				return anInt.intValue();
			} catch (NumberFormatException e) {
				return 0;
			}
		}

		return intValue;
	}

	/**
	 * This method determines if one Value object is less than another.
	 * 
	 * <p>
	 * A value is considered less than another if their currentTypes match and if
	 * the value for this object is less than the corresponsing value for that
	 * object.
	 * </p>
	 *
	 * @param anotherValue The value to compare against.
	 *
	 * @return Whether this value object is less than the passed-in value
	 *         object..
	 */
	public boolean isLessThan(Value anotherValue) {
		if (anotherValue.getCurrentType() != this.getCurrentType()) {
			return false;
		}

		switch (this.getCurrentType()) {
		case INTEGER:

			if (this.getIntValue() < anotherValue.getIntValue()) {
				return true;
			} else {
				return false;
			}

		case LONG:

			if (this.getLongValue() < anotherValue.getLongValue()) {
				return true;
			} else {
				return false;
			}

		case STRING:

			if (this.getStringValue().compareTo(anotherValue.getStringValue()) < 0) {
				return true;
			} else {
				return false;
			}

		case CHARACTER:

			if (this.getCharValue() < anotherValue.getCharValue()) {
				return true;
			} else {
				return false;
			}

		case DOUBLE:

			if (this.getDoubleValue() < anotherValue.getDoubleValue()) {
				return true;
			}

			return false;

		case DATE:

			if (this.getDateValue().before(anotherValue.getDateValue())) {
				return true;
			}

			return false;

		default:
			return false;
		}
	}

	/**
	 * This method determines if one Value object is less than or is equal to
	 * another. See isLessThan and isEqualTo for more details.
	 *
	 * @param anotherValue The value to compare against.
	 *
	 * @return Whether this value object is less than or equal to the passed-in
	 *         value object.
	 */
	public boolean isLessThanOrEqualTo(Value anotherValue) {
		if (this.isLessThan(anotherValue) || this.isEqualTo(anotherValue)) {
			return true;
		}

		return false;
	}

	/**
	 * setLongValue sets the value of the longValue member variable. It also sets
	 * the currentType to LONG.
	 *
	 * @param aLongValue the new value of the member variable.
	 */
	public void setLongValue(long aLongValue) {
		this.longValue = aLongValue;
		this.setCurrentType(Value.LONG);

		return;
	}

	/**
	 * This method returns the long value member variable; or, if the current
	 * type is not a long, it takes the string value of the current type and
	 * return the long value of that. If the conversion fails, it returns 0L
	 *
	 * @return The long long of the object
	 */
	public long getLongValue() {
		if (this.getCurrentType() != LONG) {
			Long aLong;

			try {
				aLong = Long.valueOf(this.valueAsString());

				return aLong.longValue();
			} catch (NumberFormatException e) {
				return 0L;
			}
		}

		return longValue;
	}

	/**
	 * DOCUMENT ME!
	 *
	 * @param attributeName DOCUMENT ME!
	 * @param attributeValue DOCUMENT ME!
	 */
	public void setMetaAttribute(String attributeName, Object attributeValue) {
		metaData.put(attributeName, attributeValue);

		return;
	}

	/**
	 * DOCUMENT ME!
	 *
	 * @param attributeName DOCUMENT ME!
	 *
	 * @return DOCUMENT ME!
	 */
	public Object getMetaAttribute(String attributeName) {
		return metaData.get(attributeName);
	}

	/**
	 * setMetaData assigns the value of the metaData member variable.
	 *
	 * @param aMetaData the new value of the metaData member variable.
	 */
	public void setMetaData(java.util.Map<String, Object> aMetaData) {
		this.metaData = aMetaData;

		return;
	}

	/**
	 * getMetaData returns the value of the metaData member variable.
	 *
	 * @return the value of the metaData member variable.
	 */
	public java.util.Map<String, Object> getMetaData() {
		return metaData;
	}

	/**
	 * Returns the value of the objectValue member variable.
	 *
	 * @return the value of the objectValue member variable.
	 */
	public Object getObjectValue() {
		if ((objectValue == null) && (this.currentType != Value.OBJECT)) {
			switch (this.currentType) {
			case Value.INTEGER: {
				objectValue = Integer.valueOf(this.intValue);
				break;
			}

			case Value.STRING: {
				objectValue = this.stringValue;

				break;
			}

			case Value.CHARACTER: {
				objectValue = Character.valueOf(this.charValue);

				break;
			}

			case Value.DOUBLE: {
				objectValue = Double.valueOf(this.doubleValue);

				break;
			}

			case Value.BOOLEAN: {
				objectValue = Boolean.valueOf(this.booleanValue);

				break;
			}

			case Value.DATE: {
				objectValue = this.dateValue;

				break;
			}

			case Value.LONG: {
				objectValue = Long.valueOf(this.longValue);

				break;
			}

			case Value.FILE:
			case Value.DIRECTORY: {
				objectValue = this.fileValue;
				break;
			}

			default:
			case Value.OBJECT:
				break;
			}
		}

		return objectValue;
	}

	/**
	 * setStringValue sets the value of the stringValue member variable. It also
	 * sets the currentType to STRING.
	 *
	 * @param aStringValue the new value of the member variable.
	 */
	public void setStringValue(String aStringValue) {
		this.stringValue = aStringValue;
		this.setCurrentType(Value.STRING);
	}

	/**
	 * This method returns the stringValue member variable
	 *
	 * @return the stringValue member variable
	 */
	public String getStringValue() {
		return stringValue;
	}

	/**
	 * setValue takes an object parameter and, based on the runtime type of the
	 * object, sets the appropraite value. Wrapper classes set the corresponding
	 * value, and Dates and Calendars set the date value. A string will, of
	 * course, set the string value. A null value will set the string value to
	 * null and will be considered a string. Any other value will be set as an
	 * object value.
	 *
	 * @param anObject the new value of the member variable.
	 */
	public void setValue(java.lang.Object anObject) {
		objectValue = anObject;

		if (anObject == null) {
			this.setStringValue(null);
		} else if (java.lang.Integer.class.isInstance(anObject)) {
			java.lang.Integer anInteger = (java.lang.Integer) anObject;
			this.setIntValue(anInteger.intValue());
		} else if (java.lang.Double.class.isInstance(anObject)) {
			java.lang.Double aDouble = (java.lang.Double) anObject;
			this.setDoubleValue(aDouble.doubleValue());
		} else if (java.math.BigDecimal.class.isInstance(anObject)) {
			java.math.BigDecimal aDecimal = (java.math.BigDecimal) anObject;
			this.setDoubleValue(aDecimal.doubleValue());
		} else if (java.lang.Character.class.isInstance(anObject)) {
			java.lang.Character aChar = (java.lang.Character) anObject;
			this.setCharValue(aChar.charValue());
		} else if (java.lang.Boolean.class.isInstance(anObject)) {
			java.lang.Boolean aBool = (java.lang.Boolean) anObject;
			this.setBooleanValue(aBool.booleanValue());
		} else if (java.lang.Long.class.isInstance(anObject)) {
			java.lang.Long aLong = (java.lang.Long) anObject;
			this.setLongValue(aLong.longValue());
		} else if (java.util.Date.class.isInstance(anObject)) {
			java.util.Date aDate = (java.util.Date) anObject;
			java.util.Calendar aCalendar = java.util.Calendar.getInstance();

			aCalendar.setTime(aDate);
			this.setDateValue(aCalendar);
		} else if (java.util.Calendar.class.isInstance(anObject)) {
			java.util.Calendar aCalendar = (java.util.Calendar) anObject;
			this.setDateValue(aCalendar);
		} else if (java.io.File.class.isInstance(anObject)) {
			java.io.File aFile = (java.io.File) anObject;
			this.setFileValue(aFile);
		} else if (java.lang.String.class.isInstance(anObject)) {
			String aString = (String) anObject;
			this.setStringValue(aString);
		} else {
			objectValue = anObject;
			this.currentType = OBJECT;
		}

		return;
	}

	/**
	 * This will translate the current value of this Value object to an object of
	 * the specified type. The type must be one of String, java.lang.Integer,
	 * java.lang.Double, java.math.BigDecimal, java.lang.Character,
	 * java.lang.Boolean, java.lang.Long, java.util.Date, java.sql.Date,
	 * java.sql.Timestamp, or java.util.Calendar. If it is none of these, then
	 * the result will simply return the objectValue.
	 *
	 * @param resultClass The class of object to return.
	 *
	 * @return The value as the specified class.
	 *
	 * @throws NumberFormatException If this object cannot be formatted as a
	 *            number.
	 */
	public Object getValueAs(java.lang.Class<?> resultClass)
			throws NumberFormatException {
		return this.getValueAs(resultClass, null);
	}

	/**
	 * This will translate the current value of this Value object to an object of
	 * the specified type. The type must be one of String, java.lang.Integer,
	 * java.lang.Double, java.math.BigDecimal, java.lang.Character,
	 * java.lang.Boolean, java.lang.Long, java.util.Date, java.sql.Date,
	 * java.sql.Timestamp, java.util.Calendar, of Object[]. If it is none of
	 * these, then the result will simply return the objectValue.
	 *
	 * @param resultClass The class of object to return.
	 * @param format the format string to use. This should be one of:<br>
	 *           Value.FORMAT_TYPE_CURRENCY, Value.FORMAT_TYPE_PERCENTAGE, or a
	 *           valid SimpleDateFormat format.
	 *
	 * @return The value as the specified class.
	 *
	 * @throws NumberFormatException If this object cannot be formatted as a
	 *            number.
	 */
	public Object getValueAs(java.lang.Class<?> resultClass, String format)
			throws NumberFormatException {
		return this.getValueAs(resultClass, format, null);
	}

	/**
	 * This will translate the current value of this Value object to an object of
	 * the specified type. The type must be one of String, java.lang.Integer,
	 * java.lang.Double, java.math.BigDecimal, java.lang.Character,
	 * java.lang.Boolean, java.lang.Long, java.util.Date, java.sql.Date,
	 * java.sql.Timestamp, java.util.Calendar, java.io.File, or Object[]. If it
	 * is none of these, then the result will simply return the objectValue.
	 *
	 * @param resultClass The class of object to return.
	 * @param format the format string to use. This should be one of:<br>
	 *           Value.FORMAT_TYPE_CURRENCY, Value.FORMAT_TYPE_PERCENTAGE, or a
	 *           valid SimpleDateFormat format.
	 * @param separator DOCUMENT ME!
	 *
	 * @return The value as the specified class.
	 *
	 * @throws NumberFormatException If this object cannot be formatted as a
	 *            number.
	 */
	public Object getValueAs(java.lang.Class<?> resultClass, String format,
			String separator) throws NumberFormatException {
		// First, check to see if the requested class is one of the supported
		// classes.
		Class<?>[] classesArray = new Class[] {
					java.lang.String.class, java.lang.Integer.class,
					java.lang.Double.class, java.math.BigDecimal.class,
					java.lang.Character.class, java.lang.Boolean.class,
					java.lang.Long.class, java.util.Date.class,
					java.sql.Date.class, java.sql.Timestamp.class,
					java.util.Calendar.class, Object[].class,
					java.io.File.class
		};
		java.util.List<Class<?>> supportedClasses = java.util.Arrays.asList(classesArray);

		if (supportedClasses.indexOf(resultClass) < 0) {
			return this.getObjectValue();
		}

		Number aNumber = null;

		if (this.getObjectValue() instanceof Number) {
			aNumber = (Number) this.getObjectValue();
		}

		java.lang.Object result = null;

		String aValueAsString = this.getValueAsString(format, separator);

		if (java.lang.String.class == resultClass) {
			return aValueAsString;
		}

		if ((aValueAsString == null) || "".equals(aValueAsString)) {
			return null;
		}

		if (java.lang.Integer.class == resultClass) {
			if (aNumber != null) {
				result = java.lang.Integer.valueOf(aNumber.intValue());
			} else {
				result = java.lang.Integer.valueOf(aValueAsString);
			}
		} else if ((java.lang.Double.class == resultClass)
				|| (java.math.BigDecimal.class == resultClass)) {
			if (aNumber != null) {
				if (java.math.BigDecimal.class == resultClass) {
					result = new BigDecimal(aNumber.doubleValue());
				} else {
					result = Double.valueOf(aNumber.doubleValue());
				}
			} else if (format != null) {
				try {
					NumberFormat aFormat = null;

					if (Value.FORMAT_TYPE_CURRENCY.equals(format)) {
						aFormat = Value.currencyFormat;
					} else if (Value.FORMAT_TYPE_PERCENTAGE.equals(format)) {
						aFormat = Value.percentageFormat;
					} else {
						aFormat = new DecimalFormat(format);
					}

					Number tempResult = aFormat.parse(aValueAsString);

					if (java.math.BigDecimal.class == resultClass) {
						result = new java.math.BigDecimal(tempResult
								.doubleValue());
					} else {
						result = tempResult;
					}
				} catch (Exception e) {
					if (java.math.BigDecimal.class == resultClass) {
						result = new java.math.BigDecimal(aValueAsString);
					} else {
						result = java.lang.Double.valueOf(aValueAsString);
					}
				}
			} else {
				if (java.math.BigDecimal.class == resultClass) {
					result = new java.math.BigDecimal(aValueAsString);
				} else {
					result = java.lang.Double.valueOf(aValueAsString);
				}
			}
		} else if (java.lang.Character.class == resultClass) {
			result = java.lang.Character.valueOf(aValueAsString.charAt(0));
		} else if (java.lang.Boolean.class == resultClass) {
			result = java.lang.Boolean.valueOf(aValueAsString);
		} else if (java.lang.Long.class == resultClass) {
			if (aNumber != null) {
				result = Long.valueOf(aNumber.longValue());
			} else {
				result = java.lang.Long.valueOf(aValueAsString);
			}
		} else if (java.util.Date.class == resultClass) {
			if (format != null) {
				try {
					java.text.DateFormat aFormat = new java.text.SimpleDateFormat(format);
					result = aFormat.parse(aValueAsString);
				} catch (Exception e) {
					e.printStackTrace();
					result = this.getDateValue().getTime();
				}
			} else {
				result = this.getDateValue().getTime();
			}
		} else if (java.sql.Date.class == resultClass) {
			if (format != null) {
				try {
					java.text.DateFormat aFormat = new java.text.SimpleDateFormat(format);
					result = aFormat.parse(aValueAsString);
					result = new java.sql.Date(((java.util.Date) result)
							.getTime());
				} catch (java.text.ParseException e) {
					result = new java.sql.Date(this.getDateValue().getTime()
							.getTime());
				}
			} else {
				result = new java.sql.Date(this.getDateValue().getTime()
						.getTime());
			}
		} else if (java.sql.Timestamp.class == resultClass) {
			if (format != null) {
				try {
					java.text.DateFormat aFormat = new java.text.SimpleDateFormat(format);
					result = aFormat.parse(aValueAsString);
					result = new java.sql.Timestamp(((java.util.Date) result)
							.getTime());
				} catch (Exception e) {
					e.printStackTrace();
					result = new java.sql.Timestamp(this.getDateValue().getTime()
							.getTime());
				}
			} else {
				result = new java.sql.Timestamp(this.getDateValue().getTime()
						.getTime());
			}
		} else if (java.util.Calendar.class == resultClass) {
			if (format != null) {
				try {
					java.text.DateFormat aFormat = new java.text.SimpleDateFormat(format);
					java.util.Date aDate = aFormat.parse(aValueAsString);
					Calendar aCalendar = Calendar.getInstance();
					aCalendar.setTime(aDate);
					result = aCalendar;
				} catch (Exception e) {
					e.printStackTrace();
					result = this.getDateValue();
				}
			} else {
				result = this.getDateValue();
			}
		} else if (Object[].class.isAssignableFrom(resultClass)) {
			if (objectValue instanceof Object[]) {
				result = objectValue;
			} else {
				if (this.getCurrentType() == Value.STRING) {
					String asString = this.valueAsString();

					if ((separator != null) && (asString != null)
							&& (asString.indexOf(separator) >= 0)) {
						result = asString.split(separator);
					} else {
						result = new String[] { asString };
					}
				} else {
					result = new Object[] { this.getObjectValue() };
				}
			}
		} else if (java.io.File.class == resultClass) {
			result = this.getFileValue();
		} else {
			result = objectValue;
		}

		return result;
	}

	/**
	 * This will translate the current value of this Value object to an object of
	 * the specified type. The type must be one of String, java.lang.Integer,
	 * java.lang.Double, java.math.BigDecimal, java.lang.Character,
	 * java.lang.Boolean, java.lang.Long, java.util.Date, java.sql.Date,
	 * java.sql.Timestamp, or java.util.Calendar. If it is none of these, then
	 * the result will simply return the objectValue.
	 *
	 * @param className The name of the class of object to return.
	 *
	 * @return The value as the specified class.
	 *
	 * @throws NumberFormatException If this object cannot be formatted as a
	 *            number.
	 * @throws ClassNotFoundException If the passed-in class name cannot be
	 *            found.
	 */
	public Object getValueAsClass(String className)
			throws NumberFormatException, ClassNotFoundException {
		if (className.equals("String")) {
			className = "java.lang.String";
		} else if (className.equals("int")) {
			className = "java.lang.Integer";
		} else if (className.equals("double")) {
			className = "java.lang.Double";
		} else if (className.equals("boolean")) {
			className = "java.lang.Boolean";
		} else if (className.equals("char")) {
			className = "java.lang.Character";
		} else if (className.equals("long")) {
			className = "java.lang.Long";
		}

		Class<?> resultClass = Class.forName(className);

		return this.getValueAs(resultClass, null);
	}

	/**
	 * This will translate the current value of this Value object to a String.
	 * Generally this is accomplished by writing the current value to a string;
	 * dates are assigned a default format of mm/dd/yyyy; other objects have
	 * .toString called on them.
	 *
	 * @param format the format string to use. This should be one of:<br>
	 *           Value.FORMAT_TYPE_CURRENCY, Value.FORMAT_TYPE_PERCENTAGE, or a
	 *           valid SimpleDateFormat format.
	 *
	 * @return The value as a String.
	 *
	 * @throws NumberFormatException If this object cannot be formatted as a
	 *            number.
	 */
	public String getValueAsString(String format) throws NumberFormatException {
		return this.getValueAsString(format, null);
	}

	/**
	 * This will translate the current value of this Value object to a String.
	 * Generally this is accomplished by writing the current value to a string;
	 * dates are assigned a default format of mm/dd/yyyy; other objects have
	 * .toString called on them.
	 *
	 * @param format the format string to use. This should be one of:<br>
	 *           Value.FORMAT_TYPE_CURRENCY, Value.FORMAT_TYPE_PERCENTAGE, or a
	 *           valid SimpleDateFormat format.
	 * @param separator DOCUMENT ME!
	 *
	 * @return The value as a String.
	 *
	 * @throws NumberFormatException If this object cannot be formatted as a
	 *            number.
	 */
	public String getValueAsString(String format, String separator)
			throws NumberFormatException {
		String returnString = "";

		switch (this.getCurrentType()) {
		case INTEGER:
			returnString += this.getIntValue();

			break;

		case LONG:
			returnString += this.getLongValue();

			break;

		case CHARACTER:
			returnString += this.getCharValue();

			break;

		case STRING:

			if (this.getStringValue() != null) {
				returnString += this.getStringValue();
			} else {
				returnString = null;
			}
			if (Value.FORMAT_TYPE_PHONE.equals(format)) {
				returnString = (String) this.formatPhoneNumber(returnString, false);
			} else if (FORMAT_TYPE_UNFORMAT_PHONE.equals(format)) {
				returnString = (String) this.formatPhoneNumber(returnString, true);
			}

			break;

		case DOUBLE: {
			if (format != null) {
				NumberFormat aFormat = null;

				if (Value.FORMAT_TYPE_CURRENCY.equals(format)) {
					aFormat = Value.currencyFormat;
				} else if (Value.FORMAT_TYPE_PERCENTAGE.equals(format)) {
					aFormat = Value.percentageFormat;
				} else {
					aFormat = new DecimalFormat(format);
				}

				returnString = aFormat.format(this.getDoubleValue());
			} else {
				returnString = "" + this.getDoubleValue();
			}
		}

			break;

		case BOOLEAN:

			if (this.getBooleanValue()) {
				returnString += "true";
			} else {
				returnString += "false";
			}

			break;

		// Dates default to the default format
		case DATE:

			if (this.getDateValue() != null) {
				DateFormat aDateFormat;

				if (format != null) {
					aDateFormat = new java.text.SimpleDateFormat(format);
				} else {
					aDateFormat = Value.dateFormat;
				}

				try {
					returnString = aDateFormat.format(this.getDateValue()
							.getTime());
				} catch (Exception e) {
					System.out.println(e.toString());
					System.out.println("Date value is: "
							+ this.getDateValue());
					System.out.println("Class is: "
							+ this.getDateValue().getClass().getName());
					e.printStackTrace();

					returnString += (""
							+ (dateValue.get(Calendar.MONTH) + 1));
					returnString += ("/");
					returnString += ("" + dateValue.get(Calendar.DATE));
					returnString += ("/");
					returnString += ("" + dateValue.get(Calendar.YEAR));
					returnString += (" ");
					returnString += ("" + dateValue.get(Calendar.HOUR));
					returnString += (":");
					returnString += ("" + dateValue.get(Calendar.MINUTE));
					returnString += (":");
					returnString += ("" + dateValue.get(Calendar.SECOND));
				}
			}

			break;

		case FILE:
		case DIRECTORY:
			if (this.getFileValue() != null) {
				returnString = this.getFileValue().getAbsolutePath();
			} else {
				returnString = null;
			}
			break;

		case OBJECT:

			if (objectValue instanceof Object[]) {
				Object[] anArray = (Object[]) objectValue;
				Value aValue = new Value();
				StringBuffer aBuffer = new StringBuffer();

				for (int index = 0; index < anArray.length; index++) {
					aValue.setValue(anArray[index]);
					aBuffer.append(aValue.getValueAsString(format));

					if (index < (anArray.length - 1)) {
						if (separator == null) {
							separator = ";";
						}

						aBuffer.append(separator);
					}
				}

				returnString = aBuffer.toString();
			} else {
				returnString = objectValue.toString();
			}

			break;

		default:
			break;
		}

		return returnString;
	}

	/**
	 * This method allows for the parsing of free-form dates, so long as they
	 * fall in the general format of mmddyy[yy]. That is, the specific separators
	 * between components do not matter; 08-15-2004 will be parsed the same as
	 * 08/15/2004, 081504, 8/15-2004, 8hghg15hghgh04, etc.
	 * 
	 * <p>
	 * Times can also be passed in (make sure that the time is separated from the
	 * year by a non-digit character if a two-digit year is used).
	 * </p>
	 *
	 * @param aDateString The String to parse
	 *
	 * @return The resulting date.
	 */
	public Calendar parseDateString(String aDateString) {
		if (aDateString == null) {
			return null;
		}
		Value currentInt = new Value();

		int year = 1;
		int month = 1;
		int day = 1;
		int hour = 0;
		int minute = 0;
		int second = 0;

		int stringPosition = 0;
		int length = aDateString.length();
		int currentPosition = 0;
		boolean adjustCentury = false;

		while (stringPosition < length) {
			stringPosition += this.getNextNumberFromStringAtPosition(aDateString,
					stringPosition, currentInt);
			boolean shouldBreak = false;

			switch (currentPosition) {
			default:
				shouldBreak = true;

				break;

			case 0:
				month = currentInt.getIntValue();

				break;

			case 1:
				day = currentInt.getIntValue();

				break;

			case 2:
				year = currentInt.getIntValue();
				adjustCentury = true;

				if (stringPosition < length) {
					if ((aDateString.charAt(stringPosition) >= '0')
							&& (aDateString.charAt(stringPosition) <= '9')) {
						stringPosition += this.getLastOfYear(aDateString,
								stringPosition, year, currentInt);
						year = currentInt.getIntValue();
						adjustCentury = false;
					}
				}

				break;

			case 3:
				hour = currentInt.getIntValue();

				break;

			case 4:
				minute = currentInt.getIntValue();

				break;

			case 5:
				second = currentInt.getIntValue();

				break;
			}

			++currentPosition;

			if (shouldBreak) {
				break;
			}
		}

		if (adjustCentury) {
			Calendar today = Calendar.getInstance();
			int thisYear = today.get(Calendar.YEAR);
			int startYear = (thisYear - 79) % 100;
			int century = thisYear - (thisYear % 100);
			if (year >= startYear) {
				century -= 100;
			}
			year = year + century;
		}

		Calendar aDate = Calendar.getInstance();
		aDate.clear();

		// Have to set to month -1 because months are zero indexed
		aDate.set(year, (month - 1), day, hour, minute, second);

		return aDate;
	}

	/**
	 * This will translate the current value of this Value object to a String.
	 * Generally this is accomplished by writing the current value to a string;
	 * dates are assigned a default format of mm/dd/yyyy; other objects have
	 * .toString called on them.
	 *
	 * @return The value as a String.
	 */
	public String valueAsString() {
		return this.getValueAsString(null);
	}

	/**
	 * This method is used in date parsing. It will take a string and a position
	 * and the current year value that was parsed from that string. It will the
	 * nlook to see if there are any additional digits that immediately follow
	 * the current position; if so, it will add up to two of them to the year.
	 * Thus, the string 090812 will have as its year 12, but 0908123 will have
	 * 123 as its year and 09081234 will have 1234 as its year. (See
	 * parseDateString for more information on free-form date parsing, and note
	 * that 090812 would eventually be translated as the year 2012). Note that
	 * this method actually returns the number of characters parsed, the
	 * resulting year is actually returned as an output parameter.
	 *
	 * @param aString The string to parse.
	 * @param aPosition The position in the string from which to start parsing.
	 * @param year The current year that has been parsed.
	 * @param currentInt OUTPUT PARAMETER - the resulting year.
	 *
	 * @return The number of characters parsed.
	 */
	private int getLastOfYear(String aString, int aPosition, int year,
			Value currentInt) {
		int count = 0;
		int length = aString.length();
		int index = aPosition;

		int charA = -1;

		while (index < length) {
			charA = aString.charAt(index);
			++index;
			++count;

			if ((charA >= '0') && (charA <= '9')) {
				break;
			}

			charA = -1;
		}

		if (charA == -1) {
			currentInt.setIntValue(0);

			return length;
		}

		int result = year * 10;
		result += (int) (charA - '0');

		if (index < length) {
			int charB = (char) aString.charAt(index);

			if ((charB >= '0') && (charB <= '9')) {
				++count;
				result *= 10;
				result += (int) (charB - '0');
			}
		}

		currentInt.setIntValue(result);

		return count;
	}

	/**
	 * This method returns the next set of numbers from a string according to the
	 * folowing rules:<br>
	 * The parsing starts the the specified point in the string and proceeds
	 * until it finds a digit.<br>
	 * The parsing will read two digits, provided that they are not separated by
	 * any non-digit characters.<br>
	 * The parsing will end when either two digits have been read or a non-digit
	 * character has been read.
	 * 
	 * <p>
	 * This is primarily useful in parsing free-form dates; i.e., dates that do
	 * not conform to a specific format. (See the parseDateString method for more
	 * info). The string IMR78 will return 78, but IMR7L8 will return 7.
	 * (Assuming that parsing begins at index 0).
	 * </p>
	 * 
	 * <p>
	 * Note that this method actually returns how many characters of the string
	 * were parsed - the int return value is returned in one of the parameters.
	 * </p>
	 *
	 * @param aString The String to parse.
	 * @param aPosition The position in the string at which to start.
	 * @param returnInt OUTPUT PARAMETER - The resulting integer, wrapped in a
	 *           Value object.
	 *
	 * @return The number of characters parsed.
	 */
	private int getNextNumberFromStringAtPosition(String aString,
			int aPosition, Value returnInt) {
		StringBuffer aBuffer = new StringBuffer();

		int count = 0;
		int length = aString.length();
		int index = aPosition;

		int charA = -1;

		while (index < length) {
			charA = aString.charAt(index);
			++index;
			++count;

			if ((charA >= '0') && (charA <= '9')) {
				break;
			}

			charA = -1;
		}

		if (charA == -1) {
			returnInt.setIntValue(0);

			return length;
		}

		aBuffer.append((char) charA);

		if (index < length) {
			int charB = (char) aString.charAt(index);

			if ((charB >= '0') && (charB <= '9')) {
				++count;

				aBuffer.append((char) charB);
			}
		}

		Integer anInt;

		try {
			anInt = Integer.valueOf(aBuffer.toString());
		} catch (NumberFormatException e) {
			anInt = Integer.valueOf(0);
		}

		returnInt.setIntValue(anInt.intValue());

		return count;
	}

	public void setFileValue(java.io.File aFile) {
		this.setFileValueOnly(aFile);
		if (aFile != null && aFile.isDirectory()) {
			this.setCurrentType(DIRECTORY);
		} else {
			this.setCurrentType(FILE);
		}
	}

	private void setFileValueOnly(File aFile) {
		fileValue = aFile;
	}

	public File getFileValue() {
		if (currentType == DIRECTORY || currentType == FILE) {
			return fileValue;
		} else if (currentType == STRING) {
			File aFile = new File(this.getStringValue());
			return aFile;
		} else {
			return null;
		}
	}

	public void setValueFromString(String text) {
		switch (this.getCurrentType()) {
		case BOOLEAN:
			booleanValue = Boolean.valueOf(text).booleanValue();
			break;
		case CHARACTER:
			charValue = text.charAt(0);
			break;
		case DATE:
			this.dateValue = this.parseDateString(text);
			break;
		case DOUBLE:
			doubleValue = Double.parseDouble(text);
			break;
		case FILE:
		case DIRECTORY:
			fileValue = new java.io.File(text);
			break;
		case INTEGER:
			intValue = Integer.parseInt(text);
			break;
		case LONG:
			longValue = Long.parseLong(text);
		case OBJECT:
		default:
			break;
		case STRING:
			stringValue = text;
		}

	}

	private java.lang.Object formatPhoneNumber(java.lang.Object data,
			boolean unformat) {
		String digitString;
		StringBuffer aBuffer;
		int count;
		int index;
		char aChar;

		if (data == null) {
			return null;
		}

		digitString = this.digitStringFor((String) data);

		if (unformat) {
			return digitString;
		}

		else { // format
			aBuffer = new StringBuffer();
			count = digitString.length();

			for (index = 0; index < count; index++) {
				aChar = digitString.charAt(index);

				switch (index) {
				case 0:
					aBuffer.append('(');

					break;

				case 3:
					aBuffer.append(')');

					break;

				case 6:
					aBuffer.append('-');

					break;

				case 10:
					aBuffer.append('x');

					break;

				default:
					break;
				}

				aBuffer.append(aChar);
			}
			return aBuffer.toString();
		}
	}

	private String digitStringFor(String aString) {
		int index;
		int count;
		StringBuffer aBuffer;
		char aChar;

		count = aString.length();
		aBuffer = new StringBuffer();

		for (index = 0; index < count; index++) {
			aChar = aString.charAt(index);

			if (java.lang.Character.isDigit(aChar)) {
				aBuffer.append(aChar);
			}
		}

		return aBuffer.toString();
	}

}
