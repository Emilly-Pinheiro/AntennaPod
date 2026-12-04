package de.danoeh.antennapod.net.discovery;

import org.json.JSONObject;

public class FyydPodcastSearcher extends HttpPodcastSearcher {
    private static final String FYYD_API_URL = "https://api.fyyd.de/0.2/search/podcast?title=%s&count=10";

    @Override
    protected String getApiUrl() {
        return FYYD_API_URL;
    }

    @Override
    protected String getResultsArrayKey() {
        return "data";
    }

    @Override
    protected PodcastSearchResult parsePodcast(JSONObject podcastJson) {
        String title = podcastJson.optString("title", "Unknown");
        String imageUrl = podcastJson.optString("thumbImageURL", "");
        String feedUrl = podcastJson.optString("xmlURL", "");
        String author = podcastJson.optString("author", "Unknown");
        return new PodcastSearchResult(title, imageUrl, feedUrl, author);
    }

    @Override
    public String getName() {
        return "fyyd";
    }
}
