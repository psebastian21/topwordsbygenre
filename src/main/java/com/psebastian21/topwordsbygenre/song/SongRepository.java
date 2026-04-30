package com.psebastian21.topwordsbygenre.song;

import com.psebastian21.topwordsbygenre.song.lyricsfetcher.LyricsFetcher;
import com.psebastian21.topwordsbygenre.song.lyricsfetcher.LyricsFetcherFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class SongRepository {

    private final LyricsFetcherFactory lyricsFetcherFactory;

    public Map<String, Set<Song>> getSongsByGenre(Map<String, Set<Song>> songMetadataMap) {
        Set<LyricsFetcher> fetchers = songMetadataMap.values()
                .stream()
                .flatMap(Set::stream)
                .map(lyricsFetcherFactory::create)
                .collect(Collectors.toSet());
        Map<String, Set<Song>> songsByGenre = songMetadataMap.keySet()
                .stream()
                .collect(Collectors.toMap(genre -> genre, genre -> new HashSet<>()));
        try(ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<Optional<Song>>> songFutures = executor.invokeAll(fetchers);
            for (Future<Optional<Song>> songFuture : songFutures) {
                songFuture.get().ifPresent(song -> songsByGenre.get(song.songMetadata().getGenre()).add(song));
            }
        } catch (ExecutionException e) {
            //Shouldn't get here because we are catching anything before in the Callable
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Song fetching was interrupted", e);
        }
        return songsByGenre;
    }

}
