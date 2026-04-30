package com.psebastian21.topwordsbygenre.songmetadata;

import com.psebastian21.topwordsbygenre.song.Song;
import tools.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.web.client.RestClient;

import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@SpringJUnitConfig(classes = SongMetadataRepositoryIntegrationTest.TestConfig.class)
class SongMetadataRepositoryIntegrationTest {

    @Configuration
    static class TestConfig {

        @Bean
        RestClient.Builder restClientBuilder() {
            return RestClient.builder();
        }

        @Bean
        SongMetadataRepository songRepository(RestClient.Builder restClientBuilder) {
            return new SongMetadataRepository(restClientBuilder);
        }

        @Bean
        ObjectMapper objectMapper() {
            return new ObjectMapper();
        }
    }

    @Resource
    private SongMetadataRepository songMetadataRepository;

    @Resource
    private ObjectMapper objectMapper;

    @Test
    void shouldFetchSongsFromRealEndpointForSalsaAndReggaeton() {
        Map<String, Set<Song>> songsByGenre = songMetadataRepository.getSongsMetadataByGenre(Set.of("salsa", "reggaeton"), 10L);

        assertThat(songsByGenre).containsKeys("salsa", "reggaeton");
        assertThat(songsByGenre.get("salsa")).isNotEmpty();
        assertThat(songsByGenre.get("reggaeton")).isNotEmpty();

        System.out.println(objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(songsByGenre));
    }
}
