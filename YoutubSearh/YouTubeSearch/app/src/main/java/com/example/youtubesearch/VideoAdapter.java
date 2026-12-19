package com.example.youtubesearch;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.youtubesearch.model.VideoItem;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class VideoAdapter extends RecyclerView.Adapter<VideoAdapter.VideoViewHolder> {

    private final List<VideoItem> videos = new ArrayList<>();

    public void setVideos(List<VideoItem> newVideos) {
        videos.clear();
        videos.addAll(newVideos);
        notifyDataSetChanged();
    }

    public void clear() {
        videos.clear();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VideoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_video, parent, false);
        return new VideoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VideoViewHolder holder, int position) {
        VideoItem video = videos.get(position);
        Context context = holder.itemView.getContext();

        // Titles and descriptions from YouTube can contain things like &amp; or &#39;
        holder.tvTitle.setText(Html.fromHtml(video.getTitle(), Html.FROM_HTML_MODE_LEGACY));

        String desc = video.getDescription();
        holder.tvDescription.setText(desc == null || desc.isEmpty()
                ? context.getString(R.string.no_description)
                : Html.fromHtml(desc, Html.FROM_HTML_MODE_LEGACY));

        holder.tvChannel.setText(context.getString(R.string.channel_label,
                Html.fromHtml(video.getChannelTitle(), Html.FROM_HTML_MODE_LEGACY).toString()));
        holder.tvPublished.setText(context.getString(R.string.published_label,
                formatDate(video.getPublishedAt())));

        // Glide loads the image and caches it for us
        Glide.with(context)
                .load(video.getThumbnailUrl())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_report_image)
                .centerCrop()
                .into(holder.ivThumbnail);

        // Extra: tap on a video to open it on YouTube
        holder.itemView.setOnClickListener(v -> {
            if (video.getVideoId() != null) {
                Intent intent = new Intent(Intent.ACTION_VIEW,
                        Uri.parse("https://www.youtube.com/watch?v=" + video.getVideoId()));
                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return videos.size();
    }

    // "2024-03-15T10:30:00Z"  ->  "Mar 15, 2024"
    private String formatDate(String iso) {
        if (iso == null || iso.isEmpty()) return "";
        try {
            SimpleDateFormat in = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
            in.setTimeZone(TimeZone.getTimeZone("UTC"));
            Date date = in.parse(iso);
            SimpleDateFormat out = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
            return out.format(date);
        } catch (ParseException e) {
            return iso;
        }
    }

    static class VideoViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivThumbnail;
        final TextView tvTitle, tvDescription, tvChannel, tvPublished;

        VideoViewHolder(@NonNull View itemView) {
            super(itemView);
            ivThumbnail = itemView.findViewById(R.id.ivThumbnail);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvChannel = itemView.findViewById(R.id.tvChannel);
            tvPublished = itemView.findViewById(R.id.tvPublished);
        }
    }
}
