package io.github.sweetime;

import android.view.KeyCharacterMap;
import android.view.KeyEvent;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * JVM unit tests for {@link HardwareKeyConfig} (compiled against android.jar
 * using compile-time KeyEvent / KeyCharacterMap constants).
 */
public final class HardwareKeyConfigTest {
    private static int passed;

    private static void check(boolean cond, String message) {
        if (!cond) {
            throw new AssertionError("FAIL: " + message);
        }
        passed++;
    }

    private static void checkEq(int actual, int expected, String message) {
        if (actual != expected) {
            throw new AssertionError("FAIL: " + message + " (expected " + expected + ", got " + actual + ")");
        }
        passed++;
    }

    public static void main(String[] args) {
        testAltCharacterResolution();
        testAquaMozcPreset();
        testVimAndEmacsPresets();
        testPseudoCtrlModifierModes();
        testSerializationRoundTrip();
        testRepeatableActions();
        System.out.println("HardwareKeyConfigTest: " + passed + " checks passed");
    }

    private static void testAltCharacterResolution() {
        // Titan Alt layer: Alt+I -> '-', Alt+N -> ',', Alt+M -> '.', Alt+W -> '1'
        checkEq(HardwareKeyConfig.resolveAltCharacter('-', 'i'), '-', "Alt+I -> '-'");
        checkEq(HardwareKeyConfig.resolveAltCharacter('ー', 'i'), 'ー', "Alt+I -> 'ー'");
        checkEq(HardwareKeyConfig.resolveAltCharacter(',', 'n'), ',', "Alt+N -> ','");
        checkEq(HardwareKeyConfig.resolveAltCharacter('、', 'n'), '、', "Alt+N -> '、'");
        checkEq(HardwareKeyConfig.resolveAltCharacter('.', 'm'), '.', "Alt+M -> '.'");
        checkEq(HardwareKeyConfig.resolveAltCharacter('。', 'm'), '。', "Alt+M -> '。'");
        checkEq(HardwareKeyConfig.resolveAltCharacter('!', 'b'), '!', "Alt+B -> '!'");
        checkEq(HardwareKeyConfig.resolveAltCharacter('！', 'b'), '！', "Alt+B -> '！'");
        checkEq(HardwareKeyConfig.resolveAltCharacter('?', 'v'), '?', "Alt+V -> '?'");
        checkEq(HardwareKeyConfig.resolveAltCharacter('？', 'v'), '？', "Alt+V -> '？'");
        checkEq(HardwareKeyConfig.resolveAltCharacter('1', 'w'), '1', "Alt+W -> '1'");
        // Dedicated symbol key pressed with Alt still returns the symbol.
        checkEq(HardwareKeyConfig.resolveAltCharacter('-', '-'), '-', "Alt+'-' -> '-'");
        // Standard PC keyboard Alt+F without Alt KCM mapping must fall through as app shortcut.
        checkEq(HardwareKeyConfig.resolveAltCharacter('f', 'f'), 0, "Unmapped Alt+F falls through");
        checkEq(HardwareKeyConfig.resolveAltCharacter('F', 'F'), 0, "Unmapped Alt+Shift+F falls through");
        // Control characters and combining accents must fall through.
        checkEq(HardwareKeyConfig.resolveAltCharacter(0, 'a'), 0, "Zero unicode falls through");
        checkEq(HardwareKeyConfig.resolveAltCharacter('\n', '\n'), 0, "Newline falls through");
        checkEq(HardwareKeyConfig.resolveAltCharacter(0x7F, 0x7F), 0, "DEL control falls through");
        checkEq(HardwareKeyConfig.resolveAltCharacter(KeyCharacterMap.COMBINING_ACCENT | '`', 'e'), 0,
                "Combining accent falls through");
    }

