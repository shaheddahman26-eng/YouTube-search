package com.example.youtubesearch.model;

// One video in the results list.
public class VideoItem {

    private Id id;
    private Snippet snippet;

    public String getVideoId() {
        return id == null ? null : id.videoId;
    }

    public String getTitle() {
        return snippet == null ? "" : snippet.title;
    }

    public String getDescription() {
        return snippet == null ? "" : snippet.description;
    }

    public String getPublishedAt() {
        return snippet == null ? "" : snippet.publishedAt;
    }

    public String getChannelTitle() {
        return snippet == null ? "" : snippet.channelTitle;
    }

    // Try to give the best thumbnail we have (medium -> high -> default)
    public String getThumbnailUrl() {
        if (snippet == null || snippet.thumbnails == null) return null;
        Thumbnails t = snippet.thumbnails;
        if (t.medium != null) return t.medium.url;
        if (t.high != null) return t.high.url;
        if (t.defaultThumb != null) return t.defaultThumb.url;
        return null;
    }

    // ---------- small inner classes that match the JSON ----------

    private static class Id {
        String videoId;
    }

    private static class Snippet {
        String publishedAt;
        String channelTitle;
        String title;
        String description;
        Thumbnails thumbnails;
    }

    private static class Thumbnails {
        @com.google.gson.annotations.SerializedName("default")
        Thumbnail defaultThumb;   // "default" is a Java keyword so we rename it
        Thumbnail medium;
        Thumbnail high;
    }

    private static class Thumbnail {
        String url;
    }
}
