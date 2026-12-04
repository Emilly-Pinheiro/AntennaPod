package de.danoeh.antennapod.playback.base;

import android.content.ContentResolver;
import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import de.danoeh.antennapod.net.common.HttpCredentialEncoder;
import android.util.Log;
import androidx.annotation.AnyRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.Nullable;
import androidx.annotation.RawRes;
import androidx.media3.common.MediaItem;
import androidx.media3.common.MediaMetadata;
import com.bumptech.glide.Glide;
import com.google.common.collect.ImmutableList;
import de.danoeh.antennapod.model.feed.Feed;
import de.danoeh.antennapod.model.feed.FeedItem;
import de.danoeh.antennapod.model.feed.FeedMedia;
import de.danoeh.antennapod.model.feed.FeedPreferences;
import de.danoeh.antennapod.model.playback.Playable;
import de.danoeh.antennapod.system.utils.ThreadUtils;

import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class MediaItemAdapter {
    private static final String TAG = "MediaItemAdapter";
    public static final String MEDIA_ID_FEED_PREFIX = "FeedId:";
    public static final String MEDIA_ID_CONFIRM_STREAMING = "confirm_streaming";
    public static final String KEY_STREAM_URL = "stream_url";
    public static final String KEY_AUTHORIZATION_HEADER = "authorization_header";

    /**
     * Create a basic media item without attached metadata.
     * Should be used when initiating playback from outside the service.
     */
    public static MediaItem fromMediaIdStub(long mediaId) {
        MediaMetadata.Builder metadataBuilder = new MediaMetadata.Builder();
        metadataBuilder.setIsPlayable(true);
        metadataBuilder.setIsBrowsable(false);
        return new MediaItem.Builder()
                .setMediaId(String.valueOf(mediaId))
                .setMediaMetadata(metadataBuilder.build())
                .build();
    }

    /**
     * Create a media item and load all its metadata, including cover art using Glide.
     * Do NOT use this method on the main thread.
     */
    public static MediaItem fromPlayable(Context context, Playable playable, boolean forBrowse) {
        ThreadUtils.assertNotMainThread();
        MediaMetadata.Builder metadataBuilder = new MediaMetadata.Builder();
        metadataBuilder.setTitle(playable.getEpisodeTitle());
        metadataBuilder.setIsPlayable(true);
        metadataBuilder.setIsBrowsable(false);
        metadataBuilder.setMediaType(MediaMetadata.MEDIA_TYPE_PODCAST_EPISODE);
        String mediaId = "0";
        if (playable instanceof FeedMedia) {
            FeedMedia feedMedia = (FeedMedia) playable;
            mediaId = String.valueOf(feedMedia.getId());
            metadataBuilder.setSubtitle(feedMedia.getFeedTitle());
            metadataBuilder.setArtist(feedMedia.getFeedTitle());
        }
        if (!forBrowse) {
            int iconSize = (int) (128 * context.getResources().getDisplayMetrics().density);
            Bitmap bitmap = loadArtworkBitmap(context, playable, iconSize);
            if (bitmap != null) {
                // media3 prefers artworkData over artworkUri for local playback.
                // Chromecast ignores artworkData and needs artworkUri.
                metadataBuilder.setArtworkData(bitmapToJpegBytes(bitmap, 80), MediaMetadata.PICTURE_TYPE_FRONT_COVER);
            }
        }
        if (playable.getImageLocation() != null && playable.getImageLocation().startsWith("http")) {
            metadataBuilder.setArtworkUri(Uri.parse(playable.getImageLocation()));
        }
        Bundle extras = new Bundle();
        extras.putString(KEY_STREAM_URL, playable.getStreamUrl());
        metadataBuilder.setExtras(extras);
        String localPlaybackUri;
        if (playable.localFileAvailable()) {
            localPlaybackUri = playable.getLocalFileUrl();
        } else {
            localPlaybackUri = playable.getStreamUrl();
        }
        Bundle requestExtras = new Bundle();
        if (!playable.localFileAvailable() && playable instanceof FeedMedia) {
            FeedMedia feedMedia = (FeedMedia) playable;
            if (feedMedia.getItem() != null && feedMedia.getItem().getFeed() != null) {
                FeedPreferences prefs = feedMedia.getItem().getFeed().getPreferences();
                if (prefs != null && !TextUtils.isEmpty(prefs.getUsername())
                        && !TextUtils.isEmpty(prefs.getPassword())) {
                    requestExtras.putString(KEY_AUTHORIZATION_HEADER,
                            HttpCredentialEncoder.encode(prefs.getUsername(), prefs.getPassword(), "ISO-8859-1"));
                }
            }
        }
        return new MediaItem.Builder()
                .setUri(localPlaybackUri != null ? Uri.parse(localPlaybackUri) : null)
                .setMediaId(mediaId)
                .setMediaMetadata(metadataBuilder.build())
                .setRequestMetadata(new MediaItem.RequestMetadata.Builder()
                        .setExtras(requestExtras)
                        .build())
                .build();
    }

    private static Bitmap loadArtworkBitmap(Context context, Playable playable, int iconSize) {
        try {
            String imageLocation = playable.getImageLocation();
            return loadBitmapFromGlide(context, imageLocation, iconSize,
                    imageLocation != null && imageLocation.startsWith("http"));
        } catch (Exception tr1) {
            // fall through to try feed image
        }
        if (!(playable instanceof FeedMedia)) {
            return null;
        }
        FeedMedia feedMedia = (FeedMedia) playable;
        if (feedMedia.getItem() == null || feedMedia.getItem().getFeed() == null) {
            return null;
        }
        String fallback = feedMedia.getItem().getFeed().getImageUrl();
        if (fallback == null) {
            return null;
        }
        try {
            return loadBitmapFromGlide(context, fallback, iconSize, fallback.startsWith("http"));
        } catch (Exception tr2) {
            Log.e(TAG, "Skipping to load artwork bitmap: " + tr2.getMessage());
        }
        return null;
    }

    public static MediaItem fromFeed(Context context, Feed feed) {
        MediaMetadata.Builder metadataBuilder = new MediaMetadata.Builder();
        metadataBuilder.setTitle(feed.getTitle());

        Bitmap bitmap = null;
        try {
            int iconSize = (int) (128 * context.getResources().getDisplayMetrics().density);
            bitmap = loadBitmapFromGlide(context, feed.getImageUrl(), iconSize, true);
        } catch (Exception exception) {
            Log.e(TAG, "Skipping to load artwork bitmap:" + exception.getMessage());
        }
        if (bitmap != null) {
            metadataBuilder.setArtworkData(bitmapToJpegBytes(bitmap, 90), MediaMetadata.PICTURE_TYPE_FRONT_COVER);
        } else if (feed.getImageUrl() != null && feed.getImageUrl().startsWith("http")) {
            metadataBuilder.setArtworkUri(Uri.parse(feed.getImageUrl()));
        }
        metadataBuilder.setSubtitle(feed.getAuthor());
        metadataBuilder.setIsBrowsable(true);
        metadataBuilder.setIsPlayable(false);
        return new MediaItem.Builder()
                .setMediaId(MEDIA_ID_FEED_PREFIX + feed.getId())
                .setMediaMetadata(metadataBuilder.build())
                .build();
    }

    public static MediaItem from(Context context, String id, String title,
                                      @DrawableRes int iconResId, @Nullable String subtitle) {
        Uri iconUri = resourceUri(context, iconResId);

        MediaMetadata.Builder metadataBuilder = new MediaMetadata.Builder();
        metadataBuilder.setTitle(title);
        metadataBuilder.setArtworkUri(iconUri);
        if (subtitle != null) {
            metadataBuilder.setSubtitle(subtitle);
        }
        metadataBuilder.setIsBrowsable(true);
        metadataBuilder.setIsPlayable(false);
        return new MediaItem.Builder()
                .setMediaId(id)
                .setMediaMetadata(metadataBuilder.build())
                .build();
    }

    public static MediaItem buildStreamingConfirmationItem(Context context,
                                                              @RawRes int audioResId,
                                                              String title, String description) {
        Uri uri = resourceUri(context, audioResId);
        MediaMetadata metadata = new MediaMetadata.Builder()
                .setTitle(title)
                .setDescription(description)
                .setIsPlayable(true)
                .setIsBrowsable(false)
                .build();
        return new MediaItem.Builder()
                .setMediaId(MEDIA_ID_CONFIRM_STREAMING)
                .setUri(uri)
                .setMediaMetadata(metadata)
                .build();
    }

    private static Bitmap loadBitmapFromGlide(Context context, String url, int iconSize, boolean onlyFromCache)
            throws Exception {
        return Glide.with(context)
                .asBitmap()
                .onlyRetrieveFromCache(onlyFromCache)
                .load(url)
                .submit(iconSize, iconSize)
                .get(500, TimeUnit.MILLISECONDS);
    }

    private static byte[] bitmapToJpegBytes(Bitmap bitmap, int quality) {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, bos);
        return bos.toByteArray();
    }

    private static Uri resourceUri(Context context, @AnyRes int resId) {
        return new Uri.Builder()
                .scheme(ContentResolver.SCHEME_ANDROID_RESOURCE)
                .authority(context.getResources().getResourcePackageName(resId))
                .appendPath(context.getResources().getResourceTypeName(resId))
                .appendPath(context.getResources().getResourceEntryName(resId))
                .build();
    }

    public static ImmutableList<MediaItem> fromItemList(Context context, List<FeedItem> feedItems) {
        ImmutableList.Builder<MediaItem> itemsBuilder = ImmutableList.builder();
        for (FeedItem item : feedItems) {
            FeedMedia media = item.getMedia();
            if (media != null && (media.localFileAvailable() || media.getStreamUrl() != null)) {
                itemsBuilder.add(fromPlayable(context, media, true));
            }
        }
        return itemsBuilder.build();
    }
}
