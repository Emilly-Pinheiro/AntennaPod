package de.danoeh.antennapod.ui.statistics;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import de.danoeh.antennapod.event.StatisticsEvent;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.schedulers.Schedulers;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

public abstract class BaseStatisticsFragment<T, A extends RecyclerView.Adapter<?>> extends Fragment {
    private Disposable disposable;
    private RecyclerView statisticsList;
    private ProgressBar progressBar;
    protected A listAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.statistics_fragment, container, false);
        statisticsList = root.findViewById(R.id.statistics_list);
        progressBar = root.findViewById(R.id.progressBar);
        listAdapter = createAdapter();
        statisticsList.setLayoutManager(new LinearLayoutManager(getContext()));
        statisticsList.setAdapter(listAdapter);
        if (shouldSubscribeToStatisticsEvents()) {
            EventBus.getDefault().register(this);
        }
        return root;
    }

    @Override
    public void onStart() {
        super.onStart();
        refreshStatistics();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (shouldSubscribeToStatisticsEvents()) {
            EventBus.getDefault().unregister(this);
        }
        if (disposable != null) {
            disposable.dispose();
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void statisticsEvent(StatisticsEvent event) {
        refreshStatistics();
    }

    protected void refreshStatistics() {
        progressBar.setVisibility(View.VISIBLE);
        statisticsList.setVisibility(View.GONE);
        if (disposable != null) {
            disposable.dispose();
        }
        onBeforeLoad();
        disposable = Observable.fromCallable(this::loadData)
                .subscribeOn(Schedulers.computation())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    onDataLoaded(result);
                    progressBar.setVisibility(View.GONE);
                    statisticsList.setVisibility(View.VISIBLE);
                }, error -> Log.e(getLogTag(), Log.getStackTraceString(error)));
    }

    protected boolean shouldSubscribeToStatisticsEvents() {
        return true;
    }

    protected void onBeforeLoad() {
    }

    protected abstract String getLogTag();

    protected abstract A createAdapter();

    protected abstract T loadData();

    protected abstract void onDataLoaded(T result);
}
