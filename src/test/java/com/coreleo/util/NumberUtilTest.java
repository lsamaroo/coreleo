package com.coreleo.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.text.DecimalFormat;

import org.junit.jupiter.api.Test;

class NumberUtilTest
{
	private static final Integer NULL_INTEGER = null;
	private static final Double NULL_DOUBLE = null;
	private static final Long NULL_LONG = null;
	private static final Float NULL_FLOAT = null;
	private static final BigDecimal NULL_BIG = null;
	private static final Number NULL_NUMBER = null;
	private static final Object NULL_OBJECT = null;

	@Test
	void powerOfTwo()
	{
		assertTrue(NumberUtil.isPowerTwo(1));
		assertTrue(NumberUtil.isPowerTwo(64));
		assertFalse(NumberUtil.isPowerTwo(0));
		assertFalse(NumberUtil.isPowerTwo(6));
	}

	@Test
	void binaryString()
	{
		assertEquals("0000", NumberUtil.toBinaryString(0, 4));
		assertEquals("0101", NumberUtil.toBinaryString(5, 4));
		assertEquals("1010", NumberUtil.toBinaryString(-6, 4));
	}

	@Test
	void inRange()
	{
		assertTrue(NumberUtil.inRange(5, 1, 10));
		assertTrue(NumberUtil.inRange(1, 1, 10));
		assertFalse(NumberUtil.inRange(11, 1, 10));
		assertTrue(NumberUtil.inRange(2.5f, 1f, 3f));
		assertFalse(NumberUtil.inRange(3.5f, 1f, 3f));
		assertTrue(NumberUtil.inRange(5L, 1L, 10L));
		assertFalse(NumberUtil.inRange(0L, 1L, 10L));
		assertTrue(NumberUtil.inRange(2.5d, 1d, 3d));
		assertFalse(NumberUtil.inRange(0.5d, 1d, 3d));
		assertTrue(NumberUtil.inRange(Integer.valueOf(5), Integer.valueOf(1), Integer.valueOf(10)));
		assertTrue(NumberUtil.inRange(Integer.valueOf(10), Integer.valueOf(1), Integer.valueOf(10)));
		assertFalse(NumberUtil.inRange(Integer.valueOf(11), Integer.valueOf(1), Integer.valueOf(10)));
		assertFalse(NumberUtil.inRange(NULL_NUMBER, Integer.valueOf(1), Integer.valueOf(10)));
		assertThrows(IllegalArgumentException.class,
				() -> NumberUtil.inRange(Long.valueOf(5), Integer.valueOf(1), Integer.valueOf(10)));
	}

	@Test
	void padSingleDigits()
	{
		assertEquals("05", NumberUtil.toStringPadSingleDigitsWithZeros(5, 2));
		assertEquals("-5".length() + 1, NumberUtil.toStringPadSingleDigitsWithZeros(-5, 2).length());
		assertEquals("0", NumberUtil.toStringPadSingleDigitsWithZeros(0, 2));
		assertEquals("12", NumberUtil.toStringPadSingleDigitsWithZeros(12, 2));
	}

	@Test
	void equalsAny()
	{
		assertTrue(NumberUtil.equalsAny(Integer.valueOf(2), Integer.valueOf(1), Integer.valueOf(2)));
		assertFalse(NumberUtil.equalsAny(Integer.valueOf(3), Integer.valueOf(1), Integer.valueOf(2)));
		assertFalse(NumberUtil.equalsAny(NULL_INTEGER, Integer.valueOf(1)));
		assertFalse(NumberUtil.equalsAny(Integer.valueOf(1), (Integer[]) null));
		assertTrue(NumberUtil.equalsAny((Number) Long.valueOf(2), (Number) Long.valueOf(1), (Number) Long.valueOf(2)));
		assertFalse(NumberUtil.equalsAny((Number) Long.valueOf(3), (Number) Long.valueOf(1)));
		assertFalse(NumberUtil.equalsAny(NULL_NUMBER, (Number) Long.valueOf(1)));
		assertFalse(NumberUtil.equalsAny((Number) Long.valueOf(1), (Number[]) null));
	}

