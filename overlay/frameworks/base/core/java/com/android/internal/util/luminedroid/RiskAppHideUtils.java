/*
 * SPDX-FileCopyrightText: LumineDroid / cerro maintainers
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.internal.util.luminedroid;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Binder;
import android.os.Process;
import android.text.TextUtils;

/**
 * Hide Lineage / Lumine packages and {@code org.lineageos.*} system features from
 * third-party apps (all non-system callers). System / shell / priv-system apps are exempt.
 * Callers on {@link Settings.Secure#LINEAGE_HIDE_EXEMPT_APPLIST} are also exempt.
 *
 * @hide
 */
public final class RiskAppHideUtils {

    private RiskAppHideUtils() {}

    public static boolean shouldHideFromCaller(Context context, int callingUid) {
        if (context == null || !HideAppListUtils.isBootCompleted()) {
            return false;
        }
        if (LineageHideExemptUtils.isCallerExempt(context, callingUid)) {
            return false;
        }
        if (callingUid < Process.SYSTEM_UID) {
            return false;
        }
        if (isSystemOrRootOrShell(callingUid)) {
            return false;
        }
        if (Process.isIsolated(callingUid) || Process.isSdkSandboxUid(callingUid)) {
            return false;
        }
        final PackageManager pm = context.getPackageManager();
        if (pm == null) {
            return false;
        }
        final String[] packages = pm.getPackagesForUid(callingUid);
        if (packages == null || packages.length == 0) {
            return callingUid >= Process.FIRST_APPLICATION_UID;
        }
        for (String pkg : packages) {
            if (TextUtils.isEmpty(pkg)) {
                continue;
            }
            try {
                ApplicationInfo ai = pm.getApplicationInfo(pkg, 0);
                if (ai == null) {
                    continue;
                }
                final int flags = ai.flags;
                if ((flags & ApplicationInfo.FLAG_SYSTEM) != 0
                        || (flags & ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0) {
                    return false;
                }
            } catch (PackageManager.NameNotFoundException ignored) {
            }
        }
        return true;
    }

    private static boolean isSystemOrRootOrShell(int callingUid) {
        return callingUid == Process.SYSTEM_UID
                || callingUid == Process.ROOT_UID
                || callingUid == Process.SHELL_UID;
    }

    public static boolean isLineageExposurePackage(String packageName) {
        if (TextUtils.isEmpty(packageName)) {
            return false;
        }
        if (packageName.startsWith("org.lineageos.")
                || packageName.startsWith("com.luminedroid.")
                || packageName.startsWith("org.luminedroid.")
                || packageName.startsWith("lineageos.platform")) {
            return true;
        }
        return "io.chaldeaprjkt.gamespace".equals(packageName);
    }

    public static boolean shouldHidePackageFromCaller(Context context, int callingUid,
            String targetPackage) {
        if (!isLineageExposurePackage(targetPackage)) {
            return false;
        }
        if (!shouldHideFromCaller(context, callingUid)) {
            return false;
        }
        final PackageManager pm = context.getPackageManager();
        if (pm != null) {
            final String caller = pm.getNameForUid(callingUid);
            if (targetPackage.equals(caller)) {
                return false;
            }
        }
        return true;
    }

    public static boolean shouldHideLineageFeature(Context context, String featureName,
            int callingUid) {
        if (TextUtils.isEmpty(featureName) || !featureName.startsWith("org.lineageos.")) {
            return false;
        }
        return shouldHideFromCaller(context, callingUid);
    }
}
