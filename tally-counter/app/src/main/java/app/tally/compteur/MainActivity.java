package app.tally.compteur;

import android.app.Activity;
import android.app.Dialog;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Locale;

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

    private SharedPreferences preferences;
    private String selectedThemeId = "night";
    private String selectedAccentId = "violet";
    private ThemePalette palette;

    private TextView totalView;
    private TextView resetButton;
    private LinearLayout screenContainer;
    private LinearLayout bottomNavigation;
    private String currentTab = "count";
    private ArrayList<String> tabOrder = new ArrayList<>(Arrays.asList("count", "settings"));

    private final CounterItem[] counters = new CounterItem[]{
            new CounterItem("adults", "Adultes", "A"),
            new CounterItem("children", "Enfants", "E"),
            new CounterItem("bicycles", "Vélos", "V"),
            new CounterItem("dogs", "Chiens", "C"),
            new CounterItem("accessibility", "Personnes en situation de handicap", "P")
    };

    private static final class CounterItem {
        final String id;
        final String label;
        final String marker;
        long value;
        TextView valueView;
        TextView minusButton;
        TextView plusButton;

        CounterItem(String id, String label, String marker) {
            this.id = id;
            this.label = label;
            this.marker = marker;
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
            return new ThemePalette(base.id, "Système (auto)",
                    "Suit le mode clair ou sombre d'Android",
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
                // Explicit light surfaces and dark text. Force Dark is disabled in AppTheme
                // so Android does not automatically recolor these surfaces on dark devices.
                return new ThemePalette("light", "Clair", "Blanc lumineux et épuré",
                        Color.rgb(247, 248, 252), Color.rgb(235, 239, 247), Color.WHITE, Color.rgb(252, 253, 255), Color.rgb(218, 224, 237),
                        Color.rgb(28, 34, 50), Color.rgb(100, 110, 130), Color.rgb(229, 234, 245), Color.rgb(75, 86, 110),
                        Color.rgb(233, 237, 247), Color.rgb(239, 242, 249), Color.rgb(207, 215, 231),
                        Color.rgb(239, 242, 249), Color.rgb(213, 220, 235), Color.rgb(120, 130, 150),
                        Color.rgb(119, 99, 245), Color.rgb(57, 126, 239), Color.rgb(242, 244, 250), Color.WHITE);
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
        loadTabOrder();
        loadCounters();
        palette = resolvePalette(selectedThemeId);
        applySystemBars();
        buildInterface();
        refreshCounts();
    }

    private void loadCounters() {
        boolean hasSavedCategories = false;
        for (CounterItem item : counters) {
            String key = KEY_COUNT_PREFIX + item.id;
            if (preferences.contains(key)) hasSavedCategories = true;
            item.value = Math.max(0L, preferences.getLong(key, 0L));
        }

        // Keep the previous single counter when upgrading: transfer it to Adultes.
        if (!hasSavedCategories && preferences.contains(KEY_OLD_COUNT)) {
            counters[0].value = Math.max(0L, preferences.getLong(KEY_OLD_COUNT, 0L));
            saveCounter(counters[0]);
        }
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
        String saved = preferences.getString(KEY_TAB_ORDER, "count,settings");
        ArrayList<String> restored = new ArrayList<>();
        if (saved != null) {
            for (String id : saved.split(",")) {
                String value = id.trim();
                if (("count".equals(value) || "settings".equals(value)) && !restored.contains(value)) {
                    restored.add(value);
                }
            }
        }
        if (!restored.contains("count")) restored.add("count");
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
        root.setBackground(gradient(
                new int[]{palette.backgroundTop, palette.backgroundBottom},
                GradientDrawable.Orientation.TOP_BOTTOM, 0, 0));

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setPadding(dp(20), dp(12), dp(20), dp(10));

        TextView brandMark = text("+", 25, Color.WHITE, Typeface.BOLD);
        brandMark.setGravity(Gravity.CENTER);
        brandMark.setBackground(rounded(new int[]{palette.accentStart, palette.accentEnd}, 16, 0));
        header.addView(brandMark, new LinearLayout.LayoutParams(dp(46), dp(46)));

        TextView brandTitle = text("TALLY", 18, palette.text, Typeface.BOLD);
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
        for (CounterItem item : counters) {
            item.valueView = null;
            item.minusButton = null;
            item.plusButton = null;
        }

        if ("settings".equals(currentTab)) {
            buildSettingsScreen(screenContainer);
        } else {
            buildCounterScreen(screenContainer);
        }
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
            tab.setContentDescription("Ouvrir l'onglet " + ("settings".equals(tabId) ? "Réglages" : "Comptage"));

            TextView icon = text("settings".equals(tabId) ? "⚙" : "＋",
                    22, selected ? palette.accentStart : palette.muted, Typeface.BOLD);
            icon.setGravity(Gravity.CENTER);
            tab.addView(icon, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(27)));

            TextView label = text("settings".equals(tabId) ? "Réglages" : "Comptage",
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
                    currentTab = tabId;
                    renderCurrentTab();
                }
            });
        }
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

    private void buildCounterScreen(LinearLayout parent) {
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
        resetButton.setOnClickListener(view -> showResetConfirmation());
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

    /** Large, separated +/- touch targets for use with gloves. */
    private void addCounterRow(LinearLayout parent, CounterItem item) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(13), dp(12), dp(13), dp(13));
        card.setBackground(rounded(new int[]{palette.cardTop, palette.cardBottom}, 20, palette.cardStroke));

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView marker = text(item.marker, 15, palette.accentStart, Typeface.BOLD);
        marker.setGravity(Gravity.CENTER);
        marker.setBackground(rounded(new int[]{palette.optionBackground}, 13, palette.cardStroke));
        header.addView(marker, new LinearLayout.LayoutParams(dp(42), dp(42)));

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

        TextView plus = text("+", 34, Color.WHITE, Typeface.BOLD);
        plus.setGravity(Gravity.CENTER);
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

        TextView appearanceTitle = text("Personnalisation", 16, palette.text, Typeface.BOLD);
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

        scrollView.addView(content);
        parent.addView(scrollView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    private String getCurrentThemeLabel() {
        return getPalette(selectedThemeId).name;
    }

    private String getCurrentAccentLabel() {
        return "system".equals(selectedAccentId) ? "Accents dynamiques" : "Accents violets";
    }

    private void addTabOrderRow(LinearLayout parent, String tabId, int position) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(13), dp(8), dp(10), dp(8));
        row.setBackground(rounded(new int[]{palette.cardTop, palette.cardBottom}, 17, palette.cardStroke));

        TextView icon = text("settings".equals(tabId) ? "⚙" : "＋",
                22, palette.accentStart, Typeface.BOLD);
        icon.setGravity(Gravity.CENTER);
        row.addView(icon, new LinearLayout.LayoutParams(dp(42), dp(48)));

        TextView label = text("settings".equals(tabId) ? "Réglages" : "Comptage",
                15, palette.text, Typeface.BOLD);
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

        TextView title = text("Personnaliser l'apparence", 20, palette.text, Typeface.BOLD);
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
        swatchDrawable.setShape(GradientDrawable.OVAL);
        swatchDrawable.setStroke(dp(1), option.cardStroke);
        swatch.setBackground(swatchDrawable);
        row.addView(swatch, new LinearLayout.LayoutParams(dp(36), dp(36)));

        LinearLayout labels = new LinearLayout(this);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.setPadding(dp(12), 0, 0, 0);
        LinearLayout.LayoutParams labelsParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        row.addView(labels, labelsParams);

        TextView name = text(option.name, 14, palette.text, Typeface.BOLD);
        TextView description = text(option.description, 11, palette.muted, Typeface.NORMAL);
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
        swatchDrawable.setShape(GradientDrawable.OVAL);
        swatchDrawable.setStroke(dp(1), palette.cardStroke);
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
                        ? "Couleur de base choisie sur cet appareil"
                        : "Le violet signature de Tally",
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
        if (getTotal() == 0L) return;
        android.app.AlertDialog alert = new android.app.AlertDialog.Builder(this)
                .setTitle("Tout remettre à zéro ?")
                .setMessage("Les compteurs Adultes, Enfants, Vélos, Chiens et Personnes en situation de handicap seront remis à zéro.")
                .setNegativeButton("Annuler", (dialog, which) -> dialog.dismiss())
                .setPositiveButton("Réinitialiser", (dialog, which) -> {
                    for (CounterItem item : counters) {
                        item.value = 0L;
                        saveCounter(item);
                    }
                    refreshCounts();
                })
                .create();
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
        });
        alert.show();
    }

    private TextView text(String value, float sizeSp, int color, int style) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(sizeSp);
        view.setTextColor(color);
        view.setTypeface(Typeface.create("sans-serif", style));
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
        drawable.setCornerRadius(dp(radiusDp));
        if (strokeColor != 0) drawable.setStroke(dp(1), strokeColor);
        return drawable;
    }

    private GradientDrawable gradient(int[] colors, GradientDrawable.Orientation orientation,
                                      int radiusDp, int strokeColor) {
        GradientDrawable drawable = new GradientDrawable(orientation, colors);
        drawable.setCornerRadius(dp(radiusDp));
        if (strokeColor != 0) drawable.setStroke(dp(1), strokeColor);
        return drawable;
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
