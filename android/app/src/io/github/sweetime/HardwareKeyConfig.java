package io.github.sweetime;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.KeyEvent;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Hardware keyboard configuration for physical QWERTY devices such as the
 * Unihertz Titan series: Alt symbol composition retention, sticky one-shot /
 * lock Shift and Alt modifiers, status bar indicator, Japanese/English toggle
 * chords, flexible pseudo-Ctrl key selection (up to 2 keys), and customizable
 * shortcut presets including F6-F10 transliteration actions.
 */
final class HardwareKeyConfig {
    // Individual selectable pseudo-Ctrl modifier flags (up to MAX_PSEUDO_CTRL_KEYS).
    static final int FLAG_SYM = 1 << 0;
    static final int FLAG_RIGHT_SHIFT = 1 << 1;
    static final int FLAG_LEFT_SHIFT = 1 << 2;
    static final int FLAG_ALT = 1 << 3;
    static final int MAX_PSEUDO_CTRL_KEYS = 2;
    static final int DEFAULT_PSEUDO_CTRL_MASK = FLAG_SYM | FLAG_RIGHT_SHIFT;

    static final int[] SELECTABLE_MOD_FLAGS = {
        FLAG_SYM,
        FLAG_RIGHT_SHIFT,
        FLAG_LEFT_SHIFT,
        FLAG_ALT,
    };

    static final String[] SELECTABLE_MOD_LABELS = {
        "Sym キー",
        "右Shift キー",
        "左Shift キー",
        "Alt キー",
    };

    static final String[] SELECTABLE_MOD_SHORT = {
        "Sym",
        "右Shift",
        "左Shift",
        "Alt",
    };

    // Legacy single-choice indices kept for seamless migration from earlier builds.
    static final int LEGACY_MOD_SYM_OR_RIGHT_SHIFT = 0;
    static final int LEGACY_MOD_SYM = 1;
    static final int LEGACY_MOD_RIGHT_SHIFT = 2;
    static final int LEGACY_MOD_LEFT_SHIFT = 3;
    static final int LEGACY_MOD_ANY_SHIFT = 4;
    static final int LEGACY_MOD_ALT = 5;
    static final int LEGACY_MOD_NONE = 6;

    // Shortcut presets.
    static final int PRESET_AQUAMOZC = 0;
    static final int PRESET_VIM = 1;
    static final int PRESET_EMACS = 2;
    static final int PRESET_OFF = 3;
    static final int PRESET_CUSTOM = 4;

    static final String[] PRESET_LABELS = {
        "AquaMozc 風（標準）",
        "Vim 風（HJKL）",
        "Emacs 風（PNBF）",
        "なし（無効）",
        "カスタム",
    };

    // Shortcut action IDs (persisted as integers in HW_SHORTCUT_MAP).
    static final int ACTION_NONE = 0;
    static final int ACTION_UP = 1;
    static final int ACTION_DOWN = 2;
    static final int ACTION_LEFT = 3;
    static final int ACTION_RIGHT = 4;
    static final int ACTION_HOME = 5;
    static final int ACTION_END = 6;
    static final int ACTION_SELECT_ALL_OR_HOME = 7;
    static final int ACTION_SELECT_ALL = 8;
    static final int ACTION_COPY = 9;
    static final int ACTION_CUT = 10;
    static final int ACTION_PASTE = 11;
    static final int ACTION_UNDO = 12;
    static final int ACTION_REDO = 13;
    static final int ACTION_BACKSPACE = 14;
    static final int ACTION_DELETE = 15;
    static final int ACTION_ENTER = 16;
    static final int ACTION_ESCAPE = 17;
    static final int ACTION_TOGGLE_MODE = 18;
    static final int ACTION_TO_HIRAGANA = 19;
    static final int ACTION_TO_KATAKANA = 20;
    static final int ACTION_TO_HALF_KATAKANA = 21;
    static final int ACTION_TO_FULL_ASCII = 22;
    static final int ACTION_TO_HALF_ASCII = 23;
    static final int ACTION_SHRINK_SEGMENT = 24;
    static final int ACTION_EXTEND_SEGMENT = 25;
    static final int ACTION_OPEN_EMOJI = 26;
    static final int ACTION_OPEN_CLIPBOARD = 27;

