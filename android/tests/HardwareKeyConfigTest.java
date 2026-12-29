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
        testPseudoCtrlBitmaskAndMigration();
        testStickyModifierStateMachine();
        testSerializationRoundTrip();
        testRepeatableActions();
        testAdvancedTitanOptions();
        System.out.println("HardwareKeyConfigTest: " + passed + " checks passed");
    }

    private static void testAltCharacterResolution() {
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
        checkEq(HardwareKeyConfig.resolveAltCharacter('-', '-'), '-', "Alt+'-' -> '-'");
        checkEq(HardwareKeyConfig.resolveAltCharacter('f', 'f'), 0, "Unmapped Alt+F falls through");
        checkEq(HardwareKeyConfig.resolveAltCharacter('F', 'F'), 0, "Unmapped Alt+Shift+F falls through");
        checkEq(HardwareKeyConfig.resolveAltCharacter(0, 'a'), 0, "Zero unicode falls through");
        checkEq(HardwareKeyConfig.resolveAltCharacter('\n', '\n'), 0, "Newline falls through");
        checkEq(HardwareKeyConfig.resolveAltCharacter(0x7F, 0x7F), 0, "DEL control falls through");
        checkEq(HardwareKeyConfig.resolveAltCharacter(KeyCharacterMap.COMBINING_ACCENT | '`', 'e'), 0,
                "Combining accent falls through");
    }

    private static void testAquaMozcPreset() {
        HardwareKeyConfig cfg = HardwareKeyConfig.defaults();
        check(cfg.altKeepComposing, "Default altKeepComposing is true");
        check(cfg.stickyModifiers, "Default stickyModifiers is true");
        check(cfg.statusIcon, "Default statusIcon is true");
        check(cfg.altSpaceToggle, "Default altSpaceToggle is true");
        check(cfg.shiftSpaceToggle, "Default shiftSpaceToggle is true");
        checkEq(cfg.pseudoCtrlMask, HardwareKeyConfig.FLAG_SYM | HardwareKeyConfig.FLAG_RIGHT_SHIFT,
                "Default pseudo-Ctrl is Sym | RightShift");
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
        // F6-F10 transliteration bindings
        checkEq(cfg.actionFor(KeyEvent.KEYCODE_U), HardwareKeyConfig.ACTION_TO_HIRAGANA, "U -> F6 Hiragana");
        checkEq(cfg.actionFor(KeyEvent.KEYCODE_Y), HardwareKeyConfig.ACTION_TO_KATAKANA, "Y -> F7 Katakana");
        checkEq(cfg.actionFor(KeyEvent.KEYCODE_O), HardwareKeyConfig.ACTION_TO_HALF_KATAKANA, "O -> F8 Half Katakana");
        checkEq(cfg.actionFor(KeyEvent.KEYCODE_P), HardwareKeyConfig.ACTION_TO_FULL_ASCII, "P -> F9 Full ASCII");
        checkEq(cfg.actionFor(KeyEvent.KEYCODE_T), HardwareKeyConfig.ACTION_TO_HALF_ASCII, "T -> F10 Half ASCII");
        checkEq(cfg.actionFor(KeyEvent.KEYCODE_Q), HardwareKeyConfig.ACTION_NONE, "Unbound key Q -> NONE");
    }

    private static void testVimAndEmacsPresets() {
        Map<Integer, Integer> vim = HardwareKeyConfig.presetMap(HardwareKeyConfig.PRESET_VIM);
        checkEq(vim.get(KeyEvent.KEYCODE_H), HardwareKeyConfig.ACTION_LEFT, "Vim H -> LEFT");
        checkEq(vim.get(KeyEvent.KEYCODE_J), HardwareKeyConfig.ACTION_DOWN, "Vim J -> DOWN");
        checkEq(vim.get(KeyEvent.KEYCODE_K), HardwareKeyConfig.ACTION_UP, "Vim K -> UP");
        checkEq(vim.get(KeyEvent.KEYCODE_L), HardwareKeyConfig.ACTION_RIGHT, "Vim L -> RIGHT");
        checkEq(vim.get(KeyEvent.KEYCODE_Y), HardwareKeyConfig.ACTION_TO_HIRAGANA, "Vim Y -> F6 Hiragana");
        checkEq(vim.get(KeyEvent.KEYCODE_I), HardwareKeyConfig.ACTION_TO_KATAKANA, "Vim I -> F7 Katakana");
        checkEq(vim.get(KeyEvent.KEYCODE_O), HardwareKeyConfig.ACTION_TO_HALF_KATAKANA, "Vim O -> F8 Half Katakana");
        checkEq(vim.get(KeyEvent.KEYCODE_P), HardwareKeyConfig.ACTION_TO_FULL_ASCII, "Vim P -> F9 Full ASCII");
        checkEq(vim.get(KeyEvent.KEYCODE_T), HardwareKeyConfig.ACTION_TO_HALF_ASCII, "Vim T -> F10 Half ASCII");

        Map<Integer, Integer> emacs = HardwareKeyConfig.presetMap(HardwareKeyConfig.PRESET_EMACS);
        checkEq(emacs.get(KeyEvent.KEYCODE_P), HardwareKeyConfig.ACTION_UP, "Emacs P -> UP");
        checkEq(emacs.get(KeyEvent.KEYCODE_N), HardwareKeyConfig.ACTION_DOWN, "Emacs N -> DOWN");
        checkEq(emacs.get(KeyEvent.KEYCODE_B), HardwareKeyConfig.ACTION_LEFT, "Emacs B -> LEFT");
        checkEq(emacs.get(KeyEvent.KEYCODE_F), HardwareKeyConfig.ACTION_RIGHT, "Emacs F -> RIGHT");
        checkEq(emacs.get(KeyEvent.KEYCODE_I), HardwareKeyConfig.ACTION_TO_KATAKANA, "Emacs I -> F7 Katakana");

        HardwareKeyConfig offNoSymTap = new HardwareKeyConfig(true, true, true, true, true,
                HardwareKeyConfig.DEFAULT_PSEUDO_CTRL_MASK, HardwareKeyConfig.PRESET_OFF,
                HardwareKeyConfig.presetMap(HardwareKeyConfig.PRESET_OFF),
                HardwareKeyConfig.LONG_PRESS_AUTO, HardwareKeyConfig.SYM_TAP_NONE,
                HardwareKeyConfig.CANDIDATE_FLOATING, true, true);
        check(!offNoSymTap.consumesSymKey(), "OFF preset with SYM_TAP_NONE does not consume SYM");
        check(!offNoSymTap.isShortcutModifierActive(KeyEvent.META_SYM_ON | KeyEvent.META_CTRL_ON,
                true, true, true, true, false),
                "OFF preset never activates shortcuts");

        HardwareKeyConfig offWithSymTap = new HardwareKeyConfig(true, true, true, true, true,
                HardwareKeyConfig.DEFAULT_PSEUDO_CTRL_MASK, HardwareKeyConfig.PRESET_OFF,
                HardwareKeyConfig.presetMap(HardwareKeyConfig.PRESET_OFF));
        check(offWithSymTap.consumesSymKey(), "OFF preset with default SYM_TAP_EMOJI still consumes SYM");
    }

    private static void testPseudoCtrlBitmaskAndMigration() {
        // Sanitizing enforces max 2 keys.
        int allFour = HardwareKeyConfig.FLAG_SYM | HardwareKeyConfig.FLAG_RIGHT_SHIFT
                | HardwareKeyConfig.FLAG_LEFT_SHIFT | HardwareKeyConfig.FLAG_ALT;
        int sanitized = HardwareKeyConfig.sanitizePseudoCtrlMask(allFour);
        checkEq(HardwareKeyConfig.countSelectedPseudoCtrl(sanitized), 2, "Sanitized mask caps at 2 keys");
        checkEq(sanitized, HardwareKeyConfig.FLAG_SYM | HardwareKeyConfig.FLAG_RIGHT_SHIFT,
                "First two flags kept when capping");

        // Legacy migration
        checkEq(HardwareKeyConfig.migrateLegacyPseudoCtrl(HardwareKeyConfig.LEGACY_MOD_NONE), 0, "Legacy NONE -> 0");
        checkEq(HardwareKeyConfig.migrateLegacyPseudoCtrl(HardwareKeyConfig.LEGACY_MOD_SYM),
                HardwareKeyConfig.FLAG_SYM, "Legacy SYM -> FLAG_SYM");
        checkEq(HardwareKeyConfig.migrateLegacyPseudoCtrl(HardwareKeyConfig.LEGACY_MOD_ANY_SHIFT),
                HardwareKeyConfig.FLAG_LEFT_SHIFT | HardwareKeyConfig.FLAG_RIGHT_SHIFT,
                "Legacy ANY_SHIFT -> LEFT|RIGHT");

        Map<Integer, Integer> map = HardwareKeyConfig.presetMap(HardwareKeyConfig.PRESET_VIM);
        HardwareKeyConfig symAndAlt = new HardwareKeyConfig(true, true, true, true, true,
                HardwareKeyConfig.FLAG_SYM | HardwareKeyConfig.FLAG_ALT, HardwareKeyConfig.PRESET_VIM, map);
        check(symAndAlt.isPseudoCtrlKey(KeyEvent.KEYCODE_SYM), "SYM is pseudo-Ctrl");
        check(symAndAlt.isPseudoCtrlKey(KeyEvent.KEYCODE_ALT_LEFT), "ALT is pseudo-Ctrl");
        check(!symAndAlt.isPseudoCtrlKey(KeyEvent.KEYCODE_SHIFT_RIGHT), "RightShift is not pseudo-Ctrl");
        check(symAndAlt.isShortcutModifierActive(0, false, true, false, false, false), "SYM activates");
        check(symAndAlt.isShortcutModifierActive(0, false, false, false, false, true), "ALT activates");
        check(symAndAlt.isShortcutModifierActive(KeyEvent.META_CTRL_ON, false, false, false, false, false),
                "Physical Ctrl activates");
        check("Ctrl / Sym / Alt".equals(symAndAlt.modifierPrefix()), "Prefix shows Ctrl / Sym / Alt");

        HardwareKeyConfig ctrlOnly = new HardwareKeyConfig(true, true, true, true, true,
                0, HardwareKeyConfig.PRESET_VIM, map,
                HardwareKeyConfig.LONG_PRESS_AUTO, HardwareKeyConfig.SYM_TAP_NONE,
                HardwareKeyConfig.CANDIDATE_FLOATING, true, true);
        check("Ctrl".equals(ctrlOnly.modifierPrefix()), "Prefix shows Ctrl when mask is 0");
        check(!ctrlOnly.consumesSymKey(), "Physical Ctrl only with SYM_TAP_NONE does not consume SYM");
        check(!ctrlOnly.isPseudoCtrlKey(KeyEvent.KEYCODE_SHIFT_RIGHT), "No pseudo-Ctrl keys in 0 mask");
        check(ctrlOnly.isShortcutModifierActive(KeyEvent.META_CTRL_ON, false, false, false, false, false),
                "META_CTRL_ON activates in physical Ctrl only mode");
        check(ctrlOnly.isShortcutModifierActive(0, true, false, false, false, false),
                "Tracked physical Ctrl activates in physical Ctrl only mode");
        check(!ctrlOnly.isShortcutModifierActive(KeyEvent.META_SYM_ON | KeyEvent.META_SHIFT_RIGHT_ON,
                false, true, true, true, false),
                "Pseudo-Ctrl keys do not activate in 0 mask");
        check(!ctrlOnly.isShortcutModifierActive(KeyEvent.META_CTRL_ON | KeyEvent.META_ALT_ON,
                true, false, false, false, true),
                "Ctrl+Alt falls through");
    }

    private static void testStickyModifierStateMachine() {
        HardwareKeyConfig.StickyModifier mod = new HardwareKeyConfig.StickyModifier();

        // 1. Chorded hold: hold -> key1 -> key2 -> release => returns to OFF.
        checkEq(mod.indicatorState(), HardwareKeyConfig.StickyModifier.OFF, "Initially OFF");
        mod.onKeyDown(0);
        check(mod.isActive(), "Active while held");
        checkEq(mod.indicatorState(), HardwareKeyConfig.StickyModifier.ONESHOT, "Indicator ONESHOT while held");
        mod.onKeyDown(1); // Key repeat must not promote to LOCKED
        checkEq(mod.indicatorState(), HardwareKeyConfig.StickyModifier.ONESHOT, "Key repeat stays ONESHOT");
        mod.onNonModifierKey();
        check(mod.isActive(), "Still active while held after first chorded key");
        mod.onNonModifierKey();
        check(mod.isActive(), "Still active while held after second chorded key");
        mod.onKeyUp();
        check(!mod.isActive(), "Deactivates on release after chorded use");
        checkEq(mod.indicatorState(), HardwareKeyConfig.StickyModifier.OFF, "Indicator OFF after chorded release");

        // 2. Single tap -> one-shot for next single key.
        mod.onKeyDown(0);
        mod.onKeyUp();
        check(mod.isActive(), "Active after single tap");
        checkEq(mod.indicatorState(), HardwareKeyConfig.StickyModifier.ONESHOT, "Indicator ONESHOT after tap");
        mod.onNonModifierKey();
        check(!mod.isActive(), "Consumed after one non-modifier key");
        checkEq(mod.indicatorState(), HardwareKeyConfig.StickyModifier.OFF, "Indicator OFF after one-shot consumed");

        // 3. Double tap -> LOCKED across multiple keys, third tap -> OFF.
        mod.onKeyDown(0);
        mod.onKeyUp();
        mod.onKeyDown(0);
        checkEq(mod.indicatorState(), HardwareKeyConfig.StickyModifier.LOCKED, "Double tap locks immediately");
        mod.onKeyUp();
        check(mod.isActive(), "Stays active after second tap release");
        checkEq(mod.indicatorState(), HardwareKeyConfig.StickyModifier.LOCKED, "Indicator LOCKED after release");
        mod.onNonModifierKey();
        mod.onNonModifierKey();
        check(mod.isActive(), "Stays locked across multiple keys");
        checkEq(mod.indicatorState(), HardwareKeyConfig.StickyModifier.LOCKED, "Indicator stays LOCKED");
        mod.onKeyDown(0);
        check(!mod.isActive(), "Third tap immediately deactivates lock");
        checkEq(mod.indicatorState(), HardwareKeyConfig.StickyModifier.OFF, "Indicator OFF on third tap");
        mod.onKeyUp();
        check(!mod.isActive(), "Stays OFF after third tap release");
    }

    private static void testSerializationRoundTrip() {
        LinkedHashMap<Integer, Integer> original = new LinkedHashMap<>();
        original.put(KeyEvent.KEYCODE_H, HardwareKeyConfig.ACTION_LEFT);
        original.put(KeyEvent.KEYCODE_I, HardwareKeyConfig.ACTION_TO_KATAKANA);
        original.put(KeyEvent.KEYCODE_T, HardwareKeyConfig.ACTION_TO_HALF_ASCII);
        original.put(KeyEvent.KEYCODE_COMMA, HardwareKeyConfig.ACTION_SHRINK_SEGMENT);
        original.put(KeyEvent.KEYCODE_PERIOD, HardwareKeyConfig.ACTION_EXTEND_SEGMENT);
        original.put(KeyEvent.KEYCODE_M, HardwareKeyConfig.ACTION_OPEN_EMOJI);
        original.put(KeyEvent.KEYCODE_N, HardwareKeyConfig.ACTION_OPEN_CLIPBOARD);
        String serialized = HardwareKeyConfig.serializeShortcuts(original);
        LinkedHashMap<Integer, Integer> parsed = HardwareKeyConfig.deserializeShortcuts(serialized);
        check(original.equals(parsed), "Shortcut serialization round-trip including segment/panel actions");

        LinkedHashMap<Integer, Integer> noisy = HardwareKeyConfig.deserializeShortcuts(
                "bad;=-1;29=999;33=1;foo=bar;50=20;41=27");
        checkEq(noisy.size(), 3, "Only valid entries kept");
        checkEq(noisy.get(33), 1, "Entry 33=1 preserved");
        checkEq(noisy.get(50), 20, "Entry 50=20 (F7) preserved");
        checkEq(noisy.get(41), 27, "Entry 41=27 (OPEN_CLIPBOARD) preserved");
    }

    private static void testRepeatableActions() {
        check(HardwareKeyConfig.isRepeatableAction(HardwareKeyConfig.ACTION_UP), "UP repeats");
        check(HardwareKeyConfig.isRepeatableAction(HardwareKeyConfig.ACTION_LEFT), "LEFT repeats");
        check(HardwareKeyConfig.isRepeatableAction(HardwareKeyConfig.ACTION_SHRINK_SEGMENT), "SHRINK_SEGMENT repeats");
        check(HardwareKeyConfig.isRepeatableAction(HardwareKeyConfig.ACTION_EXTEND_SEGMENT), "EXTEND_SEGMENT repeats");
        check(HardwareKeyConfig.isRepeatableAction(HardwareKeyConfig.ACTION_BACKSPACE), "BACKSPACE repeats");
        check(!HardwareKeyConfig.isRepeatableAction(HardwareKeyConfig.ACTION_COPY), "COPY does not repeat");
        check(!HardwareKeyConfig.isRepeatableAction(HardwareKeyConfig.ACTION_TO_KATAKANA), "F7 does not repeat");
        check(!HardwareKeyConfig.isRepeatableAction(HardwareKeyConfig.ACTION_OPEN_EMOJI), "OPEN_EMOJI does not repeat");
        check(!HardwareKeyConfig.isRepeatableAction(HardwareKeyConfig.ACTION_OPEN_CLIPBOARD), "OPEN_CLIPBOARD does not repeat");
    }

    private static void testAdvancedTitanOptions() {
        HardwareKeyConfig def = HardwareKeyConfig.defaults();
        checkEq(def.longPressMode, HardwareKeyConfig.LONG_PRESS_AUTO, "Default longPressMode is AUTO");
        checkEq(def.symTapAction, HardwareKeyConfig.SYM_TAP_EMOJI, "Default symTapAction is EMOJI");
        checkEq(def.candidateStyle, HardwareKeyConfig.CANDIDATE_FLOATING, "Default candidateStyle is FLOATING");
        check(def.enDoubleSpacePeriod, "Default enDoubleSpacePeriod is true");
        check(def.enAutoCap, "Default enAutoCap is true");

        checkEq(def.effectiveLongPress(true), HardwareKeyConfig.LONG_PRESS_SHIFT, "AUTO in EN -> SHIFT");
        checkEq(def.effectiveLongPress(false), HardwareKeyConfig.LONG_PRESS_ALT, "AUTO in JP -> ALT");

        Map<Integer, Integer> empty = HardwareKeyConfig.presetMap(HardwareKeyConfig.PRESET_OFF);
        HardwareKeyConfig lpOff = new HardwareKeyConfig(true, true, true, true, true, 0,
                HardwareKeyConfig.PRESET_OFF, empty,
                HardwareKeyConfig.LONG_PRESS_OFF, HardwareKeyConfig.SYM_TAP_NONE,
                HardwareKeyConfig.CANDIDATE_BOTTOM_BAR, false, false);
        checkEq(lpOff.effectiveLongPress(true), HardwareKeyConfig.LONG_PRESS_OFF, "OFF in EN -> OFF");
        checkEq(lpOff.effectiveLongPress(false), HardwareKeyConfig.LONG_PRESS_OFF, "OFF in JP -> OFF");

        HardwareKeyConfig lpAlt = new HardwareKeyConfig(true, true, true, true, true, 0,
                HardwareKeyConfig.PRESET_OFF, empty,
                HardwareKeyConfig.LONG_PRESS_ALT, HardwareKeyConfig.SYM_TAP_CLIPBOARD,
                HardwareKeyConfig.CANDIDATE_FLOATING, true, true);
        checkEq(lpAlt.effectiveLongPress(true), HardwareKeyConfig.LONG_PRESS_ALT, "ALT in EN -> ALT");
        checkEq(lpAlt.effectiveLongPress(false), HardwareKeyConfig.LONG_PRESS_ALT, "ALT in JP -> ALT");
        check(lpAlt.consumesSymKey(), "SYM_TAP_CLIPBOARD consumes SYM");

        HardwareKeyConfig lpShift = new HardwareKeyConfig(true, true, true, true, true, 0,
                HardwareKeyConfig.PRESET_OFF, empty,
                HardwareKeyConfig.LONG_PRESS_SHIFT, HardwareKeyConfig.SYM_TAP_NONE,
                HardwareKeyConfig.CANDIDATE_FLOATING, true, true);
        checkEq(lpShift.effectiveLongPress(true), HardwareKeyConfig.LONG_PRESS_SHIFT, "SHIFT in EN -> SHIFT");
        checkEq(lpShift.effectiveLongPress(false), HardwareKeyConfig.LONG_PRESS_SHIFT, "SHIFT in JP -> SHIFT");

        checkEq(HardwareKeyConfig.clampLongPressMode(-1), HardwareKeyConfig.LONG_PRESS_AUTO, "Clamp invalid longPress");
        checkEq(HardwareKeyConfig.clampSymTapAction(99), HardwareKeyConfig.SYM_TAP_EMOJI, "Clamp invalid symTap");
        checkEq(HardwareKeyConfig.clampCandidateStyle(42), HardwareKeyConfig.CANDIDATE_FLOATING, "Clamp invalid candidateStyle");
    }
}
