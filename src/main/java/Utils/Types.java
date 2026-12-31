package Utils;

/**
 * The `Types` class serves as a static utility container for handling Pokémon type information.
 * It provides constants representing different Pokémon Types and contains methods for retrieving type
 * identifiers and names. Additionally, it includes a type effectiveness matrix to determine
 * the effectiveness of various Types in battles.
 *
 * Static Fields:
 * - Integer constants representing different Pokémon Types (e.g., NORMAL, FIRE, WATER, etc.).
 * - Arrays categorizing Types into `special` and `physical`.
 * - A 2D array `TYPE_EFFECTIVNESS` to represent the effectiveness of one type against another,
 *   where values encode the effectiveness levels (e.g., normal, super effective, not very effective, or immune).
 *
 * Static Methods:
 * - `getType(String type)`: Takes a type name (as a string) and returns the corresponding type identifier.
 * - `typeName(int id)`: Converts a type identifier back into its respective type name (as a string).
 */
public class Types {
    public static final int NORMAL = 0;
    public static final int FIRE = 1;
    public static final int WATER = 2;
    public static final int ELECTRIC = 3;
    public static final int GRASS = 4;
    public static final int ICE = 5;
    public static final int FIGHTING = 6;
    public static final int POISON = 7;
    public static final int GROUND = 8;
    public static final int FLYING = 9;
    public static final int PSYCHIC = 10;
    public static final int BUG = 11;
    public static final int ROCK = 12;
    public static final int GHOST = 13;
    public static final int DRAGON = 14;
    public static final int NO_TYPE = 15; // For pokemon without a secondary type.
    public static final int[] special = {FIRE, WATER, ELECTRIC, GRASS, ICE, PSYCHIC, DRAGON};
    public static final int[] physical = {NORMAL, FIGHTING, POISON, GROUND, FLYING, BUG, ROCK, GHOST, NO_TYPE};

    // If a type is normally effective, 1, super effective is 2, not very effective is 0.5, and immune
    // is 0
    public static final double[][] TYPE_EFFECTIVNESS = {
            {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, .5, 0, 1, 1}, // Normal
            {1, .5, .5, 1, 2, 2, 1, 1, 1, 1, 1, 2, .5, 1, .5, 1}, // Fire
            {1, 2, .5, 1, .5, 1, 1, 1, 2, 1, 1, 1, 2, 1, .5, 1}, // Water
            {1, 1, 2, .5, .5, 1, 1, 1, 0, 2, 1, 1, 1, 1, .5, 1}, // Electric
            {1, .5, 2, 1, .5, 1, 1, .5, 2, .5, 1, .5, 2, 1, .5, 1}, // Grass
            {1, 1, .5, 1, 2, .5, 1, 1, 1, 2, 1, 1, 1, 1, 2, 1}, // Ice
            {2, 1, 1, 1, 1, 2, 1, .5, 1, .5, .5, .5, 2, 0, 1, 1}, // Fighting
            {1, 1, 1, 1, 2, 1, 1, .5, .5, 1, 1, 2, .5, .5, 1, 1}, // Poison
            {1, 2, 1, 2, .5, 1, 1, 2, 1, 0, 1, .5, 2, 1, 1, 1}, // Ground
            {1, 1, 1, .5, 2, 1, 2, 1, 1, 1, 1, 2, .5, 1, 1, 1}, // Flying
            {1, 1, 1, 1, 1, 1, 2, 2, 1, 1, .5, 1, 1, 1, 1, 1}, // Psychic
            {1, .5, 1, 1, 2, 1, .5, 2, 1, .5, 2, 1, 1, .5, 1, 1}, // Bug
            {1, 2, 1, 1, 1, 2, .5, 1, .5, 2, 1, 2, 1, 1, 1, 1}, // Rock
            {0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 1, 1, 2, 1, 1}, // Ghost
            {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 2, 1}, // Dragon
            {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1} // No type, shouldn't be needed...
    };

    public static int getType(String type) {
        switch (type.toUpperCase()) {
            case ("NORMAL"):
                return 0;
            case ("FIRE"):
                return 1;
            case ("WATER"):
                return 2;
            case ("ELECTRIC"):
                return 3;
            case ("GRASS"):
                return 4;
            case ("ICE"):
                return 5;
            case ("FIGHTING"):
                return 6;
            case ("POISON"):
                return 7;
            case ("GROUND"):
                return 8;
            case ("FLYING"):
                return 9;
            case ("PSYCHIC"):
                return 10;
            case ("BUG"):
                return 11;
            case ("ROCK"):
                return 12;
            case ("GHOST"):
                return 13;
            case ("DRAGON"):
                return 14;
            default:
                return 15;
        }
    }


    public static String typeName(int id) {
        switch (id) {
            case (0):
                return "NORMAL";
            case (1):
                return "FIRE";
            case (2):
                return "WATER";
            case (3):
                return "ELECTRIC";
            case (4):
                return "GRASS";
            case (5):
                return "ICE";
            case (6):
                return "FIGHTING";
            case (7):
                return "POISON";
            case (8):
                return "GROUND";
            case (9):
                return "FLYING";
            case (10):
                return "PSYCHIC";
            case (11):
                return "BUG";
            case (12):
                return "ROCK";
            case (13):
                return "GHOST";
            case (14):
                return "DRAGON";
            default:
                return "NO TYPE";
        }
    }
}
