package util;

import java.util.*;

/**
 * Compact, zero-dependency RFC-8259 UTF-8 JSON parser for externalized EN/TH scripts & tells.
 * Returns LinkedHashMap<String, Object>, ArrayList<Object>, String, Number, Boolean, or null.
 */
public final class MiniJson {
    private final String s;
    private int pos;

    private MiniJson(String s) {
        this.s = s;
    }

    public static Object parse(String json) {
        if (json == null) return null;
        String clean = json.startsWith("\uFEFF") ? json.substring(1) : json;
        MiniJson p = new MiniJson(clean);
        p.skipWs();
        return p.readValue();
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Object> parseObject(String json) {
        Object v = parse(json);
        return (v instanceof Map<?, ?>) ? (Map<String, Object>) v : Collections.emptyMap();
    }

    private Object readValue() {
        skipWs();
        if (pos >= s.length()) return null;
        char c = s.charAt(pos);
        return switch (c) {
            case '{' -> readObject();
            case '[' -> readArray();
            case '"' -> readString();
            case 't' -> readLiteral("true", Boolean.TRUE);
            case 'f' -> readLiteral("false", Boolean.FALSE);
            case 'n' -> readLiteral("null", null);
            default  -> readNumber();
        };
    }

    private Map<String, Object> readObject() {
        Map<String, Object> map = new LinkedHashMap<>();
        pos++; // '{'
        skipWs();
        if (pos < s.length() && s.charAt(pos) == '}') {
            pos++;
            return map;
        }
        while (pos < s.length()) {
            skipWs();
            String key = readString();
            skipWs();
            expect(':');
            Object val = readValue();
            map.put(key, val);
            skipWs();
            if (pos < s.length() && s.charAt(pos) == ',') {
                pos++;
            } else {
                expect('}');
                break;
            }
        }
        return map;
    }

    private List<Object> readArray() {
        List<Object> list = new ArrayList<>();
        pos++; // '['
        skipWs();
        if (pos < s.length() && s.charAt(pos) == ']') {
            pos++;
            return list;
        }
        while (pos < s.length()) {
            list.add(readValue());
            skipWs();
            if (pos < s.length() && s.charAt(pos) == ',') {
                pos++;
            } else {
                expect(']');
                break;
            }
        }
        return list;
    }

    private String readString() {
        expect('"');
        StringBuilder sb = new StringBuilder();
        while (pos < s.length()) {
            char c = s.charAt(pos++);
            if (c == '"') return sb.toString();
            if (c == '\\' && pos < s.length()) {
                char e = s.charAt(pos++);
                switch (e) {
                    case '"', '\\', '/' -> sb.append(e);
                    case 'b' -> sb.append('\b');
                    case 'f' -> sb.append('\f');
                    case 'n' -> sb.append('\n');
                    case 'r' -> sb.append('\r');
                    case 't' -> sb.append('\t');
                    case 'u' -> {
                        if (pos + 4 <= s.length()) {
                            int cp = Integer.parseInt(s.substring(pos, pos + 4), 16);
                            sb.append((char) cp);
                            pos += 4;
                        }
                    }
                    default -> sb.append(e);
                }
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private Number readNumber() {
        int start = pos;
        if (pos < s.length() && s.charAt(pos) == '-') pos++;
        boolean isFloat = false;
        while (pos < s.length()) {
            char c = s.charAt(pos);
            if (c >= '0' && c <= '9') {
                pos++;
            } else if (c == '.' || c == 'e' || c == 'E' || c == '+' || c == '-') {
                if (pos == start) break;
                isFloat = true;
                pos++;
            } else {
                break;
            }
        }
        String num = s.substring(start, pos);
        if (num.isEmpty()) throw new IllegalArgumentException("Invalid JSON token at " + pos);
        return isFloat ? Double.parseDouble(num) : Integer.parseInt(num);
    }

    private Object readLiteral(String lit, Object val) {
        if (s.startsWith(lit, pos)) {
            pos += lit.length();
            return val;
        }
        throw new IllegalArgumentException("Expected " + lit + " at " + pos);
    }

    private void expect(char ch) {
        skipWs();
        if (pos >= s.length() || s.charAt(pos) != ch) {
            throw new IllegalArgumentException("Expected '" + ch + "' at " + pos);
        }
        pos++;
    }

    private void skipWs() {
        while (pos < s.length()) {
            char c = s.charAt(pos);
            if (c == ' ' || c == '\t' || c == '\r' || c == '\n') pos++;
            else break;
        }
    }
}
