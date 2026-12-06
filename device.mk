#
# Copyright (C) 2025 The LineageOS Project
#
# SPDX-License-Identifier: Apache-2.0
#

# Product flags must precede common product evaluation.
TARGET_HAS_UDFPS := true

# Audio
# Device-specific Cirrus/WCD routing precedes common inheritance so first-match
# PRODUCT_COPY_FILES deduplication selects ishtar's configs (including ODM backend_conf.xml).
PRODUCT_COPY_FILES += \
    $(LOCAL_PATH)/audio/mixer_paths_kalama_mtp.xml:$(TARGET_COPY_OUT_VENDOR)/etc/audio/sku_kalama/mixer_paths_kalama_mtp.xml \
    $(LOCAL_PATH)/audio/resourcemanager_kalama_mtp.xml:$(TARGET_COPY_OUT_VENDOR)/etc/audio/sku_kalama/resourcemanager_kalama_mtp.xml \
    $(LOCAL_PATH)/audio/usecaseKvManager.xml:$(TARGET_COPY_OUT_VENDOR)/etc/usecaseKvManager.xml \
    $(LOCAL_PATH)/audio/backend_conf.xml:$(TARGET_COPY_OUT_ODM)/etc/backend_conf.xml

# Haptics
PRODUCT_COPY_FILES += \
    vendor/xiaomi/ishtar/proprietary/vendor/etc/vibrator/effect_0.bin:$(TARGET_COPY_OUT_VENDOR)/etc/vibrator/primitive_effect_1.bin \
    vendor/xiaomi/ishtar/proprietary/vendor/etc/vibrator/effect_2.bin:$(TARGET_COPY_OUT_VENDOR)/etc/vibrator/primitive_effect_7.bin

# Overlay
PRODUCT_PACKAGES += \
    ApertureOverlayIshtar \
    FrameworkResOverlayIshtar \
    FrameworkResOverlayIshtarProBatt \
    LineageResIshtar \
    SettingsOverlayIshtar \
    SettingsProviderResIshtar \
    SystemUIOverlayIshtar \
    WifiResIshtar

# PowerShare
$(call soong_config_set,lineage_powershare,powershare_path,/sys/class/qcom-battery/reverse_chg_mode)
PRODUCT_PACKAGES += \
    vendor.lineage.powershare-service.default

# Soong namespaces
PRODUCT_SOONG_NAMESPACES += \
    $(LOCAL_PATH)

# Dolby Vision recording
PRODUCT_COPY_FILES += \
    $(LOCAL_PATH)/media/media_codecs_c2.xml:$(TARGET_COPY_OUT_VENDOR)/etc/media_codecs_c2.xml

# Initial camera preferences for new users.
PRODUCT_COPY_FILES += \
    $(LOCAL_PATH)/configs/ishtar-camera-preferred.xml:$(TARGET_COPY_OUT_SYSTEM_EXT)/etc/preferred-apps/ishtar-camera.xml

# FTS is probed in first stage, before the modem firmware partition is mounted.
PRODUCT_COPY_FILES += \
    vendor/xiaomi/ishtar/proprietary/odm/firmware/st_fts_m1.ftb:recovery/root/lib/firmware/st_fts_m1.ftb

# Match Camera navigation background to its bottom panel, with the gesture handle retained.
PRODUCT_PACKAGES += IshtarCameraNavigationOverlay

# Device-owned daily/game thermal scene selection and staged GPU profiles.
# Included before ishtar-vendor.mk so first-match deduplication selects these profiles.
include device/xiaomi/ishtar/thermal/device-thermal.mk

# Curved-edge mistouch prevention settings and vendor_init hook.
include device/xiaomi/ishtar/edgetouch/device-edgetouch.mk

# Inherit from xiaomi sm8550-common
$(call inherit-product, device/xiaomi/sm8550-common/common.mk)

# Inherit from the proprietary version
$(call inherit-product, vendor/xiaomi/ishtar/ishtar-vendor.mk)

# Owner-accepted MIUI camera03 native integration.
$(call inherit-product, vendor/xiaomi/ishtar-camera/camera.mk)
