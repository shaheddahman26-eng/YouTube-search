# YouTube Video Search App

Mobile App Development 2 – Assignment 2
Student: Shahd Hani Dahman

## What is this project?
This is a simple Android app (written in **Java**) that lets the user search for videos on YouTube.
The user types a word, presses **Search**, and the app shows a list of videos with:

- Thumbnail image
- Video title
- Channel name
- Publish date
- Short description

If you tap on any video, it opens on YouTube.

## How it works (in simple words)
1. The user types a word in the `EditText` and presses the button (or the Search key on the keyboard).
2. The app builds a URL for the **YouTube Data API v3** (`search` endpoint) using the word, the number of results (25) and the API key.
3. The request is sent with `HttpURLConnection` **on a background thread** (`ExecutorService`), so the screen never freezes.
4. The JSON answer is converted into Java objects using **Gson** (model classes).
5. The results are shown in a `RecyclerView` using an adapter, and the thumbnails are loaded with **Glide**.
6. A `ProgressBar` is shown while loading and hidden when the results or an error appear.

## Error handling
| Problem | What the app does |
|---|---|
| Empty input | Shows "Please enter a search word first." |
| No internet / timeout | Shows a network failure message |
| No results | Shows "No results found for ..." |
| Invalid / missing API key | Shows "Invalid API key..." (it reads the error that YouTube sends) |
| Quota finished (403) | Shows a quota message |

## Bonus features (optional part)
- **Sort by:** Relevance, Upload date, View count, Rating (`order` parameter)
- **Filter by duration:** Short, Medium, Long (`videoDuration` parameter)
- **Filter by upload date:** Today, This week, This month, This year (`publishedAfter` parameter)
- **Filter by channel:** type a Channel ID (`channelId` parameter)

## Project structure
```
app/src/main/java/com/example/youtubesearch/
├── MainActivity.java      -> the screen, search logic, loading and errors
├── YouTubeApi.java        -> builds the URL, sends the request, handles API errors
├── VideoAdapter.java      -> RecyclerView adapter (shows each video + Glide)
└── model/
    ├── SearchResponse.java
    └── VideoItem.java      -> video data (title, description, channel, date, thumbnail)

app/src/main/res/layout/
├── activity_main.xml      -> search box, spinners, list
└── item_video.xml         -> one video card
```

## Libraries used
- Glide 4.16.0 (load images)
- Gson 2.10.1 (read JSON)
- RecyclerView
- Material Components (CardView style)

## How to run the project
1. Open the project folder in **Android Studio** (File > Open).
2. Wait for Gradle sync to finish.
3. Open `YouTubeApi.java` and make sure `API_KEY` has your YouTube Data API key.
4. Create an emulator (for example Pixel 6, API 34) from **Device Manager**, and make sure it has internet.
5. Press the green **Run** button.

> Note: the app needs the `INTERNET` permission (already added in `AndroidManifest.xml`).

## Notes
- I used `ExecutorService` + `Handler` instead of `AsyncTask` because `AsyncTask` is deprecated.
- Do not upload `build/`, `.gradle/` or `local.properties` to GitHub (they are already in `.gitignore`).
