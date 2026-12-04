package de.danoeh.antennapod.net.download.service.episode.autodownload;

import androidx.annotation.NonNull;

import java.util.Comparator;
import java.util.Date;

import de.danoeh.antennapod.model.feed.FeedItem;

/**
 * A cleanup algorithm that removes any item that isn't a favorite but only if space is needed.
 */
public class ExceptFavoriteCleanupAlgorithm extends CandidateEpisodeCleanupAlgorithm {

    private static final String TAG = "ExceptFavCleanupAlgo";

    @NonNull
    @Override
    protected Comparator<FeedItem> getCandidateComparator() {
        // in the absence of better data, we'll sort by item publication date
        return (lhs, rhs) -> {
            Date l = lhs.getPubDate();
            Date r = rhs.getPubDate();

            if (l != null && r != null) {
                return l.compareTo(r);
            } else {
                // No date - compare by id which should be always incremented
                return Long.compare(lhs.getId(), rhs.getId());
            }
        };
    }

    @NonNull
    @Override
    protected String getTag() {
        return TAG;
    }
}
