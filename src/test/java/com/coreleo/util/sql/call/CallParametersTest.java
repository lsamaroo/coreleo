package com.coreleo.util.sql.call;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Proxy;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.List;

import org.junit.jupiter.api.Test;

class CallParametersTest {

    private static final Timestamp WHEN = new Timestamp(1_700_000_000_000L);
    private static final Object OBJECT = new Object();

    /** A CallableStatement that returns fixed values for the getters SimpleOut uses. */
    private static CallableStatement stub(final ResultSet resultSet, final Connection con) {
        return (CallableStatement) Proxy.newProxyInstance(CallParametersTest.class.getClassLoader(),
                new Class<?>[] { CallableStatement.class }, (proxy, method, args) -> {
                    switch (method.getName()) {
                    case "getDouble":
                        return 2.5d;
                    case "getFloat":
                        return 1.5f;
                    case "getInt":
                        return 7;
                    case "getString":
                        return "text";
                    case "getTimestamp":
                        return WHEN;
                    case "getObject":
                        return resultSet != null ? resultSet : OBJECT;
                    case "getConnection":
                        return con;
                    default:
                        return null;
                    }
                });
    }

    private static Object read(final int type) throws Exception {
        final SimpleOut out = new SimpleOut(type);
        out.setIndex(1);
        out.setValue(stub(null, null));
        return out.getValue();
    }

    @Test
    void readsEachSupportedType() throws Exception {
        assertEquals(2.5d, read(Types.DOUBLE));
        assertEquals(1.5f, read(Types.FLOAT));
        assertEquals(7, read(Types.INTEGER));
        assertEquals(7, read(Types.BIGINT));
        assertEquals(7, read(Types.TINYINT));
        assertEquals(7, read(Types.NUMERIC));
        assertEquals("text", read(Types.VARCHAR));
        assertEquals("text", read(Types.LONGVARCHAR));
        assertEquals("text", read(Types.CHAR));
        assertEquals(WHEN, read(Types.DATE));
        assertEquals(WHEN, read(Types.TIMESTAMP));
        assertSame(OBJECT, read(Types.OTHER));
    }

    @Test
    void simpleOutHoldsItsSettings() {
        final SimpleOut out = new SimpleOut(Types.INTEGER);
        assertEquals(Types.INTEGER, out.getType());
        out.setType(Types.VARCHAR);
        out.setIndex(3);
        assertEquals(Types.VARCHAR, out.getType());
        assertEquals(3, out.getIndex());
        assertNull(out.getValue());
        assertEquals("OUT", out.toString());
    }

    @Test
    void nullParametersKeepTheirType() {
        final NullParameter p = new NullParameter(Types.INTEGER);
        assertEquals(Types.INTEGER, p.getType());
        p.setType(Types.VARCHAR);
        assertEquals(Types.VARCHAR, p.getType());
        assertEquals("NULL parameter", p.toString());
    }

    @Test
    void resultSetOutParsesTheReturnedRows() throws Exception {
        final boolean[] closed = { false };
        final ResultSet rs = (ResultSet) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[] { ResultSet.class }, (proxy, method, args) -> {
                    if (method.getName().equals("close")) {
                        closed[0] = true;
                    }
                    return null;
                });
        final ResultSetOut out = new ResultSetOut(Types.OTHER, (con, set) -> List.of("parsed"));
        out.setIndex(2);
        out.setValue(stub(rs, null));
        assertEquals(List.of("parsed"), out.getValue());
        assertTrue(closed[0], "the result set is closed after parsing");
    }
}
