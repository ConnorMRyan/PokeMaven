package ActionStuff.Move;

import MonsterStuff.Monster;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static Utils.Types.NORMAL;
import static Utils.Types.NO_TYPE;
import static Utils.Types.WATER;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StatBoostTest {
    @AfterEach
    void tearDown() {
        BattleMove.resetRandom();
    }

    private static Monster monster() {
        return new Monster(200, 100, 100, 100, 50, NO_TYPE, NO_TYPE, 50, "Test");
    }

    /** Every call uses the same random numbers, so only the boosts can change the result. */
    private static int damage(int type, Monster user, Monster target) {
        BattleMove.setRandomSeed(1L);
        new BattleMove(80, 100, type, 10, "Hit").execute(user, target);
        return target.getTOTAL_HP() - target.getCurrentHp();
    }

    @Test
    void defenseBoostLowersPhysicalDamageOnly() {
        Monster boosted = monster();
        boosted.setDefMod(2);
        assertTrue(damage(NORMAL, monster(), boosted) < damage(NORMAL, monster(), monster()));

        Monster alsoBoosted = monster();
        alsoBoosted.setDefMod(2);
        assertEquals(damage(WATER, monster(), monster()), damage(WATER, monster(), alsoBoosted));
    }

    @Test
    void droppedDefenseRaisesPhysicalDamage() {
        Monster lowered = monster();
        lowered.setDefMod(-2);
        assertTrue(damage(NORMAL, monster(), lowered) > damage(NORMAL, monster(), monster()));
    }

    @Test
    void specialBoostLowersSpecialDamageTaken() {
        Monster boosted = monster();
        boosted.setSpcMod(2);
        assertTrue(damage(WATER, monster(), boosted) < damage(WATER, monster(), monster()));
    }

    @Test
    void specialBoostRaisesSpecialDamageDealt() {
        Monster boosted = monster();
        boosted.setSpcMod(2);
        assertTrue(damage(WATER, boosted, monster()) > damage(WATER, monster(), monster()));
    }
}
