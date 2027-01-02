package TeamStuff;

import ActionStuff.Move.MoveBase;
import BattleStuff.Team;
import GSONClasses.Deserializers.MoveBaseAdapter;
import MonsterStuff.Monster;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.util.Arrays;
import java.util.stream.Collectors;

// Takes in and creates a new team from a File

public class TeamParser {
    private static final String TEAM_DIRECTORY = "Teams";

    static File teamFile(String trainerName) {
        return new File(TEAM_DIRECTORY, trainerName + ".json");
    }

    /** The names of the saved teams, such as "Blue, Red". */
    public static String savedTeams() {
        String[] files = new File(TEAM_DIRECTORY).list((dir, name) -> name.endsWith(".json"));
        if (files == null || files.length == 0) {
            return "none yet";
        }
        return Arrays.stream(files)
                .map(name -> name.substring(0, name.length() - ".json".length()))
                .sorted()
                .collect(Collectors.joining(", "));
    }

    public static Team makeTeam(String trainerName) throws FileNotFoundException {
        Gson gson = new GsonBuilder().registerTypeAdapter(MoveBase.class, new MoveBaseAdapter())
                .create();
        Team team = gson.fromJson(new FileReader(teamFile(trainerName)),Team.class);
        for (Monster monster : team.getTeamList()) {
            for (MoveBase moveBase : monster.getMovesList()) {
                moveBase.refillPP();
            }
        }
        return team;

    }

    static void saveTeam(Team team) {

    }
}
