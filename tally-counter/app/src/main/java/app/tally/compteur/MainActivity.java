package app.tally.compteur;

import android.app.Activity;
import android.app.Dialog;
import android.content.SharedPreferences;
import android.content.Intent;
import android.net.Uri;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.BitmapFactory;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.CountDownTimer;
import android.os.Bundle;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.MotionEvent;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.EditText;
import android.widget.Button;
import android.widget.Toast;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Locale;
import java.util.Date;
import java.text.SimpleDateFormat;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * A small, offline counting tool for everyday field use.
 * Each category is stored locally on the device.
 */
public class MainActivity extends Activity {
    private static final String PREFS_NAME = "tally_preferences";
    private static final String KEY_OLD_COUNT = "count";
    private static final String KEY_THEME = "theme";
    private static final String KEY_ACCENT = "accent";
    private static final String KEY_COUNT_PREFIX = "count_";
    private static final String KEY_TAB_ORDER = "tab_order";
    private static final String KEY_SIMPLE_COUNT = "simple_count";
    private static final String KEY_DOG_TAPS = "dog_nose_taps";
    private static final String KEY_PATTOUNE_UNLOCKED = "pattoune_unlocked";
    private static final String KEY_SIERA_LOG = "siera_log_v1";
    private static final String KEY_SIERA_ALLOWED = "siera_allowed_count";
    private static final String KEY_SIERA_REDIRECTED = "siera_redirected_count";
    private static final String KEY_EMERGENCY_DELAY = "emergency_delay_seconds";

    private SharedPreferences preferences;
    private String selectedThemeId = "night";
    private String selectedAccentId = "violet";
    private ThemePalette palette;
    private long simpleCount = 0L;
    private boolean pattouneUnlocked = false;
    private int emergencyDelaySeconds = 5;
    private CountDownTimer emergencyTimer;
    private boolean emergencyWaiting = false;
    private boolean emergencyReady = false;
    private TextView emergencyButton;
    private TextView emergencyCancelButton;

    private TextView simpleValueView;
    private TextView simpleMinusButton;
    private TextView simplePlusButton;
    private TextView totalView;
    private TextView resetButton;
    private LinearLayout screenContainer;
    private LinearLayout bottomNavigation;
    private String currentTab = "count";
    private String tabBeforeSiera = "count";
    private ArrayList<String> tabOrder = new ArrayList<>(Arrays.asList("count", "people", "siera", "settings"));

    private final CounterItem[] counters = new CounterItem[]{
            new CounterItem("adults", "Adultes"),
            new CounterItem("children", "Enfants"),
            new CounterItem("dogs", "Chiens")
    };

    private static final class SieraRecord {
        final long timestamp;
        final String type;
        final String motif;
        final String description;

        SieraRecord(long timestamp, String type, String motif, String description) {
            this.timestamp = timestamp;
            this.type = type;
            this.motif = motif == null ? "" : motif;
            this.description = description == null ? "" : description;
        }
    }

    private static final class CounterItem {
        final String id;
        final String label;
        long value;
        TextView valueView;
        TextView minusButton;
        TextView plusButton;

        CounterItem(String id, String label) {
            this.id = id;
            this.label = label;
        }
    }

    private static final class ThemePalette {
        final String id;
        final String name;
        final String description;
        final int backgroundTop;
        final int backgroundBottom;
        final int cardTop;
        final int cardBottom;
        final int cardStroke;
        final int text;
        final int muted;
        final int tagBackground;
        final int tagText;
        final int chipBackground;
        final int controlBackground;
        final int controlStroke;
        final int resetBackground;
        final int resetStroke;
        final int privacy;
        final int accentStart;
        final int accentEnd;
        final int optionBackground;
        final int dialogBackground;

        ThemePalette(String id, String name, String description,
                     int backgroundTop, int backgroundBottom,
                     int cardTop, int cardBottom, int cardStroke,
                     int text, int muted, int tagBackground, int tagText,
                     int chipBackground, int controlBackground, int controlStroke,
                     int resetBackground, int resetStroke, int privacy,
                     int accentStart, int accentEnd, int optionBackground,
                     int dialogBackground) {
            this.id = id;
            this.name = name;
            this.description = description;
            this.backgroundTop = backgroundTop;
            this.backgroundBottom = backgroundBottom;
            this.cardTop = cardTop;
            this.cardBottom = cardBottom;
            this.cardStroke = cardStroke;
            this.text = text;
            this.muted = muted;
            this.tagBackground = tagBackground;
            this.tagText = tagText;
            this.chipBackground = chipBackground;
            this.controlBackground = controlBackground;
            this.controlStroke = controlStroke;
            this.resetBackground = resetBackground;
            this.resetStroke = resetStroke;
            this.privacy = privacy;
            this.accentStart = accentStart;
            this.accentEnd = accentEnd;
            this.optionBackground = optionBackground;
            this.dialogBackground = dialogBackground;
        }

        ThemePalette withAccents(int start, int end) {
            return new ThemePalette(id, name, description,
                    backgroundTop, backgroundBottom,
                    cardTop, cardBottom, cardStroke,
                    text, muted, tagBackground, tagText,
                    chipBackground, controlBackground, controlStroke,
                    resetBackground, resetStroke, privacy,
                    start, end, optionBackground, dialogBackground);
        }
    }

    private ThemePalette getPalette(String id) {
        if ("system".equals(id)) {
            ThemePalette base = getPalette(isSystemInDarkMode() ? "night" : "light");
            return new ThemePalette(base.id, "Auto",
                    "Suit le mode clair/sombre de l'appareil",
                    base.backgroundTop, base.backgroundBottom,
                    base.cardTop, base.cardBottom, base.cardStroke,
                    base.text, base.muted, base.tagBackground, base.tagText,
                    base.chipBackground, base.controlBackground, base.controlStroke,
                    base.resetBackground, base.resetStroke, base.privacy,
                    base.accentStart, base.accentEnd, base.optionBackground,
                    base.dialogBackground);
        }
        switch (id) {
            case "amoled":
                return new ThemePalette("amoled", "AMOLED noir pur", "Noir absolu · pixels éteints",
                        Color.BLACK, Color.BLACK, Color.BLACK, Color.BLACK, Color.rgb(38, 38, 38),
                        Color.WHITE, Color.rgb(174, 174, 181), Color.BLACK, Color.rgb(190, 190, 198),
                        Color.BLACK, Color.BLACK, Color.rgb(48, 48, 48),
                        Color.BLACK, Color.rgb(42, 42, 42), Color.rgb(126, 126, 134),
                        Color.rgb(143, 115, 255), Color.rgb(57, 130, 255), Color.BLACK, Color.BLACK);
            case "light":
                // Pure white, Discord-inspired light theme with explicit dark text.
                // Force Dark is disabled in AppTheme so Android never flips these colors.
                return new ThemePalette("light", "Clair", "Blanc lumineux et épuré",
                        Color.WHITE, Color.WHITE, Color.WHITE, Color.WHITE, Color.rgb(226, 230, 237),
                        Color.rgb(35, 39, 47), Color.rgb(103, 112, 124), Color.rgb(243, 244, 246), Color.rgb(75, 85, 99),
                        Color.rgb(243, 244, 246), Color.rgb(248, 249, 251), Color.rgb(220, 224, 231),
                        Color.rgb(243, 244, 246), Color.rgb(220, 224, 231), Color.rgb(120, 130, 150),
                        Color.rgb(119, 99, 245), Color.rgb(57, 126, 239), Color.rgb(243, 244, 246), Color.WHITE);
            case "ocean":
                return new ThemePalette("ocean", "Océan", "Bleu profond et frais",
                        Color.rgb(5, 24, 39), Color.rgb(8, 39, 59), Color.rgb(12, 48, 69), Color.rgb(15, 57, 79), Color.rgb(35, 81, 105),
                        Color.rgb(239, 249, 255), Color.rgb(157, 190, 207), Color.rgb(20, 65, 86), Color.rgb(178, 214, 229),
                        Color.rgb(18, 61, 83), Color.rgb(18, 62, 83), Color.rgb(42, 91, 114),
                        Color.rgb(13, 52, 72), Color.rgb(37, 83, 106), Color.rgb(126, 164, 184),
                        Color.rgb(35, 183, 205), Color.rgb(45, 126, 245), Color.rgb(16, 56, 76), Color.rgb(11, 43, 61));
            case "forest":
                return new ThemePalette("forest", "Forêt", "Vert sombre et naturel",
                        Color.rgb(12, 28, 23), Color.rgb(19, 43, 34), Color.rgb(24, 49, 39), Color.rgb(29, 58, 46), Color.rgb(55, 86, 70),
                        Color.rgb(242, 250, 244), Color.rgb(166, 190, 174), Color.rgb(35, 68, 51), Color.rgb(190, 218, 198),
                        Color.rgb(32, 64, 48), Color.rgb(34, 66, 49), Color.rgb(59, 91, 69),
                        Color.rgb(25, 54, 40), Color.rgb(53, 84, 64), Color.rgb(135, 164, 143),
                        Color.rgb(69, 190, 128), Color.rgb(37, 145, 103), Color.rgb(28, 56, 43), Color.rgb(20, 43, 33));
            case "pattoune":
            case "pattounes":
                return new ThemePalette("pattoune", "Pattounes", "",
                        Color.rgb(32, 24, 54), Color.rgb(39, 30, 55), Color.rgb(59, 43, 72), Color.rgb(49, 38, 64), Color.rgb(183, 126, 65),
                        Color.rgb(255, 241, 207), Color.rgb(205, 181, 218), Color.rgb(83, 58, 89), Color.rgb(255, 226, 172),
                        Color.rgb(75, 53, 82), Color.rgb(71, 51, 79), Color.rgb(193, 139, 73),
                        Color.rgb(73, 50, 75), Color.rgb(178, 124, 67), Color.rgb(177, 157, 194),
                        Color.rgb(137, 194, 62), Color.rgb(79, 143, 48), Color.rgb(67, 47, 73), Color.rgb(45, 32, 61));
            case "night":
            default:
                return new ThemePalette("night", "Nuit", "Bleu nuit et violet",
                        Color.rgb(11, 16, 32), Color.rgb(21, 28, 51), Color.rgb(22, 30, 53), Color.rgb(25, 35, 61), Color.rgb(48, 61, 91),
                        Color.rgb(247, 248, 255), Color.rgb(157, 169, 195), Color.rgb(31, 41, 67), Color.rgb(164, 174, 201),
                        Color.rgb(31, 41, 67), Color.rgb(39, 50, 78), Color.rgb(57, 71, 102),
                        Color.rgb(26, 35, 59), Color.rgb(49, 61, 88), Color.rgb(118, 132, 162),
                        Color.rgb(128, 112, 255), Color.rgb(65, 139, 255), Color.rgb(25, 34, 57), Color.rgb(19, 26, 46));
        }
    }

