package com.psebastian21.topwordsbygenre.song.lyricscache;

import com.psebastian21.topwordsbygenre.song.Song;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class LyricsCache {

    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;

    public Optional<Song> get(String key) {
        String json = redis.opsForValue().get(key);
        if (json == null) {
            return Optional.empty();
        }
        return Optional.of(objectMapper.readValue(json, Song.class));
    }

    public void put(Song song) {
        redis.opsForValue().set(song.getKey(), objectMapper.writeValueAsString(song), Duration.ofDays(30));
    }
}
