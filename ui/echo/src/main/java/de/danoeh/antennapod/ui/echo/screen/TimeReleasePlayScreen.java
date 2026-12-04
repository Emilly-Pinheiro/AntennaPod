package de.danoeh.antennapod.ui.echo.screen;

import android.content.Context;
import android.view.LayoutInflater;
import de.danoeh.antennapod.storage.database.DBReader;
import de.danoeh.antennapod.ui.common.Converter;
import de.danoeh.antennapod.ui.echo.EchoConfig;
import de.danoeh.antennapod.ui.echo.R;
import de.danoeh.antennapod.ui.echo.background.RotatingSquaresBackground;

public class TimeReleasePlayScreen extends EchoScreen {
    private static final String TAG = "TimeReleasePlayScreen";

    public TimeReleasePlayScreen(Context context, LayoutInflater layoutInflater) {
        super(context, layoutInflater);
        viewBinding.aboveLabel.setText(R.string.echo_listened_after_title);
        viewBinding.backgroundImage.setImageDrawable(new RotatingSquaresBackground(context));
    }

    private void display(long timeBetweenReleaseAndPlay) {
        if (timeBetweenReleaseAndPlay <= 1000L * 3600 * 24 * 2.5) {
            viewBinding.largeLabel.setText(R.string.echo_listened_after_emoji_run);
            viewBinding.belowLabel.setText(R.string.echo_listened_after_comment_addict);
        } else {
            viewBinding.largeLabel.setText(R.string.echo_listened_after_emoji_yoga);
            viewBinding.belowLabel.setText(R.string.echo_listened_after_comment_easy);
        }
        viewBinding.smallLabel.setText(context.getString(R.string.echo_listened_after_time,
                Converter.getDurationStringLocalized(
                        getLocalizedResources(getEchoLanguage()), timeBetweenReleaseAndPlay, true)));
    }

    @Override
    public void startLoading(DBReader.StatisticsResult statisticsResult) {
        super.startLoading(statisticsResult);
        loadAsync(TAG,
                () -> DBReader.getTimeBetweenReleaseAndPlayback(EchoConfig.jan1(), Long.MAX_VALUE),
                this::display);
    }
}