    // Long-press key modes.
    static final int LONG_PRESS_OFF = 0;
    static final int LONG_PRESS_AUTO = 1;
    static final int LONG_PRESS_ALT = 2;
    static final int LONG_PRESS_SHIFT = 3;

    static final String[] LONG_PRESS_LABELS = {
        "オフ",
        "自動（英語は大文字・日本語はAlt記号）",
        "常に Alt 記号・数字を入力",
        "常に大文字（Shift）を入力",
    };

    // Sym single-tap actions.
    static final int SYM_TAP_NONE = 0;
    static final int SYM_TAP_EMOJI = 1;
    static final int SYM_TAP_CLIPBOARD = 2;

    static final String[] SYM_TAP_LABELS = {
        "なし",
        "絵文字パネルを開く",
        "クリップボード履歴を開く",
    };

    // Hardware candidate display styles.
    static final int CANDIDATE_FLOATING = 0;
    static final int CANDIDATE_BOTTOM_BAR = 1;

    static final String[] CANDIDATE_STYLE_LABELS = {
        "カーソル追従（縦リスト・標準）",
        "画面下部に横1行バー（コンパクト）",
    };

    static final int[] ASSIGNABLE_ACTIONS = {
        ACTION_UP,
        ACTION_DOWN,
        ACTION_LEFT,
        ACTION_RIGHT,
        ACTION_SHRINK_SEGMENT,
        ACTION_EXTEND_SEGMENT,
        ACTION_SELECT_ALL_OR_HOME,
        ACTION_SELECT_ALL,
        ACTION_HOME,
        ACTION_END,
        ACTION_COPY,
        ACTION_CUT,
        ACTION_PASTE,
        ACTION_UNDO,
        ACTION_REDO,
        ACTION_TO_HIRAGANA,
        ACTION_TO_KATAKANA,
        ACTION_TO_HALF_KATAKANA,
        ACTION_TO_FULL_ASCII,
        ACTION_TO_HALF_ASCII,
        ACTION_OPEN_EMOJI,
        ACTION_OPEN_CLIPBOARD,
        ACTION_BACKSPACE,
        ACTION_DELETE,
        ACTION_ENTER,
        ACTION_ESCAPE,
        ACTION_TOGGLE_MODE,
    };

    static final int[] ASSIGNABLE_KEYS = {
        KeyEvent.KEYCODE_A, KeyEvent.KEYCODE_B, KeyEvent.KEYCODE_C, KeyEvent.KEYCODE_D,
        KeyEvent.KEYCODE_E, KeyEvent.KEYCODE_F, KeyEvent.KEYCODE_G, KeyEvent.KEYCODE_H,
        KeyEvent.KEYCODE_I, KeyEvent.KEYCODE_J, KeyEvent.KEYCODE_K, KeyEvent.KEYCODE_L,
        KeyEvent.KEYCODE_M, KeyEvent.KEYCODE_N, KeyEvent.KEYCODE_O, KeyEvent.KEYCODE_P,
        KeyEvent.KEYCODE_Q, KeyEvent.KEYCODE_R, KeyEvent.KEYCODE_S, KeyEvent.KEYCODE_T,
        KeyEvent.KEYCODE_U, KeyEvent.KEYCODE_V, KeyEvent.KEYCODE_W, KeyEvent.KEYCODE_X,
        KeyEvent.KEYCODE_Y, KeyEvent.KEYCODE_Z,
        KeyEvent.KEYCODE_0, KeyEvent.KEYCODE_1, KeyEvent.KEYCODE_2, KeyEvent.KEYCODE_3,
        KeyEvent.KEYCODE_4, KeyEvent.KEYCODE_5, KeyEvent.KEYCODE_6, KeyEvent.KEYCODE_7,
        KeyEvent.KEYCODE_8, KeyEvent.KEYCODE_9,
        KeyEvent.KEYCODE_SPACE, KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_DEL,
        KeyEvent.KEYCODE_TAB, KeyEvent.KEYCODE_COMMA, KeyEvent.KEYCODE_PERIOD,
        KeyEvent.KEYCODE_SLASH, KeyEvent.KEYCODE_MINUS, KeyEvent.KEYCODE_SEMICOLON,
    };

    /**
     * AquaMozc-style sticky modifier state machine for Shift or Alt:
     * hold for chorded typing, single tap for one-shot (next key only),
     * double tap for lock (stays active until tapped again).
     */
    static final class StickyModifier {
        static final int OFF = 0;
        static final int ONESHOT = 1;
        static final int LOCKED = 2;

