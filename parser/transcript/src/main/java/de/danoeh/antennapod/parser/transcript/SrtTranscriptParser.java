package de.danoeh.antennapod.parser.transcript;

import org.apache.commons.lang3.StringUtils;

import java.util.Set;
import java.util.regex.Pattern;

import de.danoeh.antennapod.model.feed.Transcript;
import de.danoeh.antennapod.model.feed.TranscriptSegment;

public class SrtTranscriptParser extends CueBasedTranscriptParser {
    private static final Pattern TIMECODE_PATTERN = Pattern.compile("^([0-9]{2}):([0-9]{2}):([0-9]{2}),([0-9]{3})$");

    private String speaker = "";
    private String prevSpeaker = "";
    private String segmentBody = "";
    private long spanStartTimecode = -1L;
    private long endTimecode = -1L;
    private long duration = 0L;

    public static Transcript parse(String str) {
        return new SrtTranscriptParser().parseTranscript(str);
    }

    @Override
    protected Pattern getTimestampPattern() {
        return TIMECODE_PATTERN;
    }

    @Override
    protected void processCue(CueTimings timings, String payload,
                              Transcript transcript, Set<String> speakers) {
        long spanEndTimecode = endTimecode;
        long startTimecode = timings.start();
        endTimecode = timings.end();

        if (spanStartTimecode == -1) {
            spanStartTimecode = startTimecode;
        }
        duration += endTimecode - startTimecode;

        String body = payload;
        if (body.contains(": ") || body.endsWith(":")) {
            String[] parts = body.trim().split(":");
            if (parts.length < 2) {
                return;
            }
            prevSpeaker = speaker;
            speaker = parts[0];
            speakers.add(speaker);
            body = StringUtils.strip(parts[1]);
            if (StringUtils.isNotEmpty(prevSpeaker) && !StringUtils.equals(speaker, prevSpeaker)) {
                if (StringUtils.isNotEmpty(segmentBody)) {
                    transcript.addSegment(new TranscriptSegment(spanStartTimecode,
                            spanEndTimecode, segmentBody, prevSpeaker));
                    duration = 0L;
                    spanStartTimecode = startTimecode;
                    segmentBody = body;
                    return;
                }
            }
        } else if (StringUtils.isNotEmpty(prevSpeaker) && StringUtils.isEmpty(speaker)) {
            speaker = prevSpeaker;
        }

        segmentBody += " " + body;
        segmentBody = StringUtils.trim(segmentBody);
        if (duration >= TranscriptParser.MIN_SPAN && endTimecode > spanStartTimecode) {
            transcript.addSegment(new TranscriptSegment(spanStartTimecode, endTimecode, segmentBody, speaker));
            duration = 0L;
            spanStartTimecode = -1L;
            segmentBody = "";
        }
    }

    @Override
    protected void onFinish(Transcript transcript) {
        if (!StringUtils.isBlank(segmentBody) && endTimecode > spanStartTimecode) {
            segmentBody = StringUtils.trim(segmentBody);
            transcript.addSegment(new TranscriptSegment(spanStartTimecode, endTimecode, segmentBody, speaker));
        }
    }

    static long parseTimecode(String timecode) {
        return new SrtTranscriptParser().parseTimestamp(timecode);
    }
}
