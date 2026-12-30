// JsonSimples.java - Zero-dependency JSON reader and serializer used by the JavaFX desktop client.

// Import Java collections used to represent parsed JSON arrays and objects.
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Lightweight recursive-descent JSON parser and Map-to-JSON serializer.
public class JsonSimples {

    // Raw JSON text currently being parsed.
    private final String s;
    // Current character cursor position inside the raw JSON string.
    private int i = 0;

    // Private constructor initializing the parser state for a single JSON string.
    private JsonSimples(String s) {
        this.s = s;
    }

    // Parse a JSON string into Java Maps, Lists, Strings, Numbers, Booleans, or null.
    public static Object ler(String texto) {
        // Return null safely for empty or whitespace-only payloads (e.g., HTTP 204).
        if (texto == null || texto.isBlank()) return null;
        // Start recursive-descent parsing from the root JSON value.
        return new JsonSimples(texto).valor();
    }

    // Serialize a Java Map<String, ?> into a RFC 8259-compliant JSON object string.
    public static String escrever(Map<String, ?> dados) {
        // Open JSON object brace.
        StringBuilder sb = new StringBuilder("{");
        // Track whether the current entry is the first key-value pair (to insert commas properly).
        boolean primeiro = true;
        // Iterate over each map entry in deterministic order.
        for (Map.Entry<String, ?> e : dados.entrySet()) {
            // Append comma separator before every entry after the first.
            if (!primeiro) sb.append(',');
            primeiro = false;
            // Write escaped key name wrapped in double quotes followed by colon.
            sb.append('"').append(escapar(e.getKey())).append("\":");
            // Read entry value to determine its JSON representation.
            Object v = e.getValue();
            if (v == null) {
                // Serialize Java null as JSON literal null.
                sb.append("null");
            } else if (v instanceof Boolean || v instanceof Number) {
                // Serialize booleans and numbers unquoted.
                sb.append(v);
            } else {
                // Serialize all other values as escaped JSON strings.
                sb.append('"').append(escapar(v.toString())).append('"');
            }
        }
        // Close JSON object brace and return resulting string.
        sb.append('}');
        return sb.toString();
    }

    // Escape special characters inside JSON strings (quotes, backslashes, and control characters).
    private static String escapar(String texto) {
        StringBuilder sb = new StringBuilder();
        // Inspect every character sequentially.
        for (int k = 0; k < texto.length(); k++) {
            char c = texto.charAt(k);
            // Replace characters that require JSON backslash escaping.
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> sb.append(c);
            }
        }
        return sb.toString();
    }

    // Dispatch parsing based on the next non-whitespace token character.
    private Object valor() {
        espacos();
        char c = s.charAt(i);
        // Dispatch objects, arrays, strings, boolean/null literals, or numbers.
        if (c == '{') return objeto();
        if (c == '[') return lista();
        if (c == '"') return texto();
        if (s.startsWith("true", i)) { i += 4; return Boolean.TRUE; }
        if (s.startsWith("false", i)) { i += 5; return Boolean.FALSE; }
        if (s.startsWith("null", i)) { i += 4; return null; }
        return numero();
    }

    // Parse a JSON object "{ key: value, ... }" into a LinkedHashMap preserving key order.
    private Map<String, Object> objeto() {
        Map<String, Object> m = new LinkedHashMap<>();
        // Consume opening '{'.
        i++;
        espacos();
        // Handle empty JSON object "{}".
        if (s.charAt(i) == '}') { i++; return m; }
        // Parse key-value pairs until closing '}'.
        while (true) {
            espacos();
            // Parse the string key.
            String chave = texto();
            espacos();
            // Consume separating ':'.
            i++;
            // Recursively parse the associated JSON value.
            m.put(chave, valor());
            espacos();
            // Consume ',' to continue or '}' to terminate the object.
            if (s.charAt(i++) == '}') return m;
        }
    }

    // Parse a JSON array "[ value, ... ]" into an ArrayList.
    private List<Object> lista() {
        List<Object> l = new ArrayList<>();
        // Consume opening '['.
        i++;
        espacos();
        // Handle empty JSON array "[]".
        if (s.charAt(i) == ']') { i++; return l; }
        // Parse elements until closing ']'.
        while (true) {
            // Recursively parse next array element.
            l.add(valor());
            espacos();
            // Consume ',' to continue or ']' to terminate the array.
            if (s.charAt(i++) == ']') return l;
        }
    }

    // Parse a double-quoted JSON string, decoding standard and hex Unicode escape sequences.
    private String texto() {
        StringBuilder sb = new StringBuilder();
        // Consume opening '"'.
        i++;
        while (true) {
            char c = s.charAt(i++);
            // Terminate string upon unescaped closing quote.
            if (c == '"') return sb.toString();
            if (c == '\\') {
                // Decode escaped character immediately following backslash.
                char e = s.charAt(i++);
                switch (e) {
                    case 'n' -> sb.append('\n');
                    case 'r' -> sb.append('\r');
                    case 't' -> sb.append('\t');
                    case 'u' -> {
                        // Parse 4-digit hexadecimal Unicode code point.
                        sb.append((char) Integer.parseInt(s.substring(i, i + 4), 16));
                        i += 4;
                    }
                    default -> sb.append(e);
                }
            } else {
                // Append ordinary literal character.
                sb.append(c);
            }
        }
    }

    // Parse an integer or floating-point JSON number into Long or Double.
    private Number numero() {
        int ini = i;
        // Advance cursor across all valid numeric characters.
        while (i < s.length() && "+-0123456789.eE".indexOf(s.charAt(i)) >= 0) i++;
        String n = s.substring(ini, i);
        // Return Double for decimals/scientific notation, otherwise Long.
        if (n.contains(".") || n.contains("e") || n.contains("E")) return Double.valueOf(n);
        return Long.valueOf(n);
    }

    // Advance the cursor past any whitespace characters.
    private void espacos() {
        while (i < s.length() && Character.isWhitespace(s.charAt(i))) i++;
    }
}
