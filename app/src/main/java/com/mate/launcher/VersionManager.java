
package com.mate.launcher;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class VersionManager {

    private static final String VERSION_MANIFEST =
        "https://piston-meta.mojang.com/mc/game/version_manifest_v2.json";

    public static List<String> getSupportedVersions() throws Exception {

        List<String> supportedVersions = new ArrayList<>();

        URL url = new URL(VERSION_MANIFEST);
        HttpURLConnection connection =
            (HttpURLConnection) url.openConnection();

        connection.setRequestMethod("GET");
        connection.setConnectTimeout(15000);
        connection.setReadTimeout(15000);

        try {
            BufferedReader reader = new BufferedReader(
                new InputStreamReader(connection.getInputStream())
            );

            StringBuilder response = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                response.append(line);
            }

            reader.close();

            JSONObject manifest =
                new JSONObject(response.toString());

            JSONArray versions = manifest.getJSONArray("versions");

            for (int i = 0; i < versions.length(); i++) {

                JSONObject version = versions.getJSONObject(i);

                String id = version.getString("id");
                String type = version.getString("type");

                if (!type.equals("release")) {
                    continue;
                }

                if (id.matches("1\\.21(\\.\\d+)?")
                    || id.matches("1\\.20\\.\\d+")) {

                    supportedVersions.add(id);
                }
            }

        } finally {
            connection.disconnect();
        }

        return supportedVersions;
    }
}
