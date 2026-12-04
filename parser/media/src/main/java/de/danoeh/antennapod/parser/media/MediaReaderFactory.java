package de.danoeh.antennapod.parser.media;

import de.danoeh.antennapod.parser.media.id3.ChapterReader;
import de.danoeh.antennapod.parser.media.id3.ID3ReaderException;
import de.danoeh.antennapod.parser.media.id3.Id3MetadataReader;
import de.danoeh.antennapod.parser.media.m4a.M4AChapterReader;
import de.danoeh.antennapod.parser.media.m4a.M4AMetadataReader;
import de.danoeh.antennapod.parser.media.vorbis.VorbisCommentChapterReader;
import de.danoeh.antennapod.parser.media.vorbis.VorbisCommentMetadataReader;
import de.danoeh.antennapod.parser.media.vorbis.VorbisCommentReaderException;
import org.apache.commons.io.input.CountingInputStream;

import java.io.BufferedInputStream;
import java.util.Collections;

public final class MediaReaderFactory {
    private MediaReaderFactory() {
    }

    public static MediaChapterReader createChapterReader(MediaFormatDetector.Format format) {
        return switch (format) {
            case ID3 -> input -> {
                try {
                    ChapterReader reader = new ChapterReader(new CountingInputStream(input));
                    reader.readInputStream();
                    return reader.getChapters();
                } catch (ID3ReaderException e) {
                    throw new MediaReaderException(e);
                }
            };
            case OGG, FLAC -> input -> {
                try {
                    VorbisCommentChapterReader reader =
                            new VorbisCommentChapterReader(new BufferedInputStream(input));
                    reader.readInputStream();
                    return reader.getChapters();
                } catch (VorbisCommentReaderException e) {
                    throw new MediaReaderException(e);
                }
            };
            case M4A -> input -> {
                M4AChapterReader reader = new M4AChapterReader(new BufferedInputStream(input));
                reader.readInputStream();
                return reader.getChapters();
            };
            default -> input -> Collections.emptyList();
        };
    }

    public static MediaMetadataReader createMetadataReader(MediaFormatDetector.Format format) {
        return switch (format) {
            case ID3 -> input -> {
                try {
                    Id3MetadataReader reader = new Id3MetadataReader(
                            new CountingInputStream(new BufferedInputStream(input)));
                    reader.readInputStream();
                    return reader.getComment();
                } catch (ID3ReaderException e) {
                    throw new MediaReaderException(e);
                }
            };
            case OGG, FLAC -> input -> {
                try {
                    VorbisCommentMetadataReader reader = new VorbisCommentMetadataReader(input);
                    reader.readInputStream();
                    return reader.getDescription();
                } catch (VorbisCommentReaderException e) {
                    throw new MediaReaderException(e);
                }
            };
            case M4A -> input -> {
                M4AMetadataReader reader = new M4AMetadataReader(new BufferedInputStream(input));
                reader.readInputStream();
                return reader.getDescription();
            };
            default -> input -> null;
        };
    }
}
