package com.coreleo.util.sql;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Properties;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class DBConnectionPoolTest {

    private static int counter;

    private DBConnectionPool pool;

    private static String newUrl() {
        return "jdbc:h2:mem:pool" + (++counter) + ";DB_CLOSE_DELAY=-1";
    }

    private DBConnectionPool newPool(final int initial, final int min, final int max, final String... sqlOnCreate) {
        this.pool = new DBConnectionPool("test", "org.h2.Driver", newUrl(), "sa", "", 60_000, 60_000, 60_000, initial,
                min, max, sqlOnCreate.length == 0 ? null : sqlOnCreate);
        return this.pool;
    }

    @AfterEach
    void closePool() {
        if (this.pool != null) {
            this.pool.close();
        }
    }

    @Test
    void checksOutWrappedConnectionsAndReusesThem() throws Exception {
        newPool(0, 0, 5);
        final Connection first = this.pool.getConnection();
        assertTrue(first instanceof DBConnectionWrapper);
        assertEquals(1, this.pool.getNumberOfObjectsLocked());
        first.close();
        assertEquals(1, this.pool.getNumberOfObjectsUnLocked());
        assertSame(first, this.pool.getConnection("ignored", "ignored"));
    }

    @Test
    void connectionsReallyWork() throws Exception {
        newPool(1, 0, 5);
        assertEquals(1, this.pool.getInitialConnectionsInPool());
        try (Connection con = this.pool.getConnection(); Statement st = con.createStatement();
                ResultSet rs = st.executeQuery("SELECT 41 + 1")) {
            assertTrue(rs.next());
            assertEquals(42, rs.getInt(1));
        }
    }

    @Test
    void runsStartupSqlOnEachNewConnection() throws Exception {
        newPool(0, 0, 5, "CREATE TABLE IF NOT EXISTS boot (id INT)", "THIS IS NOT SQL");
        try (Connection con = this.pool.getConnection(); Statement st = con.createStatement();
                ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM boot")) {
            assertTrue(rs.next());
            assertEquals(0, rs.getInt(1));
        }
        assertEquals(2, this.pool.getExecuteSqlOnCreate().length);
        this.pool.setExecuteSqlOnCreate(null);
        assertEquals(null, this.pool.getExecuteSqlOnCreate());
    }

    @Test
    void replacesConnectionsThatWentBad() throws Exception {
        newPool(0, 0, 5);
        final DBConnectionWrapper first = (DBConnectionWrapper) this.pool.getConnection();
        first.close();
        first.closePhysicalConnection();
        final Connection second = this.pool.getConnection();
        assertNotSame(first, second);
        assertFalse(second.isClosed());
    }

    @Test
    void validatesWithAQueryWhenOneIsSet() throws Exception {
        newPool(0, 0, 5);
        this.pool.setValidationQuery("SELECT 1");
        assertEquals("SELECT 1", this.pool.getValidationQuery());
        this.pool.setValidationQueryTimeout(3);
        assertEquals(3, this.pool.getValidationQueryTimeout());
        final Connection first = this.pool.getConnection();
        first.close();
        assertSame(first, this.pool.getConnection());

        // a validation query that fails marks the connection invalid
        first.close();
        this.pool.setValidationQuery("SELECT * FROM no_such_table");
        assertNotSame(first, this.pool.getConnection());
        assertEquals(DBConnectionPool.DEFAULT_VALIDATION_QUERY_TIMEOUT,
                new DBConnectionPool().getValidationQueryTimeout());
    }

    @Test
    void nullConnectionsAreNotValid() {
        newPool(0, 0, 5);
        assertFalse(this.pool.validate(null));
    }

    @Test
    void exposesAndChangesItsSettings() {
        newPool(0, 0, 5);
        assertEquals("sa", this.pool.getUsername());
        assertEquals("", this.pool.getPassword());
        assertTrue(this.pool.getUrl().startsWith("jdbc:h2:mem:pool"));
        assertEquals("org.h2.Driver", this.pool.getDriverClassName());
        this.pool.setUser("u");
        this.pool.setPassword("p");
        this.pool.setUrl("jdbc:h2:mem:other");
        this.pool.setDriverClass("org.h2.Driver");
        assertEquals("u", this.pool.getUsername());
        assertEquals("p", this.pool.getPassword());
        assertEquals("jdbc:h2:mem:other", this.pool.getUrl());
        this.pool.setUsername("sa");
        this.pool.setPassword("");
        this.pool.setUrl(newUrl());
    }

    @Test
    void shortConstructorsUseDefaults() throws Exception {
        final DBConnectionPool a = new DBConnectionPool("a", "org.h2.Driver", newUrl(), "sa", "", 3);
        assertEquals(3, a.getMaximumObjectsInPool());
        a.close();
        final DBConnectionPool b = new DBConnectionPool("b", "org.h2.Driver", newUrl(), "sa", "", 1000, 1000, 1000, 0,
                0, 2);
        assertEquals(1000, b.getObjectLife());
        b.close();
    }

    @Test
    void badInitialConnectionsOnlyWarn() {
        final DBConnectionPool bad = new DBConnectionPool("bad", "org.h2.Driver", "jdbc:nonsense:nothing", "sa", "", 1000,
                1000, 1000, 1, 0, 2, null);
        bad.close();
    }

    @Test
    void checkOutFailuresBecomeSqlExceptions() {
        final DBConnectionPool bad = new DBConnectionPool("bad", "org.h2.Driver", "jdbc:nonsense:nothing", "sa", "", 1000,
                1000, 1000, 0, 0, 2, null);
        try {
            assertThrows(SQLException.class, bad::getConnection);
        } finally {
            bad.close();
        }
    }

    @Test
    void unsupportedDataSourceMethodsSayso() throws Exception {
        newPool(0, 0, 5);
        assertThrows(SQLException.class, () -> this.pool.getLoginTimeout());
        assertThrows(SQLException.class, () -> this.pool.getLogWriter());
        assertThrows(SQLException.class, () -> this.pool.setLoginTimeout(1));
        assertThrows(SQLException.class, () -> this.pool.setLogWriter(null));
        assertThrows(SQLException.class, () -> this.pool.unwrap(Object.class));
        assertThrows(SQLFeatureNotSupportedException.class, () -> this.pool.getParentLogger());
        assertFalse(this.pool.isWrapperFor(Object.class));
    }

    @Test
    void expiringToleratesNullAndBrokenConnections() throws Exception {
        newPool(0, 0, 5);
        this.pool.expire(null);
        final DBConnectionWrapper wrapper = (DBConnectionWrapper) this.pool.getConnection();
        wrapper.closePhysicalConnection();
        this.pool.expire(wrapper);
    }

    // ---- DBConnectionWrapper delegates every Connection method ----

    @Test
    void wrapperDelegatesEveryMethodToTheRealConnection() throws Exception {
        newPool(0, 0, 5);
        final List<String> seen = new ArrayList<>();
        final InvocationHandler recorder = (proxy, method, args) -> {
            seen.add(method.getName());
            final Class<?> type = method.getReturnType();
            if (type == boolean.class) {
                return false;
            }
            if (type == int.class) {
                return 0;
            }
            if (type == long.class) {
                return 0L;
            }
            return null;
        };
        final Connection fake = (Connection) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[] { Connection.class }, recorder);
        final DBConnectionWrapper wrapper = new DBConnectionWrapper(this.pool, fake);
        assertSame(fake, wrapper.getPhysicalConnection());

        final List<String> expected = new ArrayList<>();
        for (final Method method : Connection.class.getMethods()) {
            if (method.getName().equals("close") || method.isDefault()) {
                continue;
            }
            expected.add(method.getName());
            try {
                method.invoke(wrapper, defaultArguments(method.getParameterTypes()));
            } catch (final java.lang.reflect.InvocationTargetException e) {
                throw new AssertionError(method + " failed: " + e.getCause(), e.getCause());
            }
        }
        for (final String name : expected) {
            assertTrue(seen.contains(name), name + " was not passed to the real connection");
        }

        wrapper.closePhysicalConnection();
        assertTrue(seen.contains("close"));
    }

    @Test
    void closingTheWrapperReturnsItToThePool() throws Exception {
        newPool(0, 0, 5);
        final Connection con = this.pool.getConnection();
        assertEquals(1, this.pool.getNumberOfObjectsLocked());
        con.close();
        assertEquals(0, this.pool.getNumberOfObjectsLocked());
        assertNotNull(((DBConnectionWrapper) con).getPhysicalConnection());
    }

    private static Object[] defaultArguments(final Class<?>[] types) {
        final Object[] args = new Object[types.length];
        for (int i = 0; i < types.length; i++) {
            final Class<?> t = types[i];
            if (t == int.class) {
                args[i] = 0;
            } else if (t == boolean.class) {
                args[i] = false;
            } else if (t == String.class) {
                args[i] = "x";
            } else if (t == Properties.class) {
                args[i] = new Properties();
            } else if (t == java.util.Map.class) {
                args[i] = new HashMap<String, Class<?>>();
            } else if (t == Object[].class) {
                args[i] = new Object[0];
            } else if (t == int[].class) {
                args[i] = new int[0];
            } else if (t == String[].class) {
                args[i] = new String[0];
            } else if (t == Class.class) {
                args[i] = Object.class;
            } else if (t == java.util.concurrent.Executor.class) {
                args[i] = (java.util.concurrent.Executor) Runnable::run;
            }
        }
        return args;
    }
}
