package de.danoeh.antennapod.parser.transcript;

import org.jsoup.Jsoup;

import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import de.danoeh.antennapod.model.feed.Transcript;
import de.danoeh.antennapod.model.feed.TranscriptSegment;

public class VttTranscriptParser extends CueBasedTranscriptParser {
    private static final Pattern TIMESTAMP_PATTERN =
            Pattern.compile("^(?:([0-9]{1,2}):)?([0-9]{2}):([0-9]{2})\\.([0-9]{3})$");

    private static final Pattern VOICE_SPAN =
            Pattern.compile("<v(?:\\.[^\\t\\n\\r &<>.]+)*[ \\t]([^\\n\\r&>]+)>");

    private String speaker = "";
    private TranscriptSegment segment = null;

    public static Transcript parse(String str) {
        return new VttTranscriptParser().parseTranscript(str);
    }

    @Override
    protected Pattern getTimestampPattern() {
        return TIMESTAMP_PATTERN;
    }

    @Override
    protected String normalizeEndTimestamp(String rawEnd) {
        return rawEnd.trim().split("[ \\t]")[0];
    }

    @Override
    protected boolean abortOnInvalidTiming() {
        return true;
    }

    @Override
    protected boolean isCuePayloadTerminator(String line) {
        return line.isEmpty();
    }

    @Override
    protected void processCue(CueTimings timings, String payload,
                              Transcript transcript, Set<String> speakers) {
        Matcher matcher = VOICE_SPAN.matcher(payload);
        if (matcher.find()) {
            speaker = matcher.group(1);
            speakers.add(speaker);
        }

        String text = Jsoup.parse(payload).text();

        if (segment != null && segment.getSpeaker().equals(speaker)
                && timings.end() - segment.getStartTime() < TranscriptParser.MAX_SPAN) {
            segment.append(timings.end(), text);
        } else {
            if (segment != null) {
                transcript.addSegment(segment);
            }
            segment = new TranscriptSegment(timings.start(), timings.end(), text, speaker);
        }

        if (segment.getEndTime() - segment.getStartTime() >= TranscriptParser.MIN_SPAN) {
            transcript.addSegment(segment);
            segment = null;
        }
    }

    @Override
    protected void onFinish(Transcript transcript) {
        if (segment != null) {
            transcript.addSegment(segment);
        }
    }
}
