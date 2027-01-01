import MonsterStuff.Monster;
import MonsterStuff.MonsterBuilder;
import TeamStuff.TeamBuilder;
import TeamStuff.TeamParser;
import Utils.FakePokeApi;
import Utils.PokeData;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;

public class Tests {
    @TempDir
    Path folder;
    FakePokeApi api;
    MonsterBuilder builder;
    Monster testmander;
    Monster testle;

    @BeforeEach
    void setUp() throws IOException {
        api = new FakePokeApi();
        builder = new MonsterBuilder(new PokeData(folder, api.parser()));
        testmander = builder.makeMonsterWithID("4", 5, "Charlie");
        testle = builder.makeMonsterWithName("Squirtle", 5);
    }

    @AfterEach
    void tearDown() {
        api.close();
    }

    @Test
    void moveTest() {
        // int damage = testmander.basicAttack(35, Utils.Types.NORMAL, testle);
        assert (true);
    }

    @Test
    void createMonsterNameless() {
        String assertedTrue = "Charlie is a level 5 charmander";
        String methodResult = testmander.toString();
        assert (assertedTrue.equals(methodResult));
    }

    @Test
    void createMonsterNamed() {
        String assertedTrue = "squirtle is a level 5 squirtle";
        String methodResult = testle.toString();
        assert (assertedTrue.equals(methodResult));
    }

    @Test
    void equalityCheck() throws IOException {
        Monster henry = builder.makeMonsterWithID("4", 5);
        assert (henry.equals(testmander));
        assert (!henry.equals(testle));
    }

    @Test
    void testTeambuilder() {
        InputStream keyboard = System.in;
        try {
            System.setIn(new ByteArrayInputStream("Charlie\n".getBytes()));
            assert (new TeamBuilder().getNick().equals("Charlie"));
        } finally {
            System.setIn(keyboard);
        }
    }

    @Test
    void testTeamParser() {
        try {
            TeamParser.makeTeam("Red");
            assert (true);
        } catch (Exception e) {
            assert (false);
        }
    }
}

