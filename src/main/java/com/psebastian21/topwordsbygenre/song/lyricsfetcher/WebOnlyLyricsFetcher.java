package com.psebastian21.topwordsbygenre.song.lyricsfetcher;

import com.psebastian21.topwordsbygenre.song.Song;
import lombok.RequiredArgsConstructor;
import org.springframework.web.client.RestClient;

import java.util.Optional;
import java.util.concurrent.Semaphore;

@RequiredArgsConstructor
class WebOnlyLyricsFetcher implements LyricsFetcher {

    private final Song song;
    private final RestClient restClient;
    private final Semaphore lyricsOVHSemaphore;
    private final Semaphore lrcLibSemaphore;

    @Override
    public Optional<Song> call() {
        try {
            return tryLRCLib(true)
                    .or(() -> tryLRCLib(false))
                    .or(() -> tryLyricsOVH(true))
                    .or(() -> tryLyricsOVH(false))
                    .map(lyrics -> new Song(song.songMetadata(), lyrics));
        } catch (Exception e) {
            // TODO: Logging
            return Optional.empty();
        }
    }

    private Optional<String> tryLRCLib(boolean useArtistCredit) {
        String artistName = useArtistCredit ? song.songMetadata().getArtistCredit() : song.songMetadata().getArtists().getFirst();
        try {
            lrcLibSemaphore.acquire();
            return Optional.ofNullable(restClient.get()
                            .uri(uriBuilder -> uriBuilder
                                    .scheme("https")
                                    .host("lrclib.net")
                                    .path("/api/get")
                                    .queryParam("artist_name", artistName)
                                    .queryParam("track_name", song.songMetadata().getTitle())
                                    .build()
                            )
                            .retrieve()
                            .toEntity(LRCLibResponse.class)
                            .getBody()
                    )
                    .map(LRCLibResponse::plainLyrics);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return Optional.empty();
        } finally {
            lrcLibSemaphore.release();
        }
    }

    private Optional<String> tryLyricsOVH(boolean useArtistCredit) {
        try {
            lyricsOVHSemaphore.acquire();
            String artistName = useArtistCredit ? song.songMetadata().getArtistCredit() : song.songMetadata().getArtists().getFirst();
            return Optional.ofNullable(restClient.get()
                            .uri(uriBuilder -> uriBuilder
                                    .scheme("https")
                                    .host("api.lyrics.ovh")
                                    .path("/v1/{artist_name}/{track_name}")
                                    .build(artistName, song.songMetadata().getTitle())
                            )
                            .retrieve()
                            .toEntity(LyricsOVHResponse.class)
                            .getBody()
                    )
                    .map(LyricsOVHResponse::lyrics);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return Optional.empty();
        } finally {
            lyricsOVHSemaphore.release();
        }
    }
}
