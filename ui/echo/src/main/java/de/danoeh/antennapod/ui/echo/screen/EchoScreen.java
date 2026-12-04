package de.danoeh.antennapod.ui.echo.screen;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import androidx.annotation.NonNull;
import de.danoeh.antennapod.storage.database.DBReader;
import de.danoeh.antennapod.ui.echo.R;
import de.danoeh.antennapod.ui.echo.databinding.SimpleEchoScreenBinding;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.functions.Consumer;
import io.reactivex.rxjava3.schedulers.Schedulers;

import java.util.Locale;
import java.util.concurrent.Callable;

public abstract class EchoScreen {
    protected final Context context;
    protected final SimpleEchoScreenBinding viewBinding;
    private Disposable disposable;

    public EchoScreen(Context context, LayoutInflater layoutInflater) {
        this.context = context;
        this.viewBinding = SimpleEchoScreenBinding.inflate(layoutInflater);
    }

    protected final Locale getEchoLanguage() {
        boolean hasTranslation = !context.getString(R.string.echo_listened_after_title)
                .equals(getLocalizedResources(Locale.US).getString(R.string.echo_listened_after_title));
        if (hasTranslation) {
            return Locale.getDefault();
        } else {
            return Locale.US;
        }
    }

    @NonNull
    protected Resources getLocalizedResources(Locale desiredLocale) {
        Configuration conf = context.getResources().getConfiguration();
        conf = new Configuration(conf);
        conf.setLocale(desiredLocale);
        Context localizedContext = context.createConfigurationContext(conf);
        return localizedContext.getResources();
    }

    public void postInvalidate() {
        viewBinding.backgroundImage.postInvalidate();
    }

    public View getView() {
        return viewBinding.getRoot();
    }

    protected <T> void loadAsync(String logTag, Callable<T> loader, Consumer<T> onLoaded) {
        if (disposable != null) {
            disposable.dispose();
        }
        disposable = Observable.fromCallable(loader)
                .subscribeOn(Schedulers.computation())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(onLoaded, error -> Log.e(logTag, Log.getStackTraceString(error)));
    }

    public void startLoading(DBReader.StatisticsResult statisticsResult) {
        // Do nothing by default
    }
}
