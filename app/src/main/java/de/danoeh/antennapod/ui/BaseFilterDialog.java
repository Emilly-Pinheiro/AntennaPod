package de.danoeh.antennapod.ui;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.button.MaterialButtonToggleGroup;

import de.danoeh.antennapod.databinding.FilterDialogBinding;
import de.danoeh.antennapod.databinding.FilterDialogRowBinding;
import de.danoeh.antennapod.ui.common.ExpandedBottomSheetDialogFragment;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public abstract class BaseFilterDialog extends ExpandedBottomSheetDialogFragment {
    private LinearLayout rows;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        FilterDialogBinding binding = FilterDialogBinding.inflate(inflater);
        rows = binding.filterRows;

        for (FilterGroup item : getFilterGroups()) {
            FilterGroup.ItemProperties[] values = item.getValues();
            FilterDialogRowBinding rowBinding = FilterDialogRowBinding.inflate(inflater);
            rowBinding.getRoot().addOnButtonCheckedListener(
                    (group, checkedId, isChecked) -> onFilterChanged(getNewFilterValues()));
            rowBinding.buttonGroup.setWeightSum(values.length);
            rowBinding.filterButton1.setText(values[0].displayName);
            rowBinding.filterButton1.setTag(values[0].filterId);
            if (values.length == 2) {
                rowBinding.filterButton2.setText(values[1].displayName);
                rowBinding.filterButton2.setTag(values[1].filterId);
            } else {
                rowBinding.filterButton2.setVisibility(View.GONE);
            }
            rowBinding.filterButton1.setMaxLines(3);
            rowBinding.filterButton1.setSingleLine(false);
            rowBinding.filterButton2.setMaxLines(3);
            rowBinding.filterButton2.setSingleLine(false);
            rows.addView(rowBinding.getRoot());
        }

        binding.clearFilterButton.setOnClickListener(view -> {
            onFilterChanged(Collections.emptySet());
            for (int i = 0; i < rows.getChildCount(); i++) {
                if (rows.getChildAt(i) instanceof MaterialButtonToggleGroup) {
                    ((MaterialButtonToggleGroup) rows.getChildAt(i)).clearChecked();
                }
            }
        });

        for (String filterId : getInitialFilterValues()) {
            if (!TextUtils.isEmpty(filterId)) {
                Button button = binding.getRoot().findViewWithTag(filterId);
                if (button != null) {
                    ((MaterialButtonToggleGroup) button.getParent()).check(button.getId());
                }
            }
        }
        return binding.getRoot();
    }

    protected Set<String> getNewFilterValues() {
        final Set<String> newFilterValues = new HashSet<>();
        for (int i = 0; i < rows.getChildCount(); i++) {
            if (!(rows.getChildAt(i) instanceof MaterialButtonToggleGroup)) {
                continue;
            }
            MaterialButtonToggleGroup group = (MaterialButtonToggleGroup) rows.getChildAt(i);
            if (group.getCheckedButtonId() == View.NO_ID) {
                continue;
            }
            String tag = (String) group.findViewById(group.getCheckedButtonId()).getTag();
            if (tag == null) {
                continue;
            }
            newFilterValues.add(tag);
        }
        return newFilterValues;
    }

    protected abstract FilterGroup[] getFilterGroups();

    protected abstract String[] getInitialFilterValues();

    public abstract void onFilterChanged(Set<String> newFilterValues);
}
