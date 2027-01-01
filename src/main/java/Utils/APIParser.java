package Utils;

import GSONClasses.Move.Move;
import GSONClasses.Pokemon.Pokemon;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.FileNotFoundException;
import java.io.IOException;


public class APIParser {
    private static final String POKE_API = "https://pokeapi.co/api/v2/";

    private final String baseUrl;
    OkHttpClient client = new OkHttpClient();
    GsonBuilder builder = new GsonBuilder()
            .setPrettyPrinting();
    Gson gson = builder.create();

    public APIParser() {
        // -Dpokeapi.url points the game at another copy of the API
        this(System.getProperty("pokeapi.url", POKE_API));
    }

    public APIParser(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getAMonster(String mon) throws IOException {
        return gson.toJson(gson.fromJson(fetch("pokemon/" + mon), Pokemon.class));
    }

    public String getAMove(String move) throws IOException {
        return gson.toJson(gson.fromJson(fetch("move/" + move), Move.class));
    }

    private String fetch(String path) throws IOException {
        Request request = new Request.Builder()
                .url(baseUrl + path)
                .build();
        try (Response response = client.newCall(request).execute()) {
            if (response.code() == 404) {
                throw new FileNotFoundException("PokeAPI has no " + path);
            }
            if (!response.isSuccessful() || response.body() == null) {
                throw new IOException("PokeAPI answered with status " + response.code());
            }
            return response.body().string();
        }
    }
}
