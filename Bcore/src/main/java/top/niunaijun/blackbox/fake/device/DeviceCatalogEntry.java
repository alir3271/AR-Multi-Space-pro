package top.niunaijun.blackbox.fake.device;

/** Model-only catalog item; not a complete firmware or hardware identity. */
public final class DeviceCatalogEntry {
    public final String id;
    /** Android Build.MANUFACTURER value. */
    public final String manufacturer;
    /** Android Build.BRAND value. */
    public final String brand;
    public final String model;
    public final String category;

    public DeviceCatalogEntry(String id, String manufacturer, String model, String category) {
        this(id,
             ("Redmi".equalsIgnoreCase(manufacturer) || "POCO".equalsIgnoreCase(manufacturer)) ? "Xiaomi" : manufacturer,
             manufacturer,
             model,
             category);
    }

    public DeviceCatalogEntry(String id, String manufacturer, String brand, String model, String category) {
        this.id = id;
        this.manufacturer = manufacturer;
        this.brand = brand == null ? manufacturer.toLowerCase(java.util.Locale.US) : brand.toLowerCase(java.util.Locale.US);
        this.model = model;
        this.category = category;
    }

    @Override public String toString() { return manufacturer + " " + model; }
}