	@SuppressWarnings("deprecation")
	@Test
	void equality()
	{
		assertTrue(NumberUtil.equals(1, 1));
		assertFalse(NumberUtil.equals(1, 2));
		assertTrue(NumberUtil.isEqual(1, 1));
		assertTrue(NumberUtil.equals(1.5d, 1.5d));
		assertTrue(NumberUtil.isEqual(1.5d, 1.5d));
		assertTrue(NumberUtil.equals(Integer.valueOf(2), Double.valueOf(2)));
		assertFalse(NumberUtil.equals(NULL_NUMBER, Double.valueOf(2)));
		assertFalse(NumberUtil.equals(Integer.valueOf(2), NULL_NUMBER));
		assertTrue(NumberUtil.isEqual(Integer.valueOf(2), Double.valueOf(2)));

		assertTrue(NumberUtil.equals((Object) "2", (Object) " 2.0 "));
		assertFalse(NumberUtil.equals((Object) "abc", (Object) "2"));
		assertFalse(NumberUtil.equals(NULL_OBJECT, (Object) "2"));
		assertFalse(NumberUtil.equals((Object) "2", NULL_OBJECT));
		assertTrue(NumberUtil.isEqual((Object) "2", (Object) "2"));

		assertTrue(NumberUtil.equals((Object) " 7", 7));
		assertFalse(NumberUtil.equals((Object) "7", 8));
		assertFalse(NumberUtil.equals((Object) "x", 8));
		assertFalse(NumberUtil.equals(NULL_OBJECT, 8));
		assertTrue(NumberUtil.isEqual((Object) "7", 7));

		assertTrue(NumberUtil.notEquals(1, 2));
		assertFalse(NumberUtil.notEquals(1, 1));
		assertTrue(NumberUtil.isNotEqual(1, 2));
		assertTrue(NumberUtil.notEquals((Object) "1", (Object) "2"));
		assertTrue(NumberUtil.isNotEqual((Object) "1", (Object) "2"));
		assertTrue(NumberUtil.notEquals((Object) "1", 2));
		assertTrue(NumberUtil.isNotEqual((Object) "1", 2));
	}

	@Test
	void signAndKindChecks()
	{
		assertTrue(NumberUtil.isPositiveInteger(1));
		assertFalse(NumberUtil.isPositiveInteger(0));
		assertTrue(NumberUtil.isPositiveInteger((Object) "3"));
		assertFalse(NumberUtil.isPositiveInteger((Object) "-3"));
		assertFalse(NumberUtil.isPositiveInteger((Object) "x"));
		assertFalse(NumberUtil.isPositiveInteger(NULL_OBJECT));

		assertTrue(NumberUtil.isNegativeInteger(-1));
		assertFalse(NumberUtil.isNegativeInteger(0));
		assertTrue(NumberUtil.isNegativeInteger((Object) "-3"));
		assertFalse(NumberUtil.isNegativeInteger((Object) "3"));
		assertFalse(NumberUtil.isNegativeInteger((Object) "x"));

		assertTrue(NumberUtil.isZero("0"));
		assertFalse(NumberUtil.isZero("1"));
		assertFalse(NumberUtil.isZero("x"));
		assertFalse(NumberUtil.isZero(null));

		assertTrue(NumberUtil.isInteger(Integer.valueOf(1)));
		assertTrue(NumberUtil.isInteger(" 12 "));
		assertFalse(NumberUtil.isInteger("1.5"));
		assertFalse(NumberUtil.isInteger(null));

		assertTrue(NumberUtil.isLong(Long.valueOf(1)));
		assertTrue(NumberUtil.isLong("12345678901"));
		assertFalse(NumberUtil.isLong("1.5"));
		assertFalse(NumberUtil.isLong(""));
		assertFalse(NumberUtil.isLong(null));

		assertTrue(NumberUtil.isDouble(Double.valueOf(1)));
		assertTrue(NumberUtil.isDouble("1.5"));
		assertFalse(NumberUtil.isDouble("abc"));
		assertFalse(NumberUtil.isDouble(null));

		assertTrue(NumberUtil.isFloat(Float.valueOf(1)));
		assertTrue(NumberUtil.isFloat("1.5"));
		assertFalse(NumberUtil.isFloat("abc"));
		assertFalse(NumberUtil.isFloat(null));
	}

	@SuppressWarnings("deprecation")
	@Test
	void equalsToAny()
	{
		final Number[] numbers = { Integer.valueOf(1), Double.valueOf(2) };
		final int[] ints = { 1, 2 };

		assertTrue(NumberUtil.equalsToAny(Long.valueOf(2), numbers));
		assertFalse(NumberUtil.equalsToAny(Long.valueOf(3), numbers));
		assertFalse(NumberUtil.equalsToAny(NULL_NUMBER, numbers));
		assertFalse(NumberUtil.equalsToAny(Long.valueOf(2), (Number[]) null));
		assertTrue(NumberUtil.isEqualToAny(Long.valueOf(2), numbers));

		assertTrue(NumberUtil.equalsToAny(2, numbers));
		assertFalse(NumberUtil.equalsToAny(5, numbers));
		assertTrue(NumberUtil.isEqualToAny(2, numbers));

		assertTrue(NumberUtil.equalsToAny(Long.valueOf(2), ints));
		assertFalse(NumberUtil.equalsToAny(Long.valueOf(3), ints));
		assertFalse(NumberUtil.equalsToAny(NULL_NUMBER, ints));
		assertFalse(NumberUtil.equalsToAny(Long.valueOf(2), (int[]) null));
		assertTrue(NumberUtil.isEqualToAny(Long.valueOf(2), ints));

		assertTrue(NumberUtil.equalsToAny(2, ints));
		assertFalse(NumberUtil.equalsToAny(3, ints));
		assertFalse(NumberUtil.equalsToAny(3, (int[]) null));
		assertTrue(NumberUtil.isEqualToAny(2, ints));
	}

