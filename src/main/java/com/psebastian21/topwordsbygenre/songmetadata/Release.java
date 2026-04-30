package com.psebastian21.topwordsbygenre.songmetadata;

import com.fasterxml.jackson.annotation.JsonProperty;

record Release(
        String title,
        String status,
        @JsonProperty("release-group") ReleaseGroup releaseGroup
) {
}
