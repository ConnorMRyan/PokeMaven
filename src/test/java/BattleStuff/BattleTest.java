package BattleStuff;

import ActionStuff.Move.BattleMove;
import MonsterStuff.Monster;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;

import static Utils.Types.*;
import static org.junit.jupiter.api.Assertions.*;

/** Plays whole battles with typed input. */
class BattleTest {
    private final InputStream keyboard = System.in;
    private final PrintStream screen = System.out;

    @AfterEach
    void tearDown() {
        System.setIn(keyboard);
        System.setOut(screen);
        BattleMove.resetRandom();
    }

    private static Monster monster(String name, int type, int speed, BattleMove move) {
        Monster monster = new Monster(100, 60, 60, 60, speed, type, NO_TYPE, 50, name);
        monster.addMove(move);
        return monster;
    }

    private static Team team(String name, Monster... monsters) {
        Team team = new Team(name);
        for (Monster monster : monsters) {
            team.addMonster(monster);
        }
        return team;
    }

    private static BattleMove hit(String name, int type, int power) {
        return new BattleMove(power, 100, type, 10, name);
    }

    private static String play(Runnable battle, String typed) {
        ByteArrayOutputStream shown = new ByteArrayOutputStream();
        System.setIn(new ByteArrayInputStream(typed.getBytes()));
        System.setOut(new PrintStream(shown, true));
        BattleMove.setRandomSeed(1);
        battle.run();
        return shown.toString();
    }

    @Test
    void wordsInsteadOfNumbersAreAskedAgain() {
        Team red = team("Red", monster("fast", NORMAL, 90, hit("smash", NORMAL, 2000)));
        Team blue = team("Blue", monster("slow", NORMAL, 10, hit("tap", NORMAL, 1)));
        String shown = play(() -> new Battle(red, blue, true), "attack 9 1 smash 0 1 7 1 ");
        assertTrue(shown.contains("\"attack\" isn't a number"));
        assertTrue(shown.contains("Red Won!"));
    }

    @Test
    void thePlayerChoosesWhoReplacesAFaintedMonster() {
        Team red = team("Red",
                monster("lead", NORMAL, 10, hit("tap", NORMAL, 1)),
                monster("second", NORMAL, 10, hit("tap", NORMAL, 1)),
                monster("third", NORMAL, 99, hit("smash", GROUND, 2000)));
        Team blue = team("Blue", monster("rival", NORMAL, 50, hit("smash", GROUND, 2000)));
        String shown = play(() -> new Battle(red, blue, true), "1 1 1 3 1 1 ");
        assertTrue(shown.contains("Red sent out third."));
        assertTrue(shown.contains("Red Won!"));
        assertFalse(red.getMonster(1).isFainted());
    }

    @Test
    void theComputerReplacesWithItsBestMatchup() {
        Monster target = monster("target", FIRE, 50, hit("tap", NORMAL, 1));
        Team team = team("Blue",
                monster("gone", WATER, 50, hit("surf", WATER, 90)),
                monster("grass", GRASS, 50, hit("leaf", GRASS, 90)),
                monster("water", WATER, 50, hit("surf", WATER, 80)));
        team.getMonster(0).takeDamage(9999);
        assertEquals(2, AI.chooseReplacement(team, target));
    }

    @Test
    void aTwoPlayerBattleResumesWithEachPlayersOwnMoves() throws Exception {
        Team red = team("Red", monster("r", NORMAL, 90, hit("red-move", NORMAL, 2000)));
        Team blue = team("Blue", monster("b", NORMAL, 10, hit("blue-move", NORMAL, 1)));
        String save = "test-" + System.nanoTime();
        try {
            // Player one attacks, then player two saves
            play(() -> new Battle(red, blue), "1 1 4 " + save + " ");
            Battle[] resumed = new Battle[1];
            String shown = play(() -> {
                try {
                    resumed[0] = BattleSaveManager.loadBattle(save);
                } catch (java.io.FileNotFoundException e) {
                    throw new AssertionError(e);
                }
                resumed[0].runBattle();
            }, "1 1 1 1 ");
            assertTrue(shown.startsWith("Red, it's your turn."));
            assertTrue(shown.contains("r did") && shown.contains("with red-move"));
            assertTrue(shown.contains("Red Won!"));
        } finally {
            java.nio.file.Files.deleteIfExists(java.nio.file.Paths.get("BattleSaves", save + ".json"));
        }
    }

    @Test
    void quarterDamageHasItsOwnMessage() {
        Monster charizard = new Monster(78, 84, 78, 109, 100, FIRE, FLYING, 50, "charizard");
        Monster venusaur = monster("venusaur", GRASS, 80, hit("razor-leaf", GRASS, 55));
        String shown = play(() -> venusaur.getMove(0).execute(venusaur, charizard), "");
        assertTrue(shown.contains("not very effective"));
    }

    @Test
    void everyKindOfMoveSurvivesASave() throws Exception {
        Team red = TeamStuff.TeamParser.makeTeam("Red");
        Team blue = TeamStuff.TeamParser.makeTeam("Blue");
        String save = "test-" + System.nanoTime();
        try {
            play(() -> new Battle(red, blue, true), "1 4 4 " + save + " ");
            Battle resumed = BattleSaveManager.loadBattle(save);
            assertEquals(red.getMonster(0).getCurrentHp(), resumed.teamOne.getMonster(0).getCurrentHp());
            assertEquals(blue.activeMonster.getStatus(), resumed.teamTwo.activeMonster.getStatus());
            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 4; j++) {
                    assertSame(blue.getMonster(i).getMove(j).getClass(), resumed.teamTwo.getMonster(i).getMove(j).getClass());
                }
            }
        } finally {
            java.nio.file.Files.deleteIfExists(java.nio.file.Paths.get("BattleSaves", save + ".json"));
        }
    }
}
