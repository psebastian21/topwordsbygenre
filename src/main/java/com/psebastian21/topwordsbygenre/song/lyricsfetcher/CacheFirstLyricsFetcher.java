package com.psebastian21.topwordsbygenre.song.lyricsfetcher;

import com.psebastian21.topwordsbygenre.song.Song;
import com.psebastian21.topwordsbygenre.song.lyricscache.LyricsCache;
import lombok.RequiredArgsConstructor;

import java.util.Optional;

@RequiredArgsConstructor
public class CacheFirstLyricsFetcher implements LyricsFetcher {

    private final LyricsFetcher delegate;
    private final LyricsCache cache;
    private final Song song;

    @Override
    public Optional<Song> call() throws Exception {
        String key = song.getKey();

        Optional<Song> cached = cache.get(key);
        if (cached.isPresent()) {
            return cached;
        }

        Optional<Song> result = delegate.call();

        result.ifPresent(cache::put);

        return result;
    }
}