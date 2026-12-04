package de.danoeh.antennapod.ui.screen.subscriptions;

import de.danoeh.antennapod.event.FeedItemEvent;
import de.danoeh.antennapod.model.feed.SubscriptionsFilter;
import de.danoeh.antennapod.storage.preferences.UserPreferences;
import de.danoeh.antennapod.ui.BaseFilterDialog;
import de.danoeh.antennapod.ui.FilterGroup;
import org.greenrobot.eventbus.EventBus;

import java.util.Collections;
import java.util.Set;

public class SubscriptionsFilterDialog extends BaseFilterDialog {

    @Override
    protected FilterGroup[] getFilterGroups() {
        return SubscriptionsFilterGroup.values();
    }

    @Override
    protected String[] getInitialFilterValues() {
        return UserPreferences.getSubscriptionsFilter().getValues();
    }

    @Override
    public void onFilterChanged(Set<String> filterValues) {
        SubscriptionsFilter subscriptionsFilter = new SubscriptionsFilter(filterValues.toArray(new String[0]));
        UserPreferences.setSubscriptionsFilter(subscriptionsFilter);
        EventBus.getDefault().post(new FeedItemEvent(Collections.emptyList(), true));
    }
}
