package com.psebastian21.topwordsbygenre.wordcounter;

import com.psebastian21.topwordsbygenre.song.Song;
import com.psebastian21.topwordsbygenre.songmetadata.SongMetadata;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import static org.assertj.core.api.Assertions.assertThat;

class WordCounterTest {

    @Test
    void countsNormalizedWordsByGenre() {
        ConcurrentMap<String, ConcurrentMap<String, Integer>> wordsByGenre = new ConcurrentHashMap<>();
        SongMetadata songMetadata = new SongMetadata("1", "Cancion", List.of("Artist"), "Artist", "salsa");
        Song song = new Song(songMetadata, "Cancion, canción!\nNiño; pingüino   niño... amor?");

        new WordCounter(wordsByGenre, song).run();

        assertThat(wordsByGenre.get("salsa"))
                .containsEntry("cancion", 2)
                .containsEntry("niño", 2)
                .containsEntry("pinguino", 1)
                .containsEntry("amor", 1);
    }
}
