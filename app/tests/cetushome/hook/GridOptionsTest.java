package cetushome.hook;

import java.util.ArrayList;

/** JVM regression tests for the grid picker option cleanup (hook 22,
 *  GridOptions). Pins the semantics from DESIGN.md §19: repeats are
 *  dropped keeping first-seen order, a list without repeats comes back as
 *  the very same object (stock's list is handed on untouched), and the
 *  input list is never modified. Run via tools/run-tests.sh. */
public final class GridOptionsTest {

    private static int failures;

    public static void main(String[] args) {
        // --- the reported shape: no-word list once 3c pins both X bounds
        // stock emits {Xmin×Ymin, Xmax×Ymin, Xmin×Ymax}; with Xmin==Xmax
        // the first two are the same layout
        ArrayList<CharSequence> noWord = list("3x6", "3x6", "3x7");
        check("no-word duplicate dropped",
                list("3x6", "3x7"), GridOptions.distinct(noWord));
        check("input list left intact", 3, noWord.size());
        check("input list content intact", "3x6", noWord.get(1));

        // --- lists without repeats are passed through untouched ---------
        ArrayList<CharSequence> text = list("3x6", "3x7");
        check("distinct list is the same object",
                true, GridOptions.distinct(text) == text);
        ArrayList<CharSequence> empty = new ArrayList<>();
        check("empty list is the same object",
                true, GridOptions.distinct(empty) == empty);
        check("single option kept",
                list("4x6"), GridOptions.distinct(list("4x6")));
        check("stock no-word list untouched",
                list("4x6", "5x6", "4x7"),
                GridOptions.distinct(list("4x6", "5x6", "4x7")));

        // --- repeats anywhere in the list ---------------------------------
        check("first-seen order kept",
                list("4x6", "5x6", "4x7"),
                GridOptions.distinct(list("4x6", "5x6", "4x6", "4x7")));
        check("non-adjacent repeat dropped",
                list("4x6", "5x6"),
                GridOptions.distinct(list("4x6", "5x6", "4x6")));
        check("all same collapses to one",
                list("3x6"), GridOptions.distinct(list("3x6", "3x6", "3x6")));
        check("trailing repeat dropped",
                list("3x6", "3x7"),
                GridOptions.distinct(list("3x6", "3x7", "3x7")));

        // --- comparison is by content, not CharSequence identity ---------
        ArrayList<CharSequence> mixed = new ArrayList<>();
        mixed.add(new StringBuilder("3x6"));
        mixed.add("3x6");
        ArrayList<CharSequence> out = GridOptions.distinct(mixed);
        check("equal content via other CharSequence impls", 1, out.size());
        check("kept option is the first occurrence", "3x6", out.get(0).toString());

        if (failures > 0) {
            System.out.println(failures + " FAILURE(S)");
            System.exit(1);
        }
        System.out.println("ALL PASS");
    }

    private static ArrayList<CharSequence> list(String... options) {
        ArrayList<CharSequence> list = new ArrayList<>();
        for (String option : options) {
            list.add(option);
        }
        return list;
    }

    private static void check(String name, Object want, Object got) {
        boolean ok = want == null ? got == null : want.equals(got);
        if (!ok) {
            failures++;
            System.out.println("FAIL " + name + "\n  want: " + want + "\n  got:  " + got);
        } else {
            System.out.println("pass " + name);
        }
    }

    private GridOptionsTest() {
    }
}
