package com.psebastian21.topwordsbygenre.wordcounter;

import com.psebastian21.topwordsbygenre.song.Song;
import lombok.RequiredArgsConstructor;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.regex.Pattern;

@RequiredArgsConstructor
public class WordCounter implements Runnable {

    private static final Pattern DIACRITICS = Pattern.compile("\\p{M}+");
    private static final Pattern NON_LETTER_OR_DIGIT = Pattern.compile("[^\\p{IsAlphabetic}\\p{IsDigit}]+");
    private static final Pattern WHITESPACE = Pattern.compile("\\s+");

    private final ConcurrentMap<String, ConcurrentMap<String, Integer>> wordsByGenre;
    private final Song song;

    @Override
    public void run() {
        String genre = song.songMetadata().getGenre();
        ConcurrentMap<String, Integer> words = wordsByGenre.computeIfAbsent(genre, ignored -> new ConcurrentHashMap<>());

        Arrays.stream(wordsFrom(song.lyrics()))
                .filter(word -> !word.isBlank())
                .forEach(word -> words.merge(word, 1, Integer::sum));
    }

    private String[] wordsFrom(String lyrics) {
        String normalizedLyrics = Normalizer.normalize(lyrics, Normalizer.Form.NFD)
                .replace("n\u0303", "ñ")
                .replace("N\u0303", "Ñ");
        String plainLyrics = DIACRITICS.matcher(normalizedLyrics).replaceAll("");
        String cleanedLyrics = NON_LETTER_OR_DIGIT.matcher(plainLyrics).replaceAll(" ");
        return WHITESPACE.split(cleanedLyrics.trim().toLowerCase(Locale.ROOT));
    }
}
