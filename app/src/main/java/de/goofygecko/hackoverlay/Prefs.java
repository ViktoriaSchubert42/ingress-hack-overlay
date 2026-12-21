package de.goofygecko.hackoverlay;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;

/** Shared preference keys and defaults used by the settings screen and the overlay. */
final class Prefs {
    static final String FILE = "hackoverlay";

    static final String BUTTON_COLOR = "button_color";
    static final String FACTION = "faction";          // index into FACTION_NAMES, -1 = not chosen yet
    static final String VERTICAL = "vertical";        // false = buttons in a row, true = in a column
    static final String BUTTON_SIZE = "button_size";
    static final String HIDDEN = "hidden";           // buttons hidden by the user, e.g. for a screenshot
    static final String SERVICE_ON = "service_on";   // overlay started and not stopped by the user

    /**
     * Portal mod slots 0–3 (top left, top right, bottom left, bottom right). Each holds an index into
     * the mod lists below: 0 = empty, then common, rare, very rare.
     */
    static final int MOD_SLOTS = 4;
    static final String[] MH_NAMES = {"Empty", "Common multihack", "Rare multihack", "Very rare multihack"};
    static final int[] MH_HACK_BONUS = {0, 4, 8, 12};
    static final int[] MH_ICONS = {0, R.drawable.mod_mh_common, R.drawable.mod_mh_rare, R.drawable.mod_mh_veryrare};
    static final int BASE_HACKS = 4;

    static final String[] HS_NAMES = {"Empty", "Common heat sink", "Rare heat sink", "Very rare heat sink"};
    static final int[] HS_PERCENT = {0, 20, 50, 70};  // cooldown decrease
    static final int[] HS_ICONS = {0, R.drawable.mod_hs_common, R.drawable.mod_hs_rare, R.drawable.mod_hs_veryrare};

    /**
     * The game's cooldown between two hacks without heat sinks, on a portal of the player's own
     * faction and on any other. Ingress changes these at times, so the user can set each one,
     * either as a time or as a reduction of the default in percent. Only one of the two is ever
     * stored. They apply to every Hacking Speed Timer.
     */
    static final String OWN_COOLDOWN = "base_cooldown_own";
    static final String OTHER_COOLDOWN = "base_cooldown_other";
    static final String OWN_REDUCTION = "base_reduction_own";
    static final String OTHER_REDUCTION = "base_reduction_other";
    static final int NO_REDUCTION = -1;
    static final int MAX_REDUCTION = 99;
    static final int DEFAULT_OWN_COOLDOWN_SECS = 180;
    static final int DEFAULT_OTHER_COOLDOWN_SECS = 300;

    /** How long a burned-out portal rests, in minutes; applies to every Portal Burnout Refresh. */
    static final String BURNOUT_MINS = "burnout_mins";
    static final int DEFAULT_BURNOUT_MINS = 4 * 60;
    static final int MAX_BURNOUT_MINS = 24 * 60;

    static final int DEFAULT_COUNTDOWN_START = 4;
    static final int MAX_COOLDOWN_SECS = 3600;
    static final int MAX_COUNTDOWN = 50;
    static final int DEFAULT_DRONE_MINS = 60;
    static final int MAX_DRONE_MINS = 60;
    static final int MIN_BUTTON_SIZE = 33;
    static final int MAX_BUTTON_SIZE = 100;

    /**
     * Button background choices, in the order shown on the settings screen. The colors are deep,
     * dark shades so the buttons stand apart from the game's bright links and fields.
     */
    static final String[] COLOR_NAMES = {"Black", "Green", "Red", "Blue"};
    static final int[] COLOR_VALUES = {
            Color.argb(200, 0, 0, 0),
            Color.argb(225, 0x14, 0x3D, 0x24),
            Color.argb(225, 0x4A, 0x16, 0x16),
            Color.argb(225, 0x14, 0x26, 0x4A),
    };

    static final String[] FACTION_NAMES = {"Enlightenment", "Resistance"};
    static final int[] FACTION_COLORS = {Color.rgb(0x00, 0xD0, 0x00), Color.rgb(0x1E, 0x90, 0xFF)};
    static final int[] FACTION_LOGOS = {R.drawable.logo_enl, R.drawable.logo_res};

    private Prefs() {}