        private int state = OFF;
        private boolean held;
        private boolean usedWhileHeld;
        private boolean unlockedOnDown;

        void onKeyDown(int repeatCount) {
            if (repeatCount > 0) return;
            held = true;
            usedWhileHeld = false;
            unlockedOnDown = false;
            if (state == OFF) {
                state = ONESHOT;
            } else if (state == ONESHOT) {
                state = LOCKED;
            } else {
                state = OFF;
                unlockedOnDown = true;
            }
        }

        void onKeyUp() {
            held = false;
            if (state == ONESHOT && usedWhileHeld) {
                state = OFF;
            }
            usedWhileHeld = false;
            unlockedOnDown = false;
        }

        boolean isActive() {
            return held ? !unlockedOnDown : (state != OFF);
        }

        boolean isHeld() {
            return held;
        }

        /** Indicator level for the status bar: 0=OFF, 1=ONESHOT/held, 2=LOCKED. */
        int indicatorState() {
            if (state == LOCKED) return LOCKED;
            if (state == ONESHOT || (held && !unlockedOnDown)) return ONESHOT;
            return OFF;
        }

        /** Called when any non-modifier key is pressed while handling input. */
        void onNonModifierKey() {
            if (held) {
                usedWhileHeld = true;
            } else if (state == ONESHOT) {
                state = OFF;
            }
        }

        void reset() {
            state = OFF;
            held = false;
            usedWhileHeld = false;
            unlockedOnDown = false;
        }
    }

    final boolean altKeepComposing;
    final boolean stickyModifiers;
    final boolean statusIcon;
    final boolean altSpaceToggle;
    final boolean shiftSpaceToggle;
    final int pseudoCtrlMask;
    final int preset;
    final Map<Integer, Integer> shortcuts;
    final int longPressMode;
    final int symTapAction;
    final int candidateStyle;
    final boolean enDoubleSpacePeriod;
    final boolean enAutoCap;

    HardwareKeyConfig(boolean altKeepComposing, boolean stickyModifiers, boolean statusIcon,
                      boolean altSpaceToggle, boolean shiftSpaceToggle,
                      int pseudoCtrlMask, int preset, Map<Integer, Integer> shortcuts) {
        this(altKeepComposing, stickyModifiers, statusIcon, altSpaceToggle, shiftSpaceToggle,
                pseudoCtrlMask, preset, shortcuts, LONG_PRESS_AUTO, SYM_TAP_EMOJI,
                CANDIDATE_FLOATING, true, true);
    }

    HardwareKeyConfig(boolean altKeepComposing, boolean stickyModifiers, boolean statusIcon,
                      boolean altSpaceToggle, boolean shiftSpaceToggle,
                      int pseudoCtrlMask, int preset, Map<Integer, Integer> shortcuts,
                      int longPressMode, int symTapAction, int candidateStyle,
                      boolean enDoubleSpacePeriod, boolean enAutoCap) {
        this.altKeepComposing = altKeepComposing;
        this.stickyModifiers = stickyModifiers;
        this.statusIcon = statusIcon;
        this.altSpaceToggle = altSpaceToggle;
        this.shiftSpaceToggle = shiftSpaceToggle;
        this.pseudoCtrlMask = sanitizePseudoCtrlMask(pseudoCtrlMask);
        this.preset = clampPreset(preset);
        this.shortcuts = Collections.unmodifiableMap(new LinkedHashMap<>(shortcuts));
        this.longPressMode = clampLongPressMode(longPressMode);
        this.symTapAction = clampSymTapAction(symTapAction);
        this.candidateStyle = clampCandidateStyle(candidateStyle);
        this.enDoubleSpacePeriod = enDoubleSpacePeriod;
        this.enAutoCap = enAutoCap;
    }

    static HardwareKeyConfig defaults() {
        return new HardwareKeyConfig(true, true, true, true, true,
                DEFAULT_PSEUDO_CTRL_MASK, PRESET_AQUAMOZC, presetMap(PRESET_AQUAMOZC),
                LONG_PRESS_AUTO, SYM_TAP_EMOJI, CANDIDATE_FLOATING, true, true);
    }

