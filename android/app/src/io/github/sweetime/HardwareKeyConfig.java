package io.github.sweetime;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.KeyEvent;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Hardware keyboard configuration for physical QWERTY devices such as the
 * Unihertz Titan series: Alt symbol composition retention, Japanese/English
 * toggle chords, pseudo-Ctrl modifier selection, and customizable shortcut
 * presets.
 */
final class HardwareKeyConfig {
    // Pseudo-Ctrl modifier modes.
    static final int MOD_SYM_OR_RIGHT_SHIFT = 0;
    static final int MOD_SYM = 1;
    static final int MOD_RIGHT_SHIFT = 2;
    static final int MOD_LEFT_SHIFT = 3;
    static final int MOD_ANY_SHIFT = 4;
    static final int MOD_ALT = 5;
    static final int MOD_NONE = 6;

    static final String[] MOD_LABELS = {
        "Sym / 右Shift（両方）",
        "Sym キーのみ",
        "右Shift キーのみ",
        "左Shift キーのみ",
        "Shift キー（左右）",
        "Alt キー",
        "物理Ctrlキーのみ（擬似Ctrlなし）",
    };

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

    static final int[] ASSIGNABLE_ACTIONS = {
        ACTION_UP,
        ACTION_DOWN,
        ACTION_LEFT,
        ACTION_RIGHT,
        ACTION_SELECT_ALL_OR_HOME,
        ACTION_SELECT_ALL,
        ACTION_HOME,
        ACTION_END,
        ACTION_COPY,
        ACTION_CUT,
        ACTION_PASTE,
        ACTION_UNDO,
        ACTION_REDO,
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

    final boolean altKeepComposing;
    final boolean altSpaceToggle;
    final boolean shiftSpaceToggle;
    final int pseudoCtrlMode;
    final int preset;
    final Map<Integer, Integer> shortcuts;

    HardwareKeyConfig(boolean altKeepComposing, boolean altSpaceToggle, boolean shiftSpaceToggle,
                      int pseudoCtrlMode, int preset, Map<Integer, Integer> shortcuts) {
        this.altKeepComposing = altKeepComposing;
        this.altSpaceToggle = altSpaceToggle;
        this.shiftSpaceToggle = shiftSpaceToggle;
        this.pseudoCtrlMode = clampMod(pseudoCtrlMode);
        this.preset = clampPreset(preset);
        this.shortcuts = Collections.unmodifiableMap(new LinkedHashMap<>(shortcuts));
    }

    static HardwareKeyConfig defaults() {
        return new HardwareKeyConfig(true, true, true,
                MOD_SYM_OR_RIGHT_SHIFT, PRESET_AQUAMOZC, presetMap(PRESET_AQUAMOZC));
    }

    static HardwareKeyConfig load(Context context) {
        boolean altKeep = Prefs.flag(context, Prefs.HW_ALT_KEEP_COMPOSING, true);
        boolean altSpace = Prefs.flag(context, Prefs.HW_ALT_SPACE_TOGGLE, true);
        boolean shiftSpace = Prefs.flag(context, Prefs.HW_SHIFT_SPACE_TOGGLE, true);
        int mod = clampMod(Prefs.number(context, Prefs.HW_PSEUDO_CTRL, MOD_SYM_OR_RIGHT_SHIFT));
        int preset = clampPreset(Prefs.number(context, Prefs.HW_SHORTCUT_PRESET, PRESET_AQUAMOZC));
        Map<Integer, Integer> map;
        if (preset == PRESET_CUSTOM) {
            String raw = Prefs.text(context, Prefs.HW_SHORTCUT_MAP, "");
            map = deserializeShortcuts(raw);
        } else {
            map = presetMap(preset);
        }
        return new HardwareKeyConfig(altKeep, altSpace, shiftSpace, mod, preset, map);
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

    static int clampMod(int mode) {
        return mode >= 0 && mode < MOD_LABELS.length ? mode : MOD_SYM_OR_RIGHT_SHIFT;
    }

    static int clampPreset(int preset) {
        return preset >= 0 && preset < PRESET_LABELS.length ? preset : PRESET_AQUAMOZC;
    }

    /** Returns a mutable copy of the preset shortcut bindings. */
    static LinkedHashMap<Integer, Integer> presetMap(int preset) {
        LinkedHashMap<Integer, Integer> map = new LinkedHashMap<>();
        switch (preset) {
            case PRESET_AQUAMOZC:
                // Dual-hand arrow cluster (ESDX + IJKL) and standard edit keys.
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
                break;
            case PRESET_VIM:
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
        return action >= ACTION_NONE && action <= ACTION_TOGGLE_MODE;
    }

    /** Whether repeated key-down events should keep firing for this action. */
    static boolean isRepeatableAction(int action) {
        switch (action) {
            case ACTION_UP:
            case ACTION_DOWN:
            case ACTION_LEFT:
            case ACTION_RIGHT:
            case ACTION_HOME:
            case ACTION_END:
            case ACTION_BACKSPACE:
            case ACTION_DELETE:
                return true;
            default:
                return false;
        }
    }

    /** Whether KEYCODE_SYM should be consumed directly to suppress Android's symbol picker. */
    boolean consumesSymKey() {
        return (pseudoCtrlMode == MOD_SYM || pseudoCtrlMode == MOD_SYM_OR_RIGHT_SHIFT)
                && !shortcuts.isEmpty();
    }

    /**
     * Returns whether either the physical Ctrl key (without Alt/Meta) or the
     * configured pseudo-Ctrl modifier is currently active, combining Android's
     * KeyEvent meta state with tracked physical key state (necessary on devices
     * such as the Unihertz Titan where SYM does not always set META_SYM_ON).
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
        if (pseudoCtrlMode == MOD_NONE) return false;
        boolean sym = symDown || (metaState & KeyEvent.META_SYM_ON) != 0;
        boolean rightShift = rightShiftDown || (metaState & KeyEvent.META_SHIFT_RIGHT_ON) != 0;
        boolean leftShift = leftShiftDown || (metaState & KeyEvent.META_SHIFT_LEFT_ON) != 0;
        boolean anyShift = rightShift || leftShift || (metaState & KeyEvent.META_SHIFT_ON) != 0;
        switch (pseudoCtrlMode) {
            case MOD_SYM_OR_RIGHT_SHIFT:
                return !alt && (sym || rightShift);
            case MOD_SYM:
                return !alt && sym;
            case MOD_RIGHT_SHIFT:
                return !alt && rightShift;
            case MOD_LEFT_SHIFT:
                return !alt && leftShift;
            case MOD_ANY_SHIFT:
                return !alt && anyShift;
            case MOD_ALT:
                return alt;
            default:
                return false;
        }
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

    /** Short prefix shown before shortcut key labels in settings (e.g. "Sym / 右Shift"). */
    String modifierPrefix() {
        switch (pseudoCtrlMode) {
            case MOD_SYM_OR_RIGHT_SHIFT: return "Sym / 右Shift";
            case MOD_SYM: return "Sym";
            case MOD_RIGHT_SHIFT: return "右Shift";
            case MOD_LEFT_SHIFT: return "左Shift";
            case MOD_ANY_SHIFT: return "Shift";
            case MOD_ALT: return "Alt";
            default: return "Ctrl";
        }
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
            case ACTION_HOME: return "行頭へ移動（Home）";
            case ACTION_END: return "行末へ移動（End）";
            case ACTION_SELECT_ALL_OR_HOME: return "全選択（変換中は行頭）";
            case ACTION_SELECT_ALL: return "全選択";
            case ACTION_COPY: return "コピー";
            case ACTION_CUT: return "切り取り";
            case ACTION_PASTE: return "貼り付け";
            case ACTION_UNDO: return "元に戻す（Undo）";
            case ACTION_REDO: return "やり直す（Redo）";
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
        if (cfg.pseudoCtrlMode == MOD_NONE) {
            return "物理Ctrl・" + PRESET_LABELS[cfg.preset];
        }
        return cfg.modifierPrefix() + " 擬似Ctrl・" + PRESET_LABELS[cfg.preset];
    }
}
