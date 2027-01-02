package BattleStuff;

import ActionStuff.Item.HealingItem;
import ActionStuff.Move.*;
import ActionStuff.SwitchMonster;
import MonsterStuff.Monster;
import MonsterStuff.Status;
import Utils.Dice;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static Utils.Types.*;
import static org.junit.jupiter.api.Assertions.*;

/** Statuses, side effects, and the computer's use of them. */
class StatusTest {
    private final HealMove rest = new HealMove("wait", 99, 0);

    @BeforeEach
    void setUp() {
        Dice.setSeed(7);
    }

    @AfterEach
    void tearDown() {
        Dice.reset();
    }

    private static Monster monster(String name, int type, MoveBase... moves) {
        Monster monster = new Monster(100, 80, 80, 80, 80, type, NO_TYPE, 50, name);
        for (MoveBase move : moves) {
            monster.addMove(move);
        }
        return monster;
    }

    private static Team team(Monster... monsters) {
        Team team = new Team("team");
        for (Monster monster : monsters) {
            team.addMonster(monster);
        }
        team.setActiveMonster();
        return team;
    }

    private static BattleMove hit(int type, int power) {
        return new BattleMove(power, 100, type, 50, "hit");
    }

    private void turn(Team one, MoveBase first, Team two, MoveBase second) {
        new TurnResolver().resolveTurn(new TurnAction(one, two, first), new TurnAction(two, one, second));
    }

    @Test
    void burnAndPoisonTakeASixteenthEachTurn() {
        for (Status status : new Status[]{Status.BURN, Status.POISON}) {
            Team one = team(monster("a", NORMAL));
            one.activeMonster.setStatus(status);
            turn(one, rest, team(monster("b", NORMAL)), rest);
            assertEquals(one.activeMonster.getTOTAL_HP() / 16, one.activeMonster.getTOTAL_HP() - one.activeMonster.getCurrentHp());
        }
    }

    @Test
    void aWonBattleEndsBeforeStatusDamage() {
        Team one = team(monster("a", NORMAL));
        one.activeMonster.setStatus(Status.POISON);
        Team two = team(monster("b", NORMAL));
        turn(one, hit(NORMAL, 2000), two, rest);
        assertTrue(two.activeMonster.isFainted());
        assertEquals(one.activeMonster.getTOTAL_HP(), one.activeMonster.getCurrentHp());
    }

    @Test
    void sleepCostsEveryTurnItLastsIncludingTheLast() {
        Team one = team(monster("a", NORMAL));
        Team two = team(monster("b", NORMAL));
        one.activeMonster.fallAsleep(2);
        for (int i = 0; i < 2; i++) {
            turn(one, hit(NORMAL, 40), two, rest);
            assertEquals(two.activeMonster.getTOTAL_HP(), two.activeMonster.getCurrentHp());
        }
        assertEquals(Status.NONE, one.activeMonster.getStatus());
        turn(one, hit(NORMAL, 40), two, rest);
        assertTrue(two.activeMonster.getCurrentHp() < two.activeMonster.getTOTAL_HP());
    }

    @Test
    void sideEffectsSkipTheMovesOwnType() {
        BattleMove ember = hit(FIRE, 10).setInflicts(Status.BURN, 100);
        Monster fire = monster("fire", FIRE);
        Monster grass = monster("grass", GRASS);
        ember.execute(monster("user", NORMAL), fire);
        ember.execute(monster("user", NORMAL), grass);
        assertEquals(Status.NONE, fire.getStatus());
        assertEquals(Status.BURN, grass.getStatus());
    }

    @Test
    void statusMovesRespectImmunities() {
        StatusMove wave = new StatusMove("thunder-wave", ELECTRIC, 100, 20, Status.PARALYSIS);
        StatusMove spore = new StatusMove("stun-spore", GRASS, 100, 20, Status.PARALYSIS);
        StatusMove toxic = new StatusMove("toxic", POISON, 100, 20, Status.POISON);
        assertFalse(wave.canWorkOn(monster("ground", GROUND)));
        assertTrue(spore.canWorkOn(monster("ground", GROUND)));
        assertFalse(toxic.canWorkOn(monster("poison", POISON)));
    }

    @Test
    void drainingHealsAndRecoilHurts() {
        Monster user = monster("user", NORMAL);
        user.setCurrentHp(50);
        hit(GRASS, 40).setDrain(50).execute(user, monster("b", NORMAL));
        assertTrue(user.getCurrentHp() > 50);
        int before = user.getCurrentHp();
        hit(NORMAL, 40).setDrain(-25).execute(user, monster("b", NORMAL));
        assertTrue(user.getCurrentHp() < before);
        int now = user.getCurrentHp();
        hit(NORMAL, 40).setDrain(-25).execute(user, monster("ghost", GHOST));
        assertEquals(now, user.getCurrentHp(), "No damage, no recoil");
    }

