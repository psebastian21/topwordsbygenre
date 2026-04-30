package com.psebastian21.topwordsbygenre.songmetadata;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

record Recording(
        String id,
        String title,
        @JsonProperty("artist-credit") List<ArtistCredit> artistCredit,
        List<Tag> tags,
        List<Release> releases
) {
}
