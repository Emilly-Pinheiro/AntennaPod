package de.danoeh.antennapod.net.sync.gpoddernet.mapper;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import de.danoeh.antennapod.net.sync.serviceinterface.EpisodeAction;
import de.danoeh.antennapod.net.sync.serviceinterface.EpisodeActionChanges;
import de.danoeh.antennapod.net.sync.serviceinterface.SubscriptionChanges;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class ResponseMapper {

    public static SubscriptionChanges readSubscriptionChangesFromJsonObject(@NonNull JSONObject object)
            throws JSONException {
        List<String> added = readUrlList(object, "add");
        List<String> removed = readUrlList(object, "remove");
        long timestamp = object.getLong("timestamp");
        return new SubscriptionChanges(added, removed, timestamp);
    }

    private static List<String> readUrlList(@NonNull JSONObject object, String key) throws JSONException {
        List<String> urls = new LinkedList<>();
        JSONArray jsonUrls = object.getJSONArray(key);
        for (int i = 0; i < jsonUrls.length(); i++) {
            String url = jsonUrls.getString(i);
            // gpodder escapes colons unnecessarily
            url = url.replace("%3A", ":");
            urls.add(url);
        }
        return urls;
    }

    public static JSONObject writeSubscriptionChangesToJsonObject(List<String> added, List<String> removed)
            throws JSONException {
        JSONObject requestObject = new JSONObject();
        requestObject.put("add", new JSONArray(added));
        requestObject.put("remove", new JSONArray(removed));
        return requestObject;
    }

    public static JSONArray writeEpisodeActionsToJsonArray(List<EpisodeAction> episodeActions, int from, int to,
                                                           @Nullable String deviceId) throws JSONException {
        JSONArray list = new JSONArray();
        for (int i = from; i < to; i++) {
            EpisodeAction episodeAction = episodeActions.get(i);
            JSONObject obj = episodeAction.writeToJsonObject();
            if (obj != null) {
                if (deviceId != null) {
                    obj.put("device", deviceId);
                }
                list.put(obj);
            }
        }
        return list;
    }

    public static EpisodeActionChanges readEpisodeActionsFromJsonObject(@NonNull JSONObject object)
            throws JSONException {

        List<EpisodeAction> episodeActions = new ArrayList<>();

        long timestamp = object.getLong("timestamp");
        JSONArray jsonActions = object.getJSONArray("actions");
        for (int i = 0; i < jsonActions.length(); i++) {
            JSONObject jsonAction = jsonActions.getJSONObject(i);
            EpisodeAction episodeAction = EpisodeAction.readFromJsonObject(jsonAction);
            if (episodeAction != null) {
                episodeActions.add(episodeAction);
            }
        }
        return new EpisodeActionChanges(episodeActions, timestamp);
    }
}
