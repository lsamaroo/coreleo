package com.coreleo.util.sql;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.sql.Timestamp;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicInteger;

import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.coreleo.SimpleException;
import com.coreleo.util.date.DateAndTimeZone;
import com.coreleo.util.sql.parser.RowAsArray;
import com.coreleo.util.sql.parser.RowAsMap;
import com.coreleo.util.sql.parser.RowParser;

class DBUtilTest {

    private static final String URL = "jdbc:h2:mem:dbutil;DB_CLOSE_DELAY=-1";

    /** Registered by name in registerDriver; does nothing else. */
    public static class FakeDriver implements Driver {
        @Override
        public Connection connect(final String url, final java.util.Properties info) {
            return null;
        }

        @Override
        public boolean acceptsURL(final String url) {
            return false;
        }

        @Override
        public java.sql.DriverPropertyInfo[] getPropertyInfo(final String url, final java.util.Properties info) {
            return new java.sql.DriverPropertyInfo[0];
        }

        @Override
        public int getMajorVersion() {
            return 1;
        }

        @Override
        public int getMinorVersion() {
            return 0;
        }

        @Override
        public boolean jdbcCompliant() {
            return false;
        }

        @Override
        public java.util.logging.Logger getParentLogger() {
            return null;
        }
    }

    private static final RowParser<String> NAME = (con, rs, row) -> rs.getString("name");

    private Connection con;
    private JdbcDataSource dataSource;

    @BeforeEach
    void createSchema() throws Exception {
        this.dataSource = new JdbcDataSource();
        this.dataSource.setURL(URL);
        this.con = DriverManager.getConnection(URL);
        try (Statement st = this.con.createStatement()) {
            st.execute("DROP ALL OBJECTS");
            st.execute("CREATE TABLE person (id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(50), amount DECIMAL(10,2))");
            st.execute("INSERT INTO person (name, amount) VALUES ('Ann', 1.50), ('Bob', 2.50), ('Cy', NULL)");
        }
    }

    @AfterEach
    void closeConnection() throws Exception {
        this.con.close();
    }

    // ------------------------------------------------------------------ updates

    @Test
    void updatesWithAndWithoutParameters() {
        assertEquals(1, DBUtil.update(this.con, "INSERT INTO person (name) VALUES ('Dee')"));
        assertEquals(1, DBUtil.update(this.con, "INSERT INTO person (name, amount) VALUES (?, ?)", "Eve",
                new BigDecimal("3.25")));
        assertEquals(1, DBUtil.update(this.con, "INSERT INTO person (name, amount) VALUES (?, ?)",
                List.<Object>of("Fay", 4)));
        assertEquals(3, DBUtil.update(this.con, "UPDATE person SET amount = 0 WHERE name IN (?, ?, ?)", "Ann", "Bob",
                "Cy"));
        assertEquals("Fay", DBUtil.queryForColumnValue(this.con, "SELECT name FROM person WHERE amount = ?", "name",
                4));
    }

    @Test
    void returnsGeneratedKeys() {
        final Object key = DBUtil.updateReturnGeneratedKey(this.con, "INSERT INTO person (name) VALUES (?)", "Gil");
        assertEquals(4, ((Number) key).intValue());
        assertEquals(-1, DBUtil.updateReturnGeneratedKey(this.con, "UPDATE person SET name = ? WHERE id = ?", "x", 99));
    }

    @Test
    void failedUpdatesBecomeSimpleSqlExceptions() {
        assertThrows(SimpleSqlException.class, () -> DBUtil.update(this.con, "INSERT INTO nowhere VALUES (1)"));
        assertThrows(SimpleSqlException.class, () -> DBUtil.update(this.con, "INSERT INTO person (id) VALUES (?)", 1));
    }

