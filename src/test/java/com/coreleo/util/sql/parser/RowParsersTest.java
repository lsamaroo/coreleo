package com.coreleo.util.sql.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.coreleo.util.date.UTCDate;
import com.coreleo.util.sql.DBUtil;

class RowParsersTest {

    private static final String URL = "jdbc:h2:mem:parsers;DB_CLOSE_DELAY=-1";
    // 2024-01-01 12:00:00 read as if it were UTC
    private static final long NOON_UTC = 1704110400000L;

    public static class Student {
        private Integer id;
        private String firstName;
        private Date createdAt;

        public Integer getId() {
            return this.id;
        }

        public void setId(final Integer id) {
            this.id = id;
        }

        public String getFirstName() {
            return this.firstName;
        }

        public void setFirstName(final String firstName) {
            this.firstName = firstName;
        }

        public Date getCreatedAt() {
            return this.createdAt;
        }

        public void setCreatedAt(final Date createdAt) {
            this.createdAt = createdAt;
        }
    }

    private Connection con;

    @BeforeEach
    void createData() throws Exception {
        this.con = DriverManager.getConnection(URL);
        try (Statement st = this.con.createStatement()) {
            st.execute("DROP ALL OBJECTS");
            st.execute("CREATE TABLE student (id INT PRIMARY KEY, first_name VARCHAR(30), created_at TIMESTAMP, bio CLOB)");
            st.execute("INSERT INTO student VALUES (1, 'Ann', TIMESTAMP '2024-01-01 12:00:00', 'long text')");
            st.execute("INSERT INTO student VALUES (2, 'Bob', TIMESTAMP '2024-01-02 12:00:00', NULL)");
        }
    }

    @AfterEach
    void close() throws Exception {
        this.con.close();
    }

    private static final String SQL = "SELECT id, first_name, created_at, bio FROM student ORDER BY id";

    @Test
    void rowAsMapUsesColumnLabels() {
        final List<Map<String, Object>> rows = DBUtil.queryForList(this.con, SQL, new RowAsMap());
        assertEquals(2, rows.size());
        assertEquals("Ann", rows.get(0).get("FIRST_NAME"));
        assertEquals("long text", rows.get(0).get("BIO"));
        assertNull(rows.get(1).get("BIO"));
    }

    @Test
    void rowAsMapCanLowerCaseAndCamelCaseKeys() {
        final RowAsMap lower = new RowAsMap(true);
        assertTrue(lower.isKeysToLowercase());
        assertTrue(DBUtil.queryForFirstRow(this.con, SQL, lower).containsKey("first_name"));

        final RowAsMap camel = new RowAsMap();
        camel.setUnderscoreColumnNamesToCamelCase(true);
        assertTrue(camel.isUnderscoreColumnNamesToCamelCase());
        assertEquals("Ann", DBUtil.queryForFirstRow(this.con, SQL, camel).get("firstName"));

        final RowAsMap toggled = new RowAsMap();
        toggled.setKeysToLowercase(true);
        assertTrue(DBUtil.queryForFirstRow(this.con, SQL, toggled).containsKey("id"));
    }

    @Test
    void rowAsMapKeepsClobsWhenAsked() {
        final RowAsMap keep = new RowAsMap();
        assertTrue(keep.isClobValuesToString());
        keep.setClobValuesToString(false);
        assertFalse(keep.isClobValuesToString());
        assertTrue(DBUtil.queryForFirstRow(this.con, SQL, keep).get("BIO") instanceof java.sql.Clob);
    }

    @Test
    void rowAsMapReadsTimestampsInTheGivenZone() {
        final TimeZone utc = TimeZone.getTimeZone("UTC");
        final RowAsMap parser = new RowAsMap(utc);
        assertSame(utc, parser.getTimeZone());
        assertEquals(NOON_UTC, ((Date) DBUtil.queryForFirstRow(this.con, SQL, parser).get("CREATED_AT")).getTime());

        final RowAsMap both = new RowAsMap(true, utc);
        assertEquals(NOON_UTC, ((Date) DBUtil.queryForFirstRow(this.con, SQL, both).get("created_at")).getTime());

        final RowAsMap later = new RowAsMap();
        later.setTimeZone(utc);
        assertEquals(NOON_UTC, ((Date) DBUtil.queryForFirstRow(this.con, SQL, later).get("CREATED_AT")).getTime());

        assertEquals(NOON_UTC, ((Date) DBUtil.queryForFirstRow(this.con, SQL, new UTCRowAsMap()).get("CREATED_AT")).getTime());
        assertEquals(NOON_UTC,
                ((Date) DBUtil.queryForFirstRow(this.con, SQL, new UTCRowAsMap(true)).get("created_at")).getTime());
    }