    private ThemePalette resolvePalette(String themeId) {
        ThemePalette base = getPalette(themeId);
        if ("system".equals(selectedAccentId)) {
            int[] dynamic = getSystemAccentColors();
            if (dynamic != null) return base.withAccents(dynamic[0], dynamic[1]);
        }
        return base.withAccents(Color.rgb(129, 119, 255), Color.rgb(93, 79, 231));
    }

    private int[] getSystemAccentColors() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null;
        try {
            int startId = getResources().getIdentifier("system_accent1_600", "color", "android");
            int endId = getResources().getIdentifier("system_accent1_700", "color", "android");
            if (startId == 0 || endId == 0) return null;
            int start = getResources().getColor(startId, getTheme());
            int end = getResources().getColor(endId, getTheme());
            return new int[]{start, end};
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private boolean isSystemInDarkMode() {
        int nightMode = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return nightMode == Configuration.UI_MODE_NIGHT_YES;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        selectedThemeId = preferences.getString(KEY_THEME, "night");
        selectedAccentId = preferences.getString(KEY_ACCENT, "violet");
        emergencyDelaySeconds = preferences.getInt(KEY_EMERGENCY_DELAY, 5);
        if (emergencyDelaySeconds != 3 && emergencyDelaySeconds != 5 && emergencyDelaySeconds != 10) emergencyDelaySeconds = 5;
        loadTabOrder();
        loadCounters();
        palette = resolvePalette(selectedThemeId);
        applySystemBars();
        buildInterface();
        refreshCounts();
    }

    @Override
    protected void onPause() {
        resetEmergencyFlowState();
        super.onPause();
    }

    private void loadCounters() {
        boolean hasSavedCategories = false;
        for (CounterItem item : counters) {
            String key = KEY_COUNT_PREFIX + item.id;
            if (preferences.contains(key)) hasSavedCategories = true;
            item.value = Math.max(0L, preferences.getLong(key, 0L));
        }

        // The old single counter is kept as the default Compteur tab on upgrade.
        if (preferences.contains(KEY_SIMPLE_COUNT)) {
            simpleCount = Math.max(0L, preferences.getLong(KEY_SIMPLE_COUNT, 0L));
        } else {
            // Avoid duplicating a value already migrated into Adultes by an earlier build.
            simpleCount = hasSavedCategories ? 0L
                    : Math.max(0L, preferences.getLong(KEY_OLD_COUNT, 0L));
            preferences.edit().putLong(KEY_SIMPLE_COUNT, simpleCount).apply();
        }
        pattouneUnlocked = preferences.getBoolean(KEY_PATTOUNE_UNLOCKED, false);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (preferences == null) return;
        ThemePalette latest = resolvePalette(selectedThemeId);
        if (palette == null
                || !palette.id.equals(latest.id)
                || palette.accentStart != latest.accentStart
                || palette.accentEnd != latest.accentEnd) {
            palette = latest;
            applySystemBars();
            buildInterface();
            refreshCounts();
        }
    }

    private void applySystemBars() {
        Window window = getWindow();
        window.setStatusBarColor(palette.backgroundTop);
        window.setNavigationBarColor(palette.backgroundBottom);

        int flags = 0;
        if ("light".equals(palette.id)) {
            flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            }
        }
        window.getDecorView().setSystemUiVisibility(flags);
        // Keep Android's normal system-bar insets. This avoids content being placed
        // underneath the status/navigation bars on recent Android versions.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(true);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.setNavigationBarContrastEnforced(false);
            window.setStatusBarContrastEnforced(false);
        }
    }

    private void loadTabOrder() {
        String saved = preferences.getString(KEY_TAB_ORDER, "count,people,settings");
        ArrayList<String> restored = new ArrayList<>();
        if (saved != null) {
            for (String id : saved.split(",")) {
                String value = id.trim();
                if (("count".equals(value) || "people".equals(value) || "siera".equals(value) || "settings".equals(value))
                        && !restored.contains(value)) {
                    restored.add(value);
                }
            }
        }
        if (!restored.contains("count")) restored.add(0, "count");
        if (!restored.contains("people")) {
            int settingsIndex = restored.indexOf("settings");
            if (settingsIndex >= 0) restored.add(settingsIndex, "people");
            else restored.add("people");
        }
        if (!restored.contains("siera")) {
            int settingsIndex = restored.indexOf("settings");
            if (settingsIndex >= 0) restored.add(settingsIndex, "siera");
            else restored.add("siera");
        }
        if (!restored.contains("settings")) restored.add("settings");
        tabOrder = restored;
    }

    private void saveTabOrder() {
        StringBuilder value = new StringBuilder();
        for (String id : tabOrder) {
            if (value.length() > 0) value.append(',');
            value.append(id);
        }
        preferences.edit().putString(KEY_TAB_ORDER, value.toString()).apply();
    }

    private void buildInterface() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        if (isPattounesSkin()) {
            BitmapDrawable pixelBackground = new BitmapDrawable(getResources(),
                    BitmapFactory.decodeResource(getResources(), R.drawable.pattoune_background));
            pixelBackground.setTileModeXY(Shader.TileMode.REPEAT, Shader.TileMode.REPEAT);
            pixelBackground.setFilterBitmap(false);
            root.setBackground(pixelBackground);
        } else {
            root.setBackground(gradient(
                    new int[]{palette.backgroundTop, palette.backgroundBottom},
                    GradientDrawable.Orientation.TOP_BOTTOM, 0, 0));
        }

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setPadding(dp(20), dp(12), dp(20), dp(10));

        TextView brandMark = text(isPattounesSkin() ? "" : "+", isPattounesSkin() ? 22 : 25, Color.WHITE, Typeface.BOLD);
        brandMark.setGravity(Gravity.CENTER);
        if (isPattounesSkin()) setPixelPawIcon(brandMark, 30);
        brandMark.setBackground(rounded(new int[]{palette.accentStart, palette.accentEnd}, 16, 0));
        header.addView(brandMark, new LinearLayout.LayoutParams(dp(46), dp(46)));

        TextView brandTitle = text("COUNTAROK", 18, palette.text, Typeface.BOLD);
        brandTitle.setLetterSpacing(0.16f);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        titleParams.leftMargin = dp(13);
        header.addView(brandTitle, titleParams);
        root.addView(header, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        screenContainer = new LinearLayout(this);
        screenContainer.setOrientation(LinearLayout.VERTICAL);
        root.addView(screenContainer, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        if (isPattounesSkin()) {
            root.addView(buildPattouneDecoration(), new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(48)));
        }

        bottomNavigation = new LinearLayout(this);
        bottomNavigation.setOrientation(LinearLayout.HORIZONTAL);
        bottomNavigation.setGravity(Gravity.CENTER);
        bottomNavigation.setPadding(dp(12), dp(7), dp(12), dp(7));
        bottomNavigation.setBackgroundColor(palette.backgroundBottom);
        root.addView(bottomNavigation, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(76)));

        setContentView(root);
        renderCurrentTab();
    }

    private void renderCurrentTab() {
        if (screenContainer == null) return;
        screenContainer.removeAllViews();
        totalView = null;
        resetButton = null;
        simpleValueView = null;
        simpleMinusButton = null;
        simplePlusButton = null;
        emergencyButton = null;
        emergencyCancelButton = null;
        for (CounterItem item : counters) {
            item.valueView = null;
            item.minusButton = null;
            item.plusButton = null;
        }

        if ("settings".equals(currentTab)) {
            buildSettingsScreen(screenContainer);
        } else if ("people".equals(currentTab)) {
            buildPeopleScreen(screenContainer);
        } else if ("siera".equals(currentTab)) {
            buildSieraScreen(screenContainer);
        } else {
            buildSimpleCounterScreen(screenContainer);
        }
        if (!"siera".equals(currentTab)) resetEmergencyFlowState();
        buildBottomNavigation();
        refreshCounts();
    }

    private void buildBottomNavigation() {
        if (bottomNavigation == null) return;
        bottomNavigation.removeAllViews();
        for (String tabId : tabOrder) {
            boolean selected = tabId.equals(currentTab);
            LinearLayout tab = new LinearLayout(this);
            tab.setOrientation(LinearLayout.VERTICAL);
            tab.setGravity(Gravity.CENTER);
            tab.setPadding(dp(6), dp(4), dp(6), dp(4));
            tab.setBackground(rounded(
                    new int[]{selected ? palette.optionBackground : palette.backgroundBottom},
                    16, selected ? palette.cardStroke : 0));
            tab.setClickable(true);
            tab.setFocusable(true);
            String tabLabel = "settings".equals(tabId) ? "Réglages"
                    : "people".equals(tabId) ? "Personnes"
                    : "siera".equals(tabId) ? "SIERA" : "Compteur";
            tab.setContentDescription("Ouvrir l'onglet " + tabLabel);

            if ("siera".equals(tabId) || "people".equals(tabId)) {
                ImageView icon = new ImageView(this);
                icon.setImageResource("siera".equals(tabId)
                        ? R.drawable.ic_motorway : R.drawable.ic_adult);
                icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
                icon.setColorFilter(selected ? palette.accentStart : palette.muted);
                icon.setAlpha(selected ? 1f : 0.82f);
                tab.addView(icon, new LinearLayout.LayoutParams(dp(27), dp(27)));
            } else {
                String tabIcon = "settings".equals(tabId) ? "⚙" : "＋";
                TextView icon = text(tabIcon, 22, selected ? palette.accentStart : palette.muted, Typeface.BOLD);
                icon.setGravity(Gravity.CENTER);
                tab.addView(icon, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, dp(27)));
            }

            TextView label = text(tabLabel,
                    11, selected ? palette.text : palette.muted,
                    selected ? Typeface.BOLD : Typeface.NORMAL);
            label.setGravity(Gravity.CENTER);
            tab.addView(label, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(20)));

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.MATCH_PARENT, 1f);
            params.leftMargin = dp(4);
            params.rightMargin = dp(4);
            bottomNavigation.addView(tab, params);
            tab.setOnClickListener(view -> {
                if (!currentTab.equals(tabId)) {
                    if ("siera".equals(tabId) && !"siera".equals(currentTab)) {
                        tabBeforeSiera = currentTab;
                    }
                    if ("siera".equals(currentTab)) resetEmergencyFlowState();
                    currentTab = tabId;
                    renderCurrentTab();
                }
            });
        }
    }

    private FrameLayout buildPattouneDecoration() {
        FrameLayout decor = new FrameLayout(this);
        decor.setClipChildren(false);
        decor.setClipToPadding(false);
        ImageView ground = new ImageView(this);
        ground.setImageResource(R.drawable.pattoune_ground);
        ground.setScaleType(ImageView.ScaleType.FIT_XY);
        decor.addView(ground, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        return decor;
    }

    private ScrollView createPageScrollView() {
        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        scrollView.setClipToPadding(false);
        scrollView.setVerticalScrollBarEnabled(false);
        return scrollView;
    }

    private LinearLayout createPageContent() {
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(18), dp(8), dp(18), dp(20));
        return content;
    }

    private void buildSimpleCounterScreen(LinearLayout parent) {
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER);
        content.setPadding(dp(16), dp(8), dp(16), dp(12));

        LinearLayout totalCard = new LinearLayout(this);
        totalCard.setOrientation(LinearLayout.VERTICAL);
        totalCard.setGravity(Gravity.CENTER);
        totalCard.setPadding(dp(18), dp(22), dp(18), dp(24));
        totalCard.setBackground(rounded(new int[]{palette.cardTop, palette.cardBottom}, 24, palette.cardStroke));
        totalCard.setElevation(dp(1));

        TextView totalLabel = text("Total", 14, palette.muted, Typeface.BOLD);
        totalLabel.setGravity(Gravity.CENTER);
        totalCard.addView(totalLabel, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        simpleValueView = text("0", 76, palette.text, Typeface.BOLD);
        simpleValueView.setGravity(Gravity.CENTER);
        simpleValueView.setSingleLine(true);
        simpleValueView.setIncludeFontPadding(false);
        simpleValueView.setFontFeatureSettings("tnum");
        LinearLayout.LayoutParams numberParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        numberParams.topMargin = dp(10);
        totalCard.addView(simpleValueView, numberParams);

        LinearLayout.LayoutParams totalParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        totalParams.topMargin = dp(12);
        content.addView(totalCard, totalParams);

        LinearLayout controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        controls.setGravity(Gravity.CENTER);
        // Let the two touch targets occupy almost all remaining vertical space.
        LinearLayout.LayoutParams controlsParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        controlsParams.topMargin = dp(16);
        controlsParams.bottomMargin = dp(8);

        simpleMinusButton = text("−", 62, palette.text, Typeface.BOLD);
        simpleMinusButton.setGravity(Gravity.CENTER);
        simpleMinusButton.setBackground(rounded(new int[]{palette.controlBackground}, 20, palette.controlStroke));
        simpleMinusButton.setContentDescription("Retirer un appui");
        simpleMinusButton.setClickable(true);
        simpleMinusButton.setFocusable(true);
        simpleMinusButton.setMinimumHeight(dp(150));
        LinearLayout.LayoutParams minusParams = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        minusParams.rightMargin = dp(8);
        controls.addView(simpleMinusButton, minusParams);

        simplePlusButton = text(isPattounesSkin() ? "" : "+", 66, Color.WHITE, Typeface.BOLD);
        simplePlusButton.setGravity(Gravity.CENTER);
        if (isPattounesSkin()) setPixelPawIcon(simplePlusButton, 42);
        simplePlusButton.setBackground(rounded(new int[]{palette.accentStart, palette.accentEnd}, 20, 0));
        simplePlusButton.setContentDescription("Ajouter un appui");
        simplePlusButton.setClickable(true);
        simplePlusButton.setFocusable(true);
        simplePlusButton.setMinimumHeight(dp(150));
        simplePlusButton.setForeground(new RippleDrawable(
                ColorStateList.valueOf(Color.argb(55, 255, 255, 255)), null,
                rounded(new int[]{Color.WHITE}, 20, 0)));
        LinearLayout.LayoutParams plusParams = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        plusParams.leftMargin = dp(8);
        controls.addView(simplePlusButton, plusParams);
        content.addView(controls, controlsParams);

        simpleMinusButton.setOnClickListener(view -> {
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            if (simpleCount > 0L) {
                simpleCount--;
                saveSimpleCount();
                refreshCounts();
            }
        });
        simplePlusButton.setOnClickListener(view -> {
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            if (simpleCount < Long.MAX_VALUE) {
                simpleCount++;
                saveSimpleCount();
                refreshCounts();
            }
            view.animate().cancel();
            view.setScaleX(0.98f);
            view.setScaleY(0.98f);
            view.animate().scaleX(1f).scaleY(1f).setDuration(90).start();
        });

        TextView reset = text("↺  Remettre à zéro", 15, palette.muted, Typeface.BOLD);
        reset.setGravity(Gravity.CENTER);
        reset.setBackground(rounded(new int[]{palette.resetBackground}, 16, palette.resetStroke));
        reset.setClickable(true);
        reset.setFocusable(true);
        reset.setPadding(dp(16), dp(15), dp(16), dp(15));
        LinearLayout.LayoutParams resetParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(58));
        resetParams.topMargin = dp(14);
        content.addView(reset, resetParams);
        reset.setOnClickListener(view -> showSimpleResetConfirmation());

        parent.addView(content, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    private void buildPeopleScreen(LinearLayout parent) {
        ScrollView scrollView = createPageScrollView();
        LinearLayout content = createPageContent();

        LinearLayout totalCard = new LinearLayout(this);
        totalCard.setOrientation(LinearLayout.VERTICAL);
        totalCard.setGravity(Gravity.CENTER);
        totalCard.setPadding(dp(18), dp(13), dp(18), dp(14));
        totalCard.setBackground(rounded(new int[]{palette.cardTop, palette.cardBottom}, 22, palette.cardStroke));
        totalCard.setElevation(dp(1));

        LinearLayout totalHeader = new LinearLayout(this);
        totalHeader.setGravity(Gravity.CENTER_VERTICAL);
        totalHeader.setOrientation(LinearLayout.HORIZONTAL);
        TextView totalLabel = text("Total", 13, palette.muted, Typeface.BOLD);
        totalHeader.addView(totalLabel, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        resetButton = text("↺", 24, palette.muted, Typeface.NORMAL);
        resetButton.setGravity(Gravity.CENTER);
        resetButton.setContentDescription("Réinitialiser tous les compteurs");
        resetButton.setBackground(rounded(new int[]{palette.resetBackground}, 14, palette.resetStroke));
        resetButton.setClickable(true);
        resetButton.setFocusable(true);
        totalHeader.addView(resetButton, new LinearLayout.LayoutParams(dp(50), dp(48)));
        resetButton.setOnClickListener(view -> showPeopleResetConfirmation());
        totalCard.addView(totalHeader, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        totalView = text("0", 52, palette.text, Typeface.BOLD);
        totalView.setGravity(Gravity.CENTER);
        totalView.setSingleLine(true);
        totalView.setIncludeFontPadding(false);
        totalView.setFontFeatureSettings("tnum");
        LinearLayout.LayoutParams totalNumberParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        totalNumberParams.topMargin = dp(4);
        totalCard.addView(totalView, totalNumberParams);
        content.addView(totalCard, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        addSpace(content, 14);
        for (CounterItem item : counters) {
            addCounterRow(content, item);
        }

        scrollView.addView(content);
        parent.addView(scrollView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    private void buildSieraScreen(LinearLayout parent) {
        ScrollView scrollView = createPageScrollView();
        LinearLayout content = createPageContent();

        TextView heading = text("SIERA", 23, palette.text, Typeface.BOLD);
        content.addView(heading);
        TextView subtitle = text("Suivi des véhicules et événements", 12, palette.muted, Typeface.NORMAL);
        LinearLayout.LayoutParams subtitleParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subtitleParams.topMargin = dp(3);
        content.addView(subtitle, subtitleParams);

        long allowed = preferences.getLong(KEY_SIERA_ALLOWED, 0L);
        long redirected = preferences.getLong(KEY_SIERA_REDIRECTED, 0L);
        addSieraActionButton(content, "Véhicules autorisés", allowed, Color.rgb(35, 119, 82),
                () -> recordSieraVehicle("Véhicule autorisé", true));
        addSieraActionButton(content, "Véhicules redirigés", redirected, Color.rgb(55, 103, 157),
                () -> recordSieraVehicle("Véhicule redirigé", false));

        TextView eventButton = text("ÉVÉNEMENT  +", 18, Color.rgb(47, 37, 10), Typeface.BOLD);
        eventButton.setGravity(Gravity.CENTER);
        eventButton.setBackground(rounded(new int[]{Color.rgb(244, 190, 58), Color.rgb(231, 163, 38)}, 16,
                Color.rgb(179, 125, 28)));
        eventButton.setMinimumHeight(dp(72));
        eventButton.setClickable(true);
        eventButton.setFocusable(true);
        LinearLayout.LayoutParams eventParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(72));
        eventParams.topMargin = dp(10);
        content.addView(eventButton, eventParams);
        eventButton.setOnClickListener(view -> showSieraEventDialog());

        ArrayList<SieraRecord> records = readSieraRecords();
        LinearLayout historyHeader = new LinearLayout(this);
        historyHeader.setOrientation(LinearLayout.HORIZONTAL);
        historyHeader.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams historyHeaderParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        historyHeaderParams.topMargin = dp(18);
        historyHeaderParams.bottomMargin = dp(3);
        TextView historyTitle = text("HISTORIQUE", 10, palette.muted, Typeface.BOLD);
        historyTitle.setLetterSpacing(0.12f);
        historyHeader.addView(historyTitle, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView sieraReset = text("↺", 32, palette.accentStart, Typeface.BOLD);
        sieraReset.setGravity(Gravity.CENTER);
        sieraReset.setBackground(rounded(new int[]{palette.optionBackground}, 13, palette.cardStroke));
        sieraReset.setClickable(true);
        sieraReset.setFocusable(true);
        sieraReset.setContentDescription("Réinitialiser les compteurs et l'historique SIERA");
        sieraReset.setMinimumWidth(dp(52));
        historyHeader.addView(sieraReset, new LinearLayout.LayoutParams(dp(54), dp(50)));
        sieraReset.setOnClickListener(view -> showSieraResetConfirmation());
        content.addView(historyHeader, historyHeaderParams);
        if (records.isEmpty()) {
            TextView empty = text("Aucun enregistrement pour le moment.", 13, palette.muted, Typeface.NORMAL);
            empty.setPadding(dp(4), dp(10), dp(4), dp(14));
            content.addView(empty);
        } else {
            for (int i = 0; i < records.size(); i++) addSieraHistoryRow(content, records.get(i));
        }

        scrollView.addView(content);
        parent.addView(scrollView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // Keep the emergency control visible at the bottom, even when history is long.
        LinearLayout emergencyPanel = new LinearLayout(this);
        emergencyPanel.setOrientation(LinearLayout.VERTICAL);
        emergencyPanel.setPadding(dp(18), dp(7), dp(18), dp(9));
        emergencyPanel.setBackgroundColor(palette.backgroundBottom);
        emergencyButton = text(getEmergencyButtonLabel(), 17, Color.WHITE, Typeface.BOLD);
        emergencyButton.setGravity(Gravity.CENTER);
        emergencyButton.setBackground(rounded(new int[]{Color.rgb(190, 35, 45), Color.rgb(150, 22, 32)}, 16,
                Color.rgb(115, 17, 25)));
        emergencyButton.setMinimumHeight(dp(62));
        emergencyButton.setClickable(true);
        emergencyButton.setFocusable(true);
        emergencyPanel.addView(emergencyButton, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(62)));
        emergencyButton.setOnClickListener(view -> onEmergencyButtonPressed());

        emergencyCancelButton = text("Annuler la préparation", 12, palette.muted, Typeface.BOLD);
        emergencyCancelButton.setGravity(Gravity.CENTER);
        emergencyCancelButton.setVisibility(emergencyWaiting || emergencyReady ? View.VISIBLE : View.GONE);
        emergencyPanel.addView(emergencyCancelButton, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(32)));
        emergencyCancelButton.setOnClickListener(view -> {
            resetEmergencyFlowState();
            renderCurrentTab();
        });
        parent.addView(emergencyPanel, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private void addSieraActionButton(LinearLayout parent, String label, long count, int color, Runnable action) {
        TextView button = text(label + "\n" + NumberFormat.getIntegerInstance(Locale.getDefault()).format(count),
                18, Color.WHITE, Typeface.BOLD);
        button.setGravity(Gravity.CENTER);
        button.setBackground(rounded(new int[]{color, darken(color, 0.82f)}, 16, darken(color, 0.68f)));
        button.setMinimumHeight(dp(82));
        button.setClickable(true);
        button.setFocusable(true);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(82));
        params.topMargin = dp(10);
        parent.addView(button, params);
        button.setOnClickListener(view -> {
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            action.run();
        });
    }

    private int darken(int color, float factor) {
        return Color.rgb(Math.round(Color.red(color) * factor),
                Math.round(Color.green(color) * factor), Math.round(Color.blue(color) * factor));
    }

    private void recordSieraVehicle(String type, boolean allowed) {
        String key = allowed ? KEY_SIERA_ALLOWED : KEY_SIERA_REDIRECTED;
        long current = preferences.getLong(key, 0L);
        if (current < Long.MAX_VALUE) preferences.edit().putLong(key, current + 1L).apply();
        saveSieraRecord(new SieraRecord(System.currentTimeMillis(), type, "", ""));
        renderCurrentTab();
    }

    private ArrayList<SieraRecord> readSieraRecords() {
        ArrayList<SieraRecord> records = new ArrayList<>();
        String raw = preferences.getString(KEY_SIERA_LOG, "[]");
        try {
            JSONArray array = new JSONArray(raw);
            for (int i = 0; i < array.length(); i++) {
                JSONObject object = array.optJSONObject(i);
                if (object == null) continue;
                records.add(new SieraRecord(object.optLong("timestamp", 0L),
                        object.optString("type", "Événement"),
                        object.optString("motif", ""),
                        object.optString("description", "")));
            }
        } catch (Exception ignored) { }
        return records;
    }

    private void saveSieraRecord(SieraRecord record) {
        ArrayList<SieraRecord> records = readSieraRecords();
        records.add(0, record);
        if (records.size() > 500) records = new ArrayList<>(records.subList(0, 500));
        JSONArray array = new JSONArray();
        for (SieraRecord item : records) {
            JSONObject object = new JSONObject();
            try {
                object.put("timestamp", item.timestamp);
                object.put("type", item.type);
                object.put("motif", item.motif);
                object.put("description", item.description);
            } catch (Exception ignored) { }
            array.put(object);
        }
        preferences.edit().putString(KEY_SIERA_LOG, array.toString()).apply();
    }

    private String formatSieraTimestamp(long timestamp) {
        return new SimpleDateFormat("dd.MM.yyyy  HH:mm:ss.SSS", Locale.getDefault()).format(new Date(timestamp));
    }


    private void showSieraResetConfirmation() {
        long allowed = preferences.getLong(KEY_SIERA_ALLOWED, 0L);
        long redirected = preferences.getLong(KEY_SIERA_REDIRECTED, 0L);
        boolean hasRecords = !readSieraRecords().isEmpty();
        if (allowed == 0L && redirected == 0L && !hasRecords) return;

        android.app.AlertDialog alert = new android.app.AlertDialog.Builder(this)
                .setTitle("Réinitialiser SIERA ?")
                .setMessage("Les compteurs de véhicules et tout l'historique SIERA, y compris les événements détaillés, seront supprimés.")
                .setNegativeButton("Annuler", (dialog, which) -> dialog.dismiss())
                .setPositiveButton("Réinitialiser", (dialog, which) -> {
                    preferences.edit()
                            .putLong(KEY_SIERA_ALLOWED, 0L)
                            .putLong(KEY_SIERA_REDIRECTED, 0L)
                            .putString(KEY_SIERA_LOG, "[]")
                            .apply();
                    resetEmergencyFlowState();
                    renderCurrentTab();
                })
                .create();
        styleAlert(alert);
        alert.show();
    }

    private void returnFromSiera() {
        resetEmergencyFlowState();
        String destination = tabBeforeSiera;
        if (destination == null || destination.isEmpty() || "siera".equals(destination)
                || !tabOrder.contains(destination)) {
            destination = tabOrder.contains("people") ? "people" : "count";
        }
        currentTab = destination;
        renderCurrentTab();
    }

    private void addSieraHistoryRow(LinearLayout parent, SieraRecord record) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(dp(13), dp(11), dp(13), dp(11));
        row.setBackground(rounded(new int[]{palette.cardTop, palette.cardBottom}, 15, palette.cardStroke));
        row.setClickable(true);
        row.setFocusable(true);

        TextView title = text(record.type, 14, palette.text, Typeface.BOLD);
        row.addView(title);
        TextView time = text(formatSieraTimestamp(record.timestamp), 11, palette.muted, Typeface.NORMAL);
        LinearLayout.LayoutParams timeParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        timeParams.topMargin = dp(3);
        row.addView(time, timeParams);
        if (!record.motif.isEmpty()) {
            TextView motif = text("Motif : " + record.motif, 12, palette.muted, Typeface.NORMAL);
            LinearLayout.LayoutParams motifParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            motifParams.topMargin = dp(3);
            row.addView(motif, motifParams);
        }
        TextView details = text("Voir les détails  ›", 11, palette.accentStart, Typeface.BOLD);
        LinearLayout.LayoutParams detailsParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        detailsParams.topMargin = dp(6);
        row.addView(details, detailsParams);
        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowParams.topMargin = dp(7);
        parent.addView(row, rowParams);
        row.setOnClickListener(view -> showSieraRecordDetails(record));
    }

    private void showSieraRecordDetails(SieraRecord record) {
        StringBuilder message = new StringBuilder();
        message.append("Date et heure : ").append(formatSieraTimestamp(record.timestamp));
        if (!record.motif.isEmpty()) message.append("\n\nMotif : ").append(record.motif);
        if (!record.description.isEmpty()) message.append("\n\nDescription : ").append(record.description);
        if (record.motif.isEmpty() && record.description.isEmpty()) {
            message.append("\n\nAucun détail supplémentaire.");
        }
        android.app.AlertDialog alert = new android.app.AlertDialog.Builder(this)
                .setTitle(record.type).setMessage(message.toString())
                .setPositiveButton("Fermer", (dialog, which) -> dialog.dismiss()).create();
        styleAlert(alert);
        alert.show();
    }

    private void showSieraEventDialog() {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(20), dp(10), dp(20), dp(4));
        TextView motifLabel = text("Motif", 13, palette.text, Typeface.BOLD);
        form.addView(motifLabel);
        EditText motifInput = new EditText(this);
        motifInput.setSingleLine(true);
        styleThemedInput(motifInput);
        form.addView(motifInput, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52)));
        TextView descriptionLabel = text("Description du véhicule / de l'individu", 13, palette.text, Typeface.BOLD);
        LinearLayout.LayoutParams descLabelParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        descLabelParams.topMargin = dp(10);
        form.addView(descriptionLabel, descLabelParams);
        EditText descriptionInput = new EditText(this);
        styleThemedInput(descriptionInput);
        descriptionInput.setGravity(Gravity.TOP | Gravity.START);
        descriptionInput.setMinLines(3);
        descriptionInput.setMaxLines(5);
        descriptionInput.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        form.addView(descriptionInput, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(112)));

        android.app.AlertDialog alert = new android.app.AlertDialog.Builder(this)
                .setTitle("Nouvel événement")
                .setView(form)
                .setNegativeButton("Annuler", null)
                .setPositiveButton("Enregistrer", null)
                .create();
        styleAlert(alert);
        alert.show();
        Button positive = alert.getButton(android.app.AlertDialog.BUTTON_POSITIVE);
        if (positive != null) {
            positive.setTextColor(palette.accentStart);
            positive.setOnClickListener(view -> {
                String motif = motifInput.getText().toString().trim();
                String description = descriptionInput.getText().toString().trim();
                if (motif.isEmpty()) {
                    motifInput.setError("Indique un motif");
                    return;
                }
                saveSieraRecord(new SieraRecord(System.currentTimeMillis(), "Événement", motif, description));
                alert.dismiss();
                renderCurrentTab();
            });
        }
    }

    private void styleThemedInput(EditText input) {
        // Explicitly set input and cursor-related colors: Android's Light base theme
        // otherwise keeps black EditText text even when the app palette is dark.
        input.setTextColor(palette.text);
        input.setHintTextColor(palette.muted);
        input.setHighlightColor(palette.accentStart);
        input.setBackground(rounded(new int[]{palette.controlBackground}, 12, palette.controlStroke));
        input.setPadding(dp(12), dp(10), dp(12), dp(10));
        input.setSelectAllOnFocus(false);
    }

    private void addEmergencyDelaySetting(LinearLayout parent) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(14), dp(12), dp(14), dp(12));
        row.setBackground(rounded(new int[]{palette.cardTop, palette.cardBottom}, 17, palette.cardStroke));
        row.setClickable(true);
        row.setFocusable(true);
        LinearLayout labels = new LinearLayout(this);
        labels.setOrientation(LinearLayout.VERTICAL);
        TextView title = text("Délai avant confirmation", 14, palette.text, Typeface.BOLD);
        labels.addView(title);
        TextView subtitle = text("Compte à rebours avant la seconde confirmation", 11, palette.muted, Typeface.NORMAL);
        LinearLayout.LayoutParams subtitleParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subtitleParams.topMargin = dp(3);
        labels.addView(subtitle, subtitleParams);
        row.addView(labels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView value = text(emergencyDelaySeconds + " s  ›", 14, palette.accentStart, Typeface.BOLD);
        row.addView(value);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(8);
        parent.addView(row, params);
        row.setOnClickListener(view -> showEmergencyDelayDialog());
    }

    private void showEmergencyDelayDialog() {
        String[] options = {"3 secondes", "5 secondes", "10 secondes"};
        int selected = emergencyDelaySeconds == 3 ? 0 : emergencyDelaySeconds == 10 ? 2 : 1;
        android.app.AlertDialog alert = new android.app.AlertDialog.Builder(this)
                .setTitle("Délai de confirmation")
                .setSingleChoiceItems(options, selected, (dialog, which) -> {
                    emergencyDelaySeconds = which == 0 ? 3 : which == 1 ? 5 : 10;
                    preferences.edit().putInt(KEY_EMERGENCY_DELAY, emergencyDelaySeconds).apply();
                    dialog.dismiss();
                    renderCurrentTab();
                }).setNegativeButton("Fermer", null).create();
        styleAlert(alert);
        alert.show();
    }

    private String getEmergencyButtonLabel() {
        if (emergencyWaiting) return "Préparation de l'appel…";
        if (emergencyReady) return "Confirmer l'appel au 117";
        return "Appel d'urgence";
    }

    private void onEmergencyButtonPressed() {
        if (emergencyReady) {
            resetEmergencyFlowState();
            try {
                Intent dial = new Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", "117", null));
                startActivity(dial);
            } catch (Exception ignored) {
                Toast.makeText(this, "Impossible d'ouvrir le téléphone.", Toast.LENGTH_SHORT).show();
            }
            return;
        }
        if (emergencyWaiting) {
            Toast.makeText(this, "Patiente jusqu'à la fin du compte à rebours, puis confirme.", Toast.LENGTH_SHORT).show();
            return;
        }
        emergencyWaiting = true;
        emergencyReady = false;
        if (emergencyButton != null) emergencyButton.setText("Patientez… " + emergencyDelaySeconds + " s");
        if (emergencyCancelButton != null) emergencyCancelButton.setVisibility(View.VISIBLE);
        final long duration = emergencyDelaySeconds * 1000L;
        emergencyTimer = new CountDownTimer(duration, 250L) {
            @Override public void onTick(long millisUntilFinished) {
                if (emergencyButton != null) {
                    emergencyButton.setText("Patientez… " + ((millisUntilFinished + 999L) / 1000L) + " s");
                }
            }
            @Override public void onFinish() {
                emergencyWaiting = false;
                emergencyReady = true;
                if (emergencyButton != null) emergencyButton.setText(getEmergencyButtonLabel());
                if (emergencyCancelButton != null) emergencyCancelButton.setVisibility(View.VISIBLE);
                Toast.makeText(MainActivity.this, "Appuyez une seconde fois pour ouvrir le 117.", Toast.LENGTH_LONG).show();
            }
        }.start();
        if (emergencyCancelButton != null) emergencyCancelButton.setVisibility(View.VISIBLE);
    }

    private void resetEmergencyFlowState() {
        if (emergencyTimer != null) {
            emergencyTimer.cancel();
            emergencyTimer = null;
        }
        emergencyWaiting = false;
        emergencyReady = false;
        if (emergencyButton != null) emergencyButton.setText(getEmergencyButtonLabel());
        if (emergencyCancelButton != null) emergencyCancelButton.setVisibility(View.GONE);
    }

    private int getCounterIconResource(String counterId) {
        if ("adults".equals(counterId)) return R.drawable.ic_adult;
        if ("children".equals(counterId)) return R.drawable.ic_child;
        return R.drawable.ic_dog;
    }

    /** Large, separated +/- touch targets for use with gloves. */
    private void addCounterRow(LinearLayout parent, CounterItem item) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(13), dp(12), dp(13), dp(13));
        card.setBackground(rounded(new int[]{palette.cardTop, palette.cardBottom}, 20, palette.cardStroke));

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        ImageView marker = new ImageView(this);
        marker.setImageResource(getCounterIconResource(item.id));
        marker.setColorFilter(palette.accentStart);
        marker.setScaleType(ImageView.ScaleType.FIT_CENTER);
        marker.setPadding(dp(9), dp(9), dp(9), dp(9));
        marker.setContentDescription(item.label);
        marker.setBackground(rounded(new int[]{palette.optionBackground}, 13, palette.cardStroke));
        header.addView(marker, new LinearLayout.LayoutParams(dp(46), dp(46)));

        TextView label = text(item.label, 15, palette.text, Typeface.BOLD);
        label.setGravity(Gravity.CENTER_VERTICAL);
        label.setMaxLines(2);
        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        labelParams.leftMargin = dp(11);
        labelParams.rightMargin = dp(8);
        header.addView(label, labelParams);

        TextView value = text("0", 22, palette.text, Typeface.BOLD);
        value.setGravity(Gravity.CENTER);
        value.setSingleLine(true);
        value.setFontFeatureSettings("tnum");
        header.addView(value, new LinearLayout.LayoutParams(dp(64), dp(46)));
        item.valueView = value;
        card.addView(header, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        controls.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams controlsParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(72));
        controlsParams.topMargin = dp(11);

        TextView minus = text("−", 34, palette.text, Typeface.BOLD);
        minus.setGravity(Gravity.CENTER);
        minus.setBackground(rounded(new int[]{palette.controlBackground}, 16, palette.controlStroke));
        minus.setContentDescription("Retirer un élément : " + item.label);
        minus.setClickable(true);
        minus.setFocusable(true);
        minus.setMinimumHeight(dp(72));
        LinearLayout.LayoutParams minusParams = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        minusParams.rightMargin = dp(8);
        controls.addView(minus, minusParams);
        item.minusButton = minus;

        boolean pawMode = isPattounesSkin();
        TextView plus = text(pawMode ? "" : "+", pawMode ? 27 : 34, Color.WHITE, Typeface.BOLD);
        plus.setGravity(Gravity.CENTER);
        if (pawMode) setPixelPawIcon(plus, 38);
        plus.setBackground(rounded(new int[]{palette.accentStart, palette.accentEnd}, 16, 0));
        plus.setContentDescription("Ajouter un élément : " + item.label);
        plus.setClickable(true);
        plus.setFocusable(true);
        plus.setMinimumHeight(dp(72));
        plus.setForeground(new RippleDrawable(
                ColorStateList.valueOf(Color.argb(55, 255, 255, 255)), null,
                rounded(new int[]{Color.WHITE}, 16, 0)));
        LinearLayout.LayoutParams plusParams = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        plusParams.leftMargin = dp(8);
        controls.addView(plus, plusParams);
        item.plusButton = plus;

        minus.setOnClickListener(view -> {
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            decrement(item);
        });
        plus.setOnClickListener(view -> {
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            increment(item);
            view.animate().cancel();
            view.setScaleX(0.98f);
            view.setScaleY(0.98f);
            view.animate().scaleX(1f).scaleY(1f).setDuration(90).start();
        });
        card.addView(controls, controlsParams);

        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardParams.topMargin = dp(10);
        parent.addView(card, cardParams);
    }

    private void buildSettingsScreen(LinearLayout parent) {
        ScrollView scrollView = createPageScrollView();
        LinearLayout content = createPageContent();

        TextView heading = text("Réglages", 23, palette.text, Typeface.BOLD);
        LinearLayout.LayoutParams headingParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        headingParams.bottomMargin = dp(14);
        content.addView(heading, headingParams);

        addSectionLabel(content, "APPARENCE");
        LinearLayout appearanceCard = new LinearLayout(this);
        appearanceCard.setOrientation(LinearLayout.HORIZONTAL);
        appearanceCard.setGravity(Gravity.CENTER_VERTICAL);
        appearanceCard.setPadding(dp(15), dp(13), dp(15), dp(13));
        appearanceCard.setBackground(rounded(new int[]{palette.cardTop, palette.cardBottom}, 19, palette.cardStroke));
        appearanceCard.setClickable(true);
        appearanceCard.setFocusable(true);
        appearanceCard.setMinimumHeight(dp(82));

        TextView appearanceIcon = text("◐", 27, palette.accentStart, Typeface.BOLD);
        appearanceIcon.setGravity(Gravity.CENTER);
        appearanceCard.addView(appearanceIcon, new LinearLayout.LayoutParams(dp(46), dp(46)));

        LinearLayout appearanceLabels = new LinearLayout(this);
        appearanceLabels.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams appearanceLabelsParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        appearanceLabelsParams.leftMargin = dp(12);
        appearanceCard.addView(appearanceLabels, appearanceLabelsParams);

        TextView appearanceTitle = text("Galerie", 16, palette.text, Typeface.BOLD);
        TextView appearanceSubtitle = text(getCurrentThemeLabel() + " · " + getCurrentAccentLabel(),
                12, palette.muted, Typeface.NORMAL);
        appearanceLabels.addView(appearanceTitle);
        LinearLayout.LayoutParams appearanceSubtitleParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        appearanceSubtitleParams.topMargin = dp(4);
        appearanceLabels.addView(appearanceSubtitle, appearanceSubtitleParams);

        TextView chevron = text("›", 30, palette.muted, Typeface.NORMAL);
        chevron.setGravity(Gravity.CENTER);
        appearanceCard.addView(chevron, new LinearLayout.LayoutParams(dp(30), dp(44)));
        appearanceCard.setOnClickListener(view -> showThemeDialog());
        LinearLayout.LayoutParams appearanceCardParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        appearanceCardParams.topMargin = dp(8);
        content.addView(appearanceCard, appearanceCardParams);

        addSectionLabel(content, "ORDRE DES ONGLETS");
        TextView orderHint = text("Modifie l'ordre des onglets en utilisant les flèches.",
                12, palette.muted, Typeface.NORMAL);
        LinearLayout.LayoutParams hintParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hintParams.topMargin = dp(3);
        hintParams.bottomMargin = dp(8);
        content.addView(orderHint, hintParams);

        for (int i = 0; i < tabOrder.size(); i++) {
            addTabOrderRow(content, tabOrder.get(i), i);
        }

        addSectionLabel(content, "SÉCURITÉ");
        addEmergencyDelaySetting(content);

        addAboutCard(content);

        scrollView.addView(content);
        parent.addView(scrollView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    private void addAboutCard(LinearLayout parent) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(14), dp(14), dp(14), dp(14));
        card.setBackground(rounded(new int[]{palette.cardTop, palette.cardBottom}, 19, palette.cardStroke));

        FrameLayout portraitFrame = new FrameLayout(this);
        GradientDrawable woodFrame = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{Color.rgb(239, 164, 76), Color.rgb(177, 91, 37)});
        woodFrame.setCornerRadius(0f);
        woodFrame.setStroke(dp(4), Color.rgb(91, 48, 31));
        portraitFrame.setBackground(woodFrame);
        portraitFrame.setPadding(dp(7), dp(7), dp(7), dp(7));

        FrameLayout portraitStage = new FrameLayout(this);
        portraitStage.setClipChildren(false);
        portraitStage.setClipToPadding(false);
        ImageView dogImage = new ImageView(this);
        BitmapDrawable dogSprite = new BitmapDrawable(getResources(),
                BitmapFactory.decodeResource(getResources(), R.drawable.dog_malinois_pixel));
        dogSprite.setFilterBitmap(false);
        dogImage.setImageDrawable(dogSprite);
        dogImage.setScaleType(ImageView.ScaleType.FIT_CENTER);
        dogImage.setContentDescription("Mascotte malinois pixel art");
        dogImage.setClickable(true);
        dogImage.setFocusable(true);
        portraitStage.addView(dogImage, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(206), Gravity.CENTER));
        FrameLayout heartLayer = new FrameLayout(this);
        heartLayer.setClipChildren(false);
        heartLayer.setClipToPadding(false);
        heartLayer.setClickable(false);
        portraitStage.addView(heartLayer, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        dogImage.setOnTouchListener((view, event) -> {
            if (event.getAction() == MotionEvent.ACTION_UP && isNoseTouched(dogImage, event.getX(), event.getY())) {
                onDogNoseTapped(dogImage, heartLayer);
            }
            return true;
        });
        portraitFrame.addView(portraitStage, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(206), Gravity.CENTER));

        LinearLayout.LayoutParams frameParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(220));
        card.addView(portraitFrame, frameParams);

        TextView appName = text("Countarok", 22, palette.text, Typeface.BOLD);
        appName.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nameParams.topMargin = dp(14);
        card.addView(appName, nameParams);

        TextView tagline = text("C’est pour le travail.", 13, palette.muted, Typeface.NORMAL);
        tagline.setGravity(Gravity.CENTER);
        card.addView(tagline);

        TextView developer = text("Développé par BadCheeseMaker", 13, palette.text, Typeface.NORMAL);
        developer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams developerParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        developerParams.topMargin = dp(10);
        card.addView(developer, developerParams);

        LinearLayout githubRow = new LinearLayout(this);
        githubRow.setOrientation(LinearLayout.HORIZONTAL);
        githubRow.setGravity(Gravity.CENTER);
        githubRow.setPadding(dp(8), dp(8), dp(8), dp(8));
        githubRow.setBackground(rounded(new int[]{palette.optionBackground}, 12, palette.cardStroke));
        githubRow.setClickable(true);
        githubRow.setFocusable(true);
        ImageView githubIcon = new ImageView(this);
        githubIcon.setImageResource(R.drawable.ic_github);
        githubIcon.setColorFilter(palette.text);
        githubRow.addView(githubIcon, new LinearLayout.LayoutParams(dp(24), dp(24)));
        TextView githubLabel = text("Code source sur GitHub ↗", 13, palette.text, Typeface.BOLD);
        LinearLayout.LayoutParams githubLabelParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        githubLabelParams.leftMargin = dp(9);
        githubRow.addView(githubLabel, githubLabelParams);
        LinearLayout.LayoutParams githubParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(48));
        githubParams.topMargin = dp(12);
        card.addView(githubRow, githubParams);
        githubRow.setOnClickListener(view -> openGitHubRepository());

        TextView license = text("Licence MIT · Gratuit · Hors ligne", 11, palette.muted, Typeface.NORMAL);
        license.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams licenseParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        licenseParams.topMargin = dp(9);
        card.addView(license, licenseParams);

        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardParams.topMargin = dp(8);
        parent.addView(card, cardParams);
    }

    private void openGitHubRepository() {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://github.com/BadCheeseMaker/tally-counter"));
            startActivity(intent);
        } catch (Exception ignored) {
            Toast.makeText(this, "Impossible d'ouvrir GitHub sur cet appareil.", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean isNoseTouched(ImageView dogImage, float touchX, float touchY) {
        if (dogImage.getDrawable() == null || dogImage.getWidth() == 0 || dogImage.getHeight() == 0) {
            return false;
        }
        RectF imageBounds = new RectF(0f, 0f,
                dogImage.getDrawable().getIntrinsicWidth(),
                dogImage.getDrawable().getIntrinsicHeight());
        dogImage.getImageMatrix().mapRect(imageBounds);
        if (imageBounds.width() <= 0f || imageBounds.height() <= 0f
                || !imageBounds.contains(touchX, touchY)) return false;

        float imageX = (touchX - imageBounds.left) / imageBounds.width();
        float imageY = (touchY - imageBounds.top) / imageBounds.height();
        // Hit target follows the nose on the centered Malinois sprite, not the whole photo.
        return imageX >= 0.34f && imageX <= 0.69f
                && imageY >= 0.68f && imageY <= 0.91f;
    }

    private void onDogNoseTapped(ImageView dogImage, FrameLayout heartLayer) {
        dogImage.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
        dogImage.animate().cancel();
        dogImage.setScaleX(1f);
        dogImage.setScaleY(1f);
        dogImage.setRotation(0f);
        dogImage.animate().rotation(-2.5f).scaleX(0.97f).scaleY(0.97f).setDuration(85)
                .withEndAction(() -> dogImage.animate().rotation(0f).scaleX(1f).scaleY(1f)
                        .setDuration(180).start()).start();
        int taps = preferences.getInt(KEY_DOG_TAPS, 0) + 1;
        preferences.edit().putInt(KEY_DOG_TAPS, taps).apply();
        spawnPixelHearts(heartLayer, taps);
        if (!pattouneUnlocked && taps >= 10) {
            pattouneUnlocked = true;
            preferences.edit().putBoolean(KEY_PATTOUNE_UNLOCKED, true).apply();
            Toast.makeText(this,
                    "Vous avez flairé quelque chose de nouveau dans la galerie !",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void spawnPixelHearts(FrameLayout layer, int taps) {
        if (layer == null) return;
        layer.post(() -> {
            int width = layer.getWidth();
            int height = layer.getHeight();
            if (width <= 0 || height <= 0) return;
            int heartCount = Math.min(9, 1 + (taps / 2));
            Bitmap heartBitmap = createPixelHeartBitmap();
            for (int i = 0; i < heartCount; i++) {
                final int heartIndex = i;
                ImageView heart = new ImageView(this);
                BitmapDrawable heartSprite = new BitmapDrawable(getResources(), heartBitmap);
                heartSprite.setFilterBitmap(false);
                heart.setImageDrawable(heartSprite);
                heart.setScaleType(ImageView.ScaleType.FIT_XY);
                heart.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
                int size = dp(16 + ((taps + i) % 3) * 4);
                FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(size, size);
                layer.addView(heart, params);
                int seed = taps * 41 + i * 67 + (taps * i * 13);
                float availableX = Math.max(1, width - size - dp(8));
                float availableY = Math.max(1, height - size - dp(8));
                float x = dp(4) + (Math.abs(seed * 31) % (int) availableX);
                float y = dp(4) + (Math.abs(seed * 17) % (int) availableY);
                heart.setX(x);
                heart.setY(y);
                heart.setAlpha(0f);
                heart.setScaleX(0.5f);
                heart.setScaleY(0.5f);
                float drift = ((i % 2 == 0) ? 1f : -1f) * dp(12 + (i % 3) * 8);
                heart.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(110)
                        .withEndAction(() -> heart.animate().translationY(-dp(45 + (taps % 4) * 8))
                                .translationX(drift).alpha(0f).setDuration(850 + (heartIndex % 3) * 100L)
                                .withEndAction(() -> layer.removeView(heart)).start()).start();
            }
        });
    }

    private Bitmap createPixelHeartBitmap() {
        String[] pixels = {
                ".XX..XX.",
                "XPPXXPPX",
                "XPPPPPPX",
                ".XPPPPX.",
                "..XPPX..",
                "...XX...",
                "....X...",
                "........"
        };
        int light = Color.rgb(255, 173, 204);
        int pink = Color.rgb(232, 71, 137);
        int dark = Color.rgb(151, 39, 98);
        int[] colors = new int[8 * 8];
        for (int y = 0; y < 8; y++) {
            for (int x = 0; x < 8; x++) {
                char c = pixels[y].charAt(x);
                colors[y * 8 + x] = c == 'X' ? dark : c == 'P' ? pink : Color.TRANSPARENT;
            }
        }
        // Add two pale pixels as a classic 16-bit glint.
        colors[1 * 8 + 1] = light;
        colors[2 * 8 + 1] = light;
        Bitmap bitmap = Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888);
        bitmap.setPixels(colors, 0, 8, 0, 0, 8, 8);
        return bitmap;
    }

    private boolean isPattounesSkin() {
        return "pattoune".equals(selectedThemeId) || "pattounes".equals(selectedThemeId);
    }

    private String getCurrentThemeLabel() {
        return getPalette(selectedThemeId).name;
    }

    private String getCurrentAccentLabel() {
        return "system".equals(selectedAccentId) ? "Dynamique" : "Violet";
    }

    private void addTabOrderRow(LinearLayout parent, String tabId, int position) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(13), dp(8), dp(10), dp(8));
        row.setBackground(rounded(new int[]{palette.cardTop, palette.cardBottom}, 17, palette.cardStroke));

        String tabLabel = "settings".equals(tabId) ? "Réglages"
                : "people".equals(tabId) ? "Personnes"
                : "siera".equals(tabId) ? "SIERA" : "Compteur";
        if ("siera".equals(tabId) || "people".equals(tabId)) {
            ImageView icon = new ImageView(this);
            icon.setImageResource("siera".equals(tabId)
                    ? R.drawable.ic_motorway : R.drawable.ic_adult);
            icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            icon.setColorFilter(palette.accentStart);
            row.addView(icon, new LinearLayout.LayoutParams(dp(42), dp(42)));
        } else {
            String tabIcon = "settings".equals(tabId) ? "⚙" : "＋";
            TextView icon = text(tabIcon, 22, palette.accentStart, Typeface.BOLD);
            icon.setGravity(Gravity.CENTER);
            row.addView(icon, new LinearLayout.LayoutParams(dp(42), dp(48)));
        }

        TextView label = text(tabLabel, 15, palette.text, Typeface.BOLD);
        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        labelParams.leftMargin = dp(8);
        row.addView(label, labelParams);

        TextView up = text("↑", 23, position > 0 ? palette.text : palette.muted, Typeface.BOLD);
        up.setGravity(Gravity.CENTER);
        up.setBackground(rounded(new int[]{palette.controlBackground}, 13, palette.controlStroke));
        up.setClickable(position > 0);
        up.setFocusable(position > 0);
        up.setEnabled(position > 0);
        up.setAlpha(position > 0 ? 1f : 0.35f);
        up.setContentDescription("Déplacer " + label.getText() + " vers le haut");
        row.addView(up, new LinearLayout.LayoutParams(dp(54), dp(54)));

        TextView down = text("↓", 23, position < tabOrder.size() - 1 ? palette.text : palette.muted, Typeface.BOLD);
        down.setGravity(Gravity.CENTER);
        down.setBackground(rounded(new int[]{palette.controlBackground}, 13, palette.controlStroke));
        down.setClickable(position < tabOrder.size() - 1);
        down.setFocusable(position < tabOrder.size() - 1);
        down.setEnabled(position < tabOrder.size() - 1);
        down.setAlpha(position < tabOrder.size() - 1 ? 1f : 0.35f);
        down.setContentDescription("Déplacer " + label.getText() + " vers le bas");
        LinearLayout.LayoutParams downParams = new LinearLayout.LayoutParams(dp(54), dp(54));
        downParams.leftMargin = dp(8);
        row.addView(down, downParams);

        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowParams.topMargin = dp(8);
        parent.addView(row, rowParams);

        up.setOnClickListener(view -> moveTab(position, -1));
        down.setOnClickListener(view -> moveTab(position, 1));
    }

    private void moveTab(int position, int delta) {
        int target = position + delta;
        if (position < 0 || target < 0 || target >= tabOrder.size()) return;
        String moved = tabOrder.remove(position);
        tabOrder.add(target, moved);
        saveTabOrder();
        renderCurrentTab();
    }

    private void showThemeDialog() {
        final Dialog dialog = new Dialog(this);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(20), dp(20), dp(20), dp(16));
        content.setBackground(rounded(new int[]{palette.dialogBackground, palette.cardTop}, 24, palette.cardStroke));

        TextView title = text("Galerie", 20, palette.text, Typeface.BOLD);
        content.addView(title);
        TextView subtitle = text("Choisis un thème et une couleur d'accent", 13, palette.muted, Typeface.NORMAL);
        LinearLayout.LayoutParams subtitleParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subtitleParams.topMargin = dp(5);
        content.addView(subtitle, subtitleParams);

        addSectionLabel(content, "THÈME");
        addDialogThemeRow(content, dialog, "system");
        addDialogThemeRow(content, dialog, "night");
        addDialogThemeRow(content, dialog, "amoled");
        addDialogThemeRow(content, dialog, "light");
        addDialogThemeRow(content, dialog, "ocean");
        addDialogThemeRow(content, dialog, "forest");
        // The hidden full pixel-art skin is always the last theme option.
        if (pattouneUnlocked) {
            addSectionLabel(content, "SKIN SECRET");
            addDialogThemeRow(content, dialog, "pattoune");
        }

        addSectionLabel(content, "COULEUR DES ACCENTS");
        addDialogAccentRow(content, dialog, "violet");
        addDialogAccentRow(content, dialog, "system");

        ScrollView dialogScroll = new ScrollView(this);
        dialogScroll.setFillViewport(false);
        dialogScroll.setVerticalScrollBarEnabled(false);
        dialogScroll.addView(content);
        dialog.setContentView(dialogScroll);
        dialog.setCancelable(true);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.addFlags(android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            android.view.WindowManager.LayoutParams params = window.getAttributes();
            params.dimAmount = 0.55f;
            window.setAttributes(params);
        }
        dialog.show();
        if (window != null) {
            window.setLayout(getResources().getDisplayMetrics().widthPixels - dp(40),
                    ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    private void addSectionLabel(LinearLayout parent, String label) {
        TextView heading = text(label, 10, palette.muted, Typeface.BOLD);
        heading.setLetterSpacing(0.12f);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(18);
        params.bottomMargin = dp(1);
        parent.addView(heading, params);
    }

    private void addDialogThemeRow(LinearLayout parent, Dialog dialog, String themeId) {
        ThemePalette option = getPalette(themeId);
        boolean selected = selectedThemeId.equals(themeId);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(14), dp(13), dp(14), dp(13));
        row.setBackground(rounded(new int[]{selected ? palette.optionBackground : palette.dialogBackground},
                16, selected ? palette.accentStart : palette.cardStroke));
        row.setClickable(true);
        row.setFocusable(true);
        row.setMinimumHeight(dp(66));

        View swatch = new View(this);
        GradientDrawable swatchDrawable = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{option.backgroundTop, option.accentStart});
        swatchDrawable.setShape("pattoune".equals(themeId)
                ? GradientDrawable.RECTANGLE : GradientDrawable.OVAL);
        swatchDrawable.setCornerRadius("pattoune".equals(themeId) ? 0f : dp(18));
        swatchDrawable.setStroke(dp(isPattounesSkin() ? 2 : 1), option.cardStroke);
        swatch.setBackground(swatchDrawable);
        row.addView(swatch, new LinearLayout.LayoutParams(dp(36), dp(36)));

        LinearLayout labels = new LinearLayout(this);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.setPadding(dp(12), 0, 0, 0);
        LinearLayout.LayoutParams labelsParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        row.addView(labels, labelsParams);

        TextView name = text(option.name, 14, palette.text, Typeface.BOLD);
        labels.addView(name);
        if (option.description != null && !option.description.isEmpty()) {
            TextView description = text(option.description, 11, palette.muted, Typeface.NORMAL);
            LinearLayout.LayoutParams descriptionParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            descriptionParams.topMargin = dp(2);
            labels.addView(description, descriptionParams);
        }

        TextView check = text(selected ? "✓" : "", 19, palette.accentStart, Typeface.BOLD);
        check.setGravity(Gravity.CENTER);
        row.addView(check, new LinearLayout.LayoutParams(dp(28), dp(36)));

        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowParams.topMargin = dp(10);
        parent.addView(row, rowParams);

        row.setOnClickListener(view -> {
            selectedThemeId = themeId;
            preferences.edit().putString(KEY_THEME, themeId).apply();
            palette = resolvePalette(themeId);
            dialog.dismiss();
            applySystemBars();
            buildInterface();
            refreshCounts();
        });
    }

    private void addDialogAccentRow(LinearLayout parent, Dialog dialog, String accentId) {
        boolean selected = selectedAccentId.equals(accentId);
        boolean isDynamic = "system".equals(accentId);
        int[] swatchColors;
        if (isDynamic) {
            swatchColors = getSystemAccentColors();
            if (swatchColors == null) {
                swatchColors = new int[]{Color.rgb(129, 119, 255), Color.rgb(93, 79, 231)};
            }
        } else {
            swatchColors = new int[]{Color.rgb(129, 119, 255), Color.rgb(93, 79, 231)};
        }

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(14), dp(13), dp(14), dp(13));
        row.setBackground(rounded(new int[]{selected ? palette.optionBackground : palette.dialogBackground},
                16, selected ? palette.accentStart : palette.cardStroke));
        row.setClickable(true);
        row.setFocusable(true);
        row.setMinimumHeight(dp(66));

        View swatch = new View(this);
        GradientDrawable swatchDrawable = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR, swatchColors);
        swatchDrawable.setShape(isPattounesSkin()
                ? GradientDrawable.RECTANGLE : GradientDrawable.OVAL);
        swatchDrawable.setCornerRadius(isPattounesSkin() ? 0f : dp(18));
        swatchDrawable.setStroke(dp(isPattounesSkin() ? 2 : 1), palette.cardStroke);
        swatch.setBackground(swatchDrawable);
        row.addView(swatch, new LinearLayout.LayoutParams(dp(36), dp(36)));

        LinearLayout labels = new LinearLayout(this);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.setPadding(dp(12), 0, 0, 0);
        LinearLayout.LayoutParams labelsParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        row.addView(labels, labelsParams);

        TextView name = text(isDynamic ? "Dynamique" : "Violet",
                14, palette.text, Typeface.BOLD);
        TextView description = text(isDynamic
                        ? "Suit les couleurs du téléphone"
                        : "Le violet signature de Countarok",
                11, palette.muted, Typeface.NORMAL);
        labels.addView(name);
        LinearLayout.LayoutParams descriptionParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        descriptionParams.topMargin = dp(2);
        labels.addView(description, descriptionParams);

        TextView check = text(selected ? "✓" : "", 19, palette.accentStart, Typeface.BOLD);
        check.setGravity(Gravity.CENTER);
        row.addView(check, new LinearLayout.LayoutParams(dp(28), dp(36)));

        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowParams.topMargin = dp(10);
        parent.addView(row, rowParams);

        row.setOnClickListener(view -> {
            selectedAccentId = accentId;
            preferences.edit().putString(KEY_ACCENT, accentId).apply();
            palette = resolvePalette(selectedThemeId);
            dialog.dismiss();
            applySystemBars();
            buildInterface();
            refreshCounts();
        });
    }

    private void setPixelPawIcon(TextView target, int sizeDp) {
        Drawable paw = getDrawable(R.drawable.pattoune_paw);
        int size = dp(sizeDp);
        paw.setBounds(0, 0, size, size);
        target.setCompoundDrawables(null, paw, null, null);
        target.setCompoundDrawablePadding(0);
        target.setGravity(Gravity.CENTER);
        target.setText("");
    }

    private void saveSimpleCount() {
        preferences.edit().putLong(KEY_SIMPLE_COUNT, simpleCount).apply();
    }

    private void showSimpleResetConfirmation() {
        if (simpleCount == 0L) return;
        android.app.AlertDialog alert = new android.app.AlertDialog.Builder(this)
                .setTitle("Remettre le compteur à zéro ?")
                .setMessage("Le total du compteur simple sera remis à zéro.")
                .setNegativeButton("Annuler", (dialog, which) -> dialog.dismiss())
                .setPositiveButton("Réinitialiser", (dialog, which) -> {
                    simpleCount = 0L;
                    saveSimpleCount();
                    refreshCounts();
                })
                .create();
        styleAlert(alert);
        alert.show();
    }

    private void showPeopleResetConfirmation() {
        if (getTotal() == 0L) return;
        android.app.AlertDialog alert = new android.app.AlertDialog.Builder(this)
                .setTitle("Réinitialiser le comptage ?")
                .setMessage("Les compteurs Adultes, Enfants et Chiens seront remis à zéro.")
                .setNegativeButton("Annuler", (dialog, which) -> dialog.dismiss())
                .setPositiveButton("Réinitialiser", (dialog, which) -> {
                    for (CounterItem item : counters) {
                        item.value = 0L;
                        saveCounter(item);
                    }
                    refreshCounts();
                })
                .create();
        styleAlert(alert);
        alert.show();
    }

    private void styleAlert(android.app.AlertDialog alert) {
        alert.setOnShowListener(dialog -> {
            int titleId = getResources().getIdentifier("alertTitle", "id", "android");
            TextView titleView = alert.findViewById(titleId);
            TextView messageView = alert.findViewById(android.R.id.message);
            if (titleView != null) titleView.setTextColor(palette.text);
            if (messageView != null) messageView.setTextColor(palette.muted);
            if (alert.getWindow() != null) {
                alert.getWindow().setBackgroundDrawable(new ColorDrawable(palette.dialogBackground));
            }
            android.widget.Button negative = alert.getButton(android.app.AlertDialog.BUTTON_NEGATIVE);
            android.widget.Button positive = alert.getButton(android.app.AlertDialog.BUTTON_POSITIVE);
            if (negative != null) negative.setTextColor(palette.muted);
            if (positive != null) positive.setTextColor(palette.accentStart);

            // Single-choice dialogs (notably the emergency confirmation delay) use
            // platform list rows. Recolor them explicitly to follow the selected theme.
            android.widget.ListView list = alert.getListView();
            if (list != null) {
                list.setBackgroundColor(palette.dialogBackground);
                list.post(() -> applyPaletteTextColor(list, palette.text));
            }
        });
    }

    private void applyPaletteTextColor(View view, int color) {
        if (view instanceof TextView) {
            ((TextView) view).setTextColor(color);
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                applyPaletteTextColor(group.getChildAt(i), color);
            }
        }
    }

    private void increment(CounterItem item) {
        if (item.value < Long.MAX_VALUE) {
            item.value++;
            saveCounter(item);
            refreshCounts();
        }
    }

    private void decrement(CounterItem item) {
        if (item.value > 0L) {
            item.value--;
            saveCounter(item);
            refreshCounts();
        }
    }

    private void saveCounter(CounterItem item) {
        preferences.edit().putLong(KEY_COUNT_PREFIX + item.id, item.value).apply();
    }

    private long getTotal() {
        long total = 0L;
        for (CounterItem item : counters) {
            if (Long.MAX_VALUE - total < item.value) return Long.MAX_VALUE;
            total += item.value;
        }
        return total;
    }

    private void refreshCounts() {
        NumberFormat formatter = NumberFormat.getIntegerInstance(Locale.getDefault());
        long total = getTotal();
        if (simpleValueView != null) {
            simpleValueView.setText(formatter.format(simpleCount));
            simpleValueView.setTextSize(simpleCount >= 100_000_000L ? 54f
                    : simpleCount >= 10_000_000L ? 62f
                    : simpleCount >= 1_000_000L ? 68f : 76f);
        }
        if (simpleMinusButton != null) {
            simpleMinusButton.setEnabled(simpleCount > 0L);
            simpleMinusButton.setAlpha(simpleCount > 0L ? 1f : 0.38f);
        }
        if (simplePlusButton != null) {
            simplePlusButton.setEnabled(simpleCount < Long.MAX_VALUE);
            simplePlusButton.setAlpha(simpleCount < Long.MAX_VALUE ? 1f : 0.45f);
        }
        if (totalView != null) {
            totalView.setText(formatter.format(total));
            totalView.setTextSize(total >= 100_000_000L ? 38f
                    : total >= 10_000_000L ? 44f
                    : total >= 1_000_000L ? 48f : 54f);
        }
        if (resetButton != null) {
            resetButton.setEnabled(total > 0L);
            resetButton.setAlpha(total > 0L ? 1f : 0.42f);
        }
        for (CounterItem item : counters) {
            if (item.valueView != null) {
                item.valueView.setText(formatter.format(item.value));
                item.valueView.setTextSize(item.value >= 10_000_000L ? 12f
                        : item.value >= 1_000_000L ? 14f : 16f);
            }
            if (item.minusButton != null) {
                boolean canDecrement = item.value > 0L;
                item.minusButton.setEnabled(canDecrement);
                item.minusButton.setAlpha(canDecrement ? 1f : 0.38f);
            }
            if (item.plusButton != null) {
                boolean canIncrement = item.value < Long.MAX_VALUE;
                item.plusButton.setEnabled(canIncrement);
                item.plusButton.setAlpha(canIncrement ? 1f : 0.45f);
            }
        }
    }

    private void showResetConfirmation() {
        if ("count".equals(currentTab)) showSimpleResetConfirmation();
        else showPeopleResetConfirmation();
    }

    private TextView text(String value, float sizeSp, int color, int style) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(sizeSp);
        view.setTextColor(color);
        view.setTypeface(Typeface.create(isPattounesSkin() ? "monospace" : "sans-serif", style));
        return view;
    }

    private void addSpace(LinearLayout parent, int heightDp) {
        View spacer = new View(this);
        parent.addView(spacer, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(heightDp)));
    }

    private GradientDrawable rounded(int[] colors, int radiusDp, int strokeColor) {
        GradientDrawable drawable;
        if (colors.length == 1) {
            drawable = new GradientDrawable();
            drawable.setColor(colors[0]);
        } else {
            drawable = new GradientDrawable(GradientDrawable.Orientation.TL_BR, colors);
        }
        boolean pixelSkin = isPattounesSkin();
        drawable.setCornerRadius(pixelSkin ? 0f : dp(radiusDp));
        if (strokeColor != 0) drawable.setStroke(dp(pixelSkin ? 2 : 1), strokeColor);
        return drawable;
    }

    private GradientDrawable gradient(int[] colors, GradientDrawable.Orientation orientation,
                                      int radiusDp, int strokeColor) {
        GradientDrawable drawable = new GradientDrawable(orientation, colors);
        boolean pixelSkin = isPattounesSkin();
        drawable.setCornerRadius(pixelSkin ? 0f : dp(radiusDp));
        if (strokeColor != 0) drawable.setStroke(dp(pixelSkin ? 2 : 1), strokeColor);
        return drawable;
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
