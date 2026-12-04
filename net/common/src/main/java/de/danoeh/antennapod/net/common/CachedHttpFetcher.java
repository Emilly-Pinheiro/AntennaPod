package de.danoeh.antennapod.net.common;

import android.util.Log;
import okhttp3.CacheControl;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

import java.io.IOException;
import java.io.InterruptedIOException;

public final class CachedHttpFetcher {
    private static final String TAG = "CachedHttpFetcher";

    public interface ResponseParser<T> {
        T parse(String body);
    }

    public interface CacheValidator<T> {
        boolean isValid(T result);
    }

    private CachedHttpFetcher() {
    }

    public static <T> T fetchWithCacheFallback(String url, boolean forceRefresh,
                                               ResponseParser<T> parser,
                                               CacheValidator<T> validator) throws InterruptedIOException {
        if (forceRefresh) {
            return fetchAndParse(url, CacheControl.FORCE_NETWORK, parser);
        }
        T cached = fetchAndParse(url, CacheControl.FORCE_CACHE, parser);
        if (cached == null || !validator.isValid(cached)) {
            return fetchAndParse(url, CacheControl.FORCE_NETWORK, parser);
        }
        return cached;
    }

    private static <T> T fetchAndParse(String url, CacheControl cacheControl,
                                       ResponseParser<T> parser) throws InterruptedIOException {
        String body = fetchString(url, cacheControl);
        return body != null ? parser.parse(body) : null;
    }

    public static String fetchString(String url, CacheControl cacheControl) throws InterruptedIOException {
        try {
            Request request = new Request.Builder().url(url).cacheControl(cacheControl).build();
            try (Response response = AntennapodHttpClient.getHttpClient().newCall(request).execute()) {
                ResponseBody body = response.body();
                if (response.isSuccessful() && body != null) {
                    return body.string();
                }
            }
        } catch (InterruptedIOException e) {
            throw e;
        } catch (IOException | IllegalArgumentException e) {
            Log.d(TAG, "Failed to load URL: " + url, e);
        }
        return null;
    }
}