	@Test
	void integers()
	{
		assertEquals(5, NumberUtil.toInteger(Integer.valueOf(5)));
		assertEquals(5, NumberUtil.toInteger(Double.valueOf(5.9)));
		assertThrows(NumberFormatException.class, () -> NumberUtil.toInteger(NULL_NUMBER));
		assertEquals(5, NumberUtil.toInteger((Object) " 5 "));
		assertThrows(NumberFormatException.class, () -> NumberUtil.toInteger((Object) "x"));
		assertThrows(NumberFormatException.class, () -> NumberUtil.toInteger(NULL_OBJECT));

		assertEquals(7, NumberUtil.toInteger((Object) "7", 1));
		assertEquals(1, NumberUtil.toInteger((Object) "x", 1));
		assertEquals(1, NumberUtil.toInteger(NULL_OBJECT, 1));

		assertEquals(7, NumberUtil.toInteger((Object) "7", (Number) Long.valueOf(1)));
		assertEquals(1, NumberUtil.toInteger((Object) "x", (Number) Long.valueOf(1)));
		assertEquals(1, NumberUtil.toInteger(NULL_OBJECT, (Number) Long.valueOf(1)));
		assertThrows(NumberFormatException.class, () -> NumberUtil.toInteger((Object) "7", NULL_NUMBER));

		assertEquals(Integer.valueOf(3), NumberUtil.toIntegerObject(3));
		final Integer same = Integer.valueOf(1000);
		assertSame(same, NumberUtil.toIntegerObject((Object) same));
		assertEquals(Integer.valueOf(4), NumberUtil.toIntegerObject((Object) Double.valueOf(4.2)));
		assertEquals(Integer.valueOf(4), NumberUtil.toIntegerObject((Object) " 4"));
		assertThrows(NumberFormatException.class, () -> NumberUtil.toIntegerObject(NULL_OBJECT));

		assertEquals(Integer.valueOf(4), NumberUtil.toIntegerObject((Object) "4", Integer.valueOf(9)));
		assertEquals(Integer.valueOf(9), NumberUtil.toIntegerObject((Object) "x", Integer.valueOf(9)));
		assertEquals(Integer.valueOf(9), NumberUtil.toIntegerObject(NULL_OBJECT, Integer.valueOf(9)));
		assertNull(NumberUtil.toIntegerObject(NULL_OBJECT, NULL_INTEGER));

		assertEquals(Integer.valueOf(4), NumberUtil.toIntegerObject((Object) "4", 9));
		assertEquals(Integer.valueOf(9), NumberUtil.toIntegerObject((Object) "x", 9));
		assertEquals(Integer.valueOf(9), NumberUtil.toIntegerObject(NULL_OBJECT, 9));
	}

	@Test
	void doubles()
	{
		assertEquals(2.5, NumberUtil.toDouble(Float.valueOf(2.5f)));
		assertEquals(2.5, NumberUtil.toDouble((Object) " 2.5 "));
		assertThrows(NumberFormatException.class, () -> NumberUtil.toDouble(NULL_OBJECT));
		assertThrows(NumberFormatException.class, () -> NumberUtil.toDouble((Object) "x"));
		assertEquals(2.5, NumberUtil.toDouble((Object) "2.5", 1d));
		assertEquals(1d, NumberUtil.toDouble((Object) "x", 1d));
		assertEquals(1d, NumberUtil.toDouble(NULL_OBJECT, 1d));

		assertEquals(Double.valueOf(3), NumberUtil.toDoubleObject(3d));
		final Double same = Double.valueOf(1.5);
		assertSame(same, NumberUtil.toDoubleObject((Object) same));
		assertEquals(Double.valueOf(3), NumberUtil.toDoubleObject((Object) Integer.valueOf(3)));
		assertEquals(Double.valueOf(3.5), NumberUtil.toDoubleObject((Object) " 3.5"));
		assertThrows(NumberFormatException.class, () -> NumberUtil.toDoubleObject(NULL_OBJECT));
		assertEquals(Double.valueOf(3.5), NumberUtil.toDoubleObject((Object) "3.5", Double.valueOf(9)));
		assertEquals(Double.valueOf(9), NumberUtil.toDoubleObject((Object) "x", Double.valueOf(9)));
		assertEquals(Double.valueOf(9), NumberUtil.toDoubleObject(NULL_OBJECT, Double.valueOf(9)));
		assertEquals(Double.valueOf(3.5), NumberUtil.toDoubleObject((Object) "3.5", 9d));
		assertEquals(Double.valueOf(9), NumberUtil.toDoubleObject((Object) "x", 9d));
		assertEquals(Double.valueOf(9), NumberUtil.toDoubleObject(NULL_OBJECT, 9d));
	}

