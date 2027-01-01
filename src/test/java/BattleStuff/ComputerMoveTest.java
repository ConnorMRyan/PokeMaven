package BattleStuff;

import ActionStuff.Move.BattleMove;
import MonsterStuff.Monster;
import org.junit.jupiter.api.Test;

import static Utils.Types.NORMAL;
import static Utils.Types.NO_TYPE;
import static Utils.Types.WATER;
import static org.junit.jupiter.api.Assertions.assertSame;

class ComputerMoveTest {
    private final Monster target = new Monster(200, 100, 100, 100, 50, NO_TYPE, NO_TYPE, 50, "Target");
    private final BattleMove weak = new BattleMove(40, 100, NORMAL, 10, "Weak");
    private final BattleMove strong = new BattleMove(100, 100, NORMAL, 10, "Strong");

    private static Monster user(int type, BattleMove... moves) {
        Monster user = new Monster(200, 100, 100, 100, 50, type, NO_TYPE, 50, "User");
        for (BattleMove move : moves) {
            user.addMove(move);
        }
        return user;
    }

    @Test
    void picksTheStrongestMoveWhereverItIs() {
        assertSame(strong, Battle.chooseMove(user(NO_TYPE, strong, weak), target));
        assertSame(strong, Battle.chooseMove(user(NO_TYPE, weak, strong), target));
    }

    @Test
    void skipsMovesWithNoUsesLeft() {
        BattleMove empty = new BattleMove(100, 100, NORMAL, 0, "Empty");
        assertSame(weak, Battle.chooseMove(user(NO_TYPE, weak, empty), target));
    }

    @Test
    void countsTheSameTypeBonus() {
        BattleMove sameType = new BattleMove(80, 100, WATER, 10, "Same type");
        assertSame(sameType, Battle.chooseMove(user(WATER, sameType, strong), target));
    }

    @Test
    void countsAccuracy() {
        BattleMove wild = new BattleMove(120, 50, NORMAL, 10, "Wild");
        assertSame(strong, Battle.chooseMove(user(NO_TYPE, strong, wild), target));
    }

    @Test
    void countsTheTargetsBoosts() {
        BattleMove special = new BattleMove(80, 100, WATER, 10, "Special");
        target.setDefMod(2);
        assertSame(special, Battle.chooseMove(user(NO_TYPE, special, strong), target));
    }
}
