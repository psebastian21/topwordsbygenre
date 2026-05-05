package com.psebastian21.topwordsbygenre.wordcounter;

import com.psebastian21.topwordsbygenre.song.Song;
import com.psebastian21.topwordsbygenre.song.SongRepository;
import com.psebastian21.topwordsbygenre.songmetadata.SongMetadata;
import com.psebastian21.topwordsbygenre.songmetadata.SongMetadataRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WordCounterServiceTest {

    @Mock
    private SongMetadataRepository songMetadataRepository;

    @Mock
    private SongRepository songRepository;

    private WordCounterService wordCounterService;

    @BeforeEach
    void setUp() {
        wordCounterService = new WordCounterService(songMetadataRepository, songRepository);
    }

    @Test
    void countsWordsByGenreSequentially() {
        Set<String> genres = Set.of("salsa", "rock");
        Map<String, Set<Song>> songsMetadataByGenre = Map.of(
                "salsa", Set.of(song("1", "salsa", null)),
                "rock", Set.of(song("2", "rock", null))
        );
        Map<String, Set<Song>> songsByGenre = Map.of(
                "salsa", Set.of(
                        song("1", "salsa", "Amor, amor!\nNiño canción"),
                        song("2", "salsa", "Canción niño")
                ),
                "rock", Set.of(song("3", "rock", "Rock rock canción"))
        );
        when(songMetadataRepository.getSongsMetadataByGenre(genres, 10)).thenReturn(songsMetadataByGenre);
        when(songRepository.getSongsByGenre(songsMetadataByGenre)).thenReturn(songsByGenre);

        Map<String, Map<String, Integer>> wordsByGenre = wordCounterService.countWordsByGenre(genres, 10, false);

        assertThat(wordsByGenre).containsOnlyKeys("salsa", "rock");
        assertThat(wordsByGenre.get("salsa"))
                .containsEntry("amor", 2)
                .containsEntry("niño", 2)
                .containsEntry("cancion", 2);
        assertThat(wordsByGenre.get("rock"))
                .containsEntry("rock", 2)
                .containsEntry("cancion", 1);
        verify(songMetadataRepository).getSongsMetadataByGenre(genres, 10);
        verify(songRepository).getSongsByGenre(songsMetadataByGenre);
    }

    @Test
    void countsWordsByGenreConcurrently() {
        Set<String> genres = Set.of("salsa");
        Map<String, Set<Song>> songsMetadataByGenre = Map.of("salsa", Set.of(song("1", "salsa", null)));
        Map<String, Set<Song>> songsByGenre = Map.of(
                "salsa", Set.of(
                        song("1", "salsa", "Vida vida"),
                        song("2", "salsa", "vida corazón")
                )
        );
        when(songMetadataRepository.getSongsMetadataByGenre(genres, 5)).thenReturn(songsMetadataByGenre);
        when(songRepository.getSongsByGenre(songsMetadataByGenre)).thenReturn(songsByGenre);

        Map<String, Map<String, Integer>> wordsByGenre = wordCounterService.countWordsByGenre(genres, 5, true);

        assertThat(wordsByGenre.get("salsa"))
                .containsEntry("vida", 3)
                .containsEntry("corazon", 1);
    }

    @Test
    void returnsImmutableResult() {
        Set<String> genres = Set.of("salsa");
        Map<String, Set<Song>> songsMetadataByGenre = Map.of("salsa", Set.of(song("1", "salsa", null)));
        Map<String, Set<Song>> songsByGenre = Map.of("salsa", Set.of(song("1", "salsa", "amor")));
        when(songMetadataRepository.getSongsMetadataByGenre(genres, 1)).thenReturn(songsMetadataByGenre);
        when(songRepository.getSongsByGenre(songsMetadataByGenre)).thenReturn(songsByGenre);

        Map<String, Map<String, Integer>> wordsByGenre = wordCounterService.countWordsByGenre(genres, 1, false);

        assertThatThrownBy(() -> wordsByGenre.put("rock", Map.of()))
                .isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> wordsByGenre.get("salsa").put("vida", 1))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    private Song song(String id, String genre, String lyrics) {
        SongMetadata songMetadata = new SongMetadata(id, "Cancion " + id, List.of("Artist"), "Artist", genre);
        return new Song(songMetadata, lyrics);
    }
}
