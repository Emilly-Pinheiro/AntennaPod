package de.danoeh.antennapod.ui.echo.screen;

import android.content.Context;
import android.view.LayoutInflater;
import de.danoeh.antennapod.storage.database.DBReader;
import de.danoeh.antennapod.storage.database.StatisticsItem;
import de.danoeh.antennapod.ui.echo.R;
import de.danoeh.antennapod.ui.echo.background.WaveformBackground;

public class HoursPlayedScreen extends EchoScreen {

    public HoursPlayedScreen(Context context, LayoutInflater layoutInflater) {
        super(context, layoutInflater);
        viewBinding.aboveLabel.setText(R.string.echo_hours_this_year);
        viewBinding.backgroundImage.setImageDrawable(new WaveformBackground(context));
    }

    private void display(long totalTime, int playedPodcasts) {
        viewBinding.largeLabel.setText(String.format(getEchoLanguage(), "%d", totalTime / 3600));
        viewBinding.belowLabel.setText(context.getResources()
                .getQuantityString(R.plurals.echo_hours_podcasts, playedPodcasts, playedPodcasts));
    }

    @Override
    public void startLoading(DBReader.StatisticsResult statisticsResult) {
        int playedPodcasts = 0;
        long totalTime = 0;
        for (StatisticsItem item : statisticsResult.feedTime) {
            totalTime += item.timePlayed;
            if (item.timePlayed > 0) {
                playedPodcasts++;
            }
        }
        display(totalTime, playedPodcasts);
    }
}
