package com.mate.launcher;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class ModrinthApi {

    private static final String API =
        "https://api.modrinth.com/v2";

    private static final String USER_AGENT =
        "revengopb/MateLauncher/1.0.0";

    // Call this method from a background thread.
    public static JSONArray searchProjects(
            String query,
            String projectType,
            int limit
    ) throws Exception {

        String encodedQuery = URLEncoder.encode(
            query == null ? "" : query,
            StandardCharsets.UTF_8.name()
        );

        String facets = "[[\"project_type:"
            + projectType + "\"]]";

        String encodedFacets = URLEncoder.encode(
            facets,
            StandardCharsets.UTF_8.name()
        );

        String endpoint = API
            + "/search?query=" + encodedQuery
            + "&facets=" + encodedFacets
            + "&limit=" + limit
            + "&index=downloads";

        HttpURLConnection connection =
            (HttpURLConnection) new URL(endpoint)
                .openConnection();

        connection.setRequestMethod("GET");
        connection.setConnectTimeout(15000);
        connection.setReadTimeout(15000);
        connection.setRequestProperty(
            "User-Agent", USER_AGENT
        );

        try {
            int responseCode =
                connection.getResponseCode();

            if (responseCode != 200) {
                throw new Exception(
                    "Modrinth API error: " + responseCode
                );
            }

            BufferedReader reader =
                new BufferedReader(
                    new InputStreamReader(
                        connection.getInputStream(),
                        StandardCharsets.UTF_8
                    )
                );

            StringBuilder response =
                new StringBuilder();

            String line;

            while ((line = reader.readLine()) != null) {
                response.append(line);
            }

            reader.close();

            JSONObject result =
                new JSONObject(response.toString());

            return result.getJSONArray("hits");

        } finally {
            connection.disconnect();
        }
    }
}