    static SharedPreferences get(Context context) {
        return context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    static int buttonSize(SharedPreferences p) {
        return clamp(p.getInt(BUTTON_SIZE, MAX_BUTTON_SIZE), MIN_BUTTON_SIZE, MAX_BUTTON_SIZE);
    }

    static boolean hidden(SharedPreferences p) {
        return p.getBoolean(HIDDEN, false);
    }

    static boolean serviceOn(SharedPreferences p) {
        return p.getBoolean(SERVICE_ON, false);
    }

    static boolean vertical(SharedPreferences p) {
        return p.getBoolean(VERTICAL, true);
    }

    /**
     * Hacks a portal allows with these mods: the base hacks plus the full bonus of the rarest
     * multihack, plus half the bonus of every other multihack.
     */
    static int portalHacks(int[] mods) {
        int best = 0, sum = 0;
        for (int m : mods) {
            int bonus = MH_HACK_BONUS[m];
            best = Math.max(best, bonus);
            sum += bonus;
        }
        return BASE_HACKS + best + (sum - best) / 2;
    }

    static int burnoutMins(SharedPreferences p) {
        return clamp(p.getInt(BURNOUT_MINS, DEFAULT_BURNOUT_MINS), 1, MAX_BURNOUT_MINS);
    }

    /** Cooldown in seconds without heat sinks, on a portal of the own faction or on any other. */
    static int baseCooldown(SharedPreferences p, boolean own) {
        int pct = reduction(p, own);
        if (pct != NO_REDUCTION) return reducedCooldown(own, pct);
        return clamp(p.getInt(own ? OWN_COOLDOWN : OTHER_COOLDOWN, defaultCooldown(own)), 1, MAX_COOLDOWN_SECS);
    }

    /** The reduction in percent, or NO_REDUCTION if a time is set instead. */
    static int reduction(SharedPreferences p, boolean own) {
        return clamp(p.getInt(own ? OWN_REDUCTION : OTHER_REDUCTION, NO_REDUCTION), NO_REDUCTION, MAX_REDUCTION);
    }

    static int defaultCooldown(boolean own) {
        return own ? DEFAULT_OWN_COOLDOWN_SECS : DEFAULT_OTHER_COOLDOWN_SECS;
    }

    /** The default cooldown minus pct percent, rounded to whole seconds (.5 rounds up). */
    static int reducedCooldown(boolean own, int pct) {
        return (defaultCooldown(own) * (100 - pct) + 50) / 100;
    }

    /** Stores a reduction, or the time if there is none, and removes the other one. */
    static void putBaseCooldown(SharedPreferences.Editor e, boolean own, int secs, int pct) {
        String timeKey = own ? OWN_COOLDOWN : OTHER_COOLDOWN;
        String reductionKey = own ? OWN_REDUCTION : OTHER_REDUCTION;
        if (pct == NO_REDUCTION) {
            e.putInt(timeKey, secs).remove(reductionKey);
        } else {
            e.putInt(reductionKey, pct).remove(timeKey);
        }
    }

    /**
     * Hack cooldown in seconds with these heat sinks: the base cooldown, times (1 - h) for the
     * rarest heat sink and (1 - x / 2) for each further one, rounded to whole seconds (.5 and
     * above rounds up).
     */
    static int heatsinkCooldown(int[] mods, int baseSecs) {
        int[] pct = new int[mods.length];
        for (int i = 0; i < mods.length; i++) pct[i] = HS_PERCENT[mods[i]];
        java.util.Arrays.sort(pct);
        // Whole-number maths: (100 - h) / 100 for the rarest, (200 - x) / 200 for the others.
        long num = baseSecs;
        long den = 1;
        for (int i = pct.length - 1; i >= 0; i--) {
            boolean rarest = i == pct.length - 1;
            num *= (rarest ? 100 : 200) - pct[i];
            den *= rarest ? 100 : 200;
        }
        return (int) ((2 * num + den) / (2 * den));
    }

    static int faction(SharedPreferences p) {
        return clamp(p.getInt(FACTION, -1), -1, FACTION_NAMES.length - 1);
    }

    static int buttonColorIndex(SharedPreferences p) {
        return clamp(p.getInt(BUTTON_COLOR, 0), 0, COLOR_VALUES.length - 1);  // black by default
    }

    static int buttonColor(SharedPreferences p) {
        return COLOR_VALUES[buttonColorIndex(p)];
    }

    static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }
}
