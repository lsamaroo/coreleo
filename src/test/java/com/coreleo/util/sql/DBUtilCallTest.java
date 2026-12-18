package com.coreleo.util.sql;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.Types;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.coreleo.util.sql.call.NullParameter;
import com.coreleo.util.sql.call.OutParameter;
import com.coreleo.util.sql.call.SimpleOut;

public class DBUtilCallTest {

    public static int addOne(final int x) {
        return x + 1;
    }

    public static String greet(final String name) {
        return name == null ? "nobody" : "hi " + name;
    }

    private Connection con;

    @BeforeEach
    void open() throws Exception {
        this.con = DriverManager.getConnection("jdbc:h2:mem:dbcall;DB_CLOSE_DELAY=-1");
        try (Statement st = this.con.createStatement()) {
            st.execute("CREATE ALIAS IF NOT EXISTS ADD_ONE FOR \"com.coreleo.util.sql.DBUtilCallTest.addOne\"");
            st.execute("CREATE ALIAS IF NOT EXISTS GREET FOR \"com.coreleo.util.sql.DBUtilCallTest.greet\"");
        }
    }

    @AfterEach
    void close() throws Exception {
        this.con.close();
    }

    @Test
    void readsAnOutParameterFromAFunction() {
        final List<OutParameter> out = DBUtil.call(this.con, "{ ? = CALL ADD_ONE(?) }", new SimpleOut(Types.INTEGER), 41);
        assertEquals(1, out.size());
        assertEquals(42, out.get(0).getValue());
        assertEquals(1, out.get(0).getIndex());
    }

    @Test
    void acceptsAListOfParameters() {
        final List<OutParameter> out = DBUtil.call(this.con, "{ ? = CALL GREET(?) }",
                List.<Object>of(new SimpleOut(Types.VARCHAR), "ann"));
        assertEquals("hi ann", out.get(0).getValue());
    }

    @Test
    void bindsNullParameters() {
        final List<OutParameter> out = DBUtil.call(this.con, "{ ? = CALL GREET(?) }", new SimpleOut(Types.VARCHAR),
                new NullParameter(Types.VARCHAR));
        assertEquals("nobody", out.get(0).getValue());
    }

    @Test
    void callsWithoutParameters() {
        assertTrue(DBUtil.call(this.con, "{ CALL ADD_ONE(1) }").isEmpty());
        assertTrue(DBUtil.call(this.con, "{ CALL ADD_ONE(1) }", (Object[]) null).isEmpty());
    }

    @Test
    void failuresBecomeSimpleSqlExceptions() {
        assertThrows(SimpleSqlException.class, () -> DBUtil.call(this.con, "{ CALL NO_SUCH_FUNCTION(?) }", 1));
    }
}
