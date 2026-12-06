package top.niunaijun.blackbox.fake.device;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Read-only manufacturer model-number references for compatibility QA.
 * Entries are not connected to DeviceSpoofManager or guest runtime assignment.
 */
public final class DeviceModelCodeReference {
    public final String manufacturer;
    public final String marketingName;
    public final String modelNumber;
    public final String region;
    public final String sourceUrl;

    private DeviceModelCodeReference(String manufacturer, String marketingName,
                                     String modelNumber, String region, String sourceUrl) {
        this.manufacturer = manufacturer;
        this.marketingName = marketingName;
        this.modelNumber = modelNumber;
        this.region = region;
        this.sourceUrl = sourceUrl;
    }

    private static final List<DeviceModelCodeReference> ENTRIES;
    static {
        List<DeviceModelCodeReference> entries = new ArrayList<>();
        entries.add(new DeviceModelCodeReference("Samsung", "Galaxy S24 Ultra", "SM-S928B/DS", "Pakistan / international", "https://www.samsung.com/pk/support/model/SM-S928BLBQPKD/"));
        entries.add(new DeviceModelCodeReference("Samsung", "Galaxy S24+", "SM-S926B", "Europe / international", "https://images.samsung.com/is/content/samsung/assets/de/pdf/promotions/Disclaimer_YouMake_Public.pdf"));
        entries.add(new DeviceModelCodeReference("Samsung", "Galaxy S24", "SM-S921B", "Europe / international", "https://images.samsung.com/is/content/samsung/assets/in/tnc/bkc-bopis-benefits-tnc.pdf"));
        entries.add(new DeviceModelCodeReference("Google", "Pixel 9", "G2YBB", "US", "https://support.google.com/pixelphone/answer/14958126?hl=en"));
        entries.add(new DeviceModelCodeReference("Google", "Pixel 9 Pro", "GR83Y", "US", "https://support.google.com/pixelphone/answer/14958126?hl=en"));
        entries.add(new DeviceModelCodeReference("Google", "Pixel 9 Pro XL", "GGX8B", "US", "https://support.google.com/pixelphone/answer/14958126?hl=en"));
        entries.add(new DeviceModelCodeReference("Google", "Pixel 9a", "GXQ96", "5G Sub-6", "https://store.google.com/us/product/pixel_9a_specs"));
        entries.add(new DeviceModelCodeReference("OnePlus", "OnePlus 13", "CPH2653", "Europe", "https://www.oneplus.com/content/dam/oneplus/2024/eu/store/safety_guide/OnePlus_13_Quick_Guide.pdf"));
        entries.add(new DeviceModelCodeReference("OnePlus", "OnePlus Nord CE5", "CPH2719", "UK / Europe", "https://www.oneplus.com/content/dam/oneplus/2025/pstisoc/OnePlus_Nord_CE5_CPH2719_SoC.pdf"));
        ENTRIES = Collections.unmodifiableList(entries);
    }

    public static List<DeviceModelCodeReference> getAll() {
        return ENTRIES;
    }

    public static List<DeviceModelCodeReference> search(String query) {
        String needle = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        if (needle.isEmpty()) return getAll();
        List<DeviceModelCodeReference> matches = new ArrayList<>();
        for (DeviceModelCodeReference entry : ENTRIES) {
            if (entry.manufacturer.toLowerCase(Locale.ROOT).contains(needle)
                    || entry.marketingName.toLowerCase(Locale.ROOT).contains(needle)
                    || entry.modelNumber.toLowerCase(Locale.ROOT).contains(needle)
                    || entry.region.toLowerCase(Locale.ROOT).contains(needle)) {
                matches.add(entry);
            }
        }
        return Collections.unmodifiableList(matches);
    }
}
