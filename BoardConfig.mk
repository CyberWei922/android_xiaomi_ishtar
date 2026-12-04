#
# Copyright (C) 2025 The LineageOS Project
#
# SPDX-License-Identifier: Apache-2.0
#

DEVICE_PATH := device/xiaomi/ishtar

# Inherit from xiaomi sm8550-common
include device/xiaomi/sm8550-common/BoardConfigCommon.mk

# Dolby Vision recording
DEVICE_MANIFEST_FILE += $(DEVICE_PATH)/media/manifest_dolby_vision.xml
DEVICE_FRAMEWORK_COMPATIBILITY_MATRIX_FILE += $(DEVICE_PATH)/media/framework_compatibility_matrix.xml

# NFC
TARGET_KERNEL_EXT_MODULES := $(filter-out nxp/opensource/driver,$(TARGET_KERNEL_EXT_MODULES))
BOARD_VENDOR_KERNEL_MODULES_LOAD := $(filter-out nxp-nci.ko,$(BOARD_VENDOR_KERNEL_MODULES_LOAD))

# Display
TARGET_SCREEN_DENSITY := 560

# Kernel
TARGET_KERNEL_EXT_MODULES += \
	st/opensource/driver

BOARD_VENDOR_KERNEL_MODULES_LOAD += \
	stm_nfc_i2c.ko \
	goodix_fod.ko \
	fts_touch_spi.ko \
	qcom_pm8008-regulator.ko \
	stmvl53l5.ko

BOARD_VENDOR_RAMDISK_RECOVERY_KERNEL_MODULES_LOAD += \
	qcom_pm8008-regulator.ko \
	fts_touch_spi.ko

BOOT_KERNEL_MODULES += \
	qcom_pm8008-regulator.ko \
	fts_touch_spi.ko

# Properties
TARGET_SYSTEM_PROP += $(DEVICE_PATH)/properties/camera-system.prop
# Framework-owned properties must be loaded from the system partition.
TARGET_SYSTEM_PROP += $(DEVICE_PATH)/properties/platform-system.prop
TARGET_ODM_PROP += $(DEVICE_PATH)/properties/odm.prop
TARGET_VENDOR_PROP += $(DEVICE_PATH)/properties/vendor.prop

# Sepolicy
BOARD_VENDOR_SEPOLICY_DIRS += $(DEVICE_PATH)/sepolicy/vendor

# Inherit from the proprietary version
include vendor/xiaomi/ishtar/BoardConfigVendor.mk

# Keep this system camera application's type exported to its narrow vendor clients.
SYSTEM_EXT_PUBLIC_SEPOLICY_DIRS += $(DEVICE_PATH)/sepolicy/public
SYSTEM_EXT_PRIVATE_SEPOLICY_DIRS += $(DEVICE_PATH)/sepolicy/private
