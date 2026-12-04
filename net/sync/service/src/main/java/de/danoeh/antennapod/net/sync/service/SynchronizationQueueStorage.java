package de.danoeh.antennapod.net.sync.service;

import android.content.Context;
import android.content.SharedPreferences;

import de.danoeh.antennapod.net.sync.serviceinterface.EpisodeAction;
import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import de.danoeh.antennapod.storage.preferences.SynchronizationSettings;

public class SynchronizationQueueStorage {

    private static final String NAME = "synchronization";
    private static final String QUEUED_EPISODE_ACTIONS = "sync_queued_episode_actions";
    private static final String QUEUED_FEEDS_REMOVED = "sync_removed";
    private static final String QUEUED_FEEDS_ADDED = "sync_added";
    private final SharedPreferences sharedPreferences;

    public SynchronizationQueueStorage(Context context) {
        this.sharedPreferences = context.getSharedPreferences(NAME, Context.MODE_PRIVATE);
    }

    public ArrayList<EpisodeAction> getQueuedEpisodeActions() {
        ArrayList<EpisodeAction> actions = new ArrayList<>();
        try {
            String json = getSharedPreferences()
                    .getString(QUEUED_EPISODE_ACTIONS, "[]");
            JSONArray queue = new JSONArray(json);
            for (int i = 0; i < queue.length(); i++) {
                actions.add(EpisodeAction.readFromJsonObject(queue.getJSONObject(i)));
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return actions;
    }

    public ArrayList<String> getQueuedRemovedFeeds() {
        return getQueuedFeeds(QUEUED_FEEDS_REMOVED);
    }

    public ArrayList<String> getQueuedAddedFeeds() {
        return getQueuedFeeds(QUEUED_FEEDS_ADDED);
    }

    private ArrayList<String> getQueuedFeeds(String key) {
        ArrayList<String> feedUrls = new ArrayList<>();
        try {
            String json = getSharedPreferences().getString(key, "[]");
            JSONArray queue = new JSONArray(json);
            for (int i = 0; i < queue.length(); i++) {
                feedUrls.add(queue.getString(i));
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return feedUrls;
    }

    public void clearEpisodeActionQueue() {
        getSharedPreferences().edit()
                .putString(QUEUED_EPISODE_ACTIONS, "[]").apply();

    }

    public void clearFeedQueues() {
        getSharedPreferences().edit()
                .putString(QUEUED_FEEDS_ADDED, "[]")
                .putString(QUEUED_FEEDS_REMOVED, "[]")
                .apply();
    }

    protected void clearQueue() {
        SynchronizationSettings.resetTimestamps();
        getSharedPreferences().edit()
                .putString(QUEUED_EPISODE_ACTIONS, "[]")
                .putString(QUEUED_FEEDS_ADDED, "[]")
                .putString(QUEUED_FEEDS_REMOVED, "[]")
                .apply();

    }

    protected void enqueueFeedAdded(String downloadUrl) {
        enqueueFeedChange(downloadUrl, QUEUED_FEEDS_ADDED, QUEUED_FEEDS_REMOVED);
    }

    /** Remove feed entries that conflict with the given list of current local subscriptions.
     * <>
     * This is only relevant for old clients that have legacy data. In newer versions, `enqueueFeedAdded`
     * and `enqueueFeedAdded` already take care of removing conflicting entries.
     * */
    protected void removeLegacyConflictingFeedEntries(Collection<String> currentLocalSubscriptions) {
        List<String> removedQueue = this.getQueuedRemovedFeeds();
        List<String> addedQueue = this.getQueuedAddedFeeds();
        removedQueue.removeAll(currentLocalSubscriptions);
        addedQueue.removeAll(removedQueue);
        sharedPreferences.edit()
                .putString(QUEUED_FEEDS_ADDED, addedQueue.toString())
                .putString(QUEUED_FEEDS_REMOVED, removedQueue.toString())
                .apply();
    }

    protected void enqueueFeedRemoved(String downloadUrl) {
        enqueueFeedChange(downloadUrl, QUEUED_FEEDS_REMOVED, QUEUED_FEEDS_ADDED);
    }

    private void enqueueFeedChange(String downloadUrl, String targetKey, String conflictingKey) {
        SharedPreferences sharedPreferences = getSharedPreferences();
        try {
            JSONArray targetQueue = new JSONArray(sharedPreferences.getString(targetKey, "[]"));
            targetQueue.put(downloadUrl);
            JSONArray conflictingQueue = new JSONArray(sharedPreferences.getString(conflictingKey, "[]"));
            conflictingQueue.remove(indexOf(downloadUrl, conflictingQueue));
            sharedPreferences.edit()
                    .putString(targetKey, targetQueue.toString())
                    .putString(conflictingKey, conflictingQueue.toString())
                    .apply();
        } catch (JSONException jsonException) {
            jsonException.printStackTrace();
        }
    }

    private int indexOf(String string, JSONArray array) {
        try {
            for (int i = 0; i < array.length(); i++) {
                if (array.getString(i).equals(string)) {
                    return i;
                }
            }
        } catch (JSONException jsonException) {
            jsonException.printStackTrace();
        }
        return -1;
    }

    protected void enqueueEpisodeAction(EpisodeAction action) {
        SharedPreferences sharedPreferences = getSharedPreferences();
        String json = sharedPreferences.getString(QUEUED_EPISODE_ACTIONS, "[]");
        try {
            JSONArray queue = new JSONArray(json);
            queue.put(action.writeToJsonObject());
            sharedPreferences.edit().putString(
                    QUEUED_EPISODE_ACTIONS, queue.toString()
            ).apply();
        } catch (JSONException jsonException) {
            jsonException.printStackTrace();
        }
    }

    private SharedPreferences getSharedPreferences() {
        return sharedPreferences;
    }
}
