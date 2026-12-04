package de.danoeh.antennapod.parser.feed.namespace;

import android.text.TextUtils;
import android.util.Log;

import de.danoeh.antennapod.model.feed.FeedItem;
import de.danoeh.antennapod.model.feed.FeedMedia;
import de.danoeh.antennapod.parser.feed.HandlerState;
import de.danoeh.antennapod.parser.feed.element.SyndElement;
import de.danoeh.antennapod.parser.feed.util.MimeTypeUtils;
import org.xml.sax.Attributes;

public abstract class Namespace {
    /** Called by a Feedhandler when in startElement and it detects a namespace element
     *     @return The SyndElement to push onto the stack
     * */
    public abstract SyndElement handleElementStart(String localName, HandlerState state, Attributes attributes);
    
    /** Called by a Feedhandler when in endElement and it detects a namespace element 
     * */
    public abstract void handleElementEnd(String localName, HandlerState state);

    protected static long parseMediaSize(String sizeStr, long minValidSize, String logTag) {
        long size = 0;
        if (!TextUtils.isEmpty(sizeStr)) {
            try {
                size = Long.parseLong(sizeStr);
                if (size < minValidSize) {
                    size = 0;
                }
            } catch (NumberFormatException e) {
                Log.d(logTag, "Length attribute could not be parsed.");
            }
        }
        return size;
    }

    protected static void attachEnclosureMedia(FeedItem item, String url, String typeAttr,
                                               String sizeStr, long minValidSize, String logTag) {
        String mimeType = MimeTypeUtils.getMimeType(typeAttr, url);
        boolean isValidMedia = MimeTypeUtils.isMediaFile(mimeType);
        if (!isValidMedia && item.getMedia() == null && !MimeTypeUtils.isImageFile(mimeType)) {
            isValidMedia = true;
            mimeType = "audio/*";
        }
        if (isValidMedia && !item.hasMedia()) {
            long size = parseMediaSize(sizeStr, minValidSize, logTag);
            item.setMedia(new FeedMedia(item, url, size, mimeType));
        }
    }
}
