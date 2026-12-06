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
import java.util.Locale;

/**
 * A tiny, offline tally counter. The value and selected theme are saved locally.
 */
public class MainActivity extends Activity {
    private static final String PREFS_NAME = "tally_preferences";
    private static final String KEY_COUNT = "count";
    private static final String KEY_THEME = "theme";
    private static final String KEY_ACCENT = "accent";

    private SharedPreferences preferences;
    private long count;
    private String selectedThemeId = "night";
    private String selectedAccentId = "violet";
    private ThemePalette palette;

    private TextView countView;
    private TextView decrementButton;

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
        // "system" follows Android's current light/dark appearance. The Activity is
        // recreated by Android when uiMode changes, so this resolves again automatically.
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
                return new ThemePalette("light", "Clair", "Blanc lumineux et épuré",
                        Color.rgb(245, 247, 252), Color.rgb(232, 237, 247), Color.WHITE, Color.rgb(249, 250, 255), Color.rgb(218, 224, 237),
                        Color.rgb(28, 34, 50), Color.rgb(100, 110, 130), Color.rgb(229, 234, 245), Color.rgb(91, 102, 126),
                        Color.rgb(232, 236, 247), Color.rgb(232, 236, 247), Color.rgb(210, 218, 233),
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

    /**
     * Applies the independently selected accent color without changing the active theme.
     * Android 12+ exposes the current wallpaper-derived Material You palette as public
     * system color resources. On older Android versions, the system option gracefully
     * falls back to Tally's violet accent.
     */
    private ThemePalette resolvePalette(String themeId) {
        ThemePalette base = getPalette(themeId);
        if ("system".equals(selectedAccentId)) {
            int[] dynamic = getSystemAccentColors();
            if (dynamic != null) return base.withAccents(dynamic[0], dynamic[1]);
        }
        // The default violet is deliberately consistent across all appearance themes.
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
            // Keep the app usable if a vendor build does not expose these resources.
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
        count = Math.max(0L, preferences.getLong(KEY_COUNT, 0L));
        selectedThemeId = preferences.getString(KEY_THEME, "night");
        selectedAccentId = preferences.getString(KEY_ACCENT, "violet");
        palette = resolvePalette(selectedThemeId);
        applySystemBars();
        buildInterface();
        refreshCount();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (preferences == null) return;
        // Re-read Android's wallpaper-derived palette when returning from Settings.
        // This lets the dynamic accent follow a newly selected wallpaper without
        // requiring the user to restart Tally manually.
        ThemePalette latest = resolvePalette(selectedThemeId);
        if (palette == null
                || !palette.id.equals(latest.id)
                || palette.accentStart != latest.accentStart
                || palette.accentEnd != latest.accentEnd) {
            palette = latest;
            applySystemBars();
            buildInterface();
            refreshCount();
        }
    }

    private void applySystemBars() {
        getWindow().setStatusBarColor(palette.backgroundTop);
        getWindow().setNavigationBarColor(palette.backgroundBottom);
        int systemUiFlags = 0;
        if ("light".equals(palette.id)) {
            systemUiFlags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                systemUiFlags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            }
        }
        getWindow().getDecorView().setSystemUiVisibility(systemUiFlags);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            getWindow().setDecorFitsSystemWindows(false);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            getWindow().setNavigationBarContrastEnforced(false);
        }
    }

    private void buildInterface() {
        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        scrollView.setBackground(gradient(
                new int[]{palette.backgroundTop, palette.backgroundBottom},
                GradientDrawable.Orientation.TOP_BOTTOM, 0, 0));
        scrollView.setClipToPadding(false);
        scrollView.setOnApplyWindowInsetsListener((view, insets) -> {
            int topInset = insets.getSystemWindowInsetTop();
            int bottomInset = insets.getSystemWindowInsetBottom();
            view.setPadding(0, topInset, 0, bottomInset);
            return insets;
        });

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setGravity(Gravity.CENTER_HORIZONTAL);
        page.setPadding(dp(24), dp(22), dp(24), dp(22));
        scrollView.addView(page, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        // Brand and theme controls.
        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setOrientation(LinearLayout.HORIZONTAL);

        TextView brandMark = text("+", 25, Color.WHITE, Typeface.BOLD);
        brandMark.setGravity(Gravity.CENTER);
        brandMark.setBackground(rounded(new int[]{palette.accentStart, palette.accentEnd}, 16, 0));
        header.addView(brandMark, new LinearLayout.LayoutParams(dp(48), dp(48)));

        LinearLayout brandText = new LinearLayout(this);
        brandText.setOrientation(LinearLayout.VERTICAL);
        brandText.setPadding(dp(13), 0, 0, 0);
        TextView brandTitle = text("TALLY", 17, palette.text, Typeface.BOLD);
        brandTitle.setLetterSpacing(0.16f);
        TextView brandSubtitle = text("Ton compteur personnel", 12, palette.muted, Typeface.NORMAL);
        LinearLayout.LayoutParams brandTextParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        header.addView(brandText, brandTextParams);
        brandText.addView(brandTitle);
        brandText.addView(brandSubtitle);

        TextView themeButton = text("◐  APPARENCE", 10, palette.text, Typeface.BOLD);
        themeButton.setGravity(Gravity.CENTER);
        themeButton.setLetterSpacing(0.04f);
        themeButton.setPadding(dp(10), dp(11), dp(10), dp(11));
        themeButton.setBackground(rounded(new int[]{palette.chipBackground}, 16, palette.cardStroke));
        themeButton.setClickable(true);
        themeButton.setFocusable(true);
        themeButton.setContentDescription("Personnaliser le thème et les accents");
        themeButton.setOnClickListener(view -> showThemeDialog());
        LinearLayout.LayoutParams themeParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(42));
        themeParams.leftMargin = dp(8);
        header.addView(themeButton, themeParams);

        page.addView(header, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        addSpace(page, 34);

        // Main counter card.
        LinearLayout counterCard = new LinearLayout(this);
        counterCard.setOrientation(LinearLayout.VERTICAL);
        counterCard.setGravity(Gravity.CENTER);
        counterCard.setPadding(dp(18), dp(28), dp(18), dp(28));
        counterCard.setBackground(rounded(new int[]{palette.cardTop, palette.cardBottom}, 28, palette.cardStroke));
        counterCard.setElevation(dp(4));

        TextView eyebrow = text("TOTAL DES APPUIS", 11, palette.muted, Typeface.BOLD);
        eyebrow.setLetterSpacing(0.14f);
        counterCard.addView(eyebrow);

        countView = text("0", 84, palette.text, Typeface.BOLD);
        countView.setGravity(Gravity.CENTER);
        countView.setSingleLine(true);
        countView.setIncludeFontPadding(false);
        countView.setFontFeatureSettings("tnum");
        LinearLayout.LayoutParams numberParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        numberParams.topMargin = dp(14);
        numberParams.bottomMargin = dp(6);
        counterCard.addView(countView, numberParams);

        TextView countCaption = text("appuis comptabilisés", 14, palette.muted, Typeface.NORMAL);
        counterCard.addView(countCaption);

        addSpace(page, 34);
        page.addView(counterCard, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(230)));

        addSpace(page, 32);

        // Main + button.
        TextView addButton = text("+", 70, Color.WHITE, Typeface.NORMAL);
        addButton.setGravity(Gravity.CENTER);
        addButton.setContentDescription("Ajouter un appui");
        GradientDrawable plusBackground = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{palette.accentStart, palette.accentEnd});
        plusBackground.setShape(GradientDrawable.OVAL);
        plusBackground.setStroke(dp(1), Color.argb(70, 255, 255, 255));
        addButton.setBackground(plusBackground);
        addButton.setElevation(dp(12));
        addButton.setClickable(true);
        addButton.setFocusable(true);
        addButton.setForeground(new RippleDrawable(
                ColorStateList.valueOf(Color.argb(55, 255, 255, 255)), null,
                ovalMask()));
        addButton.setOnClickListener(view -> {
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            increment();
            view.animate().cancel();
            view.setScaleX(0.96f);
            view.setScaleY(0.96f);
            view.animate().scaleX(1f).scaleY(1f).setDuration(110).start();
        });
        LinearLayout.LayoutParams addParams = new LinearLayout.LayoutParams(dp(154), dp(154));
        addParams.gravity = Gravity.CENTER_HORIZONTAL;
        page.addView(addButton, addParams);

        TextView addHint = text("APPUYER POUR COMPTER", 10, palette.muted, Typeface.BOLD);
        addHint.setLetterSpacing(0.13f);
        addHint.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams hintParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hintParams.topMargin = dp(16);
        page.addView(addHint, hintParams);

        addSpace(page, 26);

        // Decrement and reset controls.
        LinearLayout controls = new LinearLayout(this);
        controls.setGravity(Gravity.CENTER);
        controls.setOrientation(LinearLayout.HORIZONTAL);

        decrementButton = text("−   RETIRER 1", 13, palette.text, Typeface.BOLD);
        decrementButton.setGravity(Gravity.CENTER);
        decrementButton.setLetterSpacing(0.03f);
        decrementButton.setPadding(dp(18), 0, dp(18), 0);
        decrementButton.setBackground(rounded(new int[]{palette.controlBackground}, 18, palette.controlStroke));
        decrementButton.setMinHeight(dp(54));
        decrementButton.setClickable(true);
        decrementButton.setFocusable(true);
        decrementButton.setOnClickListener(view -> {
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            decrement();
        });
        controls.addView(decrementButton, new LinearLayout.LayoutParams(0, dp(54), 1f));

        TextView resetButton = text("↺", 23, palette.muted, Typeface.NORMAL);
        resetButton.setGravity(Gravity.CENTER);
        resetButton.setContentDescription("Réinitialiser le compteur");
        resetButton.setBackground(rounded(new int[]{palette.resetBackground}, 18, palette.resetStroke));
        resetButton.setClickable(true);
        resetButton.setFocusable(true);
        resetButton.setOnClickListener(view -> showResetConfirmation());
        LinearLayout.LayoutParams resetParams = new LinearLayout.LayoutParams(dp(58), dp(54));
        resetParams.leftMargin = dp(10);
        controls.addView(resetButton, resetParams);

        page.addView(controls, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        addSpace(page, 22);

        TextView privacyNote = text("Enregistré automatiquement sur cet appareil", 11,
                palette.privacy, Typeface.NORMAL);
        privacyNote.setGravity(Gravity.CENTER);
        page.addView(privacyNote, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        setContentView(scrollView);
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
        ThemePalette option = resolvePalette(themeId);
        boolean selected = selectedThemeId.equals(themeId);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(12), dp(10), dp(12), dp(10));
        row.setBackground(rounded(new int[]{selected ? palette.optionBackground : palette.dialogBackground},
                16, selected ? palette.accentStart : palette.cardStroke));
        row.setClickable(true);
        row.setFocusable(true);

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
            refreshCount();
        });
    }

    private void addDialogAccentRow(LinearLayout parent, Dialog dialog, String accentId) {
        boolean selected = selectedAccentId.equals(accentId);
        boolean isSystem = "system".equals(accentId);
        int[] swatchColors;
        if (isSystem) {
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
        row.setPadding(dp(12), dp(10), dp(12), dp(10));
        row.setBackground(rounded(new int[]{selected ? palette.optionBackground : palette.dialogBackground},
                16, selected ? palette.accentStart : palette.cardStroke));
        row.setClickable(true);
        row.setFocusable(true);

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

        TextView name = text(isSystem ? "Auto (Android)" : "Violet",
                14, palette.text, Typeface.BOLD);
        TextView description = text(isSystem
                        ? "Couleurs Material You du fond d'écran · Android 12+"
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
            refreshCount();
        });
    }

    private void increment() {
        if (count < Long.MAX_VALUE) {
            count++;
            saveCount();
            refreshCount();
        }
    }

    private void decrement() {
        if (count > 0L) {
            count--;
            saveCount();
            refreshCount();
        }
    }

    private void saveCount() {
        preferences.edit().putLong(KEY_COUNT, count).apply();
    }

    private void refreshCount() {
        if (countView == null || decrementButton == null) return;

        NumberFormat formatter = NumberFormat.getIntegerInstance(Locale.getDefault());
        countView.setText(formatter.format(count));
        float size = count >= 100_000_000L ? 43f
                : count >= 10_000_000L ? 52f
                : count >= 1_000_000L ? 62f
                : count >= 100_000L ? 72f : 84f;
        countView.setTextSize(size);

        boolean canDecrement = count > 0L;
        decrementButton.setEnabled(canDecrement);
        decrementButton.setAlpha(canDecrement ? 1f : 0.42f);
    }

    private void showResetConfirmation() {
        if (count == 0L) return;

        android.app.AlertDialog alert = new android.app.AlertDialog.Builder(this)
                .setTitle("Remettre à zéro ?")
                .setMessage("Le compteur actuel sera effacé.")
                .setNegativeButton("Annuler", (dialog, which) -> dialog.dismiss())
                .setPositiveButton("Réinitialiser", (dialog, which) -> {
                    count = 0L;
                    saveCount();
                    refreshCount();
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

    private GradientDrawable ovalMask() {
        GradientDrawable mask = new GradientDrawable();
        mask.setShape(GradientDrawable.OVAL);
        mask.setColor(Color.WHITE);
        return mask;
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
