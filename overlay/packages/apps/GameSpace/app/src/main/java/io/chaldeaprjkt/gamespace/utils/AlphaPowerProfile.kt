/*
 * SPDX-FileCopyrightText: 2026 AlphaDroid / LineageOS contributors
 * SPDX-License-Identifier: Apache-2.0
 */
package io.chaldeaprjkt.gamespace.utils

import android.os.SystemProperties

/**
 * Drives optional vendor thermal profile when [persist.vendor.alpha.power_profile] consumers exist
 * (e.g. alpha-thermal-engine). Safe no-op on trees without matching vendor service.
 */
object AlphaPowerProfile {
    private const val PROP = "persist.sys.alpha.power_profile"

    fun applyGameSession(beastMode: Boolean) {
        SystemProperties.set(PROP, if (beastMode) "beast" else "game")
    }

    fun applyDaily() {
        SystemProperties.set(PROP, "daily")
    }
}
