package de.danoeh.antennapod.parser.media;

import java.io.IOException;
import java.io.InputStream;

public interface MediaMetadataReader {
    String readDescription(InputStream input) throws IOException, MediaReaderException;
}
