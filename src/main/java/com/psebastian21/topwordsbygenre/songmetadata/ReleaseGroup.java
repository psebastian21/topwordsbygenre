package com.psebastian21.topwordsbygenre.songmetadata;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

record ReleaseGroup(
        String title,
        @JsonProperty("secondary-types") List<String> secondaryTypes
) {
}
