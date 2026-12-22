import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java .net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class Main {

    private static final String API_BASE_URL = "https://jsonmock.hackerrank.com/api";
    private static final HttpClient HTTP_CLIENT =
            HttpClient.newHttpClient();

    public static List<String> getAuthorHistory(String author){
        return getAuthorHistory(author, HTTP_CLIENT, API_BASE_URL);
    }

    static List<String> getAuthorHistory(String author, HttpClient httpClient, String apiBaseUrl){

        List<String> history = new ArrayList<>();

        String encodedAuthor =
                URLEncoder.encode(author, StandardCharsets.UTF_8);

        try {

            String authorUrl = apiBaseUrl + "/article_users?username=" + encodedAuthor;

            JsonObject authorResponse = getJsonResponse(authorUrl, httpClient);

            JsonArray authorData = authorResponse.getAsJsonArray("data");

            if (authorData != null && !authorData.isEmpty()) {

                JsonObject authorObject = authorData.get(0).getAsJsonObject();

                String about = getNonEmptyString(authorObject, "about");

                if (about != null) {
                    history.add(about);
                }
            }
            String articlesUrl = apiBaseUrl + "/articles?author=" + encodedAuthor + "&page=1";

            JsonObject firstPage = getJsonResponse(articlesUrl, httpClient);

            int totalPages = firstPage.get("total_pages").getAsInt();

            for (int page = 1; page <= totalPages; page++) {

                JsonObject pageResponse;

                if (page == 1) {
                    pageResponse = firstPage;
                } else {

                    String pageUrl = apiBaseUrl + "/articles?author=" + encodedAuthor + "&page=" + page;
                    pageResponse = getJsonResponse(pageUrl, httpClient);
                }
                JsonArray articles = pageResponse.getAsJsonArray("data");
                if (articles == null) {
                    continue;
                }

                for (JsonElement element : articles) {

                    JsonObject article = element.getAsJsonObject();

                    String title = getNonEmptyString(article, "title");

                    if (title == null) {
                        title = getNonEmptyString(article, "story_title");
                    }
                    if (title != null) {
                        history.add(title);
                    }
                }
            }
        } catch (IOException e) {

            throw new RuntimeException("Failed to communicate with the API", e);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("API request was interrupted", e);
        }
        return history;
    }

    private static JsonObject getJsonResponse(String url, HttpClient httpClient) throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(
                request, HttpResponse.BodyHandlers.ofString()
        );
        if (response.statusCode() != 200) {
            throw new IOException("API returned HTTP status: " + response.statusCode());
        }
        return JsonParser.parseString(response.body()).getAsJsonObject();
    }

    private static String getNonEmptyString(JsonObject object, String fieldName) {

        JsonElement element = object.get(fieldName);

        if(element == null || element.isJsonNull()) {
            return null;
        }

        String value = element.getAsString();

        if(value.isBlank()) {
            return null;
        }
        return value;
    }

    public static void main(String[] args){

        String author = args.length > 0 ? args[0] : "olalonde";

        List<String> history = getAuthorHistory(author);

        System.out.println("Author History:");

        for (String item : history) {
            System.out.println(item);
        }
        }

}