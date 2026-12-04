package de.danoeh.antennapod.ui.screen.feed;

import de.danoeh.antennapod.model.feed.FeedItemFilter;
import de.danoeh.antennapod.ui.BaseFilterDialog;
import de.danoeh.antennapod.ui.FilterGroup;

public abstract class ItemFilterDialog extends BaseFilterDialog {
    protected static final String ARGUMENT_FILTER = "filter";

    @Override
    protected FilterGroup[] getFilterGroups() {
        return FeedItemFilterGroup.values();
    }

    @Override
    protected String[] getInitialFilterValues() {
        FeedItemFilter filter = (FeedItemFilter) getArguments().getSerializable(ARGUMENT_FILTER);
        return filter.getValues();
    }
}