    @Test
    void dreamEaterNeedsASleepingTarget() {
        BattleMove eater = hit(PSYCHIC, 100).setNeedsSleep(true);
        Monster target = monster("b", NORMAL);
        eater.execute(monster("a", NORMAL), target);
        assertEquals(target.getTOTAL_HP(), target.getCurrentHp());
        target.fallAsleep(3);
        eater.execute(monster("a", NORMAL), target);
        assertTrue(target.getCurrentHp() < target.getTOTAL_HP());
    }

    @Test
    void boostsStopAtSixAndWearOffAfterSwitching() {
        StatusBoostMove dance = new StatusBoostMove("swords-dance", 100, 30, false, Collections.singletonMap("attack", 2));
        Team team = team(monster("a", NORMAL), monster("b", NORMAL));
        for (int i = 0; i < 4; i++) {
            dance.execute(team.activeMonster, monster("c", NORMAL));
        }
        assertEquals(6, team.getMonster(0).getAtkMod());
        team.sendOut(1);
        team.sendOut(0);
        assertEquals(0, team.activeMonster.getAtkMod());
    }

    @Test
    void theComputerSwitchesOutOfABadMatchupUnlessNobodyCanTakeAHit() {
        Team blue = team(monster("fire", FIRE, hit(FIRE, 80)), monster("grass", GRASS, hit(GRASS, 80)));
        Team red = team(monster("water", WATER, hit(WATER, 80)));
        assertTrue(AI.chooseAction(blue, red) instanceof SwitchMonster);
        blue.getMonster(1).setCurrentHp(10);
        assertFalse(AI.chooseAction(blue, red) instanceof SwitchMonster);
        blue.getMonster(1).setCurrentHp(150);
        red.activeMonster.setCurrentHp(1);
        assertTrue(AI.chooseAction(blue, red) instanceof BattleMove, "It can win right now");
    }

    @Test
    void theComputerDrinksAPotionWhenLow() {
        Team blue = team(monster("a", NORMAL, hit(NORMAL, 40)));
        Team red = team(monster("b", NORMAL, hit(NORMAL, 40)));
        blue.addItem(HealingItem.SUPER_POTION, 1);
        blue.activeMonster.setCurrentHp(20);
        assertTrue(AI.chooseAction(blue, red) instanceof HealingItem);
        new TurnResolver().resolveTurn(new TurnAction(blue, red, AI.chooseAction(blue, red)), new TurnAction(red, blue, rest));
        assertEquals(70, blue.activeMonster.getCurrentHp());
        assertEquals(0, blue.countItem(HealingItem.SUPER_POTION));
    }

    @Test
    void withNoMovesLeftItStruggles() {
        Monster empty = monster("a", NORMAL, new BattleMove(40, 100, NORMAL, 0, "empty"));
        MoveBase move = AI.chooseMove(empty, monster("ghost", GHOST));
        assertEquals("struggle", move.name);
        assertTrue(move.estimateEffect(empty, monster("ghost", GHOST)) > 0);
    }

    /** Whole battles between computers, which must always end. */
    @Test
    void battlesAlwaysEnd() {
        for (int game = 0; game < 200; game++) {
            Team red = team(randomMonster(), randomMonster(), randomMonster());
            Team blue = team(randomMonster(), randomMonster(), randomMonster());
            int turns = 0;
            while (red.canContinue() && blue.canContinue()) {
                assertTrue(++turns < 1000, "The battle never ended");
                new TurnResolver().resolveTurn(
                        new TurnAction(red, blue, AI.chooseAction(red, blue)),
                        new TurnAction(blue, red, AI.chooseAction(blue, red)));
                if (red.canContinue() && red.activeMonster.isFainted()) {
                    red.sendOut(AI.chooseReplacement(red, blue.activeMonster));
                }
                if (blue.canContinue() && blue.activeMonster.isFainted()) {
                    blue.sendOut(AI.chooseReplacement(blue, red.activeMonster));
                }
            }
        }
    }

    private static Monster randomMonster() {
        int type = Dice.roll(NO_TYPE);
        Status[] statuses = {Status.BURN, Status.POISON, Status.PARALYSIS, Status.SLEEP};
        return monster("random", type,
                hit(type, 40 + Dice.roll(60)).setDrain(Dice.roll(3) * 25 - 25),
                hit(Dice.roll(NO_TYPE), 40 + Dice.roll(60)).setInflicts(statuses[Dice.roll(3)], 30),
                new StatusMove("status", Dice.roll(NO_TYPE), 75, 10, statuses[Dice.roll(4)]),
                Dice.roll(2) == 0 ? new HealMove("recover", 5, 50)
                        : new StatusBoostMove("boost", 100, 10, Dice.roll(2) == 0, Collections.singletonMap("defense", 1)));
    }
}
