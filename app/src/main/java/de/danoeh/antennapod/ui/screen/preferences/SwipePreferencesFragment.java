package de.danoeh.antennapod.ui.screen.preferences;

import android.os.Bundle;
import de.danoeh.antennapod.R;
import de.danoeh.antennapod.ui.preferences.screen.AnimatedPreferenceFragment;
import de.danoeh.antennapod.ui.screen.FavoritesFragment;
import de.danoeh.antennapod.ui.swipeactions.SwipeActionsDialog;
import de.danoeh.antennapod.ui.screen.AllEpisodesFragment;
import de.danoeh.antennapod.ui.screen.download.CompletedDownloadsFragment;
import de.danoeh.antennapod.ui.screen.feed.FeedItemlistFragment;
import de.danoeh.antennapod.ui.screen.InboxFragment;
import de.danoeh.antennapod.ui.screen.PlaybackHistoryFragment;
import de.danoeh.antennapod.ui.screen.queue.QueueFragment;

public class SwipePreferencesFragment extends AnimatedPreferenceFragment {
    private static final String PREF_SWIPE_QUEUE = "prefSwipeQueue";
    private static final String PREF_SWIPE_INBOX = "prefSwipeInbox";
    private static final String PREF_SWIPE_EPISODES = "prefSwipeEpisodes";
    private static final String PREF_SWIPE_DOWNLOADS = "prefSwipeDownloads";
    private static final String PREF_SWIPE_FEED = "prefSwipeFeed";
    private static final String PREF_SWIPE_HISTORY = "prefSwipeHistory";
    private static final String PREF_SWIPE_FAVORITES = "prefSwipeFavorites";

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        addPreferencesFromResource(R.xml.preferences_swipe);

        setupSwipePreference(PREF_SWIPE_QUEUE, QueueFragment.TAG);
        setupSwipePreference(PREF_SWIPE_INBOX, InboxFragment.TAG);
        setupSwipePreference(PREF_SWIPE_EPISODES, AllEpisodesFragment.TAG);
        setupSwipePreference(PREF_SWIPE_DOWNLOADS, CompletedDownloadsFragment.TAG);
        setupSwipePreference(PREF_SWIPE_FEED, FeedItemlistFragment.TAG);
        setupSwipePreference(PREF_SWIPE_HISTORY, PlaybackHistoryFragment.TAG);
        setupSwipePreference(PREF_SWIPE_FAVORITES, FavoritesFragment.TAG);
    }

    private void setupSwipePreference(String preferenceKey, String fragmentTag) {
        findPreference(preferenceKey).setOnPreferenceClickListener(preference -> {
            new SwipeActionsDialog(requireContext(), fragmentTag).show(() -> { });
            return true;
        });
    }

    @Override
    public void onStart() {
        super.onStart();
        ((PreferenceActivity) getActivity()).getSupportActionBar().setTitle(R.string.swipeactions_label);
    }

}
