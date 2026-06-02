/*
 * SPDX-FileCopyrightText: LumineDroid / cerro maintainers
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.internal.util.luminedroid;

import android.content.ContentResolver;
import android.content.Context;
import android.provider.Settings;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Apps on this list are exempt from {@link RiskAppHideUtils}.
 *
 * @hide
 */
public class LineageHideExemptUtils {
    private static final String VENDOR_DEFAULTS =
            "/product/etc/lumine/lineage_hide_exempt_defaults.txt";

    private static volatile Set<String> sVendorDefaults;

    enum Action {
        ADD,
        REMOVE,
        SET
    }

    public static boolean isCallerExempt(Context context, int callingUid) {
        if (context == null || callingUid < 0) {
            return false;
        }
        final android.content.pm.PackageManager pm = context.getPackageManager();
        if (pm == null) {
            return false;
        }
        final String[] packages = pm.getPackagesForUid(callingUid);
        if (packages == null || packages.length == 0) {
            return false;
        }
        final Set<String> exempt = getApps(context.getContentResolver());
        if (exempt.isEmpty()) {
            return false;
        }
        for (String pkg : packages) {
            if (pkg != null && exempt.contains(pkg)) {
                return true;
            }
        }
        return false;
    }

    public static Set<String> getApps(ContentResolver cr) {
        if (cr == null) {
            return new HashSet<>();
        }
        String apps = null;
        try {
            apps = Settings.Secure.getString(cr, Settings.Secure.LINEAGE_HIDE_EXEMPT_APPLIST);
        } catch (IllegalStateException e) {
            return new HashSet<>();
        }
        if (apps == null) {
            return getVendorDefaults();
        }
        if (apps.isEmpty() || apps.equals(",")) {
            return new HashSet<>();
        }
        return new HashSet<>(Arrays.asList(apps.split(",")));
    }

    private static Set<String> getVendorDefaults() {
        if (sVendorDefaults != null) {
            return new HashSet<>(sVendorDefaults);
        }
        final Set<String> defaults = new HashSet<>();
        final File file = new File(VENDOR_DEFAULTS);
        if (!file.isFile()) {
            sVendorDefaults = defaults;
            return new HashSet<>(defaults);
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                defaults.add(line);
            }
        } catch (IOException ignored) {
        }
        sVendorDefaults = defaults;
        return new HashSet<>(defaults);
    }

    private static void putAppsForUser(
            Context context, String packageName, int userId, Action action) {
        if (context == null || userId < 0) {
            return;
        }
        final Set<String> apps = new HashSet<>(getApps(context.getContentResolver()));
        switch (action) {
            case ADD:
                apps.add(packageName);
                break;
            case REMOVE:
                apps.remove(packageName);
                break;
            case SET:
                break;
        }
        Settings.Secure.putStringForUser(
                context.getContentResolver(),
                Settings.Secure.LINEAGE_HIDE_EXEMPT_APPLIST,
                String.join(",", apps),
                userId);
    }

    public void addApp(Context context, String packageName, int userId) {
        if (context == null || packageName == null || userId < 0) {
            return;
        }
        putAppsForUser(context, packageName, userId, Action.ADD);
    }

    public void removeApp(Context context, String packageName, int userId) {
        if (context == null || packageName == null || userId < 0) {
            return;
        }
        putAppsForUser(context, packageName, userId, Action.REMOVE);
    }

    public void setApps(Context context, int userId) {
        if (context == null || userId < 0) {
            return;
        }
        putAppsForUser(context, null, userId, Action.SET);
    }
}
