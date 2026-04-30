package com.psebastian21.topwordsbygenre.song.lyricscache;

import com.psebastian21.topwordsbygenre.song.Song;
import com.psebastian21.topwordsbygenre.songmetadata.SongMetadata;
import com.redis.testcontainers.RedisContainer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
class LyricsCacheIntegrationTest {

    @Container
    static RedisContainer redis = new RedisContainer("redis:7-alpine")
            .withStartupTimeout(Duration.ofMinutes(2));

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.data.redis.host", redis::getHost);
        registry.add("spring.data.redis.port", () -> redis.getMappedPort(6379));
    }

    @Autowired
    private LyricsCache lyricsCache;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Test
    void shouldStoreAndRetrieveLyricsFromRedis() {
        Song entry = new Song(new SongMetadata("123", "Vivir la vida", null, null, "salsa"), "Voy a reír, voy a bailar");

        lyricsCache.put(entry);

        assertThat(lyricsCache.get(entry.getKey()).orElseThrow().lyrics())
                .contains("Voy a reír, voy a bailar");
    }

    @Test
    void shouldReturnEmptyWhenKeyDoesNotExist() {
        assertThat(lyricsCache.get("lyrics:artist-that-does-not-exist:song-that-does-not-exist"))
                .isEmpty();
    }

    @Test
    void shouldPersistValueUsingExpectedCacheKey() {
        Song entry = new Song(new SongMetadata("123", "Vivir la vida", null, null, "salsa"), "Voy a reír, voy a bailar");

        lyricsCache.put(entry);

        assertThat(lyricsCache.get("song:123").orElseThrow())
                .isEqualTo(entry);
    }
}
