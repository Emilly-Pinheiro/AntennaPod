package de.danoeh.antennapod.ui.echo.screen;

import android.content.Context;
import android.view.LayoutInflater;
import de.danoeh.antennapod.model.feed.FeedItem;
import de.danoeh.antennapod.storage.database.DBReader;
import de.danoeh.antennapod.storage.preferences.UserPreferences;
import de.danoeh.antennapod.ui.common.Converter;
import de.danoeh.antennapod.ui.echo.EchoConfig;
import de.danoeh.antennapod.ui.echo.R;
import de.danoeh.antennapod.ui.echo.background.StripesBackground;
import de.danoeh.antennapod.ui.episodes.PlaybackSpeedUtils;

import java.util.Calendar;

public class QueueScreen extends EchoScreen {
    private static final String TAG = "QueueScreen";

    public QueueScreen(Context context, LayoutInflater layoutInflater) {
        super(context, layoutInflater);
        viewBinding.backgroundImage.setImageDrawable(new StripesBackground(context));
    }

    private void display(int queueNumEpisodes, long queueSecondsLeft) {
        viewBinding.largeLabel.setText(String.format(getEchoLanguage(), "%d", queueSecondsLeft / 3600));
        viewBinding.belowLabel.setText(context.getResources().getQuantityString(
                R.plurals.echo_queue_hours_waiting, queueNumEpisodes, queueNumEpisodes));

        Calendar dec31 = Calendar.getInstance();
        dec31.set(Calendar.DAY_OF_MONTH, 31);
        dec31.set(Calendar.MONTH, Calendar.DECEMBER);
        int daysUntilNextYear = Math.max(1,
                dec31.get(Calendar.DAY_OF_YEAR) - Calendar.getInstance().get(Calendar.DAY_OF_YEAR) + 1);
        long secondsPerDay = queueSecondsLeft / daysUntilNextYear;
        String timePerDay = Converter.getDurationStringLocalized(
                getLocalizedResources(getEchoLanguage()), secondsPerDay * 1000, true);
        double hoursPerDay = secondsPerDay / 3600.0;
        int nextYear = EchoConfig.RELEASE_YEAR + 1;
        if (hoursPerDay < 1.5) {
            viewBinding.aboveLabel.setText(R.string.echo_queue_title_clean);
            viewBinding.smallLabel.setText(
                    context.getString(R.string.echo_queue_hours_clean, timePerDay, nextYear));
        } else if (hoursPerDay <= 24) {
            viewBinding.aboveLabel.setText(R.string.echo_queue_title_many);
            viewBinding.smallLabel.setText(
                    context.getString(R.string.echo_queue_hours_normal, timePerDay, nextYear));
        } else {
            viewBinding.aboveLabel.setText(R.string.echo_queue_title_many);
            viewBinding.smallLabel.setText(context.getString(R.string.echo_queue_hours_much, timePerDay, nextYear));
        }
    }

    @Override
    public void startLoading(DBReader.StatisticsResult statisticsResult) {
        loadAsync(TAG, DBReader::getQueue, queue -> {
            long queueSecondsLeft = 0;
            for (FeedItem item : queue) {
                float playbackSpeed = 1;
                if (UserPreferences.timeRespectsSpeed()) {
                    playbackSpeed = PlaybackSpeedUtils.getCurrentPlaybackSpeed(item.getMedia());
                }
                if (item.getMedia() != null) {
                    long itemTimeLeft = item.getMedia().getDuration() - item.getMedia().getPosition();
                    queueSecondsLeft += (long) (itemTimeLeft / playbackSpeed);
                }
            }
            queueSecondsLeft /= 1000;
            display(queue.size(), queueSecondsLeft);
        });
    }
}
