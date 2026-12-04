package de.danoeh.antennapod.parser.feed.namespace;

import android.text.TextUtils;

import androidx.core.text.HtmlCompat;
import de.danoeh.antennapod.parser.feed.HandlerState;
import de.danoeh.antennapod.parser.feed.element.SyndElement;
import de.danoeh.antennapod.parser.feed.util.DateUtils;
import de.danoeh.antennapod.parser.feed.util.SyndStringUtils;
import org.xml.sax.Attributes;

import de.danoeh.antennapod.model.feed.FeedItem;

import java.util.Locale;

/**
 * SAX-Parser for reading RSS-Feeds.
 */
public class Rss20 extends Namespace {

    private static final String TAG = "NSRSS20";

    public static final String CHANNEL = "channel";
    public static final String ITEM = "item";
    private static final String GUID = "guid";
    private static final String TITLE = "title";
    private static final String LINK = "link";
    private static final String DESCR = "description";
    private static final String PUBDATE = "pubDate";
    private static final String ENCLOSURE = "enclosure";
    private static final String IMAGE = "image";
    private static final String URL = "url";
    private static final String LANGUAGE = "language";

    private static final String ENC_URL = "url";
    private static final String ENC_LEN = "length";
    private static final String ENC_TYPE = "type";

    @Override
    public SyndElement handleElementStart(String localName, HandlerState state, Attributes attributes) {
        if (ITEM.equals(localName) && CHANNEL.equals(state.getTagstack().lastElement().getName())) {
            state.startNewItem();
        } else if (ENCLOSURE.equals(localName) && ITEM.equals(state.getTagstack().peek().getName())
                    && state.getCurrentItem() != null) {
            String url = attributes.getValue(ENC_URL);
            if (!TextUtils.isEmpty(url)) {
                attachEnclosureMedia(state.getCurrentItem(), url,
                        attributes.getValue(ENC_TYPE), attributes.getValue(ENC_LEN), 16384, TAG);
            }
        }
        return new SyndElement(localName, this);
    }

    @Override
    public void handleElementEnd(String localName, HandlerState state) {
        if (ITEM.equals(localName)) {
            if (state.getCurrentItem() != null) {
                FeedItem currentItem = state.getCurrentItem();
                // the title tag is optional in RSS 2.0. The description is used
                // as a title if the item has no title-tag.
                if (currentItem.getTitle() == null) {
                    currentItem.setTitle(currentItem.getDescription());
                }
            }
            state.finishCurrentItem();
        } else if (state.getTagstack().size() >= 2 && state.getContentBuf() != null) {
            String contentRaw = state.getContentBuf().toString();
            String content = SyndStringUtils.trimAllWhitespace(contentRaw);
            SyndElement topElement = state.getTagstack().peek();
            String top = topElement.getName();
            SyndElement secondElement = state.getSecondTag();
            String second = secondElement.getName();
            String third = null;
            if (state.getTagstack().size() >= 3) {
                third = state.getThirdTag().getName();
            }
            if (GUID.equals(top) && ITEM.equals(second)) {
                // some feed creators include an empty or non-standard guid-element in their feed,
                // which should be ignored
                if (!TextUtils.isEmpty(contentRaw) && state.getCurrentItem() != null) {
                    state.getCurrentItem().setItemIdentifier(contentRaw);
                }
            } else if (TITLE.equals(top)) {
                // Calling fromHtml only if needed because it is slow for huge feeds
                String contentFromHtml = HtmlCompat.fromHtml(content, HtmlCompat.FROM_HTML_MODE_COMPACT).toString();
                if (ITEM.equals(second) && state.getCurrentItem() != null) {
                    state.getCurrentItem().setTitle(contentFromHtml);
                } else if (CHANNEL.equals(second) && state.getFeed() != null) {
                    state.getFeed().setTitle(contentFromHtml);
                }
            } else if (LINK.equals(top)) {
                if (CHANNEL.equals(second) && state.getFeed() != null) {
                    state.getFeed().setLink(content);
                } else if (ITEM.equals(second) && state.getCurrentItem() != null) {
                    state.getCurrentItem().setLink(content);
                }
            } else if (PUBDATE.equals(top) && ITEM.equals(second) && state.getCurrentItem() != null) {
                state.getCurrentItem().setPubDate(DateUtils.parseOrNullIfFuture(content));
            } else if (URL.equals(top) && IMAGE.equals(second) && CHANNEL.equals(third)) {
                // prefer itunes:image
                if (state.getFeed() != null && state.getFeed().getImageUrl() == null) {
                    state.getFeed().setImageUrl(content);
                }
            } else if (DESCR.equals(localName)) {
                if (CHANNEL.equals(second) && state.getFeed() != null) {
                    // Calling fromHtml only if needed because it is slow for huge feeds
                    String contentFromHtml = HtmlCompat.fromHtml(content, HtmlCompat.FROM_HTML_MODE_COMPACT).toString();
                    state.getFeed().setDescription(contentFromHtml);
                } else if (ITEM.equals(second) && state.getCurrentItem() != null) {
                    state.getCurrentItem().setDescriptionIfLonger(content); // fromHtml here breaks \n when not html
                }
            } else if (LANGUAGE.equals(localName) && state.getFeed() != null) {
                state.getFeed().setLanguage(content.toLowerCase(Locale.US));
            }
        }
    }

}
