package com.psebastian21.topwordsbygenre.song.lyricsfetcher;

import com.psebastian21.topwordsbygenre.song.Song;
import com.psebastian21.topwordsbygenre.songmetadata.SongMetadata;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.concurrent.Semaphore;

@Component
public class LyricsFetcherFactory {

    private final RestClient restClient;
    private final Semaphore lyricsOVHSemaphore;
    private final Semaphore lrcLibSemaphore;

    public LyricsFetcherFactory(RestClient.Builder restClient) {
        this.restClient = restClient.build();
        this.lyricsOVHSemaphore = new Semaphore(5);
        this.lrcLibSemaphore = new Semaphore(5);
    }

    public LyricsFetcher create(Song song) {
        return new WebOnlyLyricsFetcher(song, restClient, lyricsOVHSemaphore, lrcLibSemaphore);
    }
}