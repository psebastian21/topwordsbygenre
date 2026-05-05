package com.psebastian21.topwordsbygenre.song.lyricsfetcher;

import com.psebastian21.topwordsbygenre.song.Song;
import com.psebastian21.topwordsbygenre.song.lyricscache.LyricsCache;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.concurrent.Semaphore;

@Component
public class LyricsFetcherFactory {

    private final RestClient restClient;
    private final Semaphore lyricsOVHSemaphore;
    private final Semaphore lrcLibSemaphore;
    private final LyricsCache lyricsCache;

    public LyricsFetcherFactory(RestClient.Builder restClient, LyricsCache lyricsCache) {
        this.restClient = restClient.build();
        this.lyricsOVHSemaphore = new Semaphore(5);
        this.lrcLibSemaphore = new Semaphore(5);
        this.lyricsCache = lyricsCache;
    }

    public LyricsFetcher create(Song song) {
        return new CacheFirstLyricsFetcher(
                new WebOnlyLyricsFetcher(song, restClient, lyricsOVHSemaphore, lrcLibSemaphore),
                lyricsCache,
                song
        );
    }
}