    private static void testAquaMozcPreset() {
        HardwareKeyConfig cfg = HardwareKeyConfig.defaults();
        check(cfg.altKeepComposing, "Default altKeepComposing is true");
        check(cfg.altSpaceToggle, "Default altSpaceToggle is true");
        check(cfg.shiftSpaceToggle, "Default shiftSpaceToggle is true");
        checkEq(cfg.pseudoCtrlMode, HardwareKeyConfig.MOD_SYM_OR_RIGHT_SHIFT, "Default pseudo-Ctrl is Sym/RightShift");
        checkEq(cfg.preset, HardwareKeyConfig.PRESET_AQUAMOZC, "Default preset is AquaMozc");
        checkEq(cfg.actionFor(KeyEvent.KEYCODE_E), HardwareKeyConfig.ACTION_UP, "E -> UP");
        checkEq(cfg.actionFor(KeyEvent.KEYCODE_I), HardwareKeyConfig.ACTION_UP, "I -> UP");
        checkEq(cfg.actionFor(KeyEvent.KEYCODE_X), HardwareKeyConfig.ACTION_DOWN, "X -> DOWN");
        checkEq(cfg.actionFor(KeyEvent.KEYCODE_K), HardwareKeyConfig.ACTION_DOWN, "K -> DOWN");
        checkEq(cfg.actionFor(KeyEvent.KEYCODE_S), HardwareKeyConfig.ACTION_LEFT, "S -> LEFT");
        checkEq(cfg.actionFor(KeyEvent.KEYCODE_J), HardwareKeyConfig.ACTION_LEFT, "J -> LEFT");
        checkEq(cfg.actionFor(KeyEvent.KEYCODE_D), HardwareKeyConfig.ACTION_RIGHT, "D -> RIGHT");
        checkEq(cfg.actionFor(KeyEvent.KEYCODE_L), HardwareKeyConfig.ACTION_RIGHT, "L -> RIGHT");
        checkEq(cfg.actionFor(KeyEvent.KEYCODE_A), HardwareKeyConfig.ACTION_SELECT_ALL_OR_HOME, "A -> SELECT_ALL_OR_HOME");
        checkEq(cfg.actionFor(KeyEvent.KEYCODE_C), HardwareKeyConfig.ACTION_COPY, "C -> COPY");
        checkEq(cfg.actionFor(KeyEvent.KEYCODE_V), HardwareKeyConfig.ACTION_PASTE, "V -> PASTE");
        checkEq(cfg.actionFor(KeyEvent.KEYCODE_Z), HardwareKeyConfig.ACTION_UNDO, "Z -> UNDO");
        checkEq(cfg.actionFor(KeyEvent.KEYCODE_T), HardwareKeyConfig.ACTION_NONE, "Unbound key T -> NONE");
    }

    private static void testVimAndEmacsPresets() {
        Map<Integer, Integer> vim = HardwareKeyConfig.presetMap(HardwareKeyConfig.PRESET_VIM);
        checkEq(vim.get(KeyEvent.KEYCODE_H), HardwareKeyConfig.ACTION_LEFT, "Vim H -> LEFT");
        checkEq(vim.get(KeyEvent.KEYCODE_J), HardwareKeyConfig.ACTION_DOWN, "Vim J -> DOWN");
        checkEq(vim.get(KeyEvent.KEYCODE_K), HardwareKeyConfig.ACTION_UP, "Vim K -> UP");
        checkEq(vim.get(KeyEvent.KEYCODE_L), HardwareKeyConfig.ACTION_RIGHT, "Vim L -> RIGHT");

        Map<Integer, Integer> emacs = HardwareKeyConfig.presetMap(HardwareKeyConfig.PRESET_EMACS);
        checkEq(emacs.get(KeyEvent.KEYCODE_P), HardwareKeyConfig.ACTION_UP, "Emacs P -> UP");
        checkEq(emacs.get(KeyEvent.KEYCODE_N), HardwareKeyConfig.ACTION_DOWN, "Emacs N -> DOWN");
        checkEq(emacs.get(KeyEvent.KEYCODE_B), HardwareKeyConfig.ACTION_LEFT, "Emacs B -> LEFT");
        checkEq(emacs.get(KeyEvent.KEYCODE_F), HardwareKeyConfig.ACTION_RIGHT, "Emacs F -> RIGHT");

        HardwareKeyConfig off = new HardwareKeyConfig(true, true, true,
                HardwareKeyConfig.MOD_SYM_OR_RIGHT_SHIFT, HardwareKeyConfig.PRESET_OFF,
                HardwareKeyConfig.presetMap(HardwareKeyConfig.PRESET_OFF));
        check(!off.consumesSymKey(), "OFF preset does not consume SYM");
        check(!off.isShortcutModifierActive(KeyEvent.META_SYM_ON | KeyEvent.META_CTRL_ON,
                true, true, true, true, false),
                "OFF preset never activates shortcuts");
    }