	@Test
	void floats()
	{
		assertEquals(2.5f, NumberUtil.toFloat(Double.valueOf(2.5)));
		assertEquals(2.5f, NumberUtil.toFloat((Object) " 2.5"));
		assertThrows(NumberFormatException.class, () -> NumberUtil.toFloat(NULL_OBJECT));

		final Float same = Float.valueOf(1.5f);
		assertSame(same, NumberUtil.toFloatObject((Object) same));
		assertEquals(Float.valueOf(3), NumberUtil.toFloatObject((Object) Integer.valueOf(3)));
		assertEquals(Float.valueOf(3.5f), NumberUtil.toFloatObject((Object) " 3.5"));
		assertThrows(NumberFormatException.class, () -> NumberUtil.toFloatObject(NULL_OBJECT));
		assertEquals(Float.valueOf(2f), NumberUtil.toFloatObject(2f));
	}

	@Test
	void longs()
	{
		assertEquals(5L, NumberUtil.toLong(Integer.valueOf(5)));
		assertEquals(5L, NumberUtil.toLong((Object) " 5"));
		assertThrows(NumberFormatException.class, () -> NumberUtil.toLong(NULL_OBJECT));
		assertEquals(5L, NumberUtil.toLong((Object) "5", 1L));
		assertEquals(1L, NumberUtil.toLong((Object) "x", 1L));
		assertEquals(1L, NumberUtil.toLong(NULL_OBJECT, 1L));

		assertEquals(Long.valueOf(3), NumberUtil.toLongObject(3L));
		final Long same = Long.valueOf(1000);
		assertSame(same, NumberUtil.toLongObject((Object) same));
		assertEquals(Long.valueOf(3), NumberUtil.toLongObject((Object) Integer.valueOf(3)));
		assertEquals(Long.valueOf(3), NumberUtil.toLongObject((Object) " 3"));
		assertThrows(NumberFormatException.class, () -> NumberUtil.toLongObject(NULL_OBJECT));
		assertEquals(Long.valueOf(3), NumberUtil.toLongObject((Object) "3", Long.valueOf(9)));
		assertEquals(Long.valueOf(9), NumberUtil.toLongObject((Object) "x", Long.valueOf(9)));
		assertEquals(Long.valueOf(9), NumberUtil.toLongObject(NULL_OBJECT, Long.valueOf(9)));
		assertEquals(Long.valueOf(3), NumberUtil.toLongObject((Object) "3", 9L));
		assertEquals(Long.valueOf(9), NumberUtil.toLongObject((Object) "x", 9L));
		assertEquals(Long.valueOf(9), NumberUtil.toLongObject(NULL_OBJECT, 9L));
	}

	@Test
	void bigDecimals()
	{
		final BigDecimal same = new BigDecimal("1.25");
		assertSame(same, NumberUtil.toBigDecimal(same));
		assertEquals(0, new BigDecimal("2").compareTo(NumberUtil.toBigDecimal(Integer.valueOf(2))));
		assertEquals(new BigDecimal("3.10"), NumberUtil.toBigDecimal(" 3.10 "));
		assertThrows(NumberFormatException.class, () -> NumberUtil.toBigDecimal(NULL_OBJECT));
		assertThrows(NumberFormatException.class, () -> NumberUtil.toBigDecimal("x"));

		assertEquals(new BigDecimal("3.5"), NumberUtil.toBigDecimal("3.5", 9));
		assertEquals(0, new BigDecimal("9").compareTo(NumberUtil.toBigDecimal("x", 9)));
		assertEquals(0, new BigDecimal("9").compareTo(NumberUtil.toBigDecimal(NULL_OBJECT, 9)));

		assertEquals(new BigDecimal("3.5"), NumberUtil.toBigDecimal("3.5", BigDecimal.TEN));
		assertEquals(BigDecimal.TEN, NumberUtil.toBigDecimal("x", BigDecimal.TEN));
		assertEquals(BigDecimal.TEN, NumberUtil.toBigDecimal(NULL_OBJECT, BigDecimal.TEN));
		assertNull(NumberUtil.toBigDecimal(NULL_OBJECT, NULL_BIG));
	}

