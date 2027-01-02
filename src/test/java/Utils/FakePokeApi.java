package Utils;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** A tiny local stand-in for PokeAPI, so the tests don't need the internet. */
public class FakePokeApi implements AutoCloseable {
    public final List<String> requests = new ArrayList<>();
    private final Map<String, String> answers = new HashMap<>();
    private final HttpServer server;

    public FakePokeApi() throws IOException {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/", exchange -> {
            String path = exchange.getRequestURI().getPath();
            requests.add(path);
            String answer = answers.get(path);
            byte[] body = (answer == null ? "Not Found" : answer).getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(answer == null ? 404 : 200, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        server.start();

        pokemon(4, "charmander", "39,52,43,60,50,65", "fire");
        pokemon(6, "charizard", "78,84,78,109,85,100", "fire", "flying");
        pokemon(7, "squirtle", "44,48,65,50,64,43", "water");
        pokemon(81, "magnemite", "25,35,70,95,55,45", "electric", "steel");
        move("flamethrower", "damage+ailment", "fire", "90", "100");
        move("ember", "damage-ailment", "fire", "40", "100");
        move("swift", "damage", "normal", "60", "null");
        move("quick-attack", "damage", "normal", "40", "100", 1);
        put("/pokemon/chansey", "{\"id\":113,\"name\":\"chansey\",\"stats\":[{\"base_stat\":250},{\"base_stat\":5},{\"base_stat\":5},"
                + "{\"base_stat\":35},{\"base_stat\":105},{\"base_stat\":50}],\"types\":[{\"type\":{\"name\":\"normal\"}}],"
                + "\"past_stats\":[{\"generation\":{\"name\":\"generation-i\"},\"stats\":[{\"base_stat\":105,\"stat\":{\"name\":\"special\"}}]}]}");
        put("/move/bite", fullMove("bite", "damage", "dark", 60, 100, "selected-pokemon", "",
                "{\"type\":{\"name\":\"normal\"}}", "\"flinch_chance\":30"));
        put("/move/blizzard", fullMove("blizzard", "damage-ailment", "ice", 110, 70, "all-opponents", "",
                "{\"accuracy\":90,\"power\":null},{\"accuracy\":null,\"power\":120}", "\"ailment\":{\"name\":\"freeze\"},\"ailment_chance\":10"));
        put("/move/thunder-wave", fullMove("thunder-wave", "ailment", "electric", 0, 90, "selected-pokemon", "",
                "{\"accuracy\":100}", "\"ailment\":{\"name\":\"paralysis\"}"));
        put("/move/swords-dance", fullMove("swords-dance", "net-good-stats", "normal", 0, 0, "user", change("attack", 2), "", "\"drain\":0"));
        put("/move/tail-whip", fullMove("tail-whip", "net-good-stats", "normal", 0, 100, "all-opponents", change("defense", -1), "", "\"drain\":0"));
        put("/move/double-team", fullMove("double-team", "net-good-stats", "normal", 0, 0, "user", change("evasion", 1), "", "\"drain\":0"));
        put("/move/recover", fullMove("recover", "heal", "normal", 0, 0, "user", "", "{\"pp\":20}", "\"healing\":50"));
        put("/move/double-edge", fullMove("double-edge", "damage", "normal", 120, 100, "selected-pokemon", "", "{\"power\":100}", "\"drain\":-33"));
        move("growl", "net-good-stats", "normal", "null", "100");
    }

    public APIParser parser() {
        return new APIParser("http://" + server.getAddress().getHostString() + ":" + server.getAddress().getPort() + "/");
    }

    private void pokemon(int id, String name, String stats, String... types) {
        List<String> statList = new ArrayList<>();
        for (String stat : stats.split(",")) {
            statList.add("{\"base_stat\":" + stat + "}");
        }
        List<String> typeList = new ArrayList<>();
        for (String type : types) {
            typeList.add("{\"type\":{\"name\":\"" + type + "\"}}");
        }
        String json = "{\"id\":" + id + ",\"name\":\"" + name + "\",\"stats\":[" + String.join(",", statList)
                + "],\"types\":[" + String.join(",", typeList) + "],\"past_stats\":[]}";
        answers.put("/pokemon/" + id, json);
        answers.put("/pokemon/" + name, json);
    }

    private void move(String name, String category, String type, String power, String accuracy) {
        move(name, category, type, power, accuracy, 0);
    }

    private void move(String name, String category, String type, String power, String accuracy, int priority) {
        answers.put("/move/" + name, "{\"name\":\"" + name + "\",\"pp\":15,\"power\":" + power + ",\"accuracy\":"
                + accuracy + ",\"priority\":" + priority + ",\"type\":{\"name\":\"" + type + "\"},\"meta\":{\"category\":{\"name\":\"" + category + "\"}}}");
    }

    private void put(String path, String json) {
        answers.put(path, json);
    }

    private static String change(String stat, int by) {
        return "{\"change\":" + by + ",\"stat\":{\"name\":\"" + stat + "\"}}";
    }

    private static String fullMove(String name, String category, String type, int power, int accuracy, String target,
                                   String statChanges, String pastValues, String meta) {
        return "{\"name\":\"" + name + "\",\"pp\":5,\"power\":" + power + ",\"accuracy\":" + accuracy
                + ",\"type\":{\"name\":\"" + type + "\"},\"target\":{\"name\":\"" + target + "\"},\"stat_changes\":[" + statChanges
                + "],\"past_values\":[" + pastValues + "],\"meta\":{\"category\":{\"name\":\"" + category + "\"}," + meta + "}}";
    }

    @Override
    public void close() {
        server.stop(0);
    }
}
