package de.danoeh.antennapod.ui.discovery;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.GridView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.google.android.material.appbar.MaterialToolbar;

import de.danoeh.antennapod.net.discovery.PodcastSearchResult;
import de.danoeh.antennapod.ui.appstartintent.OnlineFeedviewActivityStarter;
import io.reactivex.rxjava3.disposables.Disposable;

import java.util.ArrayList;
import java.util.List;

public abstract class BaseOnlineSearchFragment extends Fragment {
    protected OnlineSearchAdapter adapter;
    protected GridView gridView;
    protected ProgressBar progressBar;
    protected TextView txtvError;
    protected Button butRetry;
    protected TextView txtvEmpty;
    protected MaterialToolbar toolbar;
    protected List<PodcastSearchResult> searchResults;
    protected Disposable disposable;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_online_search, container, false);
        gridView = root.findViewById(R.id.gridView);
        adapter = new OnlineSearchAdapter(getActivity(), new ArrayList<>());
        gridView.setAdapter(adapter);

        toolbar = root.findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> getParentFragmentManager().popBackStack());

        gridView.setOnItemClickListener((parent, view1, position, id) -> {
            PodcastSearchResult podcast = searchResults.get(position);
            if (podcast.feedUrl == null) {
                return;
            }
            startActivity(new OnlineFeedviewActivityStarter(getContext(), podcast.feedUrl).getIntent());
        });

        progressBar = root.findViewById(R.id.progressBar);
        txtvError = root.findViewById(R.id.txtvError);
        butRetry = root.findViewById(R.id.butRetry);
        txtvEmpty = root.findViewById(android.R.id.empty);

        onSearchViewReady(root);
        return root;
    }

    protected abstract void onSearchViewReady(View root);

    @Override
    public void onDestroy() {
        super.onDestroy();
        disposeLoader();
        adapter = null;
    }

    protected void disposeLoader() {
        if (disposable != null) {
            disposable.dispose();
        }
    }

    protected void showOnlyProgressBar() {
        gridView.setVisibility(View.GONE);
        txtvError.setVisibility(View.GONE);
        butRetry.setVisibility(View.GONE);
        txtvEmpty.setVisibility(View.GONE);
        progressBar.setVisibility(View.VISIBLE);
    }

    protected void showSearchResults(List<PodcastSearchResult> result) {
        this.searchResults = result;
        progressBar.setVisibility(View.GONE);
        adapter.clear();
        if (result != null && !result.isEmpty()) {
            gridView.setVisibility(View.VISIBLE);
            txtvEmpty.setVisibility(View.GONE);
            adapter.addAll(result);
            adapter.notifyDataSetInvalidated();
        } else {
            gridView.setVisibility(View.GONE);
            txtvEmpty.setVisibility(View.VISIBLE);
        }
    }

    protected void showError(String message, View.OnClickListener retryListener) {
        progressBar.setVisibility(View.GONE);
        txtvError.setText(message);
        txtvError.setVisibility(View.VISIBLE);
        butRetry.setOnClickListener(retryListener);
        butRetry.setVisibility(View.VISIBLE);
    }
}
