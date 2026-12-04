package de.danoeh.antennapod.net.download.service.episode.autodownload;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import de.danoeh.antennapod.model.feed.FeedItem;

/**
 * A cleanup algorithm that removes any item that isn't in the queue and isn't a favorite
 * but only if space is needed.
 */
public class APQueueCleanupAlgorithm extends CandidateEpisodeCleanupAlgorithm {

    private static final String TAG = "APQueueCleanupAlgorithm";

    @NonNull
    @Override
    protected Comparator<FeedItem> getCandidateComparator() {
        // in the absence of better data, we'll sort by item publication date
        return (lhs, rhs) -> compareDatesNullAsNow(lhs.getPubDate(), rhs.getPubDate());
    }

    @NonNull
    @Override
    protected String getTag() {
        return TAG;
    }

    @NonNull
    @Override
    protected List<FeedItem> filterCandidates(@NonNull List<FeedItem> baseCandidates) {
        List<FeedItem> candidates = new ArrayList<>();
        for (FeedItem item : baseCandidates) {
            if (!item.isTagged(FeedItem.TAG_QUEUE)) {
                candidates.add(item);
            }
        }
        return candidates;
    }
}
