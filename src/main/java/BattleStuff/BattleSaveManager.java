package BattleStuff;

import ActionStuff.Move.MoveBase;
import GSONClasses.Deserializers.MoveBaseAdapter;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class BattleSaveManager {
    private static final String SAVE_DIRECTORY = "BattleSaves";

    private static Gson createGson() {
        return new GsonBuilder()
                .registerTypeAdapter(MoveBase.class, new MoveBaseAdapter())
                .setPrettyPrinting()
                .create();
    }

    public static void saveBattle(Battle battle, String fileName) throws IOException {
        File directory = new File(SAVE_DIRECTORY);
        if (!directory.exists() && !directory.mkdirs()) {
            throw new IOException("Could not create save directory.");
        }

        File saveFile = new File(directory, fileName + ".json");
        try (FileWriter fileWriter = new FileWriter(saveFile)) {
            createGson().toJson(BattleState.fromBattle(battle), fileWriter);
        }
    }

    public static Battle loadBattle(String fileName) throws FileNotFoundException {
        File saveFile = new File(SAVE_DIRECTORY, fileName + ".json");
        if (!saveFile.exists()) {
            throw new FileNotFoundException("Save file does not exist: " + saveFile.getPath());
        }

        BattleState battleState = createGson().fromJson(new FileReader(saveFile), BattleState.class);
        if (battleState == null || battleState.getTeamOne() == null || battleState.getTeamTwo() == null) {
            throw new IllegalStateException("Save file is malformed.");
        }
        return Battle.fromState(battleState);
    }
}