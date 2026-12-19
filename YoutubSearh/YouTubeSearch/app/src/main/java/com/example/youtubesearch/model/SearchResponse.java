package com.example.youtubesearch.model;

import java.util.List;

// The whole JSON answer that YouTube sends back.
// We only need the "items" list.
public class SearchResponse {
    private List<VideoItem> items;

    public List<VideoItem> getItems() {
        return items;
    }
}
