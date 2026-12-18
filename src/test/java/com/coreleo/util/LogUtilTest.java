package com.coreleo.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;

class LogUtilTest {

    private static final Map<String, Level> LEVELS = Map.of("trace", Level.TRACE, "debug", Level.DEBUG, "info",
            Level.INFO, "warn", Level.WARN, "error", Level.ERROR, "fatal", Level.ERROR);

    private Logger root;
    private Level savedLevel;
    private ListAppender<ILoggingEvent> appender;

    @BeforeEach
    void captureLogging() {
        this.root = (Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        this.savedLevel = this.root.getLevel();
        this.root.setLevel(Level.TRACE);
        this.appender = new ListAppender<>();
        this.appender.start();
        this.root.addAppender(this.appender);
    }

    @AfterEach
    void releaseLogging() {
        this.root.detachAppender(this.appender);
        this.root.setLevel(this.savedLevel);
    }

    private static Object argumentFor(final Class<?> type) {
        if (type == String.class) {
            return "message";
        }
        if (Throwable.class.isAssignableFrom(type)) {
            return new IllegalStateException("boom");
        }
        if (type == Object[].class) {
            return new Object[] { "a" };
        }
        return "object";
    }

    private static boolean takesThrowable(final Method method) {
        return Arrays.stream(method.getParameterTypes()).anyMatch(Throwable.class::isAssignableFrom);
    }

    @Test
    void everyOverloadLogsOneEventAtItsLevel() throws Exception {
        int methodCount = 0;
        for (final Method method : LogUtil.class.getDeclaredMethods()) {
            final Level expected = LEVELS.get(method.getName());
            if (expected == null || !Modifier.isPublic(method.getModifiers())) {
                continue;
            }
            methodCount++;
            this.appender.list.clear();

            final Object[] args = Arrays.stream(method.getParameterTypes()).map(LogUtilTest::argumentFor).toArray();
            method.invoke(null, args);

            assertEquals(1, this.appender.list.size(), method.toString());
            final ILoggingEvent event = this.appender.list.get(0);
            assertEquals(expected, event.getLevel(), method.toString());
            if (takesThrowable(method)) {
                assertNotNull(event.getThrowableProxy(), method.toString());
            } else {
                assertNull(event.getThrowableProxy(), method.toString());
            }
        }
        // 11 overloads each for debug, info, error, trace, warn plus 5 deprecated fatal ones
        assertEquals(60, methodCount);
    }

    @Test
    void formatsArguments() {
        LogUtil.error("value {} and {}", new Object[] { "a", "b" });
        assertEquals("value a and b", this.appender.list.get(0).getFormattedMessage());
    }

    @Test
    void usesTheSourceClassAsLoggerName() {
        LogUtil.info(this, "from instance");
        LogUtil.info(String.class, "from class");
        LogUtil.info("no source");
        assertEquals(LogUtilTest.class.getName(), this.appender.list.get(0).getLoggerName());
        assertEquals(String.class.getName(), this.appender.list.get(1).getLoggerName());
        assertEquals(LogUtil.class.getName(), this.appender.list.get(2).getLoggerName());
    }

    @Test
    void convertsObjectMessagesToText() {
        LogUtil.warn((Object) Integer.valueOf(5));
        assertEquals("5", this.appender.list.get(0).getFormattedMessage());
        assertTrue(this.appender.list.get(0).getLevel() == Level.WARN);
    }
}
