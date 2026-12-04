package de.danoeh.antennapod.net.discovery;

import de.danoeh.antennapod.net.common.UserAgentInterceptor;
import org.json.JSONObject;

import java.security.MessageDigest;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

import okhttp3.Request;

public class PodcastIndexPodcastSearcher extends HttpPodcastSearcher {
    private static final String SEARCH_API_URL = "https://api.podcastindex.org/api/1.0/search/byterm?q=%s";

    public PodcastIndexPodcastSearcher() {
    }

    @Override
    protected String getApiUrl() {
        return SEARCH_API_URL;
    }

    @Override
    protected String getResultsArrayKey() {
        return "feeds";
    }

    @Override
    protected Request buildRequest(String url) {
        return buildAuthenticatedRequest(url);
    }

    @Override
    protected PodcastSearchResult parsePodcast(JSONObject podcastJson) {
        if (!podcastJson.has("url")) {
            return null;
        }
        String title = podcastJson.optString("title", "Unknown");
        String imageUrl = podcastJson.optString("image", "");
        String feedUrl = podcastJson.optString("url", "");
        String author = podcastJson.optString("author", "Unknown");
        return new PodcastSearchResult(title, imageUrl, feedUrl, author);
    }

    @Override
    public String getName() {
        return "Podcast Index";
    }

    private Request buildAuthenticatedRequest(String url) {
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        calendar.clear();
        Date now = new Date();
        calendar.setTime(now);
        long secondsSinceEpoch = calendar.getTimeInMillis() / 1000L;
        String apiHeaderTime = String.valueOf(secondsSinceEpoch);
        String data4Hash = BuildConfig.PODCASTINDEX_API_KEY + BuildConfig.PODCASTINDEX_API_SECRET + apiHeaderTime;
        String hashString = sha1(data4Hash);

        Request.Builder httpReq = new Request.Builder()
                .addHeader("X-Auth-Date", apiHeaderTime)
                .addHeader("X-Auth-Key", BuildConfig.PODCASTINDEX_API_KEY)
                .addHeader("Authorization", hashString)
                .addHeader("User-Agent", UserAgentInterceptor.USER_AGENT)
                .url(url);
        return httpReq.build();
    }

    private static String sha1(String clearString) {
        try {
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-1");
            messageDigest.update(clearString.getBytes("UTF-8"));
            return toHex(messageDigest.digest());
        } catch (Exception ignored) {
            ignored.printStackTrace();
            return null;
        }
    }

    private static String toHex(byte[] bytes) {
        StringBuilder buffer = new StringBuilder();
        for (byte b : bytes) {
            buffer.append(String.format(Locale.getDefault(), "%02x", b));
        }
        return buffer.toString();
    }
}
