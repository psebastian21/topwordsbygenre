package com.psebastian21.topwordsbygenre.song;

import com.psebastian21.topwordsbygenre.song.lyricscache.Cacheable;
import com.psebastian21.topwordsbygenre.songmetadata.SongMetadata;

public record Song(SongMetadata songMetadata, String lyrics) implements Cacheable {

    private static final String KEY_PREFIX = "song:";

    @Override
    public String getKeyPrefix() {
        return KEY_PREFIX;
    }

    @Override
    public String getKeySuffix() {
        return songMetadata().getSongId();
    }
}
