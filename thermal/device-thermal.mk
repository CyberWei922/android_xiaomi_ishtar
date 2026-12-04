# Copyright (C) 2026 The Ishtar Device Project
# SPDX-License-Identifier: Apache-2.0
PRODUCT_PACKAGES += ishtar-thermal-service libishtar_thermal_lifecycle
PRODUCT_SYSTEM_SERVER_JARS += system_ext:ishtar-thermal-service
PRODUCT_VENDOR_PROPERTIES += ro.vendor.thermal.default_profile=0
PRODUCT_COPY_FILES += \
    device/xiaomi/ishtar/thermal/init.ishtar.thermal.rc:$(TARGET_COPY_OUT_VENDOR)/etc/init/init.ishtar.thermal.rc \
    device/xiaomi/ishtar/thermal/init.ishtar.thermal-lifecycle.rc:$(TARGET_COPY_OUT_SYSTEM_EXT)/etc/init/init.ishtar.thermal-lifecycle.rc \
    device/xiaomi/ishtar/thermal/profiles/thermal-normal.conf:$(TARGET_COPY_OUT_ODM)/etc/thermal-normal.conf \
    device/xiaomi/ishtar/thermal/profiles/thermal-mgame.conf:$(TARGET_COPY_OUT_ODM)/etc/thermal-mgame.conf

# This boot service array is a device build-time resource, not an RRO-permitted entry.
DEVICE_PACKAGE_OVERLAYS += device/xiaomi/ishtar/thermal/overlay
PRODUCT_ENFORCE_RRO_EXCLUDED_OVERLAYS += device/xiaomi/ishtar/thermal/overlay