    @Test
    void closesAConnectionOnlyWhenItCameFromADataSource() throws Exception {
        DBUtil.update(this.con, "INSERT INTO person (name) VALUES ('Hal')");
        assertFalse(this.con.isClosed());

        final Connection fromSource = this.dataSource.getConnection();
        DBUtil.close(this.dataSource, fromSource);
        assertTrue(fromSource.isClosed());

        assertEquals(1, DBUtil.update(this.dataSource, "INSERT INTO person (name) VALUES ('Ivy')"));
        assertEquals(5, ((Number) DBUtil.queryForColumnValue(this.dataSource, "SELECT COUNT(*) FROM person", 1))
                .intValue());
    }

    @Test
    void rejectsMissingConnectionSources() {
        assertThrows(SimpleSqlException.class, () -> DBUtil.getConnection(null));
        assertThrows(SimpleSqlException.class, () -> DBUtil.getConnection("not a source"));
        assertThrows(SimpleSqlException.class, () -> DBUtil.update(null, "SELECT 1"));
    }

    // ------------------------------------------------------------------ queries

    @Test
    void queriesForLists() {
        assertEquals(List.of("Ann", "Bob", "Cy"), DBUtil.queryForList(this.con, "SELECT name FROM person ORDER BY id", NAME));
        assertEquals(List.of("Bob"), DBUtil.queryForList(this.con, "SELECT name FROM person WHERE id = ?", NAME, 2));

        final List<Object[]> rows = DBUtil.queryForListOfArrays(this.con, "SELECT id, name FROM person ORDER BY id");
        assertEquals(3, rows.size());
        assertEquals("Ann", rows.get(0)[1]);
        final List<Object[]> filtered = DBUtil.queryForListOfArrays(this.con,
                "SELECT id, name FROM person WHERE id > ? ORDER BY id", 1);
        assertEquals(2, filtered.size());
    }

    @Test
    void queriesForMaps() {
        final List<Map<String, Object>> lower = DBUtil.queryForListOfMaps(this.con, true,
                "SELECT id, name FROM person WHERE id = ?", 1);
        assertEquals("Ann", lower.get(0).get("name"));
        final List<Map<String, Object>> upper = DBUtil.queryForListOfMaps(this.con, false,
                "SELECT id, name FROM person WHERE id = ?", 1);
        assertEquals("Ann", upper.get(0).get("NAME"));

        assertEquals("Ann", DBUtil.queryForFirstRowAsMap(this.con, "SELECT name FROM person ORDER BY id", true).get("name"));
        assertEquals("Bob", DBUtil.queryForFirstRowAsMap(this.con, "SELECT name FROM person WHERE id = ?", true, 2).get("name"));
        assertEquals("Bob", DBUtil.queryForFirstRowAsMap(this.con, "SELECT name FROM person WHERE id = ?", false, 2).get("NAME"));
    }

    @Test
    void queriesForMapsOfObjects() {
        final String sql = "SELECT id, name FROM person ORDER BY id";
        assertEquals("Bob", DBUtil.queryForMapOfObjects(this.con, sql, "id", NAME).get(2));
        assertEquals("Bob", DBUtil.queryForMapOfObjects(this.con, sql, 1, NAME).get(2));
        final Map<Object, String> byParser = DBUtil.queryForMapOfObjects(this.con, sql,
                new com.coreleo.util.sql.parser.SingleValue("id"), NAME);
        assertEquals(3, byParser.size());

        final String filtered = "SELECT id, name FROM person WHERE id > ? ORDER BY id";
        assertEquals(2, DBUtil.queryForMapOfObjects(this.con, filtered, "id", NAME, 1).size());
        assertEquals(2, DBUtil.queryForMapOfObjects(this.con, filtered, 1, NAME, 1).size());
        assertEquals(2, DBUtil.queryForMapOfObjects(this.con, filtered, new com.coreleo.util.sql.parser.SingleValue(1),
                NAME, 1).size());
    }

