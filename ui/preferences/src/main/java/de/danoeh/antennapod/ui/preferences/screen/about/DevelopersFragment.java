package de.danoeh.antennapod.ui.preferences.screen.about;

import de.danoeh.antennapod.ui.common.IntentUtils;

import java.io.IOException;
import java.util.List;

public class DevelopersFragment extends SimpleIconListFragment<SimpleIconListAdapter.ListItem> {

    @Override
    protected List<SimpleIconListAdapter.ListItem> loadItems() throws IOException {
        return loadCsvAsset("developers.csv", info -> new SimpleIconListAdapter.ListItem(
                info[0], info[2], "https://avatars2.githubusercontent.com/u/" + info[1] + "?s=60&v=4"));
    }

    @Override
    protected void onItemClicked(SimpleIconListAdapter.ListItem item) {
        IntentUtils.openInBrowser(getContext(), "https://github.com/" + item.title);
    }
}
