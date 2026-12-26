package diadlo.ui.Interface.elements.impl;

import com.google.gson.*;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import diadlo.event.render.EventScreen;
import diadlo.managers.impl.dragmanager.Dragging;
import diadlo.ui.Interface.elements.ElementRender;

public final class FuntimeEventsRender implements ElementRender {
    private static final HttpClient CLIENT = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();
    private static final String URL = "https://funtime.me/api/backend/api/v1/events?event-type=all&server-type=";
    private final Dragging dragging;
    private volatile List<Entry> entries = List.of();
    private volatile String status = "Loading...";
    private long nextRequest;
    private record Entry(String server, String type, long deadline) {}

    public FuntimeEventsRender(Dragging dragging) { this.dragging = dragging; dragging.setWidth(180); dragging.setHeight(30); }
    private void refresh() {
        nextRequest = System.currentTimeMillis() + 30000;
        HttpRequest request = HttpRequest.newBuilder(URI.create(URL)).timeout(Duration.ofSeconds(12))
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/134.0.0.0 Safari/537.36")
                .header("Accept", "application/json").header("Referer", "https://funtime.me/events").GET().build();
        CLIENT.sendAsync(request, HttpResponse.BodyHandlers.ofString()).thenAccept(response -> {
            if (response.statusCode() != 200) { status = "API: HTTP " + response.statusCode(); entries = List.of(); return; }
            try {
                JsonArray servers = JsonParser.parseString(response.body()).getAsJsonObject().getAsJsonArray("response");
                List<Entry> result = new ArrayList<>(); long now = System.currentTimeMillis();
                for (JsonElement serverElement : servers) {
                    JsonObject server = serverElement.getAsJsonObject();
                    for (JsonElement eventElement : server.getAsJsonArray("events")) {
                        JsonObject event = eventElement.getAsJsonObject();
                        long seconds = Math.max(0, event.get("time-seconds-left").getAsLong());
                        result.add(new Entry(server.get("server").getAsString(), event.get("event-type").getAsString(), now + seconds * 1000));
                    }
                }
                result.sort(Comparator.comparingLong(Entry::deadline).thenComparing(Entry::server));
                entries = List.copyOf(result); status = result.isEmpty() ? "No events" : "";
            } catch (RuntimeException ex) { entries = List.of(); status = "Invalid API response"; }
        }).exceptionally(ex -> { entries = List.of(); status = "Connection error"; return null; });
    }
    @Override public void render(EventScreen event) {
        long now = System.currentTimeMillis(); if (now >= nextRequest) refresh();
        List<Entry> snapshot = entries; int count = Math.min(snapshot.size(), 10);
        int x = (int) dragging.getX(), y = (int) dragging.getY();
        int height = 17 + Math.max(1, count) * 11; dragging.setHeight(height);
        var ctx = event.drawContext(); diadlo.utils.render.BlurUtil.drawBlurredRoundedRectangle(x, y, 180, height, 3.5F, 0xB9000000, 1);
        ctx.drawText(event.client().textRenderer, "Funtime Events", x + 5, y + 4, 0xFFFFFFFF, true);
        if (count == 0) ctx.drawText(event.client().textRenderer, status, x + 5, y + 17, 0xFFFFAAAA, true);
        for (int i = 0; i < count; i++) {
            Entry entry = snapshot.get(i); long left = Math.max(0, (entry.deadline() - now + 999) / 1000);
            String line = entry.server() + "  " + entry.type() + "  " + String.format(Locale.ROOT, "%02d:%02d", left / 60, left % 60);
            ctx.drawText(event.client().textRenderer, line, x + 5, y + 17 + i * 11, 0xFFFFFFFF, true);
        }
    }
}