    static HardwareKeyConfig load(Context context) {
        SharedPreferences prefs = Prefs.keyboard(context);
        boolean altKeep = prefs.getBoolean(Prefs.HW_ALT_KEEP_COMPOSING, true);
        boolean sticky = prefs.getBoolean(Prefs.HW_STICKY_MODIFIERS, true);
        boolean icon = prefs.getBoolean(Prefs.HW_STATUS_ICON, true);
        boolean altSpace = prefs.getBoolean(Prefs.HW_ALT_SPACE_TOGGLE, true);
        boolean shiftSpace = prefs.getBoolean(Prefs.HW_SHIFT_SPACE_TOGGLE, true);
        int mask;
        if (prefs.contains(Prefs.HW_PSEUDO_CTRL_MASK)) {
            mask = sanitizePseudoCtrlMask(prefs.getInt(Prefs.HW_PSEUDO_CTRL_MASK, DEFAULT_PSEUDO_CTRL_MASK));
        } else if (prefs.contains(Prefs.HW_PSEUDO_CTRL)) {
            mask = migrateLegacyPseudoCtrl(prefs.getInt(Prefs.HW_PSEUDO_CTRL, LEGACY_MOD_SYM_OR_RIGHT_SHIFT));
        } else {
            mask = DEFAULT_PSEUDO_CTRL_MASK;
        }
        int preset = clampPreset(prefs.getInt(Prefs.HW_SHORTCUT_PRESET, PRESET_AQUAMOZC));
        Map<Integer, Integer> map;
        if (preset == PRESET_CUSTOM) {
            String raw = Prefs.text(context, Prefs.HW_SHORTCUT_MAP, "");
            map = deserializeShortcuts(raw);
        } else {
            map = presetMap(preset);
        }
        int longPress = clampLongPressMode(prefs.getInt(Prefs.HW_LONG_PRESS_MODE, LONG_PRESS_AUTO));
        int symTap = clampSymTapAction(prefs.getInt(Prefs.HW_SYM_TAP_ACTION, SYM_TAP_EMOJI));
        int candStyle = clampCandidateStyle(prefs.getInt(Prefs.HW_CANDIDATE_STYLE, CANDIDATE_FLOATING));
        boolean doubleSpace = prefs.getBoolean(Prefs.HW_EN_DOUBLE_SPACE_PERIOD, true);
        boolean autoCap = prefs.getBoolean(Prefs.HW_EN_AUTO_CAP, true);
        return new HardwareKeyConfig(altKeep, sticky, icon, altSpace, shiftSpace, mask, preset, map,
                longPress, symTap, candStyle, doubleSpace, autoCap);
    }

    static int clampLongPressMode(int mode) {
        return mode >= 0 && mode < LONG_PRESS_LABELS.length ? mode : LONG_PRESS_AUTO;
    }

    static int clampSymTapAction(int action) {
        return action >= 0 && action < SYM_TAP_LABELS.length ? action : SYM_TAP_EMOJI;
    }

    static int clampCandidateStyle(int style) {
        return style >= 0 && style < CANDIDATE_STYLE_LABELS.length ? style : CANDIDATE_FLOATING;
    }

    /** Returns LONG_PRESS_ALT, LONG_PRESS_SHIFT, or LONG_PRESS_OFF for the active input mode. */
    int effectiveLongPress(boolean english) {
        switch (longPressMode) {
            case LONG_PRESS_AUTO:
                return english ? LONG_PRESS_SHIFT : LONG_PRESS_ALT;
            case LONG_PRESS_ALT:
                return LONG_PRESS_ALT;
            case LONG_PRESS_SHIFT:
                return LONG_PRESS_SHIFT;
            default:
                return LONG_PRESS_OFF;
        }
    }

    static int migrateLegacyPseudoCtrl(int legacyMode) {
        switch (legacyMode) {
            case LEGACY_MOD_SYM: return FLAG_SYM;
            case LEGACY_MOD_RIGHT_SHIFT: return FLAG_RIGHT_SHIFT;
            case LEGACY_MOD_LEFT_SHIFT: return FLAG_LEFT_SHIFT;
            case LEGACY_MOD_ANY_SHIFT: return FLAG_LEFT_SHIFT | FLAG_RIGHT_SHIFT;
            case LEGACY_MOD_ALT: return FLAG_ALT;
            case LEGACY_MOD_NONE: return 0;
            case LEGACY_MOD_SYM_OR_RIGHT_SHIFT:
            default: return DEFAULT_PSEUDO_CTRL_MASK;
        }
    }