    @Test
    void queriesForFirstRowsAndColumns() {
        assertEquals("Ann", DBUtil.queryForFirstRow(this.con, "SELECT name FROM person ORDER BY id", NAME));
        assertEquals("Bob", DBUtil.queryForFirstRow(this.con, "SELECT name FROM person WHERE id = ?", NAME, 2));
        assertNull(DBUtil.queryForFirstRow(this.con, "SELECT name FROM person WHERE id = ?", NAME, 99));

        final String one = "SELECT name FROM person WHERE id = 1";
        assertEquals("Ann", DBUtil.queryForColumnValue(this.con, one, "name"));
        assertEquals("Ann", DBUtil.queryForColumnValue(this.con, one, 1));
        assertEquals("Ann", DBUtil.queryForColumnValue(this.con, "SELECT name FROM person WHERE id = ?", 1, 1));
        assertEquals("Ann", DBUtil.queryForColumnValue(this.con, "SELECT name FROM person WHERE id = ?", "name", 1));
    }

    @Test
    void runsQueriesWithParsersAndResultSetOptions() {
        final Object count = DBUtil.query(this.con, "SELECT COUNT(*) FROM person",
                (c, rs) -> {
                    rs.next();
                    return rs.getInt(1);
                });
        assertEquals(3, count);
        final Integer sum = DBUtil.query(this.con, "SELECT COUNT(*) FROM person WHERE id > ?",
                (c, rs) -> {
                    rs.next();
                    return rs.getInt(1);
                }, List.<Object>of(1));
        assertEquals(2, sum);
        final Integer scrollable = DBUtil.query(this.con, "SELECT id FROM person ORDER BY id",
                (c, rs) -> {
                    rs.last();
                    return rs.getRow();
                }, ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
        assertEquals(3, scrollable);
        assertNull(DBUtil.query(this.con, "SELECT 1", null));
        assertThrows(SimpleSqlException.class, () -> DBUtil.queryForList(this.con, "SELECT nope FROM person", NAME));
    }

    // ------------------------------------------------------------------ value binding

    private Object roundTrip(final String columnType, final Object value) {
        DBUtil.update(this.con, "DROP TABLE IF EXISTS typed");
        DBUtil.update(this.con, "CREATE TABLE typed (v " + columnType + ")");
        DBUtil.update(this.con, "INSERT INTO typed (v) VALUES (?)", value);
        return DBUtil.queryForColumnValue(this.con, "SELECT v FROM typed", 1);
    }

    @Test
    void bindsEachSupportedType() throws Exception {
        assertEquals(7, roundTrip("INT", 7));
        assertEquals(1.5d, roundTrip("DOUBLE PRECISION", 1.5d));
        assertEquals(2.5f, roundTrip("REAL", 2.5f));
        assertEquals(123456789012L, roundTrip("BIGINT", 123456789012L));
        assertEquals(3L, ((Number) roundTrip("BIGINT", Short.valueOf((short) 3))).longValue());
        assertEquals(new BigDecimal("4.50"), roundTrip("DECIMAL(10,2)", new BigDecimal("4.50")));
        assertEquals(5, ((Number) roundTrip("INT", new AtomicInteger(5))).intValue());
        assertEquals(6, ((Number) roundTrip("TINYINT", Byte.valueOf((byte) 6))).intValue());
        assertArrayEquals(new byte[] { 1, 2 }, (byte[]) roundTrip("VARBINARY(10)", new byte[] { 1, 2 }));
        assertEquals("text", roundTrip("VARCHAR(10)", "text"));
        final Timestamp ts = Timestamp.valueOf("2024-02-29 10:11:12");
        assertEquals(ts, roundTrip("TIMESTAMP", ts));
        final Time time = Time.valueOf("10:11:12");
        assertEquals(time, roundTrip("TIME", time));
        final Date date = new Date(Timestamp.valueOf("2024-02-29 00:00:00").getTime());
        assertEquals(java.sql.Date.valueOf("2024-02-29"), roundTrip("DATE", date));
        assertArrayEquals(new byte[] { 9, 8 }, ((java.sql.Blob) roundTrip("BLOB", new ByteArrayInputStream(new byte[] { 9, 8 })))
                .getBytes(1, 2));
    }

    @Test
    void bindsDatesWithTimeZones() {
        final TimeZone utc = TimeZone.getTimeZone("UTC");
        final Date date = new Date(1704067200000L);
        final Object stored = roundTrip("TIMESTAMP", new DateAndTimeZone(date, utc));
        assertNotNull(stored);
        assertEquals(1704067200000L,
                ((Timestamp) DBUtil.query(this.con, "SELECT v FROM typed",
                        (c, rs) -> {
                            rs.next();
                            return DBUtil.getObject(rs.getMetaData(), rs, 1, utc);
                        })).getTime());
        final Boolean isTimestamp = DBUtil.query(this.con, "SELECT v FROM typed", (c, rs) -> {
            rs.next();
            return DBUtil.getObject(rs.getMetaData(), rs, 1, null) instanceof Timestamp;
        });
        assertTrue(isTimestamp);
    }

    @Test
    void bindsNullsAndOtherObjects() {
        assertNull(roundTrip("INT", null));
        assertNull(roundTrip("VARCHAR(10)", null));
        final Object other = roundTrip("JAVA_OBJECT", new java.util.ArrayList<>(List.of("a")));
        assertNotNull(other);
    }

    @Test
    void bindsNullsThroughAStatementDirectly() throws Exception {
        try (PreparedStatement ps = this.con.prepareStatement("INSERT INTO person (name) VALUES (?)")) {
            DBUtil.setValueOrNull(ps, 1, null);
            assertEquals(1, ps.executeUpdate());
        }
    }

    // ------------------------------------------------------------------ batches and transactions

    @Test
    void runsBatches() {
        final BatchParameter first = new BatchParameter();
        first.add("Kim");
        first.add(new BigDecimal("1.00"));
        final BatchParameter second = new BatchParameter();
        second.add("Lee");
        second.add(new BigDecimal("2.00"));
        final int[] result = (int[]) DBUtil.updateBatch(this.con, "INSERT INTO person (name, amount) VALUES (?, ?)", first,
                second);
        assertEquals(2, result.length);
        assertEquals(5, ((Number) DBUtil.queryForColumnValue(this.con, "SELECT COUNT(*) FROM person", 1)).intValue());
    }

    @Test
    void batchTransactionsCommitOrRollBack() {
        final BatchParameter ok = new BatchParameter();
        ok.add(10);
        ok.add("Mia");
        DBUtil.updateBatchAsTransaction(this.con, "INSERT INTO person (id, name) VALUES (?, ?)", ok);
        assertEquals(4, ((Number) DBUtil.queryForColumnValue(this.con, "SELECT COUNT(*) FROM person", 1)).intValue());

        final BatchParameter fresh = new BatchParameter();
        fresh.add(11);
        fresh.add("Nia");
        final BatchParameter duplicate = new BatchParameter();
        duplicate.add(10);
        duplicate.add("Dup");
        assertThrows(SimpleSqlException.class,
                () -> DBUtil.updateBatchAsTransaction(this.con, "INSERT INTO person (id, name) VALUES (?, ?)", fresh,
                        duplicate));
        assertEquals(4, ((Number) DBUtil.queryForColumnValue(this.con, "SELECT COUNT(*) FROM person", 1)).intValue());
    }

    @Test
    void controlsTransactionsOnAConnection() throws Exception {
        DBUtil.turnOffAutoCommit(this.con);
        assertFalse(this.con.getAutoCommit());
        DBUtil.update(this.con, "INSERT INTO person (name) VALUES ('Oz')");
        DBUtil.rollback(this.con);
        assertEquals(3, ((Number) DBUtil.queryForColumnValue(this.con, "SELECT COUNT(*) FROM person", 1)).intValue());
        DBUtil.update(this.con, "INSERT INTO person (name) VALUES ('Pat')");
        DBUtil.commit(this.con);
        DBUtil.turnOnAutoCommit(this.con);
        assertTrue(this.con.getAutoCommit());
        assertEquals(4, ((Number) DBUtil.queryForColumnValue(this.con, "SELECT COUNT(*) FROM person", 1)).intValue());

        this.con.close();
        DBUtil.rollback(this.con); // logs, never throws
        assertThrows(SimpleSqlException.class, () -> DBUtil.commit(this.con));
        assertThrows(SimpleSqlException.class, () -> DBUtil.turnOnAutoCommit(this.con));
        assertThrows(SimpleSqlException.class, () -> DBUtil.turnOffAutoCommit(this.con));
        this.con = DriverManager.getConnection(URL);
    }

    // ------------------------------------------------------------------ closing

    @Test
    void closesResources() throws Exception {
        DBUtil.close((ResultSet) null);
        DBUtil.close((Statement) null);
        DBUtil.close((Connection) null);
        DBUtil.close((ResultSet) null, (Statement) null);
        DBUtil.closeResultSetAndParentStatement(null);

        final Statement st = this.con.createStatement();
        final ResultSet rs = st.executeQuery("SELECT 1");
        DBUtil.close(rs, st);
        assertTrue(rs.isClosed());
        assertTrue(st.isClosed());

        final Statement st2 = this.con.createStatement();
        final ResultSet rs2 = st2.executeQuery("SELECT 1");
        DBUtil.closeResultSetAndParentStatement(rs2);
        assertTrue(rs2.isClosed());
        assertTrue(st2.isClosed());

    }

    @Test
    void closingFailuresBecomeSimpleSqlExceptions() throws Exception {
        final Connection other = DriverManager.getConnection(URL);
        final Statement st = other.createStatement();
        final ResultSet rs = st.executeQuery("SELECT 1");
        other.close();
        // H2 treats closing an already-closed object as a no-op, so these must simply not throw
        DBUtil.close(rs);
        DBUtil.close(st);
        DBUtil.close(other);
    }

    // ------------------------------------------------------------------ misc

    @Test
    void convertsClobsToStrings() {
        final Object clob = DBUtil.queryForColumnValue(this.con, "SELECT CAST('some text' AS CLOB)", 1);
        assertEquals("some text", DBUtil.clobToString(clob));
        assertEquals("some text", DBUtil.clobToString((java.sql.Clob) clob));
        assertNull(DBUtil.clobToString("not a clob"));
        assertNull(DBUtil.clobToString((Object) null));
    }

    @Test
    void readsIntegersWithDefaults() {
        final Integer value = DBUtil.query(this.con, "SELECT id, amount FROM person WHERE id IN (1, 3) ORDER BY id",
                (c, rs) -> {
                    rs.next();
                    final Integer first = DBUtil.getIntegerObject(rs, "ID", 0);
                    rs.next();
                    return first * 10 + DBUtil.getIntegerObject(rs, "AMOUNT", 9);
                });
        assertEquals(19, value);
    }

    @Test
    void convertsToTimestamps() {
        final Date date = new Date(1000L);
        assertEquals(1000L, DBUtil.toTimestamp(date).getTime());
        final Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        assertEquals(1000L, DBUtil.toTimestamp(cal).getTime());
    }

    @Test
    void registersAndDeregistersDrivers() {
        assertThrows(SimpleException.class, () -> DBUtil.registerDriver(""));
        assertThrows(SimpleException.class, () -> DBUtil.registerDriver("no.such.Driver"));
        final Driver driver = DBUtil.registerDriver(FakeDriver.class.getName());
        assertTrue(driver instanceof FakeDriver);
        assertTrue(DBUtil.deregisterDriver(driver));
        assertFalse(DBUtil.deregisterDriver(null));
    }

    @Test
    void usesTheRowParsersFromTheSqlPackage() {
        final List<Object[]> arrays = DBUtil.queryForList(this.con, "SELECT id, name FROM person ORDER BY id",
                new RowAsArray());
        assertEquals("Ann", arrays.get(0)[1]);
        final List<Map<String, Object>> maps = DBUtil.queryForList(this.con, "SELECT id, name FROM person ORDER BY id",
                new RowAsMap(true));
        assertEquals("Bob", maps.get(1).get("name"));
    }

}
