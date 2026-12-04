package de.danoeh.antennapod.net.download.service.episode.autodownload;

import androidx.annotation.NonNull;
import androidx.annotation.VisibleForTesting;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

import de.danoeh.antennapod.model.feed.FeedItem;
import de.danoeh.antennapod.model.feed.FeedMedia;

/**
 * Implementation of the EpisodeCleanupAlgorithm interface used by AntennaPod.
 */
public class APCleanupAlgorithm extends CandidateEpisodeCleanupAlgorithm {

    private static final String TAG = "APCleanupAlgorithm";
    /** the number of days after playback to wait before an item is eligible to be cleaned up.
        Fractional for number of hours, e.g., 0.5 = 12 hours, 0.0416 = 1 hour.  */
    private final int numberOfHoursAfterPlayback;

    public APCleanupAlgorithm(int numberOfHoursAfterPlayback) {
        this.numberOfHoursAfterPlayback = numberOfHoursAfterPlayback;
    }

    @NonNull
    @Override
    protected Comparator<FeedItem> getCandidateComparator() {
        return (lhs, rhs) -> compareDatesNullAsNow(
                lhs.getMedia().getLastPlayedTimeHistory(),
                rhs.getMedia().getLastPlayedTimeHistory());
    }

    @NonNull
    @Override
    protected String getTag() {
        return TAG;
    }

    @VisibleForTesting
    Date calcMostRecentDateForDeletion(@NonNull Date currentDate) {
        return minusHours(currentDate, numberOfHoursAfterPlayback);
    }

    @NonNull
    @Override
    protected List<FeedItem> filterCandidates(@NonNull List<FeedItem> baseCandidates) {
        List<FeedItem> candidates = new ArrayList<>();
        Date mostRecentDateForDeletion = calcMostRecentDateForDeletion(new Date());
        for (FeedItem item : baseCandidates) {
            if (!item.isTagged(FeedItem.TAG_QUEUE) && item.isPlayed()) {
                FeedMedia media = item.getMedia();
                // make sure this candidate was played at least the proper amount of days prior
                // to now
                if (media != null
                        && media.getLastPlayedTimeHistory() != null
                        && media.getLastPlayedTimeHistory().before(mostRecentDateForDeletion)) {
                    candidates.add(item);
                }
            }
        }
        return candidates;
    }

    @VisibleForTesting
    public int getNumberOfHoursAfterPlayback() {
        return numberOfHoursAfterPlayback;
    }

    private static Date minusHours(Date baseDate, int numberOfHours) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(baseDate);

        cal.add(Calendar.HOUR_OF_DAY, -1 * numberOfHours);

        return cal.getTime();
    }

}
