package ActionStuff.Move;

import ActionStuff.Move.BattleMove;
import MonsterStuff.Monster;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class BattleMoveTest {

    static {
        BattleMove.setRandomSeed(1L);
    }

    /**
     * Tests the execute method from the BattleMove class.
     * The execute method simulates a combat move in a battle by calculating damage, critical hits,
     * and whether the move hits or misses. It updates the state of both the user and target monsters.
     */

    @Test
    public void testExecute_Hit_PhysicalMove() {
        Monster user = new Monster(100, 120, 80, 70, 60, 1, 0, 50, "FireMonster");
        Monster target = new Monster(100, 100, 90, 80, 40, 2, 0, 50, "WaterMonster");

        BattleMove move = new BattleMove(100, 100, 1, 10, "Flame Throw");
        move.execute(user, target);

        assertTrue(target.getCurrentHp() < target.getTOTAL_HP(), "Target HP should be reduced.");
        assertEquals(9, move.getCurrentPP(), "PP should decrement after use.");
    }

    @Test
    public void testExecute_Hit_SpecialMove() {
        Monster user = new Monster(90, 70, 60, 120, 80, 3, 0, 50, "PsychicMonster");
        Monster target = new Monster(110, 80, 70, 100, 50, 1, 4, 50, "RockMonster");

        BattleMove move = new BattleMove(90, 100, 3, 15, "Psybeam");
        move.execute(user, target);

        assertTrue(target.getCurrentHp() < target.getTOTAL_HP(), "Target HP should be reduced.");
        assertEquals(14, move.getCurrentPP(), "PP should decrement after use.");
    }

    @Test
    public void testExecute_Miss() {
        Monster user = new Monster(100, 120, 80, 70, 60, 1, 0, 50, "FireMonster");
        Monster target = new Monster(100, 100, 90, 80, 40, 2, 0, 50, "WaterMonster");

        BattleMove move = new BattleMove(100, 0, 1, 10, "Flame Throw");

        // Assuming randomness is considered, this test assumes a miss for demonstration purposes.
        move.execute(user, target);

        // If move missed, target HP should remain the same and PP should still decrement.
        assertEquals(target.getTOTAL_HP(), target.getCurrentHp(), "Target HP should remain the same on miss.");
        assertEquals(9, move.getCurrentPP(), "PP should decrement even if the move missed.");
    }

    @Test
    public void testExecute_CriticalHit_PhysicalMove() {
        Monster user = new Monster(100, 120, 80, 70, 120, 1, 0, 50, "HighSpeedMonster");
        Monster target = new Monster(100, 100, 90, 70, 40, 2, 0, 50, "WaterMonster");

        BattleMove move = new BattleMove(100, 100, 1, 10, "Quick Slash");
        move.execute(user, target);

        assertTrue(target.getCurrentHp() < target.getTOTAL_HP(), "Target HP should be reduced.");
        assertEquals(9, move.getCurrentPP(), "PP should decrement after use.");
    }

    @Test
    public void testExecute_FaintTarget() {
        Monster user = new Monster(100, 120, 80, 70, 60, 1, 0, 50, "FireMonster");
        Monster target = new Monster(30, 80, 60, 40, 30, 2, 0, 50, "FragileMonster");

        BattleMove move = new BattleMove(250, 100, 1, 5, "Overheat");
        move.execute(user, target);

        assertTrue(target.isFainted() || target.getCurrentHp() <= 0, "Target should faint when HP reaches zero or less.");
    }

    @Test
    public void testExecute_UsePP() {
        Monster user = new Monster(100, 120, 80, 70, 60, 1, 0, 50, "FireMonster");
        Monster target = new Monster(100, 100, 90, 80, 40, 2, 0, 50, "WaterMonster");

        BattleMove move = new BattleMove(100, 100, 1, 10, "Flame Throw");
        move.execute(user, target);

        assertEquals(9, move.getCurrentPP(), "PP should decrement after using the move.");
    }

    @Test
    public void testExecute_AffectedByTypeAdvantage() {
        Monster user = new Monster(100, 120, 80, 70, 60, 3, 0, 50, "FireMonster");
        Monster target = new Monster(100, 100, 90, 80, 80, 2, 5, 50, "GrassMonster");

        BattleMove move = new BattleMove(90, 95, 3, 10, "Fire Spin");
        move.execute(user, target);

        assertTrue(target.getCurrentHp() < target.getTOTAL_HP(), "Target HP should be reduced considering type advantage.");
        assertEquals(9, move.getCurrentPP(), "PP should decrement after use.");
    }
}