	@Test
	void maximums()
	{
		assertEquals(2f, NumberUtil.getMax(1f, 2f));
		assertEquals(2L, NumberUtil.getMax(1L, 2L));
		assertEquals(2d, NumberUtil.getMax(1d, 2d));
		assertEquals(2, NumberUtil.getMax(1, 2));
		assertEquals(2, NumberUtil.getMax((Number) Long.valueOf(2), 1));
		assertEquals(1, NumberUtil.getMax(NULL_NUMBER, 1));

		assertEquals(Integer.valueOf(2), NumberUtil.getMax(Integer.valueOf(1), Integer.valueOf(2)));
		assertEquals(Integer.valueOf(2), NumberUtil.getMax(Integer.valueOf(2), Integer.valueOf(1)));
		assertEquals(Integer.valueOf(2), NumberUtil.getMax(NULL_INTEGER, Integer.valueOf(2)));
		assertEquals(Integer.valueOf(2), NumberUtil.getMax(Integer.valueOf(2), NULL_INTEGER));
		assertNull(NumberUtil.getMax(NULL_INTEGER, NULL_INTEGER));

		assertEquals(Double.valueOf(2), NumberUtil.getMax(Double.valueOf(1), Double.valueOf(2)));
		assertEquals(Double.valueOf(2), NumberUtil.getMax(NULL_DOUBLE, Double.valueOf(2)));
		assertEquals(Double.valueOf(2), NumberUtil.getMax(Double.valueOf(2), NULL_DOUBLE));
		assertNull(NumberUtil.getMax(NULL_DOUBLE, NULL_DOUBLE));

		assertEquals(Long.valueOf(2), NumberUtil.getMax(Long.valueOf(1), Long.valueOf(2)));
		assertEquals(Long.valueOf(2), NumberUtil.getMax(NULL_LONG, Long.valueOf(2)));
		assertEquals(Long.valueOf(2), NumberUtil.getMax(Long.valueOf(2), NULL_LONG));
		assertNull(NumberUtil.getMax(NULL_LONG, NULL_LONG));

		assertEquals(Float.valueOf(2), NumberUtil.getMax(Float.valueOf(1), Float.valueOf(2)));
		assertEquals(Float.valueOf(2), NumberUtil.getMax(NULL_FLOAT, Float.valueOf(2)));
		assertEquals(Float.valueOf(2), NumberUtil.getMax(Float.valueOf(2), NULL_FLOAT));
		assertNull(NumberUtil.getMax(NULL_FLOAT, NULL_FLOAT));

		assertEquals(0, new BigDecimal("2").compareTo(NumberUtil.getMax((Object) Integer.valueOf(1), (Object) Integer.valueOf(2))));
		assertEquals(0, new BigDecimal("2").compareTo(NumberUtil.getMax((Object) Double.valueOf(1), (Object) Double.valueOf(2))));
		assertEquals(0, new BigDecimal("2").compareTo(NumberUtil.getMax((Object) Long.valueOf(1), (Object) Long.valueOf(2))));
		assertEquals(0, new BigDecimal("2").compareTo(NumberUtil.getMax((Object) Float.valueOf(1), (Object) Float.valueOf(2))));
		assertEquals(0, new BigDecimal("2").compareTo(NumberUtil.getMax((Object) "1", (Object) Integer.valueOf(2))));
		assertNull(NumberUtil.getMax(NULL_OBJECT, NULL_OBJECT));

		assertEquals(new BigDecimal("2"), NumberUtil.getMax(new BigDecimal("1"), new BigDecimal("2")));
		assertEquals(new BigDecimal("2"), NumberUtil.getMax(NULL_BIG, new BigDecimal("2")));
		assertEquals(new BigDecimal("2"), NumberUtil.getMax(new BigDecimal("2"), NULL_BIG));
		assertNull(NumberUtil.getMax(NULL_BIG, NULL_BIG));
	}