    private static void testPseudoCtrlModifierModes() {
        Map<Integer, Integer> map = HardwareKeyConfig.presetMap(HardwareKeyConfig.PRESET_AQUAMOZC);

        HardwareKeyConfig symOrRight = new HardwareKeyConfig(true, true, true,
                HardwareKeyConfig.MOD_SYM_OR_RIGHT_SHIFT, HardwareKeyConfig.PRESET_AQUAMOZC, map);
        check(symOrRight.consumesSymKey(), "Sym/RightShift consumes SYM");
        check(symOrRight.isShortcutModifierActive(0, false, true, false, false, false), "Tracked SYM activates");
        check(symOrRight.isShortcutModifierActive(KeyEvent.META_SYM_ON, false, false, false, false, false),
                "META_SYM_ON activates");
        check(symOrRight.isShortcutModifierActive(0, false, false, true, false, false), "Tracked RightShift activates");
        check(symOrRight.isShortcutModifierActive(KeyEvent.META_SHIFT_RIGHT_ON, false, false, false, false, false),
                "META_SHIFT_RIGHT_ON activates");
        check(symOrRight.isShortcutModifierActive(KeyEvent.META_CTRL_ON, false, false, false, false, false),
                "Physical Ctrl activates in Sym/RightShift mode too");
        check(!symOrRight.isShortcutModifierActive(KeyEvent.META_SHIFT_LEFT_ON, false, false, false, true, false),
                "LeftShift alone does not activate Sym/RightShift");
        check(!symOrRight.isShortcutModifierActive(0, false, false, false, false, false),
                "No modifier does not activate");

        HardwareKeyConfig symOnly = new HardwareKeyConfig(true, true, true,
                HardwareKeyConfig.MOD_SYM, HardwareKeyConfig.PRESET_AQUAMOZC, map);
        check(symOnly.consumesSymKey(), "SYM only consumes SYM");
        check(symOnly.isShortcutModifierActive(0, false, true, false, false, false), "SYM activates SYM only");
        check(!symOnly.isShortcutModifierActive(KeyEvent.META_SHIFT_RIGHT_ON, false, false, true, false, false),
                "RightShift does not activate SYM only");

        HardwareKeyConfig rightOnly = new HardwareKeyConfig(true, true, true,
                HardwareKeyConfig.MOD_RIGHT_SHIFT, HardwareKeyConfig.PRESET_AQUAMOZC, map);
        check(!rightOnly.consumesSymKey(), "RightShift only does not consume SYM");
        check(rightOnly.isShortcutModifierActive(0, false, false, true, false, false), "RightShift activates");
        check(!rightOnly.isShortcutModifierActive(KeyEvent.META_SYM_ON, false, true, false, false, false),
                "SYM does not activate RightShift only");

        HardwareKeyConfig altMode = new HardwareKeyConfig(true, true, true,
                HardwareKeyConfig.MOD_ALT, HardwareKeyConfig.PRESET_AQUAMOZC, map);
        check(altMode.isShortcutModifierActive(KeyEvent.META_ALT_ON, false, false, false, false, false),
                "Alt activates Alt mode");
        check(altMode.isShortcutModifierActive(0, false, false, false, false, true),
                "Tracked Alt activates Alt mode");

        // Physical Ctrl only mode: physical Ctrl activates configured shortcuts (e.g. Vim HJKL),
        // while Sym/Shift/Alt do not, and Ctrl+Alt / Ctrl+Meta fall through.
        HardwareKeyConfig ctrlOnly = new HardwareKeyConfig(true, true, true,
                HardwareKeyConfig.MOD_NONE, HardwareKeyConfig.PRESET_VIM,
                HardwareKeyConfig.presetMap(HardwareKeyConfig.PRESET_VIM));
        check(!ctrlOnly.consumesSymKey(), "Physical Ctrl only does not consume SYM");
        check(ctrlOnly.isShortcutModifierActive(KeyEvent.META_CTRL_ON, false, false, false, false, false),
                "META_CTRL_ON activates in physical Ctrl only mode");
        check(ctrlOnly.isShortcutModifierActive(0, true, false, false, false, false),
                "Tracked physical Ctrl activates in physical Ctrl only mode");
        check(!ctrlOnly.isShortcutModifierActive(KeyEvent.META_SYM_ON | KeyEvent.META_SHIFT_RIGHT_ON,
                false, true, true, true, false),
                "Pseudo-Ctrl keys do not activate in physical Ctrl only mode");
        check(!ctrlOnly.isShortcutModifierActive(KeyEvent.META_CTRL_ON | KeyEvent.META_ALT_ON,
                true, false, false, false, true),
                "Ctrl+Alt falls through");
        check(!ctrlOnly.isShortcutModifierActive(KeyEvent.META_CTRL_ON | KeyEvent.META_META_ON,
                true, false, false, false, false),
                "Ctrl+Meta falls through");
    }

