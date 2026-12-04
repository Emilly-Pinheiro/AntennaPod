package de.danoeh.antennapod.wearos

import android.app.Application
import de.danoeh.antennapod.model.feed.Feed
import de.danoeh.antennapod.net.sync.wearinterface.WearDataPaths
import de.danoeh.antennapod.wearos.sync.WearDataRepository

class FeedListViewModel(
    application: Application
) : WearListViewModel<Feed>(application, WearDataPaths.SUBSCRIPTIONS, WearDataRepository.feedsByPath)
