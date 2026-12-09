package org.delcom.ifs25049springbootdietworkouttracker.adapter.ai;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MiniJsonTest {

    @Test
    @SuppressWarnings("unchecked")
    void parsesNestedStructures() {
        Map<String, Object> root = (Map<String, Object>) MiniJson.parse(
                " {\"a\": [1, 2.5, -3e2], \"b\": {\"c\": true, \"d\": false, \"e\": null}, \"f\": \"x\"} ");
        List<Object> a = (List<Object>) root.get("a");
        assertEquals(3, a.size());
        assertEquals(2.5, (Double) a.get(1), 0.0001);
        assertEquals(-300.0, (Double) a.get(2), 0.0001);
        Map<String, Object> b = (Map<String, Object>) root.get("b");
        assertEquals(Boolean.TRUE, b.get("c"));
        assertEquals(Boolean.FALSE, b.get("d"));
        assertNull(b.get("e"));
        assertTrue(b.containsKey("e"));
        assertEquals("x", root.get("f"));
    }

    @Test
    void parsesEmptyContainers() {
        assertTrue(((Map<?, ?>) MiniJson.parse("{}")).isEmpty());
        assertTrue(((List<?>) MiniJson.parse("[ ]")).isEmpty());
    }

    @Test
    void parsesEscapes() {
        assertEquals("a\"b\\c\nd\te\rf\bg\fh/i\u00e9j", MiniJson.parse(
                "\"a\\\"b\\\\c\\nd\\te\\rf\\bg\\fh\\/i\\u00e9j\""));
    }

    @Test
    void rejectsMalformedJson() {
        assertThrows(IllegalArgumentException.class, () -> MiniJson.parse(""));
        assertThrows(IllegalArgumentException.class, () -> MiniJson.parse("{\"a\" 1}"));
        assertThrows(IllegalArgumentException.class, () -> MiniJson.parse("{\"a\":1"));
        assertThrows(IllegalArgumentException.class, () -> MiniJson.parse("[1,2"));
        assertThrows(IllegalArgumentException.class, () -> MiniJson.parse("\"abc"));
        assertThrows(IllegalArgumentException.class, () -> MiniJson.parse("1 2"));
        assertThrows(IllegalArgumentException.class, () -> MiniJson.parse("@"));
    }
}
