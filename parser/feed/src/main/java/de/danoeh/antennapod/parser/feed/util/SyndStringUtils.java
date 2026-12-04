package de.danoeh.antennapod.parser.feed.util;

import org.apache.commons.lang3.StringUtils;

public class SyndStringUtils {
    private SyndStringUtils() {

    }

    /**
     * Trims all whitespace from beginning and ending of a String. {{@link String#trim()}} only trims spaces.
     */
    public static String trimAllWhitespace(String string) {
        return StringUtils.strip(string);
    }
}
