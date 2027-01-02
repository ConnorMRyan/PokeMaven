package Utils;

import ActionStuff.Move.*;
import MonsterStuff.Monster;
import MonsterStuff.MonsterBuilder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

class PokeDataTest {
    @TempDir
    Path folder;
    FakePokeApi api;
    PokeData pokeData;

    @BeforeEach
    void setUp() throws IOException {
        api = new FakePokeApi();
        pokeData = new PokeData(folder, api.parser());
    }

    @AfterEach
    void tearDown() {
        api.close();
    }

    @Test
    void downloadsOnceThenReadsFromDisk() throws IOException {
        assertEquals("charmander", pokeData.getPokemon("Charmander").getName());
        assertEquals("charmander", pokeData.getPokemon("charmander").getName());
        assertEquals(Collections.singletonList("/pokemon/charmander"), api.requests);
        assertTrue(Files.exists(folder.resolve("PokemonJSONs/NAME/charmander.json")));
    }

    @Test
    void unknownNamesAreReportedAndNotSaved() {
        assertThrows(FileNotFoundException.class, () -> pokeData.getPokemon("missingno"));
        assertFalse(Files.exists(folder.resolve("PokemonJSONs")));
    }

    @Test
    void namesCannotEscapeTheDataFolder() {
        assertThrows(FileNotFoundException.class, () -> pokeData.getMove("../../pom"));
        assertTrue(api.requests.isEmpty());
    }

    @Test
    void monstersKeepTheirLevelSpeedAndBothTypes() throws IOException {
        Monster charizard = new MonsterBuilder(pokeData).makeMonsterWithID("6", 36);
        assertEquals(36, charizard.getLEVEL());
        assertEquals((((100 + 15) * 2 + 63) * 36) / 100 + 5, charizard.getSPD());
        assertEquals(Types.FIRE, charizard.getType1());
        assertEquals(Types.FLYING, charizard.getType2());
    }

    @Test
    void typesFromLaterGenerationsAreLeftOut() throws IOException {
        Monster magnemite = new MonsterBuilder(pokeData).makeMonsterWithName("magnemite", 20);
        assertEquals(Types.ELECTRIC, magnemite.getType1());
        assertEquals(Types.NO_TYPE, magnemite.getType2());
    }

    private MoveBase build(String name) throws IOException {
        return new MoveBuilder().getMoveBase(pokeData.getMove(name));
    }

    @Test
    void movesAreBuiltByWhatTheyDo() throws IOException {
        BattleMove flamethrower = (BattleMove) build("flamethrower");
        assertEquals(90, flamethrower.getPower());
        assertEquals(Types.FIRE, flamethrower.getType());
        assertNotNull(build("ember"));
        assertEquals(100, ((BattleMove) build("swift")).getAccuracy());
        assertTrue(build("thunder-wave") instanceof StatusMove);
        assertTrue(build("swords-dance") instanceof StatusBoostMove);
        assertTrue(build("recover") instanceof HealMove);
        assertNull(build("double-team"), "There is no evasion");
    }

    @Test
    void movesHaveTheirOriginalNumbers() throws IOException {
        BattleMove blizzard = (BattleMove) build("blizzard");
        assertEquals(90, blizzard.getAccuracy());
        assertEquals(120, blizzard.getPower());
        assertEquals(Types.NORMAL, ((BattleMove) build("bite")).getType());
        assertEquals(20, build("recover").getMaxPP());
    }

    @Test
    void specialIsTheOriginalOne() throws IOException {
        Monster chansey = new MonsterBuilder(pokeData).makeMonsterWithName("chansey", 50);
        assertEquals((((105 + 15) * 2 + 63) * 50) / 100 + 5, chansey.getSPC());
    }

    @Test
    void filesSavedWithoutPastStatsAreDownloadedAgain() throws IOException {
        Path file = folder.resolve("PokemonJSONs/NAME/chansey.json");
        Files.createDirectories(file.getParent());
        Files.write(file, "{\"name\":\"old\",\"stats\":[],\"types\":[]}".getBytes());
        assertEquals("chansey", pokeData.getPokemon("chansey").getName());
        api.close();
        Files.write(file, "{\"name\":\"old\",\"stats\":[],\"types\":[]}".getBytes());
        assertEquals("old", pokeData.getPokemon("chansey").getName(), "Without the internet, the old file still works");
    }

    @Test
    void sideEffectsComeWithTheMove() throws IOException {
        Monster user = new MonsterBuilder(pokeData).makeMonsterWithName("charizard", 50);
        Monster target = new MonsterBuilder(pokeData).makeMonsterWithName("squirtle", 50);
        build("swords-dance").execute(user, target);
        assertEquals(2, user.getAtkMod());
        build("tail-whip").execute(user, target);
        assertEquals(-1, target.getDefMod());
        build("double-edge").execute(user, target);
        assertTrue(user.getCurrentHp() < user.getTOTAL_HP());
        build("recover").execute(user, target);
        assertEquals(user.getTOTAL_HP(), user.getCurrentHp());
    }

    @Test
    void movesKeepTheirPriority() throws IOException {
        assertEquals(1, new MoveBuilder().getMoveBase(pokeData.getMove("quick-attack")).getPriority());
        assertEquals(0, new MoveBuilder().getMoveBase(pokeData.getMove("swift")).getPriority());
    }
}
