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
                + "],\"types\":[" + String.join(",", typeList) + "]}";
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

    @Override
    public void close() {
        server.stop(0);
    }
}