    @Test
    void rowAsBeanFillsNewBeans() {
        final List<Student> students = DBUtil.queryForList(this.con, SQL, new RowAsBean<Student>(Student.class));
        assertEquals(2, students.size());
        assertEquals(1, students.get(0).getId());
        assertEquals("Ann", students.get(0).getFirstName());
        assertNotNull(students.get(0).getCreatedAt());
        assertEquals("Bob", students.get(1).getFirstName());
    }

    @Test
    void rowAsBeanFillsAGivenBean() {
        final Student target = new Student();
        final Student result = DBUtil.queryForFirstRow(this.con, SQL, new RowAsBean<>(target));
        assertSame(target, result);
        assertEquals("Ann", target.getFirstName());
    }

    @Test
    void rowAsBeanReadsTimestampsInUtc() {
        final Student fromClass = DBUtil.queryForFirstRow(this.con, SQL, new UTCRowAsBean<Student>(Student.class));
        assertEquals(NOON_UTC, fromClass.getCreatedAt().getTime());
        final Student fromBean = DBUtil.queryForFirstRow(this.con, SQL, new UTCRowAsBean<>(new Student()));
        assertEquals(NOON_UTC, fromBean.getCreatedAt().getTime());

        final TimeZone utc = TimeZone.getTimeZone("UTC");
        assertEquals(NOON_UTC, DBUtil.queryForFirstRow(this.con, SQL, new RowAsBean<Student>(new Student(), utc))
                .getCreatedAt().getTime());
        assertEquals(NOON_UTC, DBUtil.queryForFirstRow(this.con, SQL, new RowAsBean<Student>(Student.class, utc))
                .getCreatedAt().getTime());
        final Student noCamel = DBUtil.queryForFirstRow(this.con, SQL, new RowAsBean<Student>(Student.class, utc, true));
        assertEquals("Ann", noCamel.getFirstName());
    }

    @Test
    void rowAsBeanOptions() {
        final RowAsBean<Student> parser = new RowAsBean<>(Student.class, false);
        assertFalse(parser.isUnderscoreColumnNamesToCamelCase());
        parser.setUnderscoreColumnNamesToCamelCase(true);
        assertTrue(parser.isUnderscoreColumnNamesToCamelCase());
        assertTrue(parser.isClobValuesToString());
        parser.setClobValuesToString(false);
        assertFalse(parser.isClobValuesToString());
        assertNull(parser.getTimeZone());
        final TimeZone utc = TimeZone.getTimeZone("UTC");
        parser.setTimeZone(utc);
        assertSame(utc, parser.getTimeZone());
    }

    @Test
    void otherSimpleParsers() {
        assertEquals(List.of(1, "Ann"), DBUtil.queryForFirstRow(this.con, "SELECT id, first_name FROM student ORDER BY id",
                new RowAsList()));
        assertEquals("Ann", DBUtil.queryForFirstRow(this.con, SQL, new SingleStringValue("FIRST_NAME")));
        assertEquals("1", DBUtil.queryForFirstRow(this.con, SQL, new SingleStringValue(1)));
        assertEquals(1, DBUtil.queryForFirstRow(this.con, SQL, new SingleValue(1)));
    }

    @Test
    void utcDatesCarryTheUtcZone() {
        final Date date = new Date(1000L);
        final UTCDate utcDate = new UTCDate(date);
        assertEquals(date, utcDate.getDate());
        assertEquals(0, utcDate.getTimezone().getRawOffset());
        assertEquals("UTC", utcDate.getTimezone().getID());
        assertNotNull(new UTCDate().getDate());
        assertNotNull(utcDate.toString());
    }
}
