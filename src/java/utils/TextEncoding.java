package utils;

public class TextEncoding {
    private TextEncoding() {
    }

    public static String fixIfMojibake(String s) {
        if (s == null || s.isEmpty()) {
            return s;
        }

        // Heuristics: common UTF-8-as-ISO-8859-1 artifacts in Vietnamese text
        if (!(s.contains("Ã") || s.contains("Æ") || s.contains("áº") || s.contains("á»") || s.contains("Â"))) {
            return s;
        }

        try {
            return new String(s.getBytes("ISO-8859-1"), "UTF-8");
        } catch (Exception e) {
            return s;
        }
    }
}

