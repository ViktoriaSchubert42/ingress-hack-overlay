package de.goofygecko.hackoverlay;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Reads and writes cooldown times, typed as minutes and seconds ("5:00") or as seconds ("300"). */
final class CooldownTime {
    static final int INVALID = -1;
    private static final Pattern SECONDS = Pattern.compile("[0-9]{1,5}");
    private static final Pattern MINUTES_SECONDS = Pattern.compile("([0-9]{1,3}):([0-5]?[0-9])");

    private CooldownTime() {}

    /** Seconds from "5:00" or "300", or INVALID if it's neither or not within 1–max seconds. */
    static int parse(String text, int max) {
        String s = text.trim();
        int secs;
        Matcher m = MINUTES_SECONDS.matcher(s);
        if (m.matches()) {
            secs = Integer.parseInt(m.group(1)) * 60 + Integer.parseInt(m.group(2));
        } else if (SECONDS.matcher(s).matches()) {
            secs = Integer.parseInt(s);
        } else {
            return INVALID;
        }
        return secs >= 1 && secs <= max ? secs : INVALID;
    }

    /** E.g. 300 → "5:00". */
    static String format(int secs) {
        return String.format(Locale.US, "%d:%02d", secs / 60, secs % 60);
    }
}
