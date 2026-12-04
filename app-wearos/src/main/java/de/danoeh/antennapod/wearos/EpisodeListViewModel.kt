package de.danoeh.antennapod.wearos

import android.app.Application
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import de.danoeh.antennapod.model.feed.FeedItem
import de.danoeh.antennapod.wearos.sync.WearDataRepository

class EpisodeListViewModel(
    application: Application,
    path: String
) : WearListViewModel<FeedItem>(application, path, WearDataRepository.episodesByPath) {

    companion object {
        fun factory(path: String): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                EpisodeListViewModel(checkNotNull(get(ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY)), path)
            }
        }
    }
}
