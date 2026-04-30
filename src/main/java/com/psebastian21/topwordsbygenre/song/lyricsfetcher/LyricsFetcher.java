package com.psebastian21.topwordsbygenre.song.lyricsfetcher;

import com.psebastian21.topwordsbygenre.song.Song;

import java.util.Optional;
import java.util.concurrent.Callable;

public interface LyricsFetcher extends Callable<Optional<Song>> {
}
