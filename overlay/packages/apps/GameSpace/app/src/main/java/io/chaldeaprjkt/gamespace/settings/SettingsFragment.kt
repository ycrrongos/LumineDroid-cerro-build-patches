/*
 * Copyright (C) 2021 Chaldeaprjkt
 * Copyright (C) 2022-2025 crDroid Android Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package io.chaldeaprjkt.gamespace.settings

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.preference.Preference
import androidx.preference.SwitchPreferenceCompat
import com.android.settingslib.widget.SettingsBasePreferenceFragment
import dagger.hilt.android.AndroidEntryPoint
import io.chaldeaprjkt.gamespace.R
import io.chaldeaprjkt.gamespace.data.AppSettings
import io.chaldeaprjkt.gamespace.preferences.AppListPreferences
import io.chaldeaprjkt.gamespace.preferences.QuickStartAppPreference
import io.chaldeaprjkt.gamespace.preferences.QuickStartAppPreferenceDialogFragment
import io.chaldeaprjkt.gamespace.preferences.appselector.AppSelectorActivity
import javax.inject.Inject

@AndroidEntryPoint(SettingsBasePreferenceFragment::class)
class SettingsFragment : Hilt_SettingsFragment(), Preference.OnPreferenceChangeListener {

    @Inject
    lateinit var appSettings: AppSettings

    private var apps: AppListPreferences? = null
    private var superPerformancePreference: SwitchPreferenceCompat? = null
    private var relaxedThermalPreference: SwitchPreferenceCompat? = null

    private val selectorResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            apps?.useSelectorResult(it)
        }

    private val perAppResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            apps?.usePerAppResult(it)
        }

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        setPreferencesFromResource(R.xml.root_preferences, rootKey)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        apps = findPreference(Settings.System.GAMESPACE_GAME_LIST)
        apps?.onRegisteredAppClick {
            perAppResult.launch(Intent(context, PerAppSettingsActivity::class.java).apply {
                putExtra(PerAppSettingsActivity.EXTRA_PACKAGE, it)
            })
        }

        findPreference<Preference>(AppListPreferences.KEY_ADD_GAME)
            ?.setOnPreferenceClickListener {
                selectorResult.launch(Intent(context, AppSelectorActivity::class.java))
                true
            }

        findPreference<SwitchPreferenceCompat>("gamespace_force_120hz")?.apply {
            isChecked = appSettings.force120Hz
            onPreferenceChangeListener = this@SettingsFragment
        }

        superPerformancePreference =
            findPreference<SwitchPreferenceCompat>("gamespace_super_performance_mode")?.apply {
                isChecked = appSettings.superPerformanceMode
                onPreferenceChangeListener = this@SettingsFragment
            }

        relaxedThermalPreference =
            findPreference<SwitchPreferenceCompat>("gamespace_relaxed_thermal_policy")?.apply {
                isChecked = appSettings.relaxedThermalPolicy
                onPreferenceChangeListener = this@SettingsFragment
            }
    }

    override fun onResume() {
        super.onResume()
        apps?.updateAppList()
    }

    override fun onDisplayPreferenceDialog(preference: Preference) {
        if (preference is QuickStartAppPreference) {
            QuickStartAppPreferenceDialogFragment.newInstance(preference.key)
                .apply {
                    setTargetFragment(this@SettingsFragment, 0)
                    show(parentFragmentManager, "QuickStartAppPreferenceDialogFragment")
                }
        } else {
            super.onDisplayPreferenceDialog(preference)
        }
    }

    override fun onPreferenceChange(preference: Preference, newValue: Any?): Boolean {
        when (preference.key) {
            "gamespace_force_120hz" -> {
                appSettings.force120Hz = newValue as Boolean
                return true
            }
            "gamespace_super_performance_mode" -> {
                val enabled = newValue as Boolean
                return handleDangerousToggle(
                    enabled = enabled,
                    targetPreference = superPerformancePreference,
                    save = { appSettings.superPerformanceMode = it },
                )
            }
            "gamespace_relaxed_thermal_policy" -> {
                val enabled = newValue as Boolean
                return handleDangerousToggle(
                    enabled = enabled,
                    targetPreference = relaxedThermalPreference,
                    save = { appSettings.relaxedThermalPolicy = it },
                )
            }
        }
        return false
    }

    private fun handleDangerousToggle(
        enabled: Boolean,
        targetPreference: SwitchPreferenceCompat?,
        save: (Boolean) -> Unit,
    ): Boolean {
        if (!enabled) {
            save(false)
            return true
        }
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.super_mode_danger_dialog_title)
            .setMessage(R.string.super_mode_danger_dialog_message)
            .setPositiveButton(android.R.string.ok) { _, _ ->
                save(true)
                targetPreference?.isChecked = true
            }
            .setNegativeButton(android.R.string.cancel) { _, _ ->
                save(false)
                targetPreference?.isChecked = false
            }
            .show()
        return false
    }
}
