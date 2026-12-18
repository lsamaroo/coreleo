package com.coreleo.util;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import org.junit.jupiter.api.Test;

import com.coreleo.util.closure.SurroundWithSingleQuote;

@SuppressWarnings("deprecation")
class ArrayUtilTest {

    @Test
    void sizeAndBounds() {
        assertEquals(0, ArrayUtil.size(null));
        assertEquals(2, ArrayUtil.size(new String[] { "a", "b" }));
        final Object[] array = { "a", "b" };
        assertTrue(ArrayUtil.isInbounds(array, 1));
        assertFalse(ArrayUtil.isInbounds(array, 2));
        assertFalse(ArrayUtil.isInbounds(array, -1));
        assertFalse(ArrayUtil.isInbounds(null, 0));
        assertTrue(ArrayUtil.isInbounds(array, (Object) "1"));
        assertFalse(ArrayUtil.isInbounds(array, (Object) "x"));
        assertFalse(ArrayUtil.isInbounds(null, (Object) "1"));
        assertTrue(ArrayUtil.isValidIndex(array, 0));
    }

    @Test
    void getsElements() {
        final String[] strings = { "a", "b" };
        assertEquals("b", ArrayUtil.get(strings, 1));
        assertNull(ArrayUtil.get(strings, 2));
        assertNull(ArrayUtil.get((String[]) null, 0));
        assertEquals("d", ArrayUtil.get(strings, 5, "d"));
        assertEquals("a", ArrayUtil.get(strings, 0, "d"));
        assertNull(ArrayUtil.get((String[]) null, 0, "d"));

        final Object[] objects = { 1, 2 };
        assertEquals(2, ArrayUtil.get(objects, 1));
        assertNull(ArrayUtil.get(objects, -1));
        assertNull(ArrayUtil.get((Object[]) null, 0));
        assertEquals(9, ArrayUtil.get(objects, 5, 9));
        assertEquals(1, ArrayUtil.get(objects, 0, 9));
        assertNull(ArrayUtil.get((Object[]) null, 0, 9));
    }

    @Test
    void emptiness() {
        assertTrue(ArrayUtil.isEmpty((Object) null));
        assertTrue(ArrayUtil.isEmpty((Object) new Object[0]));
        assertFalse(ArrayUtil.isEmpty((Object) new Object[] { 1 }));
        assertTrue(ArrayUtil.isEmpty((Object) "not an array"));
        assertTrue(ArrayUtil.isNotEmpty((Object) new Object[] { 1 }));

        assertTrue(ArrayUtil.isEmpty((int[]) null));
        assertTrue(ArrayUtil.isEmpty(new int[0]));
        assertTrue(ArrayUtil.isNotEmpty(new int[] { 1 }));
        assertTrue(ArrayUtil.isEmpty((long[]) null));
        assertTrue(ArrayUtil.isEmpty(new long[0]));
        assertTrue(ArrayUtil.isNotEmpty(new long[] { 1 }));
        assertTrue(ArrayUtil.isEmpty((double[]) null));
        assertTrue(ArrayUtil.isEmpty(new double[0]));
        assertTrue(ArrayUtil.isNotEmpty(new double[] { 1 }));
        assertTrue(ArrayUtil.isEmpty((float[]) null));
        assertTrue(ArrayUtil.isEmpty(new float[0]));
        assertTrue(ArrayUtil.isNotEmpty(new float[] { 1 }));
        assertTrue(ArrayUtil.isEmpty((char[]) null));
        assertTrue(ArrayUtil.isEmpty(new char[0]));
        assertTrue(ArrayUtil.isNotEmpty(new char[] { 'a' }));
        assertTrue(ArrayUtil.isEmpty((byte[]) null));
        assertTrue(ArrayUtil.isEmpty(new byte[0]));
        assertTrue(ArrayUtil.isNotEmpty(new byte[] { 1 }));
    }

    @Test
    void convertsToStringArrays() {
        assertArrayEquals(new String[] { "1", "2" }, ArrayUtil.toStringArray(new int[] { 1, 2 }));
        assertNull(ArrayUtil.toStringArray((int[]) null));
        assertArrayEquals(new String[] { "1", "2" }, ArrayUtil.toStringArray(new long[] { 1, 2 }));
        assertNull(ArrayUtil.toStringArray((long[]) null));
        assertArrayEquals(new String[] { "a", "b" }, ArrayUtil.toStringArray(new char[] { 'a', 'b' }));
        assertNull(ArrayUtil.toStringArray((char[]) null));
        assertArrayEquals(new String[] { "1.5" }, ArrayUtil.toStringArray(new double[] { 1.5 }));
        assertNull(ArrayUtil.toStringArray((double[]) null));
        assertArrayEquals(new String[] { "x", null }, ArrayUtil.toStringArray(Arrays.asList("x", null)));
        assertNull(ArrayUtil.toStringArray((java.util.Collection) null));
        assertArrayEquals(new String[] { "1", "b" }, ArrayUtil.toStringArray(new Object[] { 1, "b" }));
        assertNull(ArrayUtil.toStringArray((Object[]) null));
    }

