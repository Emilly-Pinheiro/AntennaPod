package de.danoeh.antennapod.net.download.service.episode.autodownload;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;

import de.danoeh.antennapod.model.feed.FeedItem;
import de.danoeh.antennapod.model.feed.FeedItemFilter;
import de.danoeh.antennapod.model.feed.SortOrder;
import de.danoeh.antennapod.storage.database.DBReader;
import de.danoeh.antennapod.storage.database.DBWriter;
import de.danoeh.antennapod.storage.preferences.UserPreferences;

public abstract class CandidateEpisodeCleanupAlgorithm extends EpisodeCleanupAlgorithm {

    @Override
    public int getReclaimableItems() {
        return getCandidates().size();
    }

    @Override
    public int performCleanup(Context context, int numberOfEpisodesToDelete) {
        List<FeedItem> candidates = getCandidates();
        List<FeedItem> delete;

        Collections.sort(candidates, getCandidateComparator());

        if (candidates.size() > numberOfEpisodesToDelete) {
            delete = candidates.subList(0, numberOfEpisodesToDelete);
        } else {
            delete = candidates;
        }

        for (FeedItem item : delete) {
            try {
                DBWriter.deleteFeedMediaOfItem(context, item.getMedia()).get();
            } catch (InterruptedException | ExecutionException e) {
                e.printStackTrace();
            }
        }

        int counter = delete.size();
        Log.i(getTag(), String.format(Locale.US,
                "Auto-delete deleted %d episodes (%d requested)", counter,
                numberOfEpisodesToDelete));

        return counter;
    }

    @Override
    public int getDefaultCleanupParameter() {
        return getNumEpisodesToCleanup(0);
    }

    @NonNull
    protected List<FeedItem> getCandidates() {
        List<FeedItem> baseCandidates = new ArrayList<>();
        List<FeedItem> downloadedItems = DBReader.getEpisodes(0, Integer.MAX_VALUE,
                new FeedItemFilter(FeedItemFilter.DOWNLOADED), SortOrder.DATE_NEW_OLD);
        for (FeedItem item : downloadedItems) {
            if (item.hasMedia()
                    && item.getMedia().isDownloaded()
                    && (!item.getFeed().isLocalFeed() || UserPreferences.isAutoDeleteLocal())
                    && !item.isTagged(FeedItem.TAG_FAVORITE)) {
                baseCandidates.add(item);
            }
        }
        return filterCandidates(baseCandidates);
    }

    @NonNull
    protected List<FeedItem> filterCandidates(@NonNull List<FeedItem> candidates) {
        return candidates;
    }

    @NonNull
    protected abstract Comparator<FeedItem> getCandidateComparator();

    @NonNull
    protected abstract String getTag();

    protected static int compareDatesNullAsNow(Date lhs, Date rhs) {
        Date left = lhs != null ? lhs : new Date();
        Date right = rhs != null ? rhs : new Date();
        return left.compareTo(right);
    }
}
