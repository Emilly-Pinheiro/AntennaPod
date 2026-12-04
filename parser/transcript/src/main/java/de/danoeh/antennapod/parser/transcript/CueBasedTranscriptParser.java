package de.danoeh.antennapod.parser.transcript;

import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import de.danoeh.antennapod.model.feed.Transcript;

abstract class CueBasedTranscriptParser {

    protected record CueTimings(long start, long end) {}

    public final Transcript parseTranscript(String str) {
        if (StringUtils.isBlank(str)) {
            return null;
        }
        String normalized = str.replaceAll("\r\n?", "\n");
        List<String> lines = Arrays.asList(normalized.split("\n"));
        Iterator<String> iterator = lines.iterator();

        Transcript transcript = new Transcript();
        Set<String> speakers = new HashSet<>();

        while (iterator.hasNext()) {
            String line = iterator.next();
            if (!line.contains("-->")) {
                continue;
            }
            CueTimings timings = parseCueTimings(line);
            if (timings == null) {
                if (abortOnInvalidTiming()) {
                    return null;
                }
                continue;
            }
            String payload = parseCuePayload(iterator);
            processCue(timings, payload, transcript, speakers);
        }

        onFinish(transcript);
        if (transcript.getSegmentCount() == 0) {
            return null;
        }
        transcript.setSpeakers(speakers);
        return transcript;
    }

    protected long parseTimestamp(String timestamp) {
        Matcher matcher = getTimestampPattern().matcher(timestamp);
        if (!matcher.matches()) {
            return -1;
        }
        long hours = parseIntOrZero(matcher.group(1));
        long minutes = parseIntOrZero(matcher.group(2));
        long seconds = parseIntOrZero(matcher.group(3));
        long milliseconds = parseIntOrZero(matcher.group(4));
        return (hours * 60 * 60 * 1000) + (minutes * 60 * 1000) + (seconds * 1000) + milliseconds;
    }

    private static long parseIntOrZero(String value) {
        return StringUtils.isEmpty(value) ? 0 : Integer.parseInt(value);
    }

    private CueTimings parseCueTimings(String line) {
        String[] timestamps = line.split("-->");
        if (timestamps.length < 2) {
            return null;
        }
        long start = parseTimestamp(timestamps[0].trim());
        long end = parseTimestamp(normalizeEndTimestamp(timestamps[1]));
        if (start == -1 || end == -1) {
            return null;
        }
        return new CueTimings(start, end);
    }

    private String parseCuePayload(Iterator<String> iterator) {
        StringBuilder body = new StringBuilder();
        while (iterator.hasNext()) {
            String line = iterator.next();
            if (isCuePayloadTerminator(line)) {
                break;
            }
            body.append(StringUtils.strip(line));
            body.append(" ");
        }
        return StringUtils.strip(body.toString());
    }

    protected abstract Pattern getTimestampPattern();

    protected String normalizeEndTimestamp(String rawEnd) {
        return rawEnd.trim();
    }

    protected boolean abortOnInvalidTiming() {
        return false;
    }

    protected boolean isCuePayloadTerminator(String line) {
        return StringUtils.isBlank(line);
    }

    protected abstract void processCue(CueTimings timings, String payload,
                                       Transcript transcript, Set<String> speakers);

    protected abstract void onFinish(Transcript transcript);
}
