package com.psebastian21.topwordsbygenre.songmetadata;

import com.psebastian21.topwordsbygenre.song.Song;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Repository;
import org.springframework.web.client.RestClient;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Repository
public class SongMetadataRepository {

    private static final String USER_AGENT = "TopWordsByGenre/1.0 (https://github.com/psebastian21/topwordsbygenre)";
    private static final Set<String> EXCLUDED_TITLE_TERMS = Set.of(
            "christmas",
            "navidad",
            "winter wonderland",
            "jingle bells",
            "oh tannenbaum",
            "frosty the snowman",
            "last christmas",
            "santa claus",
            "remix",
            "karaoke",
            "instrumental"
    );
    private static final Set<String> EXCLUDED_RELEASE_TITLE_TERMS = Set.of(
            "christmas",
            "navidad",
            "xmas"
    );
    private static final Set<String> EXCLUDED_RELEASE_STATUSES = Set.of(
            "bootleg",
            "promotion"
    );
    private static final Set<String> EXCLUDED_SECONDARY_TYPES = Set.of(
            "compilation",
            "live"
    );

    private final RestClient restClient;

    public SongMetadataRepository(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder
                .baseUrl("https://musicbrainz.org/ws/2")
                .defaultHeader("User-Agent", USER_AGENT)
                .build();
    }

    public Map<String, Set<Song>> getSongsMetadataByGenre(@NotEmpty Set<String> genres, @NotNull Integer limit) {
        Map<String, Set<Song>> songsByGenre = new LinkedHashMap<>();

        for (String genre : genres) {
            MusicBrainzResponse response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/recording")
                            .queryParam("query", "tag:" + genre)
                            .queryParam("fmt", "json")
                            .queryParam("limit", limit)
                            .build())
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(MusicBrainzResponse.class);

            Set<Song> songs = new LinkedHashSet<>();
            if (response != null && response.recordings() != null) {
                for (Recording recording : response.recordings()) {
                    if (!isRelevantRecording(recording, genre)) {
                        continue;
                    }

                    List<ArtistCredit> artistCredits = recording.artistCredit();
                    List<String> artists = artistCredits == null
                            ? List.of()
                            : artistCredits.stream()
                            .map(ArtistCredit::name)
                            .filter(name -> name != null && !name.isBlank())
                            .toList();

                    if (artists.isEmpty()) {
                        continue;
                    }

                    String artistCredit = artistCredits.stream()
                    .map(artist -> {
                        String name = artist.name() == null ? "" : artist.name();
                        String joinPhrase = artist.joinphrase() == null ? "" : artist.joinphrase();
                        return name + joinPhrase;
                    })
                    .reduce("", String::concat)
                    .trim();

                    if (artistCredit.isBlank()) {
                        continue;
                    }

                    songs.add(new Song(new SongMetadata(recording.id(), recording.title(), artists, artistCredit, genre), null));
                }
            }

            songsByGenre.put(genre, songs);
        }

        return songsByGenre;
    }

    private boolean isRelevantRecording(Recording recording, String genre) {
        if (recording == null || recording.id() == null || recording.title() == null) {
            return false;
        }

        if (!hasGenreTag(recording, genre)) {
            return false;
        }

        if (containsExcludedTitleTerm(recording.title())) {
            return false;
        }

        return recording.releases() == null
                || recording.releases().isEmpty()
                || recording.releases().stream().anyMatch(this::isRelevantRelease);
    }

    private boolean hasGenreTag(Recording recording, String genre) {
        if (recording.tags() == null || recording.tags().isEmpty()) {
            return false;
        }

        String normalizedGenre = normalize(genre);
        return recording.tags().stream()
                .filter(tag -> tag.name() != null)
                .anyMatch(tag -> normalize(tag.name()).equals(normalizedGenre));
    }

    private boolean isRelevantRelease(Release release) {
        if (release == null) {
            return false;
        }

        if (containsExcludedReleaseTitleTerm(release.title())) {
            return false;
        }

        if (release.status() != null && EXCLUDED_RELEASE_STATUSES.contains(normalize(release.status()))) {
            return false;
        }

        ReleaseGroup releaseGroup = release.releaseGroup();
        if (releaseGroup == null) {
            return true;
        }

        if (containsExcludedReleaseTitleTerm(releaseGroup.title())) {
            return false;
        }

        List<String> secondaryTypes = releaseGroup.secondaryTypes();
        return secondaryTypes == null || secondaryTypes.stream()
                .map(this::normalize)
                .noneMatch(EXCLUDED_SECONDARY_TYPES::contains);
    }

    private boolean containsExcludedTitleTerm(String value) {
        String normalized = normalize(value);
        return EXCLUDED_TITLE_TERMS.stream().anyMatch(normalized::contains);
    }

    private boolean containsExcludedReleaseTitleTerm(String value) {
        String normalized = normalize(value);
        return EXCLUDED_RELEASE_TITLE_TERMS.stream().anyMatch(normalized::contains);
    }

    private String normalize(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT);
    }
}