    static int sanitizePseudoCtrlMask(int mask) {
        int result = 0;
        int count = 0;
        for (int flag : SELECTABLE_MOD_FLAGS) {
            if ((mask & flag) != 0 && count < MAX_PSEUDO_CTRL_KEYS) {
                result |= flag;
                count++;
            }
        }
        return result;
    }

    static int countSelectedPseudoCtrl(int mask) {
        return Integer.bitCount(sanitizePseudoCtrlMask(mask));
    }

    static void savePseudoCtrlMask(Context context, int mask) {
        Prefs.keyboard(context).edit()
                .putInt(Prefs.HW_PSEUDO_CTRL_MASK, sanitizePseudoCtrlMask(mask))
                .apply();
    }

    static void savePreset(Context context, int preset) {
        int clamped = clampPreset(preset);
        SharedPreferences prefs = Prefs.keyboard(context);
        SharedPreferences.Editor editor = prefs.edit()
                .putInt(Prefs.HW_SHORTCUT_PRESET, clamped);
        if (clamped != PRESET_CUSTOM) {
            editor.putString(Prefs.HW_SHORTCUT_MAP, serializeShortcuts(presetMap(clamped)));
        } else if (!prefs.contains(Prefs.HW_SHORTCUT_MAP)) {
            int prev = clampPreset(prefs.getInt(Prefs.HW_SHORTCUT_PRESET, PRESET_AQUAMOZC));
            editor.putString(Prefs.HW_SHORTCUT_MAP, serializeShortcuts(presetMap(prev)));
        }
        editor.apply();
    }

    static void saveCustomShortcuts(Context context, Map<Integer, Integer> map) {
        Prefs.keyboard(context).edit()
                .putInt(Prefs.HW_SHORTCUT_PRESET, PRESET_CUSTOM)
                .putString(Prefs.HW_SHORTCUT_MAP, serializeShortcuts(map))
                .apply();
    }

    static int clampPreset(int preset) {
        return preset >= 0 && preset < PRESET_LABELS.length ? preset : PRESET_AQUAMOZC;
    }

