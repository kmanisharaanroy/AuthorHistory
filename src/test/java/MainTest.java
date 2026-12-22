import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MainTest {

    private HttpServer server;
    private final Map<String, StubResponse> responses = new HashMap<>();
    private String apiBaseUrl;

    @BeforeEach
    void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/api/", exchange -> {
            StubResponse response = responses.get(exchange.getRequestURI().getPath());
            if (response == null) {
                response = new StubResponse(404, "{}");
            }

            byte[] body = response.body().getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(response.status(), body.length);
            try (var output = exchange.getResponseBody()) {
                output.write(body);
            }
        });
        server.start();
        apiBaseUrl = "http://localhost:" + server.getAddress().getPort() + "/api";
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    @Test
    void includesAuthorAboutAndArticleTitle() {
        responses.put("/api/article_users",
                new StubResponse(200, "{\"data\":[{\"about\":\"Author bio\"}]}"));
        responses.put("/api/articles",
                new StubResponse(200, "{\"total_pages\":1,\"data\":[{\"title\":\"Article title\"}]}"));

        assertEquals(
                List.of("Author bio", "Article title"),
                Main.getAuthorHistory("test-author", HttpClient.newHttpClient(), apiBaseUrl)
        );
    }

    @Test
    void ignoresNullAuthorAbout() {
        responses.put("/api/article_users",
                new StubResponse(200, "{\"data\":[{\"about\":null}]}"));
        responses.put("/api/articles",
                new StubResponse(200, "{\"total_pages\":1,\"data\":[]}"));

        assertEquals(
                List.of(),
                Main.getAuthorHistory("test-author", HttpClient.newHttpClient(), apiBaseUrl)
        );
    }

    @Test
    void usesStoryTitleWhenArticleTitleIsEmpty() {
        responses.put("/api/article_users",
                new StubResponse(200, "{\"data\":[]}"));
        responses.put("/api/articles",
                new StubResponse(200, "{\"total_pages\":1,\"data\":[{\"title\":\"\",\"story_title\":\"Story title\"}]}"));

        assertEquals(
                List.of("Story title"),
                Main.getAuthorHistory("test-author", HttpClient.newHttpClient(), apiBaseUrl)
        );
    }

    @Test
    void reportsNon200ApiResponse() {
        responses.put("/api/article_users",
                new StubResponse(503, "{\"error\":\"unavailable\"}"));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> Main.getAuthorHistory("test-author", HttpClient.newHttpClient(), apiBaseUrl)
        );

        assertTrue(exception.getCause() instanceof IOException);
        assertEquals("API returned HTTP status: 503", exception.getCause().getMessage());
    }

    private record StubResponse(int status, String body) {
    }
}
