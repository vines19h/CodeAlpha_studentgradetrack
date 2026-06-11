package com.gradetracker;

import java.util.regex.*;

/** Minimal JSON key extractor — avoids external dependencies. */
public class SimpleJson {

    /** Extract a string value for a given key from a flat JSON object. */
    public String getString(String json, String key) {
        // Match "key": "value"
        Pattern p = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*\"([^\"]*)\"");
        Matcher m = p.matcher(json);
        if (m.find()) return m.group(1);
        // Also try unquoted numbers / booleans
        Pattern p2 = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*([\\d.]+)");
        Matcher m2 = p2.matcher(json);
        if (m2.find()) return m2.group(1);
        return null;
    }
}