    /** Returns a mutable copy of the preset shortcut bindings. */
    static LinkedHashMap<Integer, Integer> presetMap(int preset) {
        LinkedHashMap<Integer, Integer> map = new LinkedHashMap<>();
        switch (preset) {
            case PRESET_AQUAMOZC:
                // Dual-hand arrow cluster (ESDX + IJKL), standard edit keys, and F6-F10.
                map.put(KeyEvent.KEYCODE_E, ACTION_UP);
                map.put(KeyEvent.KEYCODE_I, ACTION_UP);
                map.put(KeyEvent.KEYCODE_X, ACTION_DOWN);
                map.put(KeyEvent.KEYCODE_K, ACTION_DOWN);
                map.put(KeyEvent.KEYCODE_S, ACTION_LEFT);
                map.put(KeyEvent.KEYCODE_J, ACTION_LEFT);
                map.put(KeyEvent.KEYCODE_D, ACTION_RIGHT);
                map.put(KeyEvent.KEYCODE_L, ACTION_RIGHT);
                map.put(KeyEvent.KEYCODE_A, ACTION_SELECT_ALL_OR_HOME);
                map.put(KeyEvent.KEYCODE_C, ACTION_COPY);
                map.put(KeyEvent.KEYCODE_V, ACTION_PASTE);
                map.put(KeyEvent.KEYCODE_Z, ACTION_UNDO);
                map.put(KeyEvent.KEYCODE_U, ACTION_TO_HIRAGANA);
                map.put(KeyEvent.KEYCODE_Y, ACTION_TO_KATAKANA);
                map.put(KeyEvent.KEYCODE_O, ACTION_TO_HALF_KATAKANA);
                map.put(KeyEvent.KEYCODE_P, ACTION_TO_FULL_ASCII);
                map.put(KeyEvent.KEYCODE_T, ACTION_TO_HALF_ASCII);
                break;
            case PRESET_VIM:
                // HJKL navigation + standard edit + Windows/Mozc-aligned F6-F10 (Y/I/O/P/T).
                map.put(KeyEvent.KEYCODE_H, ACTION_LEFT);
                map.put(KeyEvent.KEYCODE_J, ACTION_DOWN);
                map.put(KeyEvent.KEYCODE_K, ACTION_UP);
                map.put(KeyEvent.KEYCODE_L, ACTION_RIGHT);
                map.put(KeyEvent.KEYCODE_B, ACTION_HOME);
                map.put(KeyEvent.KEYCODE_E, ACTION_END);
                map.put(KeyEvent.KEYCODE_A, ACTION_SELECT_ALL_OR_HOME);
                map.put(KeyEvent.KEYCODE_C, ACTION_COPY);
                map.put(KeyEvent.KEYCODE_V, ACTION_PASTE);
                map.put(KeyEvent.KEYCODE_X, ACTION_CUT);
                map.put(KeyEvent.KEYCODE_Z, ACTION_UNDO);
                map.put(KeyEvent.KEYCODE_U, ACTION_UNDO);
                map.put(KeyEvent.KEYCODE_Y, ACTION_TO_HIRAGANA);
                map.put(KeyEvent.KEYCODE_I, ACTION_TO_KATAKANA);
                map.put(KeyEvent.KEYCODE_O, ACTION_TO_HALF_KATAKANA);
                map.put(KeyEvent.KEYCODE_P, ACTION_TO_FULL_ASCII);
                map.put(KeyEvent.KEYCODE_T, ACTION_TO_HALF_ASCII);
                break;
            case PRESET_EMACS:
                map.put(KeyEvent.KEYCODE_P, ACTION_UP);
                map.put(KeyEvent.KEYCODE_N, ACTION_DOWN);
                map.put(KeyEvent.KEYCODE_B, ACTION_LEFT);
                map.put(KeyEvent.KEYCODE_F, ACTION_RIGHT);
                map.put(KeyEvent.KEYCODE_A, ACTION_HOME);
                map.put(KeyEvent.KEYCODE_E, ACTION_END);
                map.put(KeyEvent.KEYCODE_H, ACTION_BACKSPACE);
                map.put(KeyEvent.KEYCODE_D, ACTION_DELETE);
                map.put(KeyEvent.KEYCODE_C, ACTION_COPY);
                map.put(KeyEvent.KEYCODE_V, ACTION_PASTE);
                map.put(KeyEvent.KEYCODE_Z, ACTION_UNDO);
                map.put(KeyEvent.KEYCODE_U, ACTION_TO_HIRAGANA);
                map.put(KeyEvent.KEYCODE_I, ACTION_TO_KATAKANA);
                map.put(KeyEvent.KEYCODE_O, ACTION_TO_HALF_KATAKANA);
                map.put(KeyEvent.KEYCODE_L, ACTION_TO_FULL_ASCII);
                map.put(KeyEvent.KEYCODE_T, ACTION_TO_HALF_ASCII);
                break;
            case PRESET_OFF:
            default:
                break;
        }
        return map;
    }

