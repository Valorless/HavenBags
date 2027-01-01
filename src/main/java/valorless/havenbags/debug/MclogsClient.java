package valorless.havenbags.debug;

import com.google.gson.*;
import org.bukkit.Bukkit;
import valorless.havenbags.Main;

import java.net.URI;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;

/**
 * Minimal client for uploading log content to the mclo.gs API.
 */
public final class MclogsClient {
    private static final URI CREATE_URI = URI.create("https://api.mclo.gs/1/log");
    private static final Gson GSON = new Gson();
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    /**
     * Uploads text content to mclo.gs and resolves with the API JSON response.
     * Never call {@code join()} on the main server thread.
     *
     * @param content full log content to upload
     * @param source source label included in the upload payload
     * @return future resolving to the API response json
     */
    public static CompletableFuture<JsonObject> upload(String content, String source) {
        JsonObject body = new JsonObject();
        body.addProperty("content", content);
        body.addProperty("source", source);

        // Optional metadata
        JsonArray metadata = new JsonArray();
        JsonObject serverVer = new JsonObject();
        serverVer.addProperty("key", "server_version");
        serverVer.addProperty("label", "Server Version");
        serverVer.addProperty("value", Bukkit.getVersion());
        serverVer.addProperty("visible", true);
        metadata.add(serverVer);
        JsonObject pluginVer = new JsonObject();
        pluginVer.addProperty("key", "plugin_version");
        pluginVer.addProperty("label", "Plugin Version");
        pluginVer.addProperty("value", Main.plugin.getDescription().getVersion());
        pluginVer.addProperty("visible", true);
        metadata.add(pluginVer);
        JsonObject utilsVer = new JsonObject();
        utilsVer.addProperty("key", "utils_version");
        utilsVer.addProperty("label", "ValorlessUtils Version");
        utilsVer.addProperty("value", Main.isStandalone() ? "standalone" :
                Bukkit.getPluginManager().getPlugin("ValorlessUtils").getDescription().getVersion());
        utilsVer.addProperty("visible", true);
        metadata.add(utilsVer);
        body.add("metadata", metadata);

        HttpRequest request = HttpRequest.newBuilder(CREATE_URI)
                .timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(GSON.toJson(body), StandardCharsets.UTF_8))
                .build();

        return HTTP.sendAsync(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8))
                .thenApply(res -> JsonParser.parseString(res.body()).getAsJsonObject());
    }
}