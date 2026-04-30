package com.psebastian21.topwordsbygenre.songmetadata;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@EqualsAndHashCode
@RequiredArgsConstructor
public class SongMetadata {

    @EqualsAndHashCode.Exclude
    private final String songId;

    private final String title;

    private final List<String> artists;

    private final String artistCredit;

    private final String genre;
}
