import java.util.*;
import java.util.stream.Collectors;

public class TenpinScorer {

    // Public API: returns per-frame scores (not cumulative). Incomplete frames →
    // null.
    public static List<Integer> frameTotals(List<String> rolls) {
        // Expand symbols to numeric roll values while preserving symbols (for spare
        // detection)
        final List<Integer> pins = mapToPins(rolls);

        final List<Integer> frames = new ArrayList<>(10);
        int cursor = 0; // index over "rolls"/"pins" (parallel)

        for (int f = 0; f < 10 && cursor < rolls.size(); f++) {
            if (isStrike(rolls, cursor)) {
                Integer score = scoreStrike(pins, cursor);
                frames.add(score);
                cursor += 1; // strike consumes one roll
            } else if (hasSecondRoll(rolls, cursor)) {
                if (isSpare(rolls, cursor)) {
                    Integer score = scoreSpare(pins, cursor);
                    frames.add(score);
                    cursor += 2; // spare consumes two rolls
                } else {
                    Integer score = scoreOpen(pins, cursor);
                    frames.add(score);
                    cursor += 2; // open frame consumes two rolls
                }
            } else {
                // Not enough info to resolve this frame yet
                frames.add(null);
                break;
            }
        }
        return frames;
    }

    // -------- helpers --------

    private static List<Integer> mapToPins(List<String> rolls) {
        List<Integer> out = new ArrayList<>(rolls.size());
        for (int i = 0; i < rolls.size(); i++) {
            String r = rolls.get(i);
            if ("X".equals(r)) {
                out.add(10);
            } else if ("/".equals(r)) {
                int prev = out.isEmpty() ? 0 : out.get(out.size() - 1);
                out.add(10 - prev);
            } else {
                // digits "0".."9"
                out.add(Integer.parseInt(r));
            }
        }
        return out;
    }

    private static boolean isStrike(List<String> rolls, int i) {
        return i < rolls.size() && "X".equals(rolls.get(i));
    }

    private static boolean hasSecondRoll(List<String> rolls, int i) {
        return i + 1 < rolls.size();
    }

    private static boolean isSpare(List<String> rolls, int i) {
        return i + 1 < rolls.size() && "/".equals(rolls.get(i + 1));
    }

    // Strike: 10 + next two rolls if available, else null
    private static Integer scoreStrike(List<Integer> pins, int i) {
        if (i + 2 >= pins.size())
            return null;
        return 10 + pins.get(i + 1) + pins.get(i + 2);
        // Note: in 10th frame, bonuses are just next two rolls in the expanded stream
    }

    // Spare: 10 + next one roll if available, else null
    private static Integer scoreSpare(List<Integer> pins, int i) {
        if (i + 2 >= pins.size())
            return null;
        return 10 + pins.get(i + 2);
    }

    // Open frame: sum of the two rolls if both present, else null
    private static Integer scoreOpen(List<Integer> pins, int i) {
        if (i + 1 >= pins.size())
            return null;
        return pins.get(i) + pins.get(i + 1);
    }

    // ------------- demo -------------

    public static void main(String[] args) {
        // Example 1: [4, 5, "X", 8] -> [9, null, null]
        System.out.println(show(frameTotals(Arrays.asList("4", "5", "X", "8"))));

        // Example 2: [4, 5, "X", 8, 1] -> [9, 19, 9]
        System.out.println(show(frameTotals(Arrays.asList("4", "5", "X", "8", "1"))));

        // A few more quick checks
        System.out.println(show(frameTotals(Arrays.asList("X", "X", "X", "X")))); // [30, 30, null, null]
        System.out.println(show(frameTotals(Arrays.asList("9", "/", "5")))); // [15, null]
        System.out.println(show(frameTotals(Arrays.asList("9", "0", "9", "/", "X", "1", "2")))); // [9, 20, 13, null]
    }

    private static String show(List<Integer> xs) {
        return xs.stream().map(String::valueOf).collect(Collectors.toList()).toString();
    }
}
