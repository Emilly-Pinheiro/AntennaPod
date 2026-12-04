package de.danoeh.antennapod.ui.statistics.downloads;

import android.view.Menu;

import androidx.annotation.NonNull;

import de.danoeh.antennapod.storage.database.DBReader;
import de.danoeh.antennapod.ui.statistics.BaseStatisticsFragment;
import de.danoeh.antennapod.ui.statistics.R;

import java.util.Collections;

/**
 * Displays the 'download statistics' screen
 */
public class DownloadStatisticsFragment
        extends BaseStatisticsFragment<DBReader.StatisticsResult, DownloadStatisticsListAdapter> {
    private static final String TAG = DownloadStatisticsFragment.class.getSimpleName();

    @Override
    protected boolean shouldSubscribeToStatisticsEvents() {
        return false;
    }

    @Override
    protected String getLogTag() {
        return TAG;
    }

    @Override
    protected DownloadStatisticsListAdapter createAdapter() {
        return new DownloadStatisticsListAdapter(getContext(), this);
    }

    @Override
    protected DBReader.StatisticsResult loadData() {
        // Filters do not matter here
        DBReader.StatisticsResult statisticsData = DBReader.getStatistics(false, 0, Long.MAX_VALUE);
        Collections.sort(statisticsData.feedTime, (item1, item2) ->
                Long.compare(item2.totalDownloadSize, item1.totalDownloadSize));
        return statisticsData;
    }

    @Override
    protected void onDataLoaded(DBReader.StatisticsResult result) {
        listAdapter.update(result.feedTime);
    }

    @Override
    public void onPrepareOptionsMenu(@NonNull Menu menu) {
        super.onPrepareOptionsMenu(menu);
        menu.findItem(R.id.statistics_reset).setVisible(false);
        menu.findItem(R.id.statistics_filter).setVisible(false);
    }
}
