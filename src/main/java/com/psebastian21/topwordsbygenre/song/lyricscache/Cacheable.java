package com.psebastian21.topwordsbygenre.song.lyricscache;

import com.fasterxml.jackson.annotation.JsonIgnore;

public interface Cacheable {
    @JsonIgnore
    String getKeyPrefix();
    @JsonIgnore
    String getKeySuffix();
    @JsonIgnore
    default String getKey() {
        return getKeyPrefix() + getKeySuffix();
    }
}
