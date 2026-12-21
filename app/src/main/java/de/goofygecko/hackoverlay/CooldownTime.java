package de.goofygecko.hackoverlay;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads and writes times: cooldowns as minutes and seconds ("5:00") or only seconds ("300"), the
 * portal burnout as hours and minutes ("4:30") or only hours ("4").
 */
final class CooldownTime {
    static final int INVALID = -1;
    private static final Pattern NUMBER = Pattern.compile("[0-9]{1,5}");
    private static final Pattern WITH_COLON = Pattern.compile("([0-9]{1,3}):([0-5]?[0-9])");

    private CooldownTime() {}

    /** Seconds from "5:00" or "300", or INVALID if it's neither or not within 1–max seconds. */
    static int parse(String text, int max) {
        return parse(text, 1, max);
    }

    /** Minutes from "4:30" or "4" (hours), or INVALID if it's neither or not within 1–max minutes. */
    static int parseHours(String text, int max) {
        return parse(text, 60, max);
    }

    /** A whole number of percent from 0 to max, or INVALID. */
    static int parsePercent(String text, int max) {
        String s = text.trim();
        if (!NUMBER.matcher(s).matches()) return INVALID;
        int value = Integer.parseInt(s);
        return value <= max ? value : INVALID;
    }

    /** A number without a colon counts in units of plainUnit, e.g. 60 when it stands for hours. */
    private static int parse(String text, int plainUnit, int max) {
        String s = text.trim();
        int value;
        Matcher m = WITH_COLON.matcher(s);
        if (m.matches()) {
            value = Integer.parseInt(m.group(1)) * 60 + Integer.parseInt(m.group(2));
        } else if (NUMBER.matcher(s).matches()) {
            value = Integer.parseInt(s) * plainUnit;
        } else {
            return INVALID;
        }
        return value >= 1 && value <= max ? value : INVALID;
    }

    /** Seconds as minutes:seconds, or minutes as hours:minutes, e.g. 300 → "5:00". */
    static String format(int value) {
        return String.format(Locale.US, "%d:%02d", value / 60, value % 60);
    }
}