    private static void testSerializationRoundTrip() {
        LinkedHashMap<Integer, Integer> original = new LinkedHashMap<>();
        original.put(KeyEvent.KEYCODE_H, HardwareKeyConfig.ACTION_LEFT);
        original.put(KeyEvent.KEYCODE_J, HardwareKeyConfig.ACTION_DOWN);
        original.put(KeyEvent.KEYCODE_SPACE, HardwareKeyConfig.ACTION_TOGGLE_MODE);
        String serialized = HardwareKeyConfig.serializeShortcuts(original);
        LinkedHashMap<Integer, Integer> parsed = HardwareKeyConfig.deserializeShortcuts(serialized);
        check(original.equals(parsed), "Shortcut serialization round-trip");

        // Malformed tokens are ignored gracefully.
        LinkedHashMap<Integer, Integer> noisy = HardwareKeyConfig.deserializeShortcuts(
                "bad;=-1;29=999;33=1;foo=bar;50=2");
        checkEq(noisy.size(), 2, "Only valid entries kept");
        checkEq(noisy.get(33), 1, "Entry 33=1 preserved");
        checkEq(noisy.get(50), 2, "Entry 50=2 preserved");
    }

    private static void testRepeatableActions() {
        check(HardwareKeyConfig.isRepeatableAction(HardwareKeyConfig.ACTION_UP), "UP repeats");
        check(HardwareKeyConfig.isRepeatableAction(HardwareKeyConfig.ACTION_LEFT), "LEFT repeats");
        check(HardwareKeyConfig.isRepeatableAction(HardwareKeyConfig.ACTION_BACKSPACE), "BACKSPACE repeats");
        check(!HardwareKeyConfig.isRepeatableAction(HardwareKeyConfig.ACTION_COPY), "COPY does not repeat");
        check(!HardwareKeyConfig.isRepeatableAction(HardwareKeyConfig.ACTION_PASTE), "PASTE does not repeat");
        check(!HardwareKeyConfig.isRepeatableAction(HardwareKeyConfig.ACTION_TOGGLE_MODE), "TOGGLE_MODE does not repeat");
    }
}
