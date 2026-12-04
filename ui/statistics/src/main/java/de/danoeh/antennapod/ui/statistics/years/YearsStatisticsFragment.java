package de.danoeh.antennapod.ui.statistics.years;

import android.view.Menu;
import androidx.annotation.NonNull;
import de.danoeh.antennapod.storage.database.DBReader;
import de.danoeh.antennapod.ui.statistics.BaseStatisticsFragment;
import de.danoeh.antennapod.ui.statistics.R;

import java.util.List;

/**
 * Displays the yearly statistics screen
 */
public class YearsStatisticsFragment
        extends BaseStatisticsFragment<List<DBReader.MonthlyStatisticsItem>, YearStatisticsListAdapter> {
    private static final String TAG = YearsStatisticsFragment.class.getSimpleName();

    @Override
    protected String getLogTag() {
        return TAG;
    }

    @Override
    protected YearStatisticsListAdapter createAdapter() {
        return new YearStatisticsListAdapter(getContext());
    }

    @Override
    protected List<DBReader.MonthlyStatisticsItem> loadData() {
        return DBReader.getMonthlyTimeStatistics();
    }

    @Override
    protected void onDataLoaded(List<DBReader.MonthlyStatisticsItem> result) {
        listAdapter.update(result);
    }

    @Override
    public void onPrepareOptionsMenu(@NonNull Menu menu) {
        super.onPrepareOptionsMenu(menu);
        menu.findItem(R.id.statistics_reset).setVisible(true);
        menu.findItem(R.id.statistics_filter).setVisible(false);
    }
}
