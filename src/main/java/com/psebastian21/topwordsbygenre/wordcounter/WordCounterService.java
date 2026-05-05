package com.psebastian21.topwordsbygenre.wordcounter;

import com.psebastian21.topwordsbygenre.song.Song;
import com.psebastian21.topwordsbygenre.song.SongRepository;
import com.psebastian21.topwordsbygenre.songmetadata.SongMetadataRepository;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WordCounterService {

    private final SongMetadataRepository songMetadataRepository;
    private final SongRepository songRepository;

    public Map<String, Map<String, Integer>> countWordsByGenre(@NotEmpty Set<String> genres, @NotNull Integer limit, @NotNull Boolean multithreaded) {
        Map<String, Set<Song>> songsByGenreNoLyrics = songMetadataRepository.getSongsMetadataByGenre(genres, limit);
        Map<String, Set<Song>> songsByGenre = songRepository.getSongsByGenre(songsByGenreNoLyrics);
        ConcurrentMap<String, ConcurrentMap<String, Integer>> wordsByGenre = new ConcurrentHashMap<>();

        List<Song> songs = songsByGenre.values().stream()
                .flatMap(Set::stream)
                .toList();

        if (multithreaded) {
            runConcurrently(wordsByGenre, songs);
        } else {
            songs.forEach(song -> new WordCounter(wordsByGenre, song).run());
        }

        return immutableCopy(wordsByGenre);
    }

    private void runConcurrently(ConcurrentMap<String, ConcurrentMap<String, Integer>> wordsByGenre, List<Song> songs) {
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            var futures = songs.stream()
                    .map(song -> new WordCounter(wordsByGenre, song))
                    .map(executor::submit)
                    .toList();

            for (Future<?> future : futures) {
                future.get();
            }
        } catch (ExecutionException e) {
            throw new RuntimeException("Word counting failed", e.getCause());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Word counting was interrupted", e);
        }
    }

    private Map<String, Map<String, Integer>> immutableCopy(ConcurrentMap<String, ConcurrentMap<String, Integer>> wordsByGenre) {
        return wordsByGenre.entrySet().stream()
                .collect(Collectors.toUnmodifiableMap(
                        Map.Entry::getKey,
                        entry -> Map.copyOf(entry.getValue())
                ));
    }

}
