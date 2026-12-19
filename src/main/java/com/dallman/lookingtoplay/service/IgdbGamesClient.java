package com.dallman.lookingtoplay.service;

import com.dallman.lookingtoplay.dto.IgdbGame;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Shapes title-specific queries and maps provider results into the application's catalogue format. */
@Service
public class IgdbGamesClient {

    private final IgdbApiClient igdbApiClient;

    public IgdbGamesClient(IgdbApiClient igdbApiClient) {
        this.igdbApiClient = igdbApiClient;
    }

    /** Finds external entries matching text entered by a visitor. */
    public List<IgdbGame> searchGameName(String gameName) {

        String bodyParms = String.format("search \"%s\"; fields name, summary, platforms, cover, first_release_date, status, total_rating, url, game_type;",
                gameName.replace("\"", "\\\""));

        return igdbApiClient.post("/games", bodyParms, new ParameterizedTypeReference<List<IgdbGame>>() {});
    }

    /** Retrieves the full importable record associated with one provider identifier. */
    public IgdbGame findById(int id) {

        String bodyParms = String.format("fields name, summary, platforms, cover, first_release_date, status, total_rating, url, game_type; " +
                "where id = %d;", id);

        List<IgdbGame> response = igdbApiClient.post("/games", bodyParms,
                new ParameterizedTypeReference<List<IgdbGame>>() {});

        return response.isEmpty() ? null : response.getFirst();
    }

    private String formatReleaseDate(Long unixTimestamp) {
        if (unixTimestamp == null || unixTimestamp == 0) {
            return "Unknown";
        }
        return Instant.ofEpochSecond(unixTimestamp).atZone(ZoneId.systemDefault())
                .format(DateTimeFormatter.ISO_LOCAL_DATE);
    }
}