	@Test
	void minimums()
	{
		assertEquals(1f, NumberUtil.getMin(1f, 2f));
		assertEquals(1L, NumberUtil.getMin(1L, 2L));
		assertEquals(1d, NumberUtil.getMin(1d, 2d));
		assertEquals(1, NumberUtil.getMin(1, 2));
		assertEquals(1, NumberUtil.getMin((Number) Long.valueOf(2), 1));
		assertEquals(1, NumberUtil.getMin(NULL_NUMBER, 1));

		assertEquals(Integer.valueOf(1), NumberUtil.getMin(Integer.valueOf(1), Integer.valueOf(2)));
		assertEquals(Integer.valueOf(1), NumberUtil.getMin(Integer.valueOf(2), Integer.valueOf(1)));
		assertEquals(Integer.valueOf(2), NumberUtil.getMin(NULL_INTEGER, Integer.valueOf(2)));
		assertEquals(Integer.valueOf(2), NumberUtil.getMin(Integer.valueOf(2), NULL_INTEGER));
		assertNull(NumberUtil.getMin(NULL_INTEGER, NULL_INTEGER));

		assertEquals(Double.valueOf(1), NumberUtil.getMin(Double.valueOf(1), Double.valueOf(2)));
		assertEquals(Double.valueOf(2), NumberUtil.getMin(NULL_DOUBLE, Double.valueOf(2)));
		assertEquals(Double.valueOf(2), NumberUtil.getMin(Double.valueOf(2), NULL_DOUBLE));
		assertNull(NumberUtil.getMin(NULL_DOUBLE, NULL_DOUBLE));

		assertEquals(Long.valueOf(1), NumberUtil.getMin(Long.valueOf(1), Long.valueOf(2)));
		assertEquals(Long.valueOf(2), NumberUtil.getMin(NULL_LONG, Long.valueOf(2)));
		assertEquals(Long.valueOf(2), NumberUtil.getMin(Long.valueOf(2), NULL_LONG));
		assertNull(NumberUtil.getMin(NULL_LONG, NULL_LONG));

		assertEquals(Float.valueOf(1), NumberUtil.getMin(Float.valueOf(1), Float.valueOf(2)));
		assertEquals(Float.valueOf(2), NumberUtil.getMin(NULL_FLOAT, Float.valueOf(2)));
		assertEquals(Float.valueOf(2), NumberUtil.getMin(Float.valueOf(2), NULL_FLOAT));
		assertNull(NumberUtil.getMin(NULL_FLOAT, NULL_FLOAT));

		assertEquals(0, new BigDecimal("1").compareTo(NumberUtil.getMin((Object) Integer.valueOf(1), (Object) Integer.valueOf(2))));
		assertEquals(0, new BigDecimal("1").compareTo(NumberUtil.getMin((Object) Double.valueOf(1), (Object) Double.valueOf(2))));
		assertEquals(0, new BigDecimal("1").compareTo(NumberUtil.getMin((Object) Long.valueOf(1), (Object) Long.valueOf(2))));
		assertEquals(0, new BigDecimal("1").compareTo(NumberUtil.getMin((Object) Float.valueOf(1), (Object) Float.valueOf(2))));
		assertEquals(0, new BigDecimal("1").compareTo(NumberUtil.getMin((Object) "1", (Object) Integer.valueOf(2))));
		assertNull(NumberUtil.getMin(NULL_OBJECT, NULL_OBJECT));

		assertEquals(new BigDecimal("1"), NumberUtil.getMin(new BigDecimal("1"), new BigDecimal("2")));
		assertEquals(new BigDecimal("2"), NumberUtil.getMin(NULL_BIG, new BigDecimal("2")));
		assertEquals(new BigDecimal("2"), NumberUtil.getMin(new BigDecimal("2"), NULL_BIG));
		assertNull(NumberUtil.getMin(NULL_BIG, NULL_BIG));
	}

	@Test
	void sums()
	{
		assertEquals(Integer.valueOf(3), NumberUtil.sum(Integer.valueOf(1), Integer.valueOf(2)));
		assertEquals(Integer.valueOf(2), NumberUtil.sum(NULL_INTEGER, Integer.valueOf(2)));
		assertEquals(Integer.valueOf(2), NumberUtil.sum(Integer.valueOf(2), NULL_INTEGER));
		assertEquals(Integer.valueOf(0), NumberUtil.sum(NULL_INTEGER, NULL_INTEGER));

		assertEquals(Double.valueOf(3), NumberUtil.sum(Double.valueOf(1), Double.valueOf(2)));
		assertEquals(Double.valueOf(2), NumberUtil.sum(NULL_DOUBLE, Double.valueOf(2)));
		assertEquals(Double.valueOf(2), NumberUtil.sum(Double.valueOf(2), NULL_DOUBLE));
		assertEquals(Double.valueOf(0), NumberUtil.sum(NULL_DOUBLE, NULL_DOUBLE));

		assertEquals(Long.valueOf(3), NumberUtil.sum(Long.valueOf(1), Long.valueOf(2)));
		assertEquals(Long.valueOf(2), NumberUtil.sum(NULL_LONG, Long.valueOf(2)));
		assertEquals(Long.valueOf(2), NumberUtil.sum(Long.valueOf(2), NULL_LONG));
		assertEquals(Long.valueOf(0), NumberUtil.sum(NULL_LONG, NULL_LONG));

		assertEquals(Float.valueOf(3), NumberUtil.sum(Float.valueOf(1), Float.valueOf(2)));
		assertEquals(Float.valueOf(2), NumberUtil.sum(NULL_FLOAT, Float.valueOf(2)));
		assertEquals(Float.valueOf(2), NumberUtil.sum(Float.valueOf(2), NULL_FLOAT));
		assertEquals(Float.valueOf(0), NumberUtil.sum(NULL_FLOAT, NULL_FLOAT));

		assertEquals(Double.valueOf(3), NumberUtil.sum((Number) Integer.valueOf(1), (Number) Long.valueOf(2)));
		assertEquals(Long.valueOf(2), NumberUtil.sum(NULL_NUMBER, (Number) Long.valueOf(2)));
		assertEquals(Long.valueOf(2), NumberUtil.sum((Number) Long.valueOf(2), NULL_NUMBER));
		assertEquals(Double.valueOf(0), NumberUtil.sum(NULL_NUMBER, NULL_NUMBER));

		assertEquals(Integer.valueOf(5), NumberUtil.sum(Integer.valueOf(2), 3));
		assertEquals(Integer.valueOf(3), NumberUtil.sum(NULL_INTEGER, 3));

		assertEquals(0, new BigDecimal("3.5").compareTo(NumberUtil.sum((Number) Integer.valueOf(1), 2.5d)));

		assertEquals(0, new BigDecimal("3").compareTo(NumberUtil.sum((Object) "1", (Object) "2")));
		assertEquals(NumberUtil.ZERO_BIGDECIMAL, NumberUtil.sum(NULL_OBJECT, NULL_OBJECT));
		assertEquals(new BigDecimal("2"), NumberUtil.sum(NULL_OBJECT, (Object) "2"));
		assertEquals(new BigDecimal("2"), NumberUtil.sum((Object) "2", NULL_OBJECT));

		assertEquals(new BigDecimal("3"), NumberUtil.sum(new BigDecimal("1"), new BigDecimal("2")));
		assertEquals(new BigDecimal("2"), NumberUtil.sum(NULL_BIG, new BigDecimal("2")));
		assertEquals(NumberUtil.ZERO_BIGDECIMAL, NumberUtil.sum(NULL_BIG, NULL_BIG));
	}

