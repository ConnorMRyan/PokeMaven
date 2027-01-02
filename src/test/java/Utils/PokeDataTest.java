package Utils;

import ActionStuff.Move.BattleMove;
import ActionStuff.Move.MoveBuilder;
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

    @Test
    void onlyMovesThatDoDamageAreBuilt() throws IOException {
        MoveBuilder builder = new MoveBuilder();
        BattleMove flamethrower = (BattleMove) builder.getMoveBase(pokeData.getMove("flamethrower"));
        assertEquals(90, flamethrower.getPower());
        assertEquals(Types.FIRE, flamethrower.getType());
        assertNotNull(builder.getMoveBase(pokeData.getMove("ember")));
        assertEquals(100, ((BattleMove) builder.getMoveBase(pokeData.getMove("swift"))).getAccuracy());
        assertNull(builder.getMoveBase(pokeData.getMove("growl")));
    }

    @Test
    void movesKeepTheirPriority() throws IOException {
        assertEquals(1, new MoveBuilder().getMoveBase(pokeData.getMove("quick-attack")).getPriority());
        assertEquals(0, new MoveBuilder().getMoveBase(pokeData.getMove("swift")).getPriority());
    }
}
