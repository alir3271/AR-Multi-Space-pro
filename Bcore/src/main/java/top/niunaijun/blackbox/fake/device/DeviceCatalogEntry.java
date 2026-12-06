package top.niunaijun.blackbox.fake.device;

/** Model-only catalog item; it is not a complete firmware identity. */
public final class DeviceCatalogEntry {
    public final String id;
    public final String manufacturer;
    public final String model;
    public final String category;

    public DeviceCatalogEntry(String id, String manufacturer, String model, String category) {
        this.id = id;
        this.manufacturer = manufacturer;
        this.model = model;
        this.category = category;
    }

    @Override public String toString() { return manufacturer + " " + model; }
}
