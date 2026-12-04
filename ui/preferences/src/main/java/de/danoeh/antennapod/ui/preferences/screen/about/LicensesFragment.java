package de.danoeh.antennapod.ui.preferences.screen.about;

import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.transition.MaterialSharedAxis;
import de.danoeh.antennapod.ui.common.IntentUtils;
import de.danoeh.antennapod.ui.preferences.R;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class LicensesFragment extends SimpleIconListFragment<LicensesFragment.LicenseItem> {

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setEnterTransition(new MaterialSharedAxis(MaterialSharedAxis.X, true));
        setReturnTransition(new MaterialSharedAxis(MaterialSharedAxis.X, false));
    }

    @Override
    protected List<LicenseItem> loadItems() throws Exception {
        List<LicenseItem> licenses = new ArrayList<>();
        try (InputStream stream = requireContext().getAssets().open("licenses.xml")) {
            DocumentBuilder docBuilder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
            NodeList libraryList = docBuilder.parse(stream).getElementsByTagName("library");
            for (int i = 0; i < libraryList.getLength(); i++) {
                NamedNodeMap lib = libraryList.item(i).getAttributes();
                licenses.add(new LicenseItem(
                        lib.getNamedItem("name").getTextContent(),
                        String.format("By %s, %s license",
                                lib.getNamedItem("author").getTextContent(),
                                lib.getNamedItem("license").getTextContent()),
                        null,
                        lib.getNamedItem("website").getTextContent(),
                        lib.getNamedItem("licenseText").getTextContent()));
            }
        }
        return licenses;
    }

    static class LicenseItem extends SimpleIconListAdapter.ListItem {
        final String licenseUrl;
        final String licenseTextFile;

        LicenseItem(String title, String subtitle, String imageUrl, String licenseUrl, String licenseTextFile) {
            super(title, subtitle, imageUrl);
            this.licenseUrl = licenseUrl;
            this.licenseTextFile = licenseTextFile;
        }
    }

    @Override
    protected void onItemClicked(LicenseItem item) {
        CharSequence[] items = {"View website", "View license"};
        new MaterialAlertDialogBuilder(getContext())
                .setTitle(item.title)
                .setItems(items, (dialog, which) -> {
                    if (which == 0) {
                        IntentUtils.openInBrowser(getContext(), item.licenseUrl);
                    } else if (which == 1) {
                        showLicenseText(item.licenseTextFile);
                    }
                }).show();
    }

    private void showLicenseText(String licenseTextFile) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                getContext().getAssets().open(licenseTextFile), "UTF-8"))) {
            StringBuilder licenseText = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                licenseText.append(line).append("\n");
            }

            new MaterialAlertDialogBuilder(getContext())
                    .setMessage(licenseText)
                    .show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onStart() {
        super.onStart();
        ((AppCompatActivity) getActivity()).getSupportActionBar().setTitle(R.string.licenses);
    }
}
