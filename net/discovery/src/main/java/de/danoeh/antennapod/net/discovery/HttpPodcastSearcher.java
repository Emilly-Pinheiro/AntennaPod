package de.danoeh.antennapod.net.discovery;

import de.danoeh.antennapod.net.common.AntennapodHttpClient;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.SingleOnSubscribe;
import io.reactivex.rxjava3.schedulers.Schedulers;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

public abstract class HttpPodcastSearcher implements PodcastSearcher {

    @Override
    public Single<List<PodcastSearchResult>> search(String query) {
        return Single.create((SingleOnSubscribe<List<PodcastSearchResult>>) subscriber -> {
            String encodedQuery;
            try {
                encodedQuery = URLEncoder.encode(query, "UTF-8");
            } catch (UnsupportedEncodingException e) {
                encodedQuery = query;
            }
            String formattedUrl = String.format(getApiUrl(), encodedQuery);

            OkHttpClient client = AntennapodHttpClient.getHttpClient();
            List<PodcastSearchResult> searchResults = new ArrayList<>();
            try (Response response = client.newCall(buildRequest(formattedUrl)).execute()) {
                if (!response.isSuccessful()) {
                    subscriber.onError(new IOException(response.toString()));
                    return;
                }
                if (response.body() == null) {
                    subscriber.onError(new IOException("Null response"));
                    return;
                }
                String resultString = response.body().string();
                JSONObject result = new JSONObject(resultString);
                JSONArray items = result.optJSONArray(getResultsArrayKey());
                if (items == null) {
                    subscriber.onError(new IOException("Null response"));
                    return;
                }

                for (int i = 0; i < items.length(); i++) {
                    PodcastSearchResult parsed = parsePodcast(items.getJSONObject(i));
                    if (parsed != null) {
                        searchResults.add(parsed);
                    }
                }
            } catch (IOException | JSONException e) {
                subscriber.onError(e);
                return;
            }
            subscriber.onSuccess(searchResults);
        })
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread());
    }

    @Override
    public Single<String> lookupUrl(String resultUrl) {
        return Single.just(resultUrl);
    }

    @Override
    public boolean urlNeedsLookup(String resultUrl) {
        return false;
    }

    protected Request buildRequest(String url) {
        return new Request.Builder().url(url).build();
    }

    protected abstract String getApiUrl();

    protected abstract String getResultsArrayKey();

    protected abstract PodcastSearchResult parsePodcast(JSONObject podcastJson);
}
