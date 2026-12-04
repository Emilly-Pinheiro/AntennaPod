package de.danoeh.antennapod.ui;

public interface FilterGroup {
    ItemProperties[] getValues();

    class ItemProperties {
        public final int displayName;
        public final String filterId;

        public ItemProperties(int displayName, String filterId) {
            this.displayName = displayName;
            this.filterId = filterId;
        }
    }
}
