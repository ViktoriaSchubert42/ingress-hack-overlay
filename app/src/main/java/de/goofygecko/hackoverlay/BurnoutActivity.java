package de.goofygecko.hackoverlay;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/** Settings page of a Portal Burnout Refresh: how long a burned-out portal has to rest. */
public class BurnoutActivity extends Activity {
    static final String EXTRA_LABEL = "label";

    private SharedPreferences prefs;
    private EditText input;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = Prefs.get(this);
        String usual = CooldownTime.format(Prefs.DEFAULT_BURNOUT_MINS);

        int pad = dp(20);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(pad, pad * 2, pad, pad);

        TextView title = new TextView(this);
        String name = getIntent().getStringExtra(EXTRA_LABEL);
        title.setText(name != null ? name : Timers.name(Timers.BURNOUT));
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 26);
        col.addView(title);

        TextView help = new TextView(this);
        help.setText("How long a burned-out portal has to rest. This is usually 4 hours, but Ingress sometimes "
                + "changes it. Type hours and minutes (4:30) or only hours (4).\n\n"
                + "The time applies to all your " + Timers.name(Timers.BURNOUT) + " buttons. A timer that is "
                + "already running keeps its old time until you start it again.");
        help.setPadding(0, dp(12), 0, dp(16));
        col.addView(help);

        TextView label = new TextView(this);
        label.setText("Burnout time (hours:minutes)");
        col.addView(label);

        int mins = Prefs.burnoutMins(prefs);
        TextView meaning = new TextView(this);
        meaning.setText(meaning(mins));
        input = new EditText(this);
        // Digits and a colon.
        input.setInputType(InputType.TYPE_CLASS_DATETIME | InputType.TYPE_DATETIME_VARIATION_TIME);
        input.setContentDescription("Burnout time in hours and minutes");
        input.setSelectAllOnFocus(true);
        input.setText(CooldownTime.format(mins));
        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                meaning.setText(meaning(typed()));
            }
        });
        col.addView(input, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        col.addView(meaning);

        Button reset = new Button(this);
        reset.setText("Reset to " + usual);
        reset.setOnClickListener(v -> input.setText(usual));
        col.addView(reset);

        Button save = new Button(this);
        save.setText("Save");
        save.setOnClickListener(v -> {
            if (typed() == CooldownTime.INVALID) {
                input.requestFocus();
                Toast.makeText(this, meaning(CooldownTime.INVALID), Toast.LENGTH_LONG).show();
                return;
            }
            saveValue();
            Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show();
            finish();
        });
        col.addView(save);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(col);
        MainActivity.keepClearOfSystemBars(scroll);
        setContentView(scroll);
    }

    @Override
    protected void onPause() {
        super.onPause();
        saveValue();
    }

    private int typed() {
        return CooldownTime.parseHours(input.getText().toString(), Prefs.MAX_BURNOUT_MINS);
    }

    /** Text that isn't a time leaves the saved one as it is. */
    private void saveValue() {
        int mins = typed();
        if (mins != CooldownTime.INVALID) prefs.edit().putInt(Prefs.BURNOUT_MINS, mins).apply();
    }

    /** How the typed time is understood, e.g. "= 4 h 30 min". */
    private static String meaning(int mins) {
        return mins == CooldownTime.INVALID
                ? "Type a time like 4:30 or 4, up to " + CooldownTime.format(Prefs.MAX_BURNOUT_MINS)
                : "= " + mins / 60 + " h " + mins % 60 + " min";
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
