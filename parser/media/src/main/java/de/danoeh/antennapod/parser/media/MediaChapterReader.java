package de.danoeh.antennapod.parser.media;

import de.danoeh.antennapod.model.feed.Chapter;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

public interface MediaChapterReader {
    List<Chapter> readChapters(InputStream input) throws IOException, MediaReaderException;
}
