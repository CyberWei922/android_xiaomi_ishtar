Copyright (C) 2025-2026 The LineageOS Project

Device configuration for Xiaomi 13 Ultra
=========================================

[English](README.md) | [简体中文](README_zh-CN.md)

The Xiaomi 13 Ultra (codenamed _"ishtar"_) is a high-end smartphone from Xiaomi.

It was released in April 2023.

## Device specifications

Basic   | Spec Sheet
-------:|:-------------------------
Platform | Snapdragon® 8 Gen 2 (SM8550)
RAM & Storage | 256GB/12GB RAM, 512GB/16GB RAM, 1TB/16GB RAM
Shipped Android Version | Android 13
Battery | Li-Po 5000 mAh, non-removable (a 5500 mAh replacement battery sold in China is also supported)
Display | 6.73″, LTPO 120Hz, 3200x1440 (~522 ppi)
Rear camera | 50MP wide, 50MP ultra wide, 50MP 3.2x telephoto, 50MP 5x periscope telephoto
Front camera | 32MP

## Tree overview

Device tree for Evolution X 12.4 (Android 17), ported from the LineageOS
Xiaomi 13 Pro (`nuwa`) tree. It builds on `device/xiaomi/sm8550-common`, uses
proprietary files from `OS3.0.307.0.WMACNXM`, and declares its repository
dependencies in `evolution.dependencies`. The product is `lineage_ishtar`.

Main differences from `nuwa`:

- **SIM**: two physical nano-SIM slots, no built-in eUICC (`ISHTAR_NO_EUICC`).
- **Hardware**: ST NFC (`stm_nfc_i2c`), PM8008 regulator and VL53L5 ToF modules,
  Goodix under-display fingerprint, Cirrus/WCD audio routing.
- **Display and battery**: dual ambient light sensor (`LineageResIshtar`),
  AOD brightness tables, 5000 mAh power profile with an automatic 5500 mAh
  overlay (`FrameworkResOverlayIshtarProBatt`, selected by
  `ro.boot.batt_capa_pro`), Wi-Fi PNO scan support.
- **Camera and media**: bundled MiuiCamera with its own SELinux domain,
  Aperture camera ID mapping, SAT RAW and OIS Hall wake blob fixups,
  Dolby Vision Codec2 HEVC recording.
- **Thermal**: scene-aware Normal/MGAME profile switching with staged GPU
  frequency ceilings, see [thermal/README.md](thermal/README.md).
