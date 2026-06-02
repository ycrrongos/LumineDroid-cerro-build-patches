#
# SPDX-FileCopyrightText: The LineageOS Project
# SPDX-License-Identifier: Apache-2.0
#

DEVICE_PATH := device/nubia/cerro

# Ship AGC (AGC8.7.250.apk) instead of Lineage Aperture on this device.
PRODUCT_NO_CAMERA := true

# Do not ship AOSP Camera2 alongside NubiaCamera (avoids HAL / privapp confusion).
PRODUCT_PACKAGES_REMOVE += Camera2

# Daily eco powerhint (pineapple base with sustained/VR/QVR blocks disabled).
POWERHINT_XML := $(DEVICE_PATH)/configs/powerhint-daily.xml

# Inherit from nubia sm8650-common
$(call inherit-product, device/nubia/sm8650-common/common.mk)

# Power profile: persist.sys.* (system_prop) — GameSpace writes; init mirrors to vendor.
PRODUCT_SYSTEM_PROPERTIES += \
    persist.sys.alpha.power_profile=daily

# Nubia 侧滑开关 + NubiaParts
$(call inherit-product, packages/apps/NubiaParts/config.mk)

# Audio
PRODUCT_COPY_FILES += \
    $(DEVICE_PATH)/audio/mixer_paths_pineapple_mtp.xml:$(TARGET_COPY_OUT_VENDOR)/etc/audio/sku_pineapple/mixer_paths_pineapple_mtp.xml

# Soong
PRODUCT_SOONG_NAMESPACES += \
    $(DEVICE_PATH)

# AGC camera sysconfig (see Android.bp android_app_import)
PRODUCT_COPY_FILES += \
    $(DEVICE_PATH)/etc/sysconfig/preinstalled-packages-com.agc.gcam87.xml:$(TARGET_COPY_OUT_PRODUCT)/etc/sysconfig/preinstalled-packages-com.agc.gcam87.xml

# Lineage hide exempt defaults (RiskAppHideUtils)
PRODUCT_COPY_FILES += \
    $(DEVICE_PATH)/etc/lineage_hide_exempt_defaults.txt:$(TARGET_COPY_OUT_PRODUCT)/etc/lumine/lineage_hide_exempt_defaults.txt

# Thermal profiles: daily (eco) vs game/beast (stock vendor tuning).
PRODUCT_PACKAGES += \
    alpha-thermal-engine

PRODUCT_COPY_FILES += \
    $(DEVICE_PATH)/configs/thermal-engine-daily.conf:$(TARGET_COPY_OUT_VENDOR)/etc/thermal-engine-daily.conf \
    vendor/nubia/cerro/proprietary/vendor/etc/thermal-engine.conf:$(TARGET_COPY_OUT_VENDOR)/etc/thermal-engine-game.conf \
    vendor/nubia/cerro/proprietary/vendor/etc/thermal-engine.conf:$(TARGET_COPY_OUT_VENDOR)/etc/thermal-engine-beast.conf \
    $(DEVICE_PATH)/init/init.alpha-power.rc:$(TARGET_COPY_OUT_VENDOR)/etc/init/init.alpha-power.rc

# Overlays + 侧滑 + AGC 相机
PRODUCT_PACKAGES += \
    SettingsProviderResCerro \
    NubiaParts_main \
    NubiaGameSwitch \
    AGCCamera \
    LineageParts

# Inherit from proprietary targets
$(call inherit-product, vendor/nubia/cerro/cerro-vendor.mk)
