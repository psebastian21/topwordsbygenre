package com.psebastian21.topwordsbygenre.songmetadata;

import com.psebastian21.topwordsbygenre.song.Song;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriBuilder;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SongMetadataRepositoryTest {

    @Mock
    private RestClient.Builder restClientBuilder;

    @Mock
    private RestClient restClient;

    @Mock
    private RestClient.RequestHeadersUriSpec<?> requestHeadersUriSpec;

    @Mock
    private RestClient.RequestHeadersSpec<?> requestHeadersSpec;

    @Mock
    private RestClient.ResponseSpec responseSpec;

    private SongMetadataRepository songMetadataRepository;

    @BeforeEach
    void setUp() {
        when(restClientBuilder.baseUrl("https://musicbrainz.org/ws/2")).thenReturn(restClientBuilder);
        when(restClientBuilder.defaultHeader(eq("User-Agent"), anyString())).thenReturn(restClientBuilder);
        when(restClientBuilder.build()).thenReturn(restClient);
        when(restClient.get()).thenReturn(cast(requestHeadersUriSpec));
        when(requestHeadersUriSpec.uri(anyUriFunction())).thenReturn(cast(requestHeadersSpec));
        when(requestHeadersSpec.accept(MediaType.APPLICATION_JSON)).thenReturn(cast(requestHeadersSpec));
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);

        songMetadataRepository = new SongMetadataRepository(restClientBuilder);
    }

    @Test
    void shouldIncludeValidRecordingWithArtistCredit() {
        when(responseSpec.body(MusicBrainzResponse.class)).thenReturn(new MusicBrainzResponse(List.of(
                new Recording(
                        "1",
                        "Mi Cancion",
                        List.of(new ArtistCredit("Artist A", " feat. "), new ArtistCredit("Artist B", null)),
                        List.of(new Tag("Rock", 1)),
                        null
                )
        )));

        Map<String, Set<Song>> songsByGenre = songMetadataRepository.getSongsMetadataByGenre(Set.of("rock"), 10L);

        assertThat(songsByGenre).containsOnlyKeys("rock");
        assertThat(songsByGenre.get("rock")).containsExactly(
                new Song(new SongMetadata("1", "Mi Cancion", List.of("Artist A", "Artist B"), "Artist A feat. Artist B", "rock"), null)
        );
    }

    @Test
    void shouldIgnoreRecordingWithoutMatchingGenreTag() {
        when(responseSpec.body(MusicBrainzResponse.class)).thenReturn(new MusicBrainzResponse(List.of(
                new Recording(
                        "1",
                        "Mi Cancion",
                        List.of(new ArtistCredit("Artist A", null)),
                        List.of(new Tag("pop", 1)),
                        null
                )
        )));

        Map<String, Set<Song>> songsByGenre = songMetadataRepository.getSongsMetadataByGenre(Set.of("rock"), 10L);

        assertThat(songsByGenre.get("rock")).isEmpty();
    }

    @Test
    void shouldIgnoreRecordingWithExcludedTitle() {
        when(responseSpec.body(MusicBrainzResponse.class)).thenReturn(new MusicBrainzResponse(List.of(
                new Recording(
                        "1",
                        "Last Christmas",
                        List.of(new ArtistCredit("Artist A", null)),
                        List.of(new Tag("rock", 1)),
                        null
                )
        )));

        Map<String, Set<Song>> songsByGenre = songMetadataRepository.getSongsMetadataByGenre(Set.of("rock"), 10L);

        assertThat(songsByGenre.get("rock")).isEmpty();
    }

    @Test
    void shouldIncludeRecordingWhenAtLeastOneReleaseIsRelevant() {
        when(responseSpec.body(MusicBrainzResponse.class)).thenReturn(new MusicBrainzResponse(List.of(
                new Recording(
                        "1",
                        "Mi Cancion",
                        List.of(new ArtistCredit("Artist A", null)),
                        List.of(new Tag("rock", 1)),
                        List.of(
                                new Release("Bootleg Edition", "bootleg", null),
                                new Release("Official Release", "official", new ReleaseGroup("Album", List.of("album")))
                        )
                )
        )));

        Map<String, Set<Song>> songsByGenre = songMetadataRepository.getSongsMetadataByGenre(Set.of("rock"), 10L);

        assertThat(songsByGenre.get("rock")).containsExactly(
                new Song(new SongMetadata("1", "Mi Cancion", List.of("Artist A"), "Artist A", "rock"), null)
        );
    }

    @Test
    void shouldExcludeRecordingWhenAllReleasesAreIrrelevant() {
        when(responseSpec.body(MusicBrainzResponse.class)).thenReturn(new MusicBrainzResponse(List.of(
                new Recording(
                        "1",
                        "Mi Cancion",
                        List.of(new ArtistCredit("Artist A", null)),
                        List.of(new Tag("rock", 1)),
                        List.of(
                                new Release("Christmas Edition", "official", null),
                                new Release("Live Release", "official", new ReleaseGroup("Live Album", List.of("live")))
                        )
                )
        )));

        Map<String, Set<Song>> songsByGenre = songMetadataRepository.getSongsMetadataByGenre(Set.of("rock"), 10L);

        assertThat(songsByGenre.get("rock")).isEmpty();
    }

    @Test
    void shouldIgnoreRecordingWithoutValidArtists() {
        when(responseSpec.body(MusicBrainzResponse.class)).thenReturn(new MusicBrainzResponse(List.of(
                new Recording(
                        "1",
                        "Mi Cancion",
                        List.of(new ArtistCredit("   ", null), new ArtistCredit(null, null)),
                        List.of(new Tag("rock", 1)),
                        null
                )
        )));

        Map<String, Set<Song>> songsByGenre = songMetadataRepository.getSongsMetadataByGenre(Set.of("rock"), 10L);

        assertThat(songsByGenre.get("rock")).isEmpty();
    }

    @Test
    void shouldReturnEmptySetWhenResponseIsNull() {
        when(responseSpec.body(MusicBrainzResponse.class)).thenReturn(null);

        Map<String, Set<Song>> songsByGenre = songMetadataRepository.getSongsMetadataByGenre(Set.of("rock"), 10L);

        assertThat(songsByGenre).containsOnlyKeys("rock");
        assertThat(songsByGenre.get("rock")).isEmpty();
    }

    @Test
    void shouldKeepOnlyUniqueSongs() {
        when(responseSpec.body(MusicBrainzResponse.class)).thenReturn(new MusicBrainzResponse(List.of(
                new Recording(
                        "1",
                        "Mi Cancion",
                        List.of(new ArtistCredit("Artist A", null)),
                        List.of(new Tag("rock", 1)),
                        null
                ),
                new Recording(
                        "2",
                        "Mi Cancion",
                        List.of(new ArtistCredit("Artist A", null)),
                        List.of(new Tag("rock", 1)),
                        null
                )
        )));

        Map<String, Set<Song>> songsByGenre = songMetadataRepository.getSongsMetadataByGenre(Set.of("rock"), 10L);

        assertThat(songsByGenre.get("rock")).containsExactly(
                new Song(new SongMetadata("1", "Mi Cancion", List.of("Artist A"), "Artist A", "rock"), null)
        );
    }

    @SuppressWarnings("unchecked")
    private static <T> T cast(Object value) {
        return (T) value;
    }

    @SuppressWarnings("unchecked")
    private static Function<UriBuilder, URI> anyUriFunction() {
        return (Function<UriBuilder, URI>) ArgumentMatchers.any(Function.class);
    }

}
