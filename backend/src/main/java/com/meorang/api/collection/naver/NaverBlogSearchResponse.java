package com.meorang.api.collection.naver;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record NaverBlogSearchResponse(
    int total,
    int start,
    int display,
    List<Item> items
) {

    public List<Item> itemsOrEmpty() {
        return items == null ? List.of() : items;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Item(
        String title,
        String link,
        String description,
        String bloggername,
        String bloggerlink,
        String postdate
    ) {
    }
}
