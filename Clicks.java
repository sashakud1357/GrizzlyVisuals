package vis;

import java.util.ArrayDeque;

/** Mouse clicks during the last second. */
public final class Clicks {
    private static final ArrayDeque<Long> LEFT = new ArrayDeque<>();
    private static final ArrayDeque<Long> RIGHT = new ArrayDeque<>();

    public static void add(int button) {
        if (button == 0) LEFT.add(System.currentTimeMillis());
        if (button == 1) RIGHT.add(System.currentTimeMillis());
    }

    public static int count(int button) {
        ArrayDeque<Long> queue = button == 0 ? LEFT : RIGHT;
        long limit = System.currentTimeMillis() - 1000;
        while (!queue.isEmpty() && queue.peek() < limit) queue.poll();
        return queue.size();
    }
}
