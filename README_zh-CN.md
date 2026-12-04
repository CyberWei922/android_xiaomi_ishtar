Copyright (C) 2025-2026 The LineageOS Project

小米 13 Ultra 设备配置
======================

[English](README.md) | [简体中文](README_zh-CN.md)

小米 13 Ultra（代号 _"ishtar"_）是小米推出的高端智能手机，发布于 2023 年 4 月。

## 设备规格

项目 | 参数
----:|:-------------------------
平台 | 骁龙® 8 Gen 2 (SM8550)
内存与存储 | 12GB+256GB、16GB+512GB、16GB+1TB
出厂 Android 版本 | Android 13
电池 | 5000 mAh 锂聚合物不可拆卸电池（同时支持国内销售的 5500 mAh 替换电池）
屏幕 | 6.73 英寸，LTPO 120Hz，3200x1440（~522 ppi）
后置摄像头 | 5000 万像素主摄、5000 万像素超广角、5000 万像素 3.2 倍长焦、5000 万像素 5 倍潜望长焦
前置摄像头 | 3200 万像素

## 设备树概述

面向 Evolution X 12.4（Android 17）的设备树，由 LineageOS 小米 13 Pro
（`nuwa`）设备树移植而来，基于 `device/xiaomi/sm8550-common`，专有文件取自
`OS3.0.307.0.WMACNXM`，仓库依赖声明在 `evolution.dependencies` 中，产品名为
`lineage_ishtar`。

相对 `nuwa` 的主要差异：

- **SIM**：两个实体 nano-SIM 卡槽，无内置 eUICC（`ISHTAR_NO_EUICC`）。
- **硬件**：ST NFC（`stm_nfc_i2c`）、PM8008 稳压与 VL53L5 ToF 模块、
  汇顶屏下指纹、Cirrus/WCD 音频通路。
- **显示与电池**：双环境光传感器（`LineageResIshtar`）、息屏亮度表、
  5000 mAh 功耗配置并按 `ro.boot.batt_capa_pro` 自动叠加 5500 mAh 配置
  （`FrameworkResOverlayIshtarProBatt`）、Wi-Fi PNO 扫描支持。
- **相机与媒体**：内置小米相机及其独立 SELinux 域、Aperture 相机 ID 映射、
  SAT RAW 与 OIS 霍尔唤醒的二进制修补、杜比视界 Codec2 HEVC 录制。
- **温控**：按场景切换 Normal/MGAME 温控配置并分阶段限制 GPU 频率，
  详见 [thermal/README.md](thermal/README.md)。
