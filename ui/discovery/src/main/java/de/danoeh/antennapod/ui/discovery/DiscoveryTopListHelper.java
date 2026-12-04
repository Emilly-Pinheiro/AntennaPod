package de.danoeh.antennapod.ui.discovery;

import android.content.Context;
import android.content.SharedPreferences;

import de.danoeh.antennapod.net.discovery.BuildConfig;
import de.danoeh.antennapod.net.discovery.ItunesTopListLoader;
import de.danoeh.antennapod.net.discovery.PodcastSearchResult;
import de.danoeh.antennapod.storage.database.DBReader;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.schedulers.Schedulers;

import java.util.List;
import java.util.Locale;

class DiscoveryTopListHelper {
    private final SharedPreferences prefs;

    DiscoveryTopListHelper(Context context) {
        this.prefs = context.getSharedPreferences(ItunesTopListLoader.PREFS, Context.MODE_PRIVATE);
    }

    String getCountryCode() {
        return prefs.getString(ItunesTopListLoader.PREF_KEY_COUNTRY_CODE, Locale.getDefault().getCountry());
    }

    void setCountryCode(String countryCode) {
        prefs.edit().putString(ItunesTopListLoader.PREF_KEY_COUNTRY_CODE, countryCode).apply();
    }

    boolean isHidden() {
        return prefs.getBoolean(ItunesTopListLoader.PREF_KEY_HIDDEN_DISCOVERY_COUNTRY, false);
    }

    void setHidden(boolean hidden) {
        prefs.edit().putBoolean(ItunesTopListLoader.PREF_KEY_HIDDEN_DISCOVERY_COUNTRY, hidden).apply();
    }

    boolean needsConfirmation() {
        //noinspection ConstantConditions
        return BuildConfig.FLAVOR.equals("free")
                && prefs.getBoolean(ItunesTopListLoader.PREF_KEY_NEEDS_CONFIRM, true);
    }

    void confirmDiscovery() {
        prefs.edit().putBoolean(ItunesTopListLoader.PREF_KEY_NEEDS_CONFIRM, false).apply();
    }

    Observable<List<PodcastSearchResult>> loadTopList(Context context, String countryCode, int count) {
        ItunesTopListLoader loader = new ItunesTopListLoader(context);
        return Observable.fromCallable(() -> loader.loadToplist(countryCode, count, DBReader.getFeedList()))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread());
    }
}
