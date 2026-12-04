package de.danoeh.antennapod.ui.preferences.screen.about;

import java.io.IOException;
import java.util.List;

public class TranslatorsFragment extends SimpleIconListFragment<SimpleIconListAdapter.ListItem> {

    @Override
    protected void configureListView() {
        getListView().setSelector(android.R.color.transparent);
    }

    @Override
    protected List<SimpleIconListAdapter.ListItem> loadItems() throws IOException {
        return loadCsvAsset("translators.csv", info -> new SimpleIconListAdapter.ListItem(info[0], info[1], null));
    }
}
