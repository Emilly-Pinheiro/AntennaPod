package de.danoeh.antennapod.storage.importexport;

import android.content.Context;
import android.util.Log;

import de.danoeh.antennapod.model.feed.Feed;
import org.apache.commons.io.IOUtils;

import java.io.IOException;
import java.io.InputStream;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.List;

abstract class HtmlExportWriter<T> {
    private static final String DOCUMENT_TEMPLATE = "html-export-template.html";
    private static final String FEED_TEMPLATE = "html-export-feed-template.html";

    final void write(List<T> items, Writer writer, Context context) throws IOException {
        Log.d(getTag(), "Starting to write document");

        String template = loadAssetTemplate(context, DOCUMENT_TEMPLATE);
        template = template.replace("{TITLE}", getTitle());
        String[] templateParts = template.split("\\{FEEDS\\}");
        String feedTemplate = loadAssetTemplate(context, FEED_TEMPLATE);

        writer.append(templateParts[0]);
        writeEntries(items, writer, context, feedTemplate);
        writer.append(templateParts[1]);

        Log.d(getTag(), "Finished writing document");
    }

    protected static String loadAssetTemplate(Context context, String assetName) throws IOException {
        try (InputStream stream = context.getAssets().open(assetName)) {
            return IOUtils.toString(stream, StandardCharsets.UTF_8);
        }
    }

    protected static void writeFeed(Writer writer, Feed feed, String feedTemplate) throws IOException {
        String feedInfo = feedTemplate
                .replace("{FEED_IMG}", safeString(feed.getImageUrl()))
                .replace("{FEED_TITLE}", safeString(feed.getTitle()))
                .replace("{FEED_LINK}", safeString(feed.getLink()))
                .replace("{FEED_WEBSITE}", safeString(feed.getDownloadUrl()));
        writer.append(feedInfo);
    }

    private static String safeString(String value) {
        return value != null ? value : "";
    }

    protected abstract String getTag();

    protected abstract String getTitle();

    protected abstract void writeEntries(List<T> items, Writer writer, Context context, String feedTemplate)
            throws IOException;
}
