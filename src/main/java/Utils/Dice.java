package Utils;

import java.util.Random;

/** Every random choice in a battle comes from here, so that a test can repeat one. */
public class Dice {
    private static Random rng = new Random();

    /** A whole number from 0 up to, but not including, the number of sides. */
    public static int roll(int sides) {
        return rng.nextInt(sides);
    }

    public static boolean chance(int percent) {
        return percent >= 100 || roll(100) < percent;
    }

    public static void setSeed(long seed) {
        rng = new Random(seed);
    }

    public static void reset() {
        rng = new Random();
    }
}
