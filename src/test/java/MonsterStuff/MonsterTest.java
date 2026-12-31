package MonsterStuff;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests for the Monster class focusing on the toString method.
 * The toString method is expected to return a string representation of
 * the Monster object in the format:
 * "[Name] is a level [Level] [Species]"
 */
public class MonsterTest {

    @Test
    public void testToString_WithNickname() {
        // Given: A monster with a nickname
        Monster monster = new Monster(50, 60, 70, 80, 90, 1, 2, 10, "Flamey", "Charmander");

        // When: Calling the toString method
        String result = monster.toString();

        // Then: The string representation should include the nickname
        assertEquals("Flamey is a level 10 Charmander", result, "The toString method did not return the expected string with nickname.");
    }

    @Test
    public void testToString_WithoutNickname() {
        // Given: A monster without a nickname
        Monster monster = new Monster(60, 70, 80, 90, 100, 1, 3, 15, "Bulbasaur");

        // When: Calling the toString method
        String result = monster.toString();

        // Then: The string representation should use the species name as the name
        assertEquals("Bulbasaur is a level 15 Bulbasaur", result, "The toString method did not return the expected string without a nickname.");
    }

    @Test
    public void testToString_ZeroLevel() {
        // Given: A monster with level 0
        Monster monster = new Monster(50, 60, 70, 80, 90, 1, 2, 0, "ZeroLevel", "Ditto");

        // When: Calling the toString method
        String result = monster.toString();

        // Then: The string representation should include "level 0"
        assertEquals("ZeroLevel is a level 0 Ditto", result, "The toString method did not handle a monster with zero level correctly.");
    }

    @Test
    public void testToString_SpecialCharactersInName() {
        // Given: A monster with special characters in its name
        Monster monster = new Monster(45, 55, 50, 60, 40, 2, 4, 8, "Ro@r!", "Pikachu");

        // When: Calling the toString method
        String result = monster.toString();

        // Then: The string representation should correctly include special characters
        assertEquals("Ro@r! is a level 8 Pikachu", result, "The toString method did not correctly handle special characters in the name.");
    }

    @Test
    public void testToString_LongSpeciesName() {
        // Given: A monster with a long species name
        Monster monster = new Monster(70, 80, 90, 100, 50, 1, 5, 20, "LongName", "CharizardMegaEvolution");

        // When: Calling the toString method
        String result = monster.toString();

        // Then: The string representation should handle a long species name correctly
        assertEquals("LongName is a level 20 CharizardMegaEvolution", result, "The toString method did not handle a long species name correctly.");
    }
}