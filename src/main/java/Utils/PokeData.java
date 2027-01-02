package Utils;

import GSONClasses.Move.Move;
import GSONClasses.Pokemon.Pokemon;
import com.google.gson.Gson;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;

/**
 * Looks up Pokemon and moves by ID or name. Each one is downloaded from PokeAPI the first time it's
 * needed, then read from disk, so it only needs the internet once.
 */
public class PokeData {
    private final Path folder;
    private final APIParser apiParser;
    private final Gson gson = new Gson();

    public PokeData() {
        this(Paths.get(""), new APIParser());
    }

    public PokeData(Path folder, APIParser apiParser) {
        this.folder = folder;
        this.apiParser = apiParser;
    }

    /**
     * @throws FileNotFoundException if there is no Pokemon with that ID or name
     */
    public Pokemon getPokemon(String idOrName) throws IOException {
        Pokemon pokemon = gson.fromJson(load("PokemonJSONs", idOrName, false), Pokemon.class);
        if (pokemon.hasPastStats()) {
            return pokemon;
        }
        try {
            return gson.fromJson(load("PokemonJSONs", idOrName, true), Pokemon.class);
        } catch (IOException e) {
            // Offline, today's stats will do
            return pokemon;
        }
    }

    /**
     * @throws FileNotFoundException if there is no move with that ID or name
     */
    public Move getMove(String idOrName) throws IOException {
        return gson.fromJson(load("MoveJSONs", idOrName, false), Move.class);
    }

    private String load(String kind, String idOrName, boolean again) throws IOException {
        String key = idOrName.toLowerCase(Locale.ROOT);
        if (!key.matches("[a-z0-9-]+")) {
            throw new FileNotFoundException("Not a valid ID or name: " + idOrName);
        }
        Path file = folder.resolve(kind).resolve(key.matches("[0-9]+") ? "ID" : "NAME").resolve(key + ".json");
        if (!again && Files.exists(file)) {
            return new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
        }
        String json = kind.equals("MoveJSONs") ? apiParser.getAMove(key) : apiParser.getAMonster(key);
        Files.createDirectories(file.getParent());
        Files.write(file, json.getBytes(StandardCharsets.UTF_8));
        return json;
    }
}
