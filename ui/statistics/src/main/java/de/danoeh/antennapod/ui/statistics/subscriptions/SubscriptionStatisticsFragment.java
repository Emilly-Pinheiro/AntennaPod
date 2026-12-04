package de.danoeh.antennapod.ui.statistics.subscriptions;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import androidx.annotation.NonNull;
import de.danoeh.antennapod.storage.database.DBReader;
import de.danoeh.antennapod.ui.statistics.BaseStatisticsFragment;
import de.danoeh.antennapod.ui.statistics.R;
import de.danoeh.antennapod.ui.statistics.StatisticsFragment;

import java.util.Collections;

/**
 * Displays the 'playback statistics' screen
 */
public class SubscriptionStatisticsFragment
        extends BaseStatisticsFragment<DBReader.StatisticsResult, PlaybackStatisticsListAdapter> {
    private static final String TAG = SubscriptionStatisticsFragment.class.getSimpleName();

    private DBReader.StatisticsResult statisticsResult;
    private boolean includeMarkedAsPlayed;
    private long timeFilterFrom;
    private long timeFilterTo;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHasOptionsMenu(true);
    }

    @Override
    protected String getLogTag() {
        return TAG;
    }

    @Override
    protected PlaybackStatisticsListAdapter createAdapter() {
        return new PlaybackStatisticsListAdapter(this);
    }

    @Override
    protected void onBeforeLoad() {
        SharedPreferences prefs = getContext().getSharedPreferences(StatisticsFragment.PREF_NAME, Context.MODE_PRIVATE);
        includeMarkedAsPlayed = prefs.getBoolean(StatisticsFragment.PREF_INCLUDE_MARKED_PLAYED, false);
        timeFilterFrom = prefs.getLong(StatisticsFragment.PREF_FILTER_FROM, 0);
        timeFilterTo = prefs.getLong(StatisticsFragment.PREF_FILTER_TO, Long.MAX_VALUE);
    }

    @Override
    protected DBReader.StatisticsResult loadData() {
        DBReader.StatisticsResult statisticsData = DBReader.getStatistics(
                includeMarkedAsPlayed, timeFilterFrom, timeFilterTo);
        Collections.sort(statisticsData.feedTime, (item1, item2) ->
                Long.compare(item2.timePlayed, item1.timePlayed));
        return statisticsData;
    }

    @Override
    protected void onDataLoaded(DBReader.StatisticsResult result) {
        statisticsResult = result;
        // When "from" is "today", set it to today
        listAdapter.setTimeFilter(includeMarkedAsPlayed, Math.max(
                        Math.min(timeFilterFrom, System.currentTimeMillis()), result.oldestDate),
                Math.min(timeFilterTo, System.currentTimeMillis()));
        listAdapter.update(result.feedTime);
    }

    @Override
    public void onPrepareOptionsMenu(@NonNull Menu menu) {
        super.onPrepareOptionsMenu(menu);
        menu.findItem(R.id.statistics_reset).setVisible(true);
        menu.findItem(R.id.statistics_filter).setVisible(true);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.statistics_filter) {
            if (statisticsResult != null) {
                new StatisticsFilterDialog(getContext(), statisticsResult.oldestDate).show();
            }
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
