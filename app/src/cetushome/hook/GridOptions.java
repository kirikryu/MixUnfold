package cetushome.hook;

import java.util.ArrayList;

/**
 * Pure option-list cleanup for the grid pickers (hook 22).
 *
 * Background (4.39.12 decompile): ScreenUtils.getScreenCellsSizeOptions
 * lists the layouts the user may switch to, and both pickers — the
 * edit-mode spinner and the system-settings launcher page — use it for
 * entries and values alike. In no-word mode stock emits exactly
 * {Xmin×Ymin, Xmax×Ymin, Xmin×Ymax}, assuming the two column bounds
 * differ. Once hook 3c pins both bounds to the configured column count
 * the first two entries describe the same layout ("3x6", "3x6", "3x7"),
 * and the pickers would show it twice.
 */
final class GridOptions {

    private GridOptions() {
    }

    /**
     * The given list itself when no option repeats (the common case — the
     * hook leaves stock's object untouched), otherwise a new list with
     * repeated options removed, keeping first-seen order. The input list
     * is never modified. Options are compared by content.
     */
    static ArrayList<CharSequence> distinct(ArrayList<CharSequence> options) {
        ArrayList<CharSequence> kept = new ArrayList<>(options.size());
        for (CharSequence option : options) {
            if (!contains(kept, option)) {
                kept.add(option);
            }
        }
        return kept.size() == options.size() ? options : kept;
    }

    private static boolean contains(ArrayList<CharSequence> options, CharSequence option) {
        for (CharSequence candidate : options) {
            if (same(candidate, option)) {
                return true;
            }
        }
        return false;
    }

    private static boolean same(CharSequence a, CharSequence b) {
        if (a == null || b == null) {
            return a == b;
        }
        // String.equals is content-based, but the list is typed CharSequence
        return a.toString().equals(b.toString());
    }
}
