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
                        entries.add(new DeviceModelCodeReference("Google", "Pixel 9", "G2YBB", "US", "https://support.google.com/pixelphone/answer/14958126?hl=en"));
        entries.add(new DeviceModelCodeReference("Google", "Pixel 9 Pro", "GR83Y", "US", "https://support.google.com/pixelphone/answer/14958126?hl=en"));
        entries.add(new DeviceModelCodeReference("Google", "Pixel 9 Pro XL", "GGX8B", "US", "https://support.google.com/pixelphone/answer/14958126?hl=en"));
        entries.add(new DeviceModelCodeReference("Google", "Pixel 9a", "GXQ96", "5G Sub-6", "https://store.google.com/us/product/pixel_9a_specs"));
        entries.add(new DeviceModelCodeReference("OnePlus", "OnePlus 13", "CPH2653", "Europe", "https://www.oneplus.com/uk/pstisoc"));
        entries.add(new DeviceModelCodeReference("OnePlus", "OnePlus Nord CE5", "CPH2719", "UK / Europe", "https://www.oneplus.com/uk/pstisoc"));
        entries.add(new DeviceModelCodeReference("OnePlus", "OnePlus 15", "CPH2747", "Manufacturer-listed model code; market variant may differ", "https://www.oneplus.com/uk/pstisoc"));
        entries.add(new DeviceModelCodeReference("OnePlus", "OnePlus 15R", "CPH2769", "Manufacturer-listed model code; market variant may differ", "https://www.oneplus.com/uk/pstisoc"));
        entries.add(new DeviceModelCodeReference("OnePlus", "OnePlus 13R", "CPH2645", "Manufacturer-listed model code; market variant may differ", "https://www.oneplus.com/uk/pstisoc"));
        entries.add(new DeviceModelCodeReference("OnePlus", "OnePlus 12", "CPH2581", "Manufacturer-listed model code; market variant may differ", "https://www.oneplus.com/uk/pstisoc"));
        entries.add(new DeviceModelCodeReference("OnePlus", "OnePlus 12R", "CPH2609", "Manufacturer-listed model code; market variant may differ", "https://www.oneplus.com/uk/pstisoc"));
        entries.add(new DeviceModelCodeReference("OnePlus", "OnePlus Open", "CPH2551", "Manufacturer-listed model code; market variant may differ", "https://www.oneplus.com/uk/pstisoc"));
        entries.add(new DeviceModelCodeReference("OnePlus", "OnePlus Nord 5", "CPH2709", "Manufacturer-listed model code; market variant may differ", "https://www.oneplus.com/uk/pstisoc"));
        entries.add(new DeviceModelCodeReference("OnePlus", "OnePlus Nord 4", "CPH2663", "Manufacturer-listed model code; market variant may differ", "https://www.oneplus.com/uk/pstisoc"));
        entries.add(new DeviceModelCodeReference("OnePlus", "OnePlus Nord CE 4 Lite", "CPH2621", "Manufacturer-listed model code; market variant may differ", "https://www.oneplus.com/uk/pstisoc"));
        entries.add(new DeviceModelCodeReference("OnePlus", "OnePlus 11", "CPH2449", "Manufacturer-listed model code; market variant may differ", "https://www.oneplus.com/uk/pstisoc"));
        entries.add(new DeviceModelCodeReference("OnePlus", "OnePlus Nord 3", "CPH2493", "Manufacturer-listed model code; market variant may differ", "https://www.oneplus.com/uk/pstisoc"));
        entries.add(new DeviceModelCodeReference("OnePlus", "OnePlus 10T", "CPH2415", "Manufacturer-listed model code; market variant may differ", "https://www.oneplus.com/uk/pstisoc"));
        entries.add(new DeviceModelCodeReference("OnePlus", "OnePlus Nord CE 3 Lite", "CPH2465", "Manufacturer-listed model code; market variant may differ", "https://www.oneplus.com/uk/pstisoc"));
        entries.add(new DeviceModelCodeReference("OnePlus", "OnePlus 10 Pro", "NE2213", "Manufacturer-listed model code; market variant may differ", "https://www.oneplus.com/uk/pstisoc"));
        entries.add(new DeviceModelCodeReference("OnePlus", "OnePlus Nord CE 2 Lite", "CPH2409", "Manufacturer-listed model code; market variant may differ", "https://www.oneplus.com/uk/pstisoc"));
        entries.add(new DeviceModelCodeReference("OnePlus", "OnePlus 9 Pro", "LE2123", "Manufacturer-listed model code; market variant may differ", "https://www.oneplus.com/uk/pstisoc"));
        entries.add(new DeviceModelCodeReference("OnePlus", "OnePlus 9", "LE2113", "Manufacturer-listed model code; market variant may differ", "https://www.oneplus.com/uk/pstisoc"));
        entries.add(new DeviceModelCodeReference("OnePlus", "OnePlus Nord 2T", "CPH2399", "Manufacturer-listed model code; market variant may differ", "https://www.oneplus.com/uk/pstisoc"));
        entries.add(new DeviceModelCodeReference("OnePlus", "OnePlus Nord CE 2", "IV2201", "Manufacturer-listed model code; market variant may differ", "https://www.oneplus.com/uk/pstisoc"));
        entries.add(new DeviceModelCodeReference("OnePlus", "OnePlus Nord 2", "DN2103", "Manufacturer-listed model code; market variant may differ", "https://www.oneplus.com/uk/pstisoc"));
        entries.add(new DeviceModelCodeReference("OnePlus", "OnePlus Nord CE", "EB2103", "Manufacturer-listed model code; market variant may differ", "https://www.oneplus.com/uk/pstisoc"));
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