	@Test
	void differencesAndPercent()
	{
		assertEquals(Double.valueOf(1), NumberUtil.difference(Integer.valueOf(3), Integer.valueOf(2)));
		assertEquals(Double.valueOf(0), NumberUtil.difference(NULL_NUMBER, NULL_NUMBER));
		assertEquals(-2d, NumberUtil.difference(NULL_NUMBER, Integer.valueOf(2)).doubleValue());
		assertEquals(Integer.valueOf(3), NumberUtil.difference(Integer.valueOf(3), NULL_NUMBER));

		assertEquals(50d, NumberUtil.percentChange(2, 3));
		assertEquals(0d, NumberUtil.percentChange(0, 3));
		assertEquals(-50d, NumberUtil.percentChange(Integer.valueOf(4), Integer.valueOf(2)));
		assertEquals(100d, NumberUtil.percentChange(Double.valueOf(1), Double.valueOf(2)));
		assertEquals(25d, NumberUtil.percentChange(4d, 5d));
	}

	@Test
	void comparisons()
	{
		assertEquals(0, NumberUtil.compare(NULL_DOUBLE, NULL_DOUBLE));
		assertEquals(-1, NumberUtil.compare(NULL_DOUBLE, Double.valueOf(1)));
		assertEquals(1, NumberUtil.compare(Double.valueOf(1), NULL_DOUBLE));
		assertTrue(NumberUtil.compare(Double.valueOf(1), Double.valueOf(2)) < 0);

		assertEquals(0, NumberUtil.compare(NULL_INTEGER, NULL_INTEGER));
		assertEquals(-1, NumberUtil.compare(NULL_INTEGER, Integer.valueOf(1)));
		assertEquals(1, NumberUtil.compare(Integer.valueOf(1), NULL_INTEGER));
		assertTrue(NumberUtil.compare(Integer.valueOf(2), Integer.valueOf(1)) > 0);

		assertEquals(0, NumberUtil.compare(NULL_LONG, NULL_LONG));
		assertEquals(-1, NumberUtil.compare(NULL_LONG, Long.valueOf(1)));
		assertEquals(1, NumberUtil.compare(Long.valueOf(1), NULL_LONG));
		assertEquals(0, NumberUtil.compare(Long.valueOf(2), Long.valueOf(2)));

		assertEquals(0, NumberUtil.compare(NULL_FLOAT, NULL_FLOAT));
		assertEquals(-1, NumberUtil.compare(NULL_FLOAT, Float.valueOf(1)));
		assertEquals(1, NumberUtil.compare(Float.valueOf(1), NULL_FLOAT));
		assertEquals(0, NumberUtil.compare(Float.valueOf(2), Float.valueOf(2)));

		assertEquals(0, NumberUtil.compare(NULL_BIG, NULL_BIG));
		assertEquals(-1, NumberUtil.compare(NULL_BIG, BigDecimal.ONE));
		assertEquals(1, NumberUtil.compare(BigDecimal.ONE, NULL_BIG));
		assertEquals(0, NumberUtil.compare(new BigDecimal("1.0"), BigDecimal.ONE));

		assertEquals(0, NumberUtil.compare(NULL_OBJECT, NULL_OBJECT));
		assertEquals(-1, NumberUtil.compare(NULL_OBJECT, (Object) Integer.valueOf(1)));
		assertEquals(1, NumberUtil.compare((Object) Integer.valueOf(1), NULL_OBJECT));
		assertTrue(NumberUtil.compare((Object) Integer.valueOf(1), (Object) Integer.valueOf(2)) < 0);
		assertTrue(NumberUtil.compare((Object) Double.valueOf(1), (Object) Double.valueOf(2)) < 0);
		assertTrue(NumberUtil.compare((Object) Long.valueOf(1), (Object) Long.valueOf(2)) < 0);
		assertTrue(NumberUtil.compare((Object) Float.valueOf(1), (Object) Float.valueOf(2)) < 0);
		assertTrue(NumberUtil.compare((Object) Integer.valueOf(1), (Object) Double.valueOf(2)) < 0);
		assertEquals(0, NumberUtil.compare((Object) "2", (Object) Long.valueOf(2)));
	}

