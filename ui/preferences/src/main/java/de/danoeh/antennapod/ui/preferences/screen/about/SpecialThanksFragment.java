package de.danoeh.antennapod.ui.preferences.screen.about;

import de.danoeh.antennapod.ui.common.IntentUtils;

import java.io.IOException;
import java.util.List;

public class SpecialThanksFragment extends SimpleIconListFragment<SpecialThanksFragment.SpecialMemberItem> {

    @Override
    protected List<SpecialMemberItem> loadItems() throws IOException {
        return loadCsvAsset("special_thanks.csv", info -> new SpecialMemberItem(info[0], info[1], info[2], info[3]));
    }

    static class SpecialMemberItem extends SimpleIconListAdapter.ListItem {
        final String githubUsername;

        SpecialMemberItem(String title, String subtitle, String imageUrl, String gitHubUsername) {
            super(title, subtitle, imageUrl);
            this.githubUsername = gitHubUsername;
        }
    }

    @Override
    protected void onItemClicked(SpecialMemberItem item) {
        IntentUtils.openInBrowser(getContext(), "https://github.com/" + item.githubUsername);
    }
}