    static String serializeShortcuts(Map<Integer, Integer> map) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<Integer, Integer> entry : map.entrySet()) {
            int keyCode = entry.getKey();
            int action = entry.getValue();
            if (keyCode <= 0 || !isValidAction(action) || action == ACTION_NONE) continue;
            if (sb.length() > 0) sb.append(';');
            sb.append(keyCode).append('=').append(action);
        }
        return sb.toString();
    }

    static LinkedHashMap<Integer, Integer> deserializeShortcuts(String raw) {
        LinkedHashMap<Integer, Integer> map = new LinkedHashMap<>();
        if (raw == null || raw.isEmpty()) return map;
        for (String pair : raw.split(";")) {
            int eq = pair.indexOf('=');
            if (eq <= 0 || eq >= pair.length() - 1) continue;
            try {
                int keyCode = Integer.parseInt(pair.substring(0, eq).trim());
                int action = Integer.parseInt(pair.substring(eq + 1).trim());
                if (keyCode > 0 && isValidAction(action) && action != ACTION_NONE) {
                    map.put(keyCode, action);
                }
            } catch (NumberFormatException ignored) {
                // Skip malformed entries rather than failing the whole map.
            }
        }
        return map;
    }

    static boolean isValidAction(int action) {
        return action >= ACTION_NONE && action <= ACTION_OPEN_CLIPBOARD;
    }

    /** Whether repeated key-down events should keep firing for this action. */
    static boolean isRepeatableAction(int action) {
        switch (action) {
            case ACTION_UP:
            case ACTION_DOWN:
            case ACTION_LEFT:
            case ACTION_RIGHT:
            case ACTION_SHRINK_SEGMENT:
            case ACTION_EXTEND_SEGMENT:
            case ACTION_HOME:
            case ACTION_END:
            case ACTION_BACKSPACE:
            case ACTION_DELETE:
                return true;
            default:
                return false;
        }
    }

    boolean hasPseudoCtrlFlag(int flag) {
        return (pseudoCtrlMask & flag) != 0;
    }

    /** Whether a modifier keyCode is currently assigned as a pseudo-Ctrl key. */
    boolean isPseudoCtrlKey(int keyCode) {
        if (shortcuts.isEmpty()) return false;
        switch (keyCode) {
            case KeyEvent.KEYCODE_SYM:
                return hasPseudoCtrlFlag(FLAG_SYM);
            case KeyEvent.KEYCODE_SHIFT_RIGHT:
                return hasPseudoCtrlFlag(FLAG_RIGHT_SHIFT);
            case KeyEvent.KEYCODE_SHIFT_LEFT:
                return hasPseudoCtrlFlag(FLAG_LEFT_SHIFT);
            case KeyEvent.KEYCODE_ALT_LEFT:
            case KeyEvent.KEYCODE_ALT_RIGHT:
                return hasPseudoCtrlFlag(FLAG_ALT);
            default:
                return false;
        }
    }

    /** Whether KEYCODE_SYM should be consumed directly to suppress Android's symbol picker. */
    boolean consumesSymKey() {
        return symTapAction != SYM_TAP_NONE
                || (hasPseudoCtrlFlag(FLAG_SYM) && !shortcuts.isEmpty());
    }

    /**
     * Returns whether either the physical Ctrl key (without Alt/Meta) or any
     * selected pseudo-Ctrl key is currently active.
     */
    boolean isShortcutModifierActive(int metaState, boolean ctrlDown, boolean symDown,
                                     boolean rightShiftDown, boolean leftShiftDown,
                                     boolean altDown) {
        if (shortcuts.isEmpty()) return false;
        if ((metaState & KeyEvent.META_META_ON) != 0) return false;
        boolean ctrl = ctrlDown || (metaState & KeyEvent.META_CTRL_ON) != 0;
        boolean alt = altDown || (metaState & KeyEvent.META_ALT_ON) != 0;
        if (ctrl) {
            return !alt;
        }
        if (pseudoCtrlMask == 0) return false;
        boolean sym = symDown || (metaState & KeyEvent.META_SYM_ON) != 0;
        boolean rightShift = rightShiftDown || (metaState & KeyEvent.META_SHIFT_RIGHT_ON) != 0;
        boolean leftShift = leftShiftDown || (metaState & KeyEvent.META_SHIFT_LEFT_ON) != 0;
        if (hasPseudoCtrlFlag(FLAG_ALT) && alt) return true;
        if (alt) return false;
        if (hasPseudoCtrlFlag(FLAG_SYM) && sym) return true;
        if (hasPseudoCtrlFlag(FLAG_RIGHT_SHIFT) && rightShift) return true;
        if (hasPseudoCtrlFlag(FLAG_LEFT_SHIFT) && leftShift) return true;
        return false;
    }

    /** Returns the shortcut action bound to `keyCode`, or {@link #ACTION_NONE}. */
    int actionFor(int keyCode) {
        Integer action = shortcuts.get(keyCode);
        return action != null ? action : ACTION_NONE;
    }

    /**
     * Resolves whether an Alt+key combination produced a printable symbol/digit
     * (such as '-' / 'ー' / '、' / '。' / '!' / '?' / '0'-'9' via a physical
     * keyboard's Alt layer) that should stay inside the IME composition rather
     * than falling through as an application Alt shortcut.
     */
    static int resolveAltCharacter(int unicodeWithAlt, int unicodeWithoutAlt) {
        if (unicodeWithAlt < 0x20 || unicodeWithAlt == 0x7F
                || (unicodeWithAlt & android.view.KeyCharacterMap.COMBINING_ACCENT) != 0) {
            return 0;
        }
        boolean altMapped = unicodeWithAlt != unicodeWithoutAlt;
        boolean asciiLetter = (unicodeWithAlt >= 'a' && unicodeWithAlt <= 'z')
                || (unicodeWithAlt >= 'A' && unicodeWithAlt <= 'Z');
        return (altMapped || !asciiLetter) ? unicodeWithAlt : 0;
    }

    /** Short prefix shown before shortcut key labels in settings (e.g. "Ctrl / Sym"). */
    String modifierPrefix() {
        StringBuilder sb = new StringBuilder("Ctrl");
        for (int i = 0; i < SELECTABLE_MOD_FLAGS.length; i++) {
            if (hasPseudoCtrlFlag(SELECTABLE_MOD_FLAGS[i])) {
                sb.append(" / ").append(SELECTABLE_MOD_SHORT[i]);
            }
        }
        return sb.toString();
    }

    static String keyLabel(int keyCode) {
        if (keyCode >= KeyEvent.KEYCODE_A && keyCode <= KeyEvent.KEYCODE_Z) {
            return String.valueOf((char) ('A' + (keyCode - KeyEvent.KEYCODE_A)));
        }
        if (keyCode >= KeyEvent.KEYCODE_0 && keyCode <= KeyEvent.KEYCODE_9) {
            return String.valueOf((char) ('0' + (keyCode - KeyEvent.KEYCODE_0)));
        }
        switch (keyCode) {
            case KeyEvent.KEYCODE_SPACE: return "Space";
            case KeyEvent.KEYCODE_ENTER: return "Enter";
            case KeyEvent.KEYCODE_DEL: return "Backspace";
            case KeyEvent.KEYCODE_TAB: return "Tab";
            case KeyEvent.KEYCODE_COMMA: return ",";
            case KeyEvent.KEYCODE_PERIOD: return ".";
            case KeyEvent.KEYCODE_SLASH: return "/";
            case KeyEvent.KEYCODE_MINUS: return "-";
            case KeyEvent.KEYCODE_SEMICOLON: return ";";
            default: return KeyEvent.keyCodeToString(keyCode).replace("KEYCODE_", "");
        }
    }

    static String actionLabel(int action) {
        switch (action) {
            case ACTION_UP: return "上矢印（↑ / 前候補）";
            case ACTION_DOWN: return "下矢印（↓ / 次候補）";
            case ACTION_LEFT: return "左矢印（← / 文節左）";
            case ACTION_RIGHT: return "右矢印（→ / 文節右）";
            case ACTION_SHRINK_SEGMENT: return "文節を縮める（Shift + ←）";
            case ACTION_EXTEND_SEGMENT: return "文節を伸ばす（Shift + →）";
            case ACTION_HOME: return "行頭へ移動（Home）";
            case ACTION_END: return "行末へ移動（End）";
            case ACTION_SELECT_ALL_OR_HOME: return "全選択（変換中は行頭）";
            case ACTION_SELECT_ALL: return "全選択";
            case ACTION_COPY: return "コピー";
            case ACTION_CUT: return "切り取り";
            case ACTION_PASTE: return "貼り付け";
            case ACTION_UNDO: return "元に戻す（Undo）";
            case ACTION_REDO: return "やり直す（Redo）";
            case ACTION_TO_HIRAGANA: return "ひらがな変換（F6）";
            case ACTION_TO_KATAKANA: return "全角カタカナ変換（F7）";
            case ACTION_TO_HALF_KATAKANA: return "半角カタカナ変換（F8）";
            case ACTION_TO_FULL_ASCII: return "全角英数変換（F9）";
            case ACTION_TO_HALF_ASCII: return "半角英数変換（F10）";
            case ACTION_OPEN_EMOJI: return "絵文字パネルを開く";
            case ACTION_OPEN_CLIPBOARD: return "クリップボード履歴を開く";
            case ACTION_BACKSPACE: return "Backspace";
            case ACTION_DELETE: return "Delete";
            case ACTION_ENTER: return "Enter";
            case ACTION_ESCAPE: return "Esc";
            case ACTION_TOGGLE_MODE: return "日英モード切替";
            default: return "なし";
        }
    }

    /** Summary line for the home page entry. */
    static String summary(Context context) {
        HardwareKeyConfig cfg = load(context);
        if (cfg.preset == PRESET_OFF || cfg.shortcuts.isEmpty()) {
            return "Alt記号入力・日英切替";
        }
        if (cfg.pseudoCtrlMask == 0) {
            return "物理Ctrl・" + PRESET_LABELS[cfg.preset];
        }
        return cfg.modifierPrefix() + "・" + PRESET_LABELS[cfg.preset];
    }
}
