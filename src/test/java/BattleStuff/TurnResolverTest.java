package BattleStuff;

import ActionStuff.ActionResult;
import ActionStuff.BattleAction;
import ActionStuff.Move.BattleMove;
import ActionStuff.SwitchMonster;
import MonsterStuff.Monster;
import MonsterStuff.Status;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TurnResolverTest {

    @BeforeEach
    void setUp() {
        RecordAction.firstAction = null;
        RecordAction.secondAction = null;
        RecordAction.firstTargetName = null;
    }

    @Test
    void resolveTurn_executesHigherPriorityActionFirst() {
        Team teamOne = buildTeam("p1", 2);
        Team teamTwo = buildTeam("p2", 2);
        TurnResolver resolver = new TurnResolver();

        BattleAction lowPriority = new RecordAction(0, "low");
        BattleAction highPriority = new RecordAction(1, "high");

        resolver.resolveTurn(
                new TurnAction(teamOne, teamTwo, lowPriority),
                new TurnAction(teamTwo, teamOne, highPriority)
        );

        assertEquals("high", RecordAction.firstAction);
        assertEquals("low", RecordAction.secondAction);
    }

    @Test
    void resolveTurn_switchActionReplacesActiveMonster() {
        Team teamOne = buildTeam("p1", 5);
        Team teamTwo = buildTeam("p2", 5);
        TurnResolver resolver = new TurnResolver();

        String expectedSwitchedTo = teamOne.getMonster(1).getNAME();

        resolver.resolveTurn(
                new TurnAction(teamOne, teamTwo, new SwitchMonster(teamOne, 1)),
                new TurnAction(teamTwo, teamOne, new RecordAction(0, "other"))
        );

        assertEquals(expectedSwitchedTo, teamOne.activeMonster.getNAME());
        assertEquals("other", RecordAction.firstAction);
    }

    @Test
    void resolveTurn_invalidSwitchDoesNotReplaceActiveMonster() {
        Team teamOne = buildTeam("p1", 5);
        Team teamTwo = buildTeam("p2", 5);
        TurnResolver resolver = new TurnResolver();

        String originalActive = teamOne.activeMonster.getNAME();

        resolver.resolveTurn(
                new TurnAction(teamOne, teamTwo, new SwitchMonster(teamOne, 0)),
                new TurnAction(teamTwo, teamOne, new RecordAction(0, "other"))
        );

        assertEquals(originalActive, teamOne.activeMonster.getNAME());
    }

    @Test
    void resolveTurn_burnAppliedBeforeNextPhysicalAttack() {
        Team teamOne = buildTeam("p1", 20);
        Team teamTwo = buildTeam("p2", 10);
        TurnResolver resolver = new TurnResolver();

        int hpBefore = teamOne.activeMonster.getCurrentHp();

        resolver.resolveTurn(
                new TurnAction(teamOne, teamTwo, new BurnInflictAction(1)),
                new TurnAction(teamTwo, teamOne, new PhysicalAttackAction(0, 20))
        );

        int damageDone = hpBefore - teamOne.activeMonster.getCurrentHp();
        assertEquals(Status.BURN, teamTwo.activeMonster.getStatus());
        assertEquals(10, damageDone);
    }

    @Test
    void resolveTurn_equalPriorityEqualSpeed_prefersFirstAction() {
        Team teamOne = buildTeam("p1", 10);
        Team teamTwo = buildTeam("p2", 10);
        TurnResolver resolver = new TurnResolver();

        resolver.resolveTurn(
                new TurnAction(teamOne, teamTwo, new RecordAction(0, "first")),
                new TurnAction(teamTwo, teamOne, new RecordAction(0, "second"))
        );

        assertEquals("first", RecordAction.firstAction);
        assertEquals("second", RecordAction.secondAction);
    }

    @Test
    void resolveTurn_paralyzedMonsterActsAfterFasterOpponent() {
        Team teamOne = buildTeam("p1", 10);
        Team teamTwo = buildTeam("p2", 10);
        TurnResolver resolver = new TurnResolver();
        teamOne.activeMonster.setStatus(Status.PARALYSIS);

        resolver.resolveTurn(
                new TurnAction(teamOne, teamTwo, new RecordAction(0, "paralyzed")),
                new TurnAction(teamTwo, teamOne, new RecordAction(0, "healthy"))
        );

        assertEquals("healthy", RecordAction.firstAction);
        assertEquals("paralyzed", RecordAction.secondAction);
    }

    @Test
    void resolveTurn_cannotUseMoveWithZeroPp() {
        Team teamOne = buildTeam("p1", 20);
        Team teamTwo = buildTeam("p2", 20);
        TurnResolver resolver = new TurnResolver();
        BattleMove noPpMove = new BattleMove(40, 100, 1, 0, "empty");

        resolver.resolveTurn(
                new TurnAction(teamOne, teamTwo, noPpMove),
                new TurnAction(teamTwo, teamOne, new RecordAction(0, "other"))
        );

        assertEquals("other", RecordAction.firstAction);
        assertEquals(null, RecordAction.secondAction);
    }

    @Test
    void resolveTurn_aFaintedMonsterDoesNotActAndWaitsToBeReplaced() {
        Team fast = buildTeam("fast", 50);
        Team slow = buildTeam("slow", 10);
        Monster fainted = slow.activeMonster;
        int fastHp = fast.activeMonster.getCurrentHp();

        new TurnResolver().resolveTurn(
                new TurnAction(fast, slow, new PhysicalAttackAction(0, fainted.getTOTAL_HP())),
                new TurnAction(slow, fast, new PhysicalAttackAction(0, 20))
        );

        assertTrue(fainted.isFainted());
        assertSame(fainted, slow.activeMonster);
        assertEquals(fastHp, fast.activeMonster.getCurrentHp());
    }

    @Test
    void resolveTurn_tellsTwoOfTheSamePokemonApart() {
        Team team = new Team("twins");
        Monster first = new Monster(100, 60, 60, 60, 10, 1, 1, 50, "twin");
        Monster second = new Monster(100, 60, 60, 60, 10, 1, 1, 50, "twin");
        team.addMonster(first);
        team.addMonster(new Monster(100, 60, 60, 60, 10, 1, 1, 50, "other"));
        team.addMonster(second);
        team.setActiveMonster();
        Team rival = buildTeam("rival", 5);

        for (int index : new int[]{2, 1, 0}) {
            new TurnResolver().resolveTurn(
                    new TurnAction(team, rival, new SwitchMonster(team, index)),
                    new TurnAction(rival, team, new RecordAction(0, "other"))
            );
            assertSame(team.getMonster(index), team.activeMonster);
            assertEquals(index, team.getActiveMonsterIndex());
        }
        assertSame(first, team.activeMonster);
    }

    @Test
    void teamsLeadWithTheirFirstMonsterAndStopAtSix() {
        Team team = new Team("full");
        for (int i = 0; i < 7; i++) {
            team.addMonster(new Monster(100, 60, 60, 60, 10, 1, 1, 50, "monster" + i));
        }
        team.setActiveMonster();
        assertEquals(6, team.numPokemon());
        assertEquals("monster0", team.activeMonster.getNAME());
    }

    private Team buildTeam(String name, int speed) {
        Team team = new Team(name);
        team.addMonster(new Monster(100, 60, 60, 60, speed, 1, 1, 50, name + "-one"));
        team.addMonster(new Monster(100, 60, 60, 60, speed + 10, 1, 1, 50, name + "-two"));
        team.setActiveMonster();
        return team;
    }

    private static class RecordAction extends BattleAction {
        static String firstAction;
        static String secondAction;
        static String firstTargetName;
        private final int priority;
        private final String value;

        RecordAction(int priority, String value) {
            this.priority = priority;
            this.value = value;
        }

        @Override
        public ActionResult execute(Monster user, Monster defender) {
            if (firstAction == null) {
                firstAction = value;
                firstTargetName = user.getNAME();
                return ActionResult.success();
            }
            secondAction = value;
            return ActionResult.success();
        }

        @Override
        public int getPriority() {
            return priority;
        }
    }

    private static class BurnInflictAction extends BattleAction {
        private final int priority;

        private BurnInflictAction(int priority) {
            this.priority = priority;
        }

        @Override
        public ActionResult execute(Monster user, Monster defender) {
            defender.setStatus(Status.BURN);
            return ActionResult.success();
        }

        @Override
        public int getPriority() {
            return priority;
        }
    }

    private static class PhysicalAttackAction extends BattleAction {
        private final int priority;
        private final int baseDamage;

        private PhysicalAttackAction(int priority, int baseDamage) {
            this.priority = priority;
            this.baseDamage = baseDamage;
        }

        @Override
        public ActionResult execute(Monster user, Monster defender) {
            int effectiveDamage = user.getStatus() == Status.BURN ? baseDamage / 2 : baseDamage;
            defender.takeDamage(effectiveDamage);
            return ActionResult.success();
        }

        @Override
        public int getPriority() {
            return priority;
        }
    }

}