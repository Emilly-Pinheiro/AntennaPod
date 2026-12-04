package de.danoeh.antennapod.actionbutton;

import android.content.Context;
import android.util.Log;
import de.danoeh.antennapod.R;
import de.danoeh.antennapod.storage.database.DBWriter;
import de.danoeh.antennapod.event.FeedItemEvent;
import de.danoeh.antennapod.event.MessageEvent;
import de.danoeh.antennapod.model.feed.FeedItem;
import de.danoeh.antennapod.model.feed.FeedMedia;
import org.greenrobot.eventbus.EventBus;

import java.util.Collections;

public class PlayActionButton extends StartPlaybackActionButton {
    private static final String TAG = "PlayActionButton";

    public PlayActionButton(FeedItem item) {
        super(item);
    }

    @Override
    protected boolean onBeforeStartPlayback(Context context, FeedMedia media) {
        if (!media.fileExists()) {
            Log.i(TAG, "Missing episode. Will update the database now.");
            media.setDownloaded(false, 0);
            media.setLocalFileUrl(null);
            DBWriter.setMediaDownloadInformation(media);
            EventBus.getDefault().post(new FeedItemEvent(Collections.singletonList(media.getItem()), false));
            EventBus.getDefault().post(new MessageEvent(context.getString(R.string.error_file_not_found)));
            return false;
        }
        return true;
    }
}