    @Test
    void convertsToIntegers() {
        assertEquals(2, ArrayUtil.getIntegerObject(new Object[] { 1, "2" }, 1));
        assertArrayEquals(new int[] { 1, 2 }, ArrayUtil.toIntegerArray(new Object[] { 1, " 2" }));
        assertNull(ArrayUtil.toIntegerArray((Object[]) null));
        assertThrows(NumberFormatException.class, () -> ArrayUtil.toIntegerArray(new Object[] { "x" }));
        assertArrayEquals(new int[] { 7 }, ArrayUtil.toIntegerArray(new Object[] { "x" }, new int[] { 7 }));
        assertArrayEquals(new int[] { 1 }, ArrayUtil.toIntegerArray(new Object[] { "1" }, new int[] { 7 }));

        final Integer[] same = { 1, 2 };
        assertSame(same, ArrayUtil.toIntegerObjectArray(same));
        assertArrayEquals(new Integer[] { 1, 2 }, ArrayUtil.toIntegerObjectArray(new Object[] { "1", 2L }));
        assertNull(ArrayUtil.toIntegerObjectArray((Object[]) null));
        assertArrayEquals(new Integer[] { 7 }, ArrayUtil.toIntegerObjectArray(new Object[] { "x" }, new Integer[] { 7 }));
        assertArrayEquals(new Integer[] { 1, 2 }, ArrayUtil.toIntegerObjectArray(new int[] { 1, 2 }));
        assertNull(ArrayUtil.toIntegerObjectArray((int[]) null));

        assertArrayEquals(new Integer[] { 1, 2 }, ArrayUtil.toIntegerObjectArray(Arrays.asList(1, 2)));
        assertArrayEquals(new Integer[] { 1, 2 }, ArrayUtil.toIntegerObjectArray(Arrays.asList("1", 2L)));
        assertNull(ArrayUtil.toIntegerObjectArray((List) null));
        assertArrayEquals(new int[] { 1, 2 }, ArrayUtil.toIntegerArray(Arrays.asList("1", 2L)));
        assertNull(ArrayUtil.toIntegerArray((List) null));
    }

    @Test
    void convertsToDoubles() {
        assertEquals(2d, ArrayUtil.getDoubleObject(new Object[] { 1, "2" }, 1));
        assertArrayEquals(new double[] { 1, 2.5 }, ArrayUtil.toDoubleArray(new Object[] { 1, " 2.5" }));
        assertNull(ArrayUtil.toDoubleArray((Object[]) null));
        assertArrayEquals(new double[] { 7 }, ArrayUtil.toDoubleArray(new Object[] { "x" }, new double[] { 7 }));

        final Double[] same = { 1d, 2d };
        assertSame(same, ArrayUtil.toDoubleObjectArray(same));
        assertArrayEquals(new Double[] { 1d, 2.5 }, ArrayUtil.toDoubleObjectArray(new Object[] { "1", 2.5f }));
        assertNull(ArrayUtil.toDoubleObjectArray((Object[]) null));
        assertArrayEquals(new Double[] { 7d }, ArrayUtil.toDoubleObjectArray(new Object[] { "x" }, new Double[] { 7d }));
        assertArrayEquals(new Double[] { 1d, 2d }, ArrayUtil.toDoubleObjectArray(new int[] { 1, 2 }));
        assertNull(ArrayUtil.toDoubleObjectArray((int[]) null));

        assertArrayEquals(new Double[] { 1d, 2d }, ArrayUtil.toDoubleObjectArray(Arrays.asList(1d, 2d)));
        assertArrayEquals(new Double[] { 1d, 2d }, ArrayUtil.toDoubleObjectArray(Arrays.asList("1", 2)));
        assertNull(ArrayUtil.toDoubleObjectArray((List) null));
        assertArrayEquals(new double[] { 1d, 2d }, ArrayUtil.toDoubleArray(Arrays.asList("1", 2)));
        assertNull(ArrayUtil.toDoubleArray((List) null));
    }

    @Test
    void convertsListsToObjectArrays() {
        assertArrayEquals(new Object[] { "a", 1 }, ArrayUtil.toObjectArray(Arrays.asList("a", 1)));
        assertEquals(0, ArrayUtil.toObjectArray(null).length);
    }

    @Test
    void delimitedStrings() {
        assertEquals("1,2", ArrayUtil.toCommaDelimitedString(new int[] { 1, 2 }));
        assertEquals("a,b", ArrayUtil.toCommaDelimitedString("a", "b"));
        assertEquals("a|b", ArrayUtil.toDelimitedString(new Object[] { "a", "b" }, "|"));
        assertEquals("'a'|'b'", ArrayUtil.toDelimitedString(new Object[] { "a", "b" }, "|", new SurroundWithSingleQuote()));
        assertArrayEquals(new Integer[] { 1, 2 }, ArrayUtil.delimitedStringToIntegerObjectArray("1;2", ";"));
        assertArrayEquals(new Integer[] { 1, 2 }, ArrayUtil.commaDelimitedStringToIntegerObjectArray("1,2"));
        assertArrayEquals(new int[] { 1, 2 }, ArrayUtil.delimitedStringToIntegerArray("1;2", ";"));
        assertArrayEquals(new int[] { 1, 2 }, ArrayUtil.commaDelimitedStringToIntegerArray("1, 2"));
    }

