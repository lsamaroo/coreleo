package com.coreleo.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.coreleo.SimpleException;

class ReflectionUtilMoreTest {

    public static class Sample {
        public String name = "n";
        public int count;
        private final String secret;

        public Sample() {
            this.secret = "none";
        }

        public Sample(final String name) {
            this.name = name;
            this.secret = "named";
        }

        public Sample(final int count, final CharSequence text) {
            this.count = count;
            this.secret = text.toString();
        }

        private Sample(final Boolean hidden) {
            this.secret = "hidden";
        }

        public String hello(final String who) {
            return "hello " + who;
        }

        public int add(final int a, final int b) {
            return a + b;
        }

        public String describe(final CharSequence text) {
            return "cs:" + text;
        }

        public void nothing() {
        }

        public static String twice(final String s) {
            return s + s;
        }

        @SuppressWarnings("unused")
        private String hiddenMethod() {
            return "hidden:" + this.secret;
        }

        public String secret() {
            return this.secret;
        }
    }

    @Test
    void listsMethodNames() {
        assertEquals(0, ReflectionUtil.getMethodNames(null).length);
        assertTrue(List.of(ReflectionUtil.getMethodNames(new Sample())).contains("hello"));
    }

    @Test
    void checksInstances() {
        assertTrue(ReflectionUtil.isInstance("java.lang.String", "x"));
        assertFalse(ReflectionUtil.isInstance("java.lang.Integer", "x"));
        assertFalse(ReflectionUtil.isInstance("no.such.Type", "x"));
        assertThrows(SimpleException.class, () -> ReflectionUtil.forName("no.such.Type"));
    }

    @Test
    void invokesStaticMethods() {
        assertEquals("abab", ReflectionUtil.invokeStatic(Sample.class, "twice", "ab"));
        assertEquals("abab", ReflectionUtil.invokeStatic(Sample.class.getName(), "twice", "ab"));
        assertThrows(SimpleException.class, () -> ReflectionUtil.invokeStatic(Sample.class, "missing", "ab"));
        assertThrows(SimpleException.class, () -> ReflectionUtil.invokeStatic("no.such.Type", "twice", "ab"));
    }

    @Test
    void createsInstances() {
        assertEquals("none", ((Sample) ReflectionUtil.newInstance(Sample.class)).secret());
        assertEquals("named", ((Sample) ReflectionUtil.newInstance(Sample.class, "x")).secret());
        assertEquals("hidden", ((Sample) ReflectionUtil.newInstance(Sample.class, Boolean.TRUE)).secret());
        // int and CharSequence are matched from Integer and String
        final Sample matched = (Sample) ReflectionUtil.newInstance(Sample.class.getName(), 4, "text");
        assertEquals(4, matched.count);
        assertEquals("text", matched.secret());
        assertNull(ReflectionUtil.newInstance(Sample.class, 1.5d));
        assertNull(ReflectionUtil.newInstance(Sample.class, 1.5d), "a failed lookup is not cached as a hit");
        assertNull(ReflectionUtil.newInstance("no.such.Type"));
        assertThrows(IllegalArgumentException.class, () -> ReflectionUtil.newInstance(""));
        assertThrows(IllegalArgumentException.class, () -> ReflectionUtil.newInstance((String) null));
    }

    @Test
    void invokesInstanceMethods() {
        final Sample sample = new Sample();
        assertEquals("hello bob", ReflectionUtil.invoke(sample, "hello", "bob"));
        assertEquals("hello bob", ReflectionUtil.invoke(sample, "hello", List.of("bob")));
        assertEquals(5, ReflectionUtil.invoke(sample, "add", 2, 3));
        assertEquals("cs:x", ReflectionUtil.invoke(sample, "describe", "x"));
        assertNull(ReflectionUtil.invoke(sample, "nothing"));
        assertEquals("hidden:none", ReflectionUtil.invoke(sample, "hiddenMethod"));
        // a second call is served from the method cache
        assertEquals("hello amy", ReflectionUtil.invoke(sample, "hello", "amy"));
    }

    @Test
    void invokeRejectsBadInput() {
        final Sample sample = new Sample();
        assertThrows(SimpleException.class, () -> ReflectionUtil.invoke(sample, "", "x"));
        assertThrows(SimpleException.class, () -> ReflectionUtil.invoke(null, "hello", "x"));
        assertThrows(SimpleException.class, () -> ReflectionUtil.invoke(sample, "missing", "x"));
        assertThrows(SimpleException.class, () -> ReflectionUtil.invoke(sample, "hello", (Object) null));
        assertThrows(SimpleException.class, () -> ReflectionUtil.invoke(sample, "hello", 5));
    }

    @Test
    void fieldAccessRejectsBadInput() {
        final Sample sample = new Sample();
        assertThrows(IllegalArgumentException.class, () -> ReflectionUtil.getFieldValue(sample, ""));
        assertThrows(IllegalArgumentException.class, () -> ReflectionUtil.getFieldValue(null, "name"));
        assertThrows(SimpleException.class, () -> ReflectionUtil.getFieldValue(sample, "secret"));
        assertThrows(IllegalArgumentException.class, () -> ReflectionUtil.setFieldValue(sample, null, "x"));
        assertThrows(IllegalArgumentException.class, () -> ReflectionUtil.setFieldValue(null, "name", "x"));
        assertThrows(SimpleException.class, () -> ReflectionUtil.setFieldValue(sample, "missing", "x"));
    }

    @Test
    void setAccessibleToleratesNull() throws Exception {
        ReflectionUtil.setAccessible((java.lang.reflect.Method) null, true);
        ReflectionUtil.setAccessible((java.lang.reflect.Constructor<?>) null, true);
        final java.lang.reflect.Method method = Sample.class.getDeclaredMethod("hiddenMethod");
        ReflectionUtil.setAccessible(method, true);
        assertTrue(method.canAccess(new Sample()));
        final java.lang.reflect.Constructor<?> constructor = Sample.class.getDeclaredConstructor(Boolean.class);
        ReflectionUtil.setAccessible(constructor, true);
        assertNotNull(constructor.newInstance(Boolean.TRUE));
    }
}
