package top.niunaijun.blackbox.fake.device;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Model-name reference catalog for compatibility QA.
 * This catalog intentionally does not invent build fingerprints, serials, or hardware IDs.
 */
public final class DeviceCatalog {
    private static final String[][] ROWS = {
        {"samsung-galaxy-z-fold6","Samsung","Galaxy Z Fold6","Foldable"},
        {"samsung-galaxy-z-fold5","Samsung","Galaxy Z Fold5","Foldable"},
        {"samsung-galaxy-z-flip6","Samsung","Galaxy Z Flip6","Foldable"},
        {"samsung-galaxy-z-flip5","Samsung","Galaxy Z Flip5","Foldable"},
        {"samsung-galaxy-tab-s9-ultra","Samsung","Galaxy Tab S9 Ultra","Tablet"},
        {"samsung-galaxy-tab-s9","Samsung","Galaxy Tab S9","Tablet"},
        {"samsung-galaxy-s24-ultra","Samsung","Galaxy S24 Ultra","Phone"},
        {"samsung-galaxy-s24-plus","Samsung","Galaxy S24+","Phone"},
        {"samsung-galaxy-s24","Samsung","Galaxy S24","Phone"},
        {"samsung-galaxy-s23-ultra","Samsung","Galaxy S23 Ultra","Phone"},
        {"samsung-galaxy-s23-plus","Samsung","Galaxy S23+","Phone"},
        {"samsung-galaxy-s23","Samsung","Galaxy S23","Phone"},
        {"samsung-galaxy-s22-ultra","Samsung","Galaxy S22 Ultra","Phone"},
        {"samsung-galaxy-s22-plus","Samsung","Galaxy S22+","Phone"},
        {"samsung-galaxy-s22","Samsung","Galaxy S22","Phone"},
        {"samsung-galaxy-s21-ultra","Samsung","Galaxy S21 Ultra","Phone"},
        {"samsung-galaxy-s21-fe","Samsung","Galaxy S21 FE","Phone"},
        {"samsung-galaxy-s21","Samsung","Galaxy S21","Phone"},
        {"samsung-galaxy-s20-fe","Samsung","Galaxy S20 FE","Phone"},
        {"samsung-galaxy-note20-ultra","Samsung","Galaxy Note20 Ultra","Phone"},
        {"samsung-galaxy-a55","Samsung","Galaxy A55 5G","Phone"},
        {"samsung-galaxy-a54","Samsung","Galaxy A54 5G","Phone"},
        {"samsung-galaxy-a35","Samsung","Galaxy A35 5G","Phone"},
        {"samsung-galaxy-a34","Samsung","Galaxy A34 5G","Phone"},
        {"samsung-galaxy-a25","Samsung","Galaxy A25 5G","Phone"},
        {"samsung-galaxy-a15","Samsung","Galaxy A15","Phone"},
        {"google-pixel-tablet","Google","Pixel Tablet","Tablet"},
        {"google-pixel-9-pro-xl","Google","Pixel 9 Pro XL","Phone"},
        {"google-pixel-9-pro","Google","Pixel 9 Pro","Phone"},
        {"google-pixel-9","Google","Pixel 9","Phone"},
        {"google-pixel-8-pro","Google","Pixel 8 Pro","Phone"},
        {"google-pixel-8","Google","Pixel 8","Phone"},
        {"google-pixel-8a","Google","Pixel 8a","Phone"},
        {"google-pixel-7-pro","Google","Pixel 7 Pro","Phone"},
        {"google-pixel-7","Google","Pixel 7","Phone"},
        {"google-pixel-7a","Google","Pixel 7a","Phone"},
        {"google-pixel-6-pro","Google","Pixel 6 Pro","Phone"},
        {"google-pixel-6","Google","Pixel 6","Phone"},
        {"google-pixel-6a","Google","Pixel 6a","Phone"},
        {"xiaomi-pad-6","Xiaomi","Pad 6","Tablet"},
        {"xiaomi-pad-6s-pro","Xiaomi","Pad 6S Pro 12.4","Tablet"},
        {"xiaomi-14-ultra","Xiaomi","14 Ultra","Phone"},
        {"xiaomi-14","Xiaomi","14","Phone"},
        {"xiaomi-13-ultra","Xiaomi","13 Ultra","Phone"},
        {"xiaomi-13-pro","Xiaomi","13 Pro","Phone"},
        {"xiaomi-13","Xiaomi","13","Phone"},
        {"xiaomi-12-pro","Xiaomi","12 Pro","Phone"},
        {"xiaomi-12","Xiaomi","12","Phone"},
        {"xiaomi-11t-pro","Xiaomi","11T Pro","Phone"},
        {"redmi-note-13-pro-plus","Redmi","Note 13 Pro+ 5G","Phone"},
        {"redmi-note-13-pro","Redmi","Note 13 Pro 5G","Phone"},
        {"redmi-note-13","Redmi","Note 13 5G","Phone"},
        {"redmi-note-12-pro","Redmi","Note 12 Pro 5G","Phone"},
        {"redmi-note-12","Redmi","Note 12","Phone"},
        {"redmi-note-11","Redmi","Note 11","Phone"},
        {"redmi-12","Redmi","12","Phone"},
        {"poco-f6-pro","POCO","F6 Pro","Phone"},
        {"poco-f6","POCO","F6","Phone"},
        {"poco-f5-pro","POCO","F5 Pro","Phone"},
        {"poco-f5","POCO","F5","Phone"},
        {"poco-x6-pro","POCO","X6 Pro","Phone"},
        {"poco-x6","POCO","X6","Phone"},
        {"oneplus-pad","OnePlus","Pad","Tablet"},
        {"oneplus-12","OnePlus","12","Phone"},
        {"oneplus-12r","OnePlus","12R","Phone"},
        {"oneplus-11","OnePlus","11","Phone"},
        {"oneplus-10-pro","OnePlus","10 Pro","Phone"},
        {"oneplus-10t","OnePlus","10T","Phone"},
        {"oneplus-9-pro","OnePlus","9 Pro","Phone"},
        {"oneplus-nord-3","OnePlus","Nord 3","Phone"},
        {"oneplus-nord-ce-3","OnePlus","Nord CE 3","Phone"},
        {"oppo-find-x7-ultra","OPPO","Find X7 Ultra","Phone"},
        {"oppo-find-x6-pro","OPPO","Find X6 Pro","Phone"},
        {"oppo-find-x5-pro","OPPO","Find X5 Pro","Phone"},
        {"oppo-reno-11-pro","OPPO","Reno11 Pro","Phone"},
        {"oppo-reno-10-pro","OPPO","Reno10 Pro","Phone"},
        {"oppo-reno-8-pro","OPPO","Reno8 Pro","Phone"},
        {"oppo-a98","OPPO","A98 5G","Phone"},
        {"vivo-x100-pro","vivo","X100 Pro","Phone"},
        {"vivo-x100","vivo","X100","Phone"},
        {"vivo-x90-pro","vivo","X90 Pro","Phone"},
        {"vivo-x80-pro","vivo","X80 Pro","Phone"},
        {"vivo-v30-pro","vivo","V30 Pro","Phone"},
        {"vivo-v29","vivo","V29","Phone"},
        {"vivo-y100","vivo","Y100","Phone"},
        {"realme-gt-5-pro","realme","GT5 Pro","Phone"},
        {"realme-gt-neo-5","realme","GT Neo 5","Phone"},
        {"realme-12-pro-plus","realme","12 Pro+","Phone"},
        {"realme-11-pro-plus","realme","11 Pro+","Phone"},
        {"realme-11-pro","realme","11 Pro","Phone"},
        {"realme-10-pro-plus","realme","10 Pro+","Phone"},
        {"motorola-edge-50-ultra","Motorola","Edge 50 Ultra","Phone"},
        {"motorola-edge-50-pro","Motorola","Edge 50 Pro","Phone"},
        {"motorola-edge-40-pro","Motorola","Edge 40 Pro","Phone"},
        {"motorola-edge-30-ultra","Motorola","Edge 30 Ultra","Phone"},
        {"motorola-moto-g84","Motorola","Moto G84 5G","Phone"},
        {"motorola-moto-g73","Motorola","Moto G73 5G","Phone"},
        {"motorola-razr-40-ultra","Motorola","Razr 40 Ultra","Foldable"},
        {"nokia-x30","Nokia","X30 5G","Phone"},
        {"nokia-g60","Nokia","G60 5G","Phone"},
        {"nokia-g42","Nokia","G42 5G","Phone"},
        {"sony-xperia-1-v","Sony","Xperia 1 V","Phone"},
        {"sony-xperia-5-v","Sony","Xperia 5 V","Phone"},
        {"sony-xperia-10-v","Sony","Xperia 10 V","Phone"},
        {"asus-rog-phone-8-pro","ASUS","ROG Phone 8 Pro","Phone"},
        {"asus-rog-phone-7","ASUS","ROG Phone 7","Phone"},
        {"asus-zenfone-10","ASUS","Zenfone 10","Phone"},
        {"honor-magic6-pro","HONOR","Magic6 Pro","Phone"},
        {"honor-magic5-pro","HONOR","Magic5 Pro","Phone"},
        {"honor-90","HONOR","90","Phone"},
        {"huawei-p60-pro","HUAWEI","P60 Pro","Phone"},
        {"huawei-mate-50-pro","HUAWEI","Mate 50 Pro","Phone"},
        {"tecno-camon-30-premier","TECNO","Camon 30 Premier 5G","Phone"},
        {"tecno-phantom-v-fold","TECNO","Phantom V Fold","Foldable"},
        {"lenovo-tab-p12","Lenovo","Tab P12","Tablet"},
        {"infinix-zero-30","Infinix","Zero 30 5G","Phone"},
        {"infinix-gt-20-pro","Infinix","GT 20 Pro","Phone"}
    };

    private DeviceCatalog() { }

    public static List<DeviceCatalogEntry> getAll() {
        List<DeviceCatalogEntry> entries = new ArrayList<>();
        for (String[] row : ROWS) entries.add(new DeviceCatalogEntry(row[0], row[1], row[2], row[3]));
        return Collections.unmodifiableList(entries);
    }

    public static DeviceCatalogEntry find(String id) {
        if (id == null) return null;
        for (String[] row : ROWS) if (id.equals(row[0])) return new DeviceCatalogEntry(row[0], row[1], row[2], row[3]);
        return null;
    }
}