    @Test
    void maximumsAndMinimumsUseTheWholeArray() {
        assertEquals(9, ArrayUtil.getMax(new Integer[] { 3, 9, 1 }));
        assertEquals(1, ArrayUtil.getMin(new Integer[] { 3, 9, 1 }));
        assertEquals(9d, ArrayUtil.getMax(new Double[] { 3d, 9d, 1d }));
        assertEquals(1d, ArrayUtil.getMin(new Double[] { 3d, 9d, 1d }));
        assertEquals(0, new BigDecimal("9").compareTo(ArrayUtil.getMax(new Object[] { 3, "9", 1.5 })));
        assertEquals(0, new BigDecimal("1.5").compareTo(ArrayUtil.getMin(new Object[] { 3, "9", 1.5 })));
        // an array longer than the old fixed bound of 24 is read to its end
        final Integer[] long25 = new Integer[30];
        Arrays.fill(long25, 1);
        long25[29] = 100;
        assertEquals(100, ArrayUtil.getMax(long25));
        assertNull(ArrayUtil.getMax((Integer[]) null));
        assertNull(ArrayUtil.getMax((Double[]) null));
        assertNull(ArrayUtil.getMax((Object[]) null));
        assertNull(ArrayUtil.getMin((Integer[]) null));
        assertNull(ArrayUtil.getMin((Double[]) null));
        assertNull(ArrayUtil.getMin((Object[]) null));
    }

    @Test
    void sums() {
        assertEquals(6, ArrayUtil.getSum(new Integer[] { 1, 2, 3 }));
        assertEquals(0, ArrayUtil.getSum((Integer[]) null));
        assertEquals(6d, ArrayUtil.getSum(new Double[] { 1d, 2d, 3d }));
        assertEquals(0d, ArrayUtil.getSum((Double[]) null));
        assertEquals(0, new BigDecimal("6.5").compareTo(ArrayUtil.getSum(new Object[] { 1, "2", 3.5, "x" }).add(BigDecimal.ZERO)
                .subtract(BigDecimal.ZERO)));
        assertEquals(0, BigDecimal.ZERO.compareTo(ArrayUtil.getSum((Object[]) null)));
    }

    @Test
    void clones() {
        final Object[] objects = { 1 };
        assertNotSame(objects, ArrayUtil.clone(objects));
        assertArrayEquals(objects, ArrayUtil.clone(objects));
        assertNull(ArrayUtil.clone((Object[]) null));
        assertArrayEquals(new int[] { 1 }, ArrayUtil.clone(new int[] { 1 }));
        assertNull(ArrayUtil.clone((int[]) null));
        assertArrayEquals(new char[] { 'a' }, ArrayUtil.clone(new char[] { 'a' }));
        assertNull(ArrayUtil.clone((char[]) null));
        assertArrayEquals(new byte[] { 1 }, ArrayUtil.clone(new byte[] { 1 }));
        assertNull(ArrayUtil.clone((byte[]) null));
    }

    @Test
    void searchesAndGrows() {
        assertTrue(ArrayUtil.isIntegerArray(new Object[] { 1, "2" }));
        assertFalse(ArrayUtil.isIntegerArray(new Object[] { 1, "x" }));
        assertFalse(ArrayUtil.isIntegerArray(null));

        assertTrue(ArrayUtil.contains(new Object[] { "a", "b" }, "b"));
        assertFalse(ArrayUtil.contains(new Object[] { "a", "b" }, "c"));
        assertFalse(ArrayUtil.contains(null, "a"));
        assertFalse(ArrayUtil.contains(new Object[] { "a" }, null));

        assertArrayEquals(new Object[] { "a", "b" }, ArrayUtil.add(new Object[] { "a" }, "b"));
        assertArrayEquals(new Object[] { "b" }, ArrayUtil.add(null, "b"));

        assertArrayEquals(new String[] { "a", null, null }, (String[]) ArrayUtil.expand(new String[] { "a" }, 3));
        assertArrayEquals(new String[] { "a" }, (String[]) ArrayUtil.expand(new String[] { "a", "b" }, 1));
        assertNull(ArrayUtil.expand("not an array", 3));

        assertArrayEquals(new Object[] { "a", "b", "c" },
                ArrayUtil.addAll(new Object[] { "a" }, new Object[] { "b", "c" }));
        assertEquals(0, ArrayUtil.addAll(null, null).length);
        final Object[] only = { "a" };
        assertSame(only, ArrayUtil.addAll(only, null));
        assertSame(only, ArrayUtil.addAll(null, only));
    }

    @Test
    void convertsASetToStrings() {
        final Set<String> set = new TreeSet<>(Arrays.asList("b", "a"));
        assertArrayEquals(new String[] { "a", "b" }, ArrayUtil.toStringArray(set));
    }
}
