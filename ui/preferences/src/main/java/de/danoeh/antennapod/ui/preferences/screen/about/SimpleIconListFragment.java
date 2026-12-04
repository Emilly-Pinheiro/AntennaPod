package de.danoeh.antennapod.ui.preferences.screen.about;

import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.ListFragment;

import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.schedulers.Schedulers;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public abstract class SimpleIconListFragment<T extends SimpleIconListAdapter.ListItem> extends ListFragment {
    private Disposable itemsLoader;
    private final List<T> items = new ArrayList<>();

    protected interface CsvRowMapper<T> {
        T map(String[] columns);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        getListView().setDivider(null);
        configureListView();

        itemsLoader = Single.fromCallable(this::loadItems)
                .subscribeOn(Schedulers.computation())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                        loadedItems -> {
                            items.clear();
                            items.addAll(loadedItems);
                            setListAdapter(new SimpleIconListAdapter<>(getContext(), items));
                        },
                        error -> Toast.makeText(getContext(), error.getMessage(), Toast.LENGTH_LONG).show()
                );
    }

    protected void configureListView() {
    }

    protected abstract List<T> loadItems() throws Exception;

    protected void onItemClicked(T item) {
    }

    protected List<T> loadCsvAsset(String assetFileName, CsvRowMapper<T> mapper) throws IOException {
        List<T> result = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                requireContext().getAssets().open(assetFileName), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                result.add(mapper.map(line.split(";")));
            }
        }
        return result;
    }

    @Override
    public void onListItemClick(@NonNull ListView l, @NonNull View v, int position, long id) {
        super.onListItemClick(l, v, position, id);
        if (position >= 0 && position < items.size()) {
            onItemClicked(items.get(position));
        }
    }

    @Override
    public void onStop() {
        super.onStop();
        if (itemsLoader != null) {
            itemsLoader.dispose();
        }
    }
}
