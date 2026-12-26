#
# Copyright (C) 2016 The CyanogenMod Project
#           (C) 2017-2026 The LineageOS Project
#
# SPDX-License-Identifier: Apache-2.0
#
# Pantech VEGA Secret Up (EF60) on the mainline kernel: board configuration.
#

DEVICE_PATH := device/pantech/ef60

include device/pantech/msm8974-common/BoardConfigCommon.mk

# Init
TARGET_INIT_VENDOR_LIB := libinit_ef60
TARGET_RECOVERY_DEVICE_MODULES := libinit_ef60

# Kernel: the aboot reads a QCDT dt.img of the EF60 DTBs alone
TARGET_CUSTOM_DTBTOOL := dtbtool_ef60
TARGET_KERNEL_CONFIG := \
    qcom_defconfig \
    pantech-msm8974.config \
    ef60.config

# OTA
TARGET_OTA_ASSERT_DEVICE := ef62l,ef60s,ef61k,ef60

# Partitions
BOARD_USERDATAIMAGE_PARTITION_SIZE := 26534215680

# Properties
TARGET_SYSTEM_PROP += $(DEVICE_PATH)/system.prop
TARGET_VENDOR_PROP += $(DEVICE_PATH)/vendor.prop

# SELinux
BOARD_VENDOR_SEPOLICY_DIRS += $(DEVICE_PATH)/sepolicy/vendor
