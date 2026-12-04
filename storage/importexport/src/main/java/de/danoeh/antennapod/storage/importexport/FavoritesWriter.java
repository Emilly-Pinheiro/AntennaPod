package de.danoeh.antennapod.storage.importexport;

import android.content.Context;

import java.io.IOException;
import java.io.Writer;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import de.danoeh.antennapod.model.feed.FeedItem;

/** Writes saved favorites to file. */
public class FavoritesWriter extends HtmlExportWriter<FeedItem> {
    private static final String TAG = "FavoritesWriter";
    private static final String FAVORITE_TEMPLATE = "html-export-favorites-item-template.html";

    public static void writeDocument(List<FeedItem> allFavorites, Writer writer, Context context)
            throws IllegalArgumentException, IllegalStateException, IOException {
        new FavoritesWriter().write(allFavorites, writer, context);
    }

    @Override
    protected String getTag() {
        return TAG;
    }

    @Override
    protected String getTitle() {
        return "Favorites";
    }

    @Override
    protected void writeEntries(List<FeedItem> allFavorites, Writer writer, Context context, String feedTemplate)
            throws IOException {
        String favTemplate = loadAssetTemplate(context, FAVORITE_TEMPLATE);
        Map<Long, List<FeedItem>> favoriteByFeed = getFeedMap(allFavorites);

        for (final Map.Entry<Long, List<FeedItem>> feedId : favoriteByFeed.entrySet()) {
            final List<FeedItem> favorites = feedId.getValue();
            writer.append("<li><div>\n");
            writeFeed(writer, favorites.get(0).getFeed(), feedTemplate);

            writer.append("<ul>\n");
            for (FeedItem item : favorites) {
                writeFavoriteItem(writer, item, favTemplate);
            }
            writer.append("</ul></div></li>\n");
        }
    }

    /**
     * Group favorite episodes by feed, sorting them by publishing date in descending order.
     *
     * @param favoritesList {@code List} of all favorite episodes.
     * @return A {@code Map} favorite episodes, keyed by feed ID.
     */
    private static Map<Long, List<FeedItem>> getFeedMap(List<FeedItem> favoritesList) {
        Map<Long, List<FeedItem>> feedMap = new TreeMap<>();

        for (FeedItem item : favoritesList) {
            List<FeedItem> feedEpisodes = feedMap.get(item.getFeedId());

            if (feedEpisodes == null) {
                feedEpisodes = new ArrayList<>();
                feedMap.put(item.getFeedId(), feedEpisodes);
            }

            feedEpisodes.add(item);
        }

        return feedMap;
    }

    private static void writeFavoriteItem(Writer writer, FeedItem item, String favoriteTemplate) throws IOException {
        String favItem = favoriteTemplate.replace("{FAV_TITLE}", item.getTitle().trim());
        if (item.getLink() != null) {
            favItem = favItem.replace("{FAV_WEBSITE}", item.getLink());
        } else {
            favItem = favItem.replace("{FAV_WEBSITE}", "");
        }
        if (item.getMedia() != null && item.getMedia().getDownloadUrl() != null) {
            favItem = favItem.replace("{FAV_MEDIA}", item.getMedia().getDownloadUrl());
        } else {
            favItem = favItem.replace("{FAV_MEDIA}", "");
        }

        writer.append(favItem);
    }
}
