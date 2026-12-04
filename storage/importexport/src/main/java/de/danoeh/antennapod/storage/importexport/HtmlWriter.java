package de.danoeh.antennapod.storage.importexport;

import android.content.Context;
import de.danoeh.antennapod.model.feed.Feed;
import java.io.IOException;
import java.io.Writer;
import java.util.List;

/** Writes HTML documents. */
public class HtmlWriter extends HtmlExportWriter<Feed> {
    private static final String TAG = "HtmlWriter";

    /**
     * Takes a list of feeds and a writer and writes those into an HTML
     * document.
     */
    public static void writeDocument(List<Feed> feeds, Writer writer, Context context)
            throws IllegalArgumentException, IllegalStateException, IOException {
        new HtmlWriter().write(feeds, writer, context);
    }

    @Override
    protected String getTag() {
        return TAG;
    }

    @Override
    protected String getTitle() {
        return "Subscriptions";
    }

    @Override
    protected void writeEntries(List<Feed> feeds, Writer writer, Context context, String feedTemplate)
            throws IOException {
        for (Feed feed : feeds) {
            if (feed.getState() != Feed.STATE_SUBSCRIBED) {
                continue;
            }
            writer.append("<li><div>");
            writeFeed(writer, feed, feedTemplate);
            writer.append("</div></li>\n");
        }
    }
}
