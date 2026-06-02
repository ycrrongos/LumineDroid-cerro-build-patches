#
# LumineDroid product for Nubia Z60 Ultra (cerro) — 非官方移植
# 安装路径: vendor/products/cerro/cerro.mk
#

BOARD_USES_QCOM_HARDWARE := true
TARGET_BOARD_PLATFORM := pineapple

$(call inherit-product, $(SRC_TARGET_DIR)/product/core_64_bit_only.mk)
$(call inherit-product, $(SRC_TARGET_DIR)/product/full_base_telephony.mk)

$(call inherit-product, device/nubia/cerro/device.mk)

$(call inherit-product, vendor/lumine/config/common_full_phone.mk)

LUMINE_MAINTAINER := rong

PRODUCT_BRAND := nubia
PRODUCT_DEVICE := cerro
PRODUCT_MANUFACTURER := nubia
PRODUCT_MODEL := NX721J
PRODUCT_NAME := cerro
PRODUCT_SYSTEM_DEVICE := PQ83A01
PRODUCT_SYSTEM_NAME := PQ83A01-UN

PRODUCT_GMS_CLIENTID_BASE := android-zte

TARGET_SCREEN_HEIGHT := 2480
TARGET_SCREEN_WIDTH := 1116

# 默认开启「停用游戏的默认帧速率」（解除游戏 60Hz 上限）
PRODUCT_PROPERTY_OVERRIDES += \
    debug.graphics.game_default_frame_rate.disabled=true

PRODUCT_BUILD_PROP_OVERRIDES += \
    BuildDesc="PQ83A01-UN PQ83A01 15 AQ3A.240812.002 20250916.013811 release-keys" \
    BuildFingerprint=nubia/PQ83A01-UN/PQ83A01:15/AQ3A.240812.002/20250916.013811:user/release-keys \
    DeviceName=$(PRODUCT_SYSTEM_DEVICE) \
    DeviceProduct=$(PRODUCT_SYSTEM_NAME)