	@Test
	void booleanComparisonsOnDoubles()
	{
		final Double one = Double.valueOf(1);
		final Double two = Double.valueOf(2);
		assertTrue(NumberUtil.booleanCompare(one, two, "<"));
		assertTrue(NumberUtil.booleanCompare(one, one, "<="));
		assertTrue(NumberUtil.booleanCompare(two, one, ">"));
		assertTrue(NumberUtil.booleanCompare(two, two, ">="));
		assertTrue(NumberUtil.booleanCompare(one, two, "!="));
		assertTrue(NumberUtil.booleanCompare(one, one, "=="));
		assertFalse(NumberUtil.booleanCompare(one, two, "=="));
		assertFalse(NumberUtil.booleanCompare(one, two, "??"));
		assertFalse(NumberUtil.booleanCompare(one, two, null));
	}

	@Test
	void booleanComparisonsOnIntegers()
	{
		final Integer one = Integer.valueOf(1);
		final Integer two = Integer.valueOf(2);
		assertTrue(NumberUtil.booleanCompare(one, two, "<"));
		assertTrue(NumberUtil.booleanCompare(one, one, "<="));
		assertTrue(NumberUtil.booleanCompare(two, one, ">"));
		assertTrue(NumberUtil.booleanCompare(two, two, ">="));
		assertTrue(NumberUtil.booleanCompare(one, two, "!="));
		assertTrue(NumberUtil.booleanCompare(one, one, "=="));
		assertFalse(NumberUtil.booleanCompare(one, two, "=="));
		assertFalse(NumberUtil.booleanCompare(one, two, "??"));
	}

	@Test
	void booleanComparisonsOnObjects()
	{
		final Object one = "1";
		final Object two = Long.valueOf(2);
		assertTrue(NumberUtil.booleanCompare(one, two, "<"));
		assertTrue(NumberUtil.booleanCompare(one, one, "<="));
		assertTrue(NumberUtil.booleanCompare(two, one, ">"));
		assertTrue(NumberUtil.booleanCompare(two, two, ">="));
		assertTrue(NumberUtil.booleanCompare(one, two, "!="));
		assertTrue(NumberUtil.booleanCompare(one, one, "=="));
		assertFalse(NumberUtil.booleanCompare(one, two, "=="));
		assertFalse(NumberUtil.booleanCompare(one, two, "??"));
	}

	@Test
	void formatting()
	{
		final DecimalFormat commas = new DecimalFormat("#,##0.00");
		assertEquals("", NumberUtil.toString(null, commas));
		assertEquals("1,234.50", NumberUtil.toString(new BigDecimal("1234.5"), commas));
		assertEquals("1,234.50", NumberUtil.toString(Double.valueOf(1234.5), commas));
		assertEquals("2000000000000000", NumberUtil.toString(new BigDecimal("2000000000000000"), commas));
	}

	@Test
	void increments()
	{
		assertEquals(NumberUtil.ONE_BIGDECIMAL, NumberUtil.increment((Object) null));
		assertEquals(0, new BigDecimal("3").compareTo(NumberUtil.increment((Object) "2")));
		assertEquals(Integer.valueOf(1), NumberUtil.increment(NULL_INTEGER));
		assertEquals(Integer.valueOf(3), NumberUtil.increment(Integer.valueOf(2)));
		assertEquals(Long.valueOf(1), NumberUtil.increment(NULL_LONG));
		assertEquals(Long.valueOf(3), NumberUtil.increment(Long.valueOf(2)));
		assertEquals(Double.valueOf(1), NumberUtil.increment(NULL_DOUBLE));
		assertEquals(Double.valueOf(3), NumberUtil.increment(Double.valueOf(2)));
		assertEquals(Float.valueOf(1), NumberUtil.increment(NULL_FLOAT));
		assertEquals(Float.valueOf(3), NumberUtil.increment(Float.valueOf(2)));
	}

	@Test
	void byteConversions()
	{
		assertEquals(1d, NumberUtil.toMegabyte(1024d * 1024d));
		assertEquals(1d, NumberUtil.toGigabyte(1024d * 1024d * 1024d));
		assertEquals(Double.valueOf(2), NumberUtil.toMegabyte(Double.valueOf(2 * 1024d * 1024d)));
		assertNull(NumberUtil.toMegabyte(NULL_DOUBLE));
		assertEquals(Double.valueOf(2), NumberUtil.toGigabyte(Double.valueOf(2 * 1024d * 1024d * 1024d)));
		assertNull(NumberUtil.toGigabyte(NULL_DOUBLE));
	}
}
