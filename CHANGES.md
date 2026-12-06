# Xiaomi 13 Ultra (`ishtar`) — Device Tree Changes vs. `nuwa`

This document summarizes the functional differences between this device tree and its upstream LineageOS baseline for maintainer review.

- **Upstream baseline:** `LineageOS/android_device_xiaomi_nuwa` @ `8e2b6ca4`
- **Target device:** Xiaomi 13 Ultra (`ishtar` / `2304FPN6DC`), stock firmware `OS3.0.307.0.WMACNXM`
- **Target ROM:** Evolution X 12.4 (Android 17, 64-bit only)
- **Diff summary:** 11 functional commits (`8e2b6ca4..959c006`), `125 files changed, +5319 / -3390` (excluding this doc update)
- **Verification:** Built and verified on device (Android 17 / Evolution X 12.4, SELinux Enforcing)

---

## Commit Overview

| # | Commit | Area | Summary |
| :-: | :--- | :--- | :--- |
| 1 | `1acf0c0` | Bring-up & eUICC | Rebrand `nuwa` baseline to `ishtar`, enforce 64-bit-only, drop built-in eUICC |
| 2 | `5b36b95` | Hardware & Blobs | Switch to ST54K NFC, add PM8008/VL53L5 modules & recovery touch FW, rebase to `.307` blobs |
| 3 | `4bac189` | Audio | Adapt WCD handset earpiece routing, SoundWire VA mics, and PAL graphs |
| 4 | `a8eb299` | Display & Power | Configure min brightness, under-OLED dual-ALS, AOD tables, 5000/5500 mAh battery, Wi-Fi PNO |
| 5 | `bf7404b` | Camera (Base) | Fix SAT RAW aspect ratio, wide OIS Hall cold-wake jump, and Aperture lens map |
| 6 | `438c8d9` | MiuiCamera | Integrate bundled MiuiCamera defaults, navbar RRO, and isolated SELinux domain |
| 7 | `7a058e6` | Media / Dolby | Support stock Dolby Vision Codec2 HEVC recording on Android 17 |
| 8 | `3fe9b1d` | Thermal | Add scene-aware `Normal`/`MGAME` thermal controller and 5-stage GPU ceilings |
| 9 | `40ea2fd` | Documentation | Rewrite `README.md` in LineageOS format and add `README_zh-CN.md` |
| 10 | `e717a1e` | Display / AOD | Tune dark-room `config_dozeMinimumBrightness` (`5 -> 2`) to match OLED floor |
| 11 | `959c006` | Touch / Edge | Add `IshtarEdgeTouch` curved-edge mistouch prevention app, `vendor_init` hook, and SELinux policy |

---

## Functional Changes vs. `nuwa`

### 1. Device Identity, Build Ordering & eUICC Removal (`1acf0c0`)
- **Why it differs:** `ishtar` ships with dual physical nano-SIM slots and no built-in eUICC hardware; keeping `nuwa`'s eUICC packages/overlays caused `EuiccGoogle` crashes on boot.
- **Key changes:**
  - Rebranded `Android.mk`, `AndroidProducts.mk`, `lineage_ishtar.mk` (`2304FPN6DC`, `.307` fingerprint, `core_64_bit_only.mk`), `board-info.txt` (`kalama|ishtar`), `extract-files.py`, `evolution.dependencies`, and all device RRO packages/strings to `ishtar`.
  - Moved `inherit-product device/xiaomi/sm8550-common/common.mk` below device-specific `PRODUCT_COPY_FILES` in `device.mk` so `ishtar` files win Soong first-match deduplication while keeping `TARGET_HAS_UDFPS := true` above `common.mk`.
  - Set `ISHTAR_NO_EUICC := true`, removed `XiaomiEuicc`, `EuiccGoogle.apk`, `overlay/EuiccResNuwa`, `init/init.nuwa.rc`, and `privapp-permissions-euiccgoogle.xml`.
  - Dropped `properties/system.prop` and `config/media_profiles_nuwa.xml`, falling back to `sm8550-common`'s `/odm/etc/media_profiles_kalama.xml` (matches stock `.307`).

### 2. Hardware Bring-up: ST54K NFC, PM8008/VL53L5, Recovery Touch & `.307` Blobs (`5b36b95`)
- **Why it differs:** `ishtar` uses an ST54K NFC controller (instead of `nuwa`'s NXP SN110T), requires `qcom_pm8008-regulator.ko` in recovery/boot for touch power, uses an ST VL53L5 laser ToF sensor, has different FOD coordinates, and ships `st_fts_m1.ftb` touch firmware.
- **Key changes:**
  - **Kernel modules (`BoardConfig.mk`):** Filtered out `nxp/opensource/driver` and `nxp-nci.ko` from `sm8550-common`; added `st/opensource/driver` (`stm_nfc_i2c.ko`), `qcom_pm8008-regulator.ko` (vendor + recovery + boot), and `stmvl53l5.ko`; dropped duplicate `cs35l41_dlkm.ko`.
  - **Recovery touch & haptics (`device.mk`):** Staged `st_fts_m1.ftb` into `recovery/root/lib/firmware/` (avoids ~123 s recovery touch init wait) and mapped vibrator `effect_{0,2}.bin` to `primitive_effect_{1,7}.bin`.
  - **Props (`properties/odm.prop`):** Set `ro.hardware.nfc=ST_NFC`, `ro.vendor.se.chip.model=ST54K`, and `persist.vendor.sys.fp.fod.location.X_Y=720,2541`.
  - **Blobs & firmware (`proprietary-files.txt`, `proprietary-firmware.txt`, `extract-files.py`):** Rebased from `nuwa` `.311` (1191 entries) to `ishtar` `.307` (1524 entries) plus 20 A/B `RADIO` firmware images; added `sqlite3_odm` suffix fixup and `liblog.so` `DT_NEEDED` on `libwrapper_dlengine.so`.
  - **Vendor SELinux (`sepolicy/vendor/`):** Labeled ST NFC 1.2 HAL, `virtual-camera-service`, `/dev/stmvl53l5` (with ioctls `0x7001`–`0x700b`), 4 camera public libs, TEE daemons (`fidoca`, `mtd@1.3`, `tidad@1.2`), `qrtr-lookup`, Goodix netlink socket, `mi_thermald` `chown`/`fowner`, and OEM MTD/thermal/QCRIL property contexts.

### 3. Audio Routing: WCD Earpiece, SoundWire VA Mics & PAL Graphs (`4bac189`)
- **Why it differs:** `nuwa` drives the handset earpiece via the Cirrus CS35L41 top speaker amp over TDM; `ishtar` keeps CS35L41 speaker-only and drives the handset earpiece via the Qualcomm WCD codec EAR PA, and uses SoundWire VA microphones instead of `MSM_DMIC`.
- **Key changes:**
  - **`audio/mixer_paths_kalama_mtp.xml`:** Replaced `handset`/`handset-vbat` Cirrus controls with WCD `RX_EAR` controls, tuned `amic1` `ADC1 Volume` (`8 -> 5`), switched `va-mic-mono*` from `MSM_DMIC` to `SWR_MIC`, and fixed `va-mic-dmic` `VA SMIC MUX0/1` pairing.
  - **`audio/resourcemanager_kalama_mtp.xml` & `audio/backend_conf.xml`:** Pointed `PAL_DEVICE_OUT_HANDSET` to `CODEC_DMA-LPAIF_RXTX-RX-1` (`ext_ec_ref_enabled=0`), aligned `PAL_DEVICE_NONE` to `TDM-LPAIF-RX-SECONDARY`, and staged stock `odm/etc/backend_conf.xml` ahead of `sm8550-common`.
  - **`audio/usecaseKvManager.xml` & `properties/vendor.prop`:** Restored Lineage `sm8550-common`'s PAL KV table (dropped in EvoX `sm8550-common` `fa8de83`, required by `PayloadBuilder::init()`) and added stock Fluence vendor properties.

### 4. Display, Under-OLED Dual-ALS, AOD, Battery & Wi-Fi PNO (`a8eb299`)
- **Why it differs:** `ishtar` has a 5000 mAh battery (with an official China 5500 mAh replacement variant signaled by `ro.boot.batt_capa_pro=1`), an under-OLED front ALS paired with a rear `tcs3408` assist sensor (`xiaomi.sensor.back_lux`), and different minimum OLED / AOD brightness thresholds.
- **Key changes:**
  - **Under-OLED dual-ALS:** Added `overlay/LineageResIshtar` (`priority=700`, overriding `LineageResXiaomi`) with rear assist sensor and 15/19-point ambient curves; imported stock `citsensorservice@2.0` blobs (rewriting `libdisplayconfig.qti.so` -> `libdisplayconfig.als.so` to preserve `ClientImplGet`); added `vendor_ishtar_als` SELinux domain; enabled `ro.surface_flinger.ishtar_als_frame_hint=true` in `properties/platform-system.prop`.
  - **Display & AOD:** Raised `config_screenBrightnessSettingMinimumFloat` (`0.000854597 -> 0.0018`) to avoid low-brightness OLED red tint; moved `xiaomi.sensor.aod` doze brightness/scrim tables to `SystemUIOverlayIshtar` and raised `config_dozeMinimumBrightness` to `5`.
  - **Battery & Power:** Updated `FrameworkResOverlayIshtar/res/xml/power_profile.xml` (`battery.capacity=5000`, non-display0 screen power keys, updated cluster2/idle values) and added `FrameworkResOverlayIshtarProBatt` (`ro.boot.batt_capa_pro=1`, `battery.capacity=5500`).
  - **Connectivity:** Enabled `bluetooth.auto_connect_profiles.enabled=true` in `SYSTEM/build.prop` (cannot be set by `vendor_init` due to `bluetooth_prop` neverallow) and `config_wifi_background_scan_support=true` for hardware Wi-Fi PNO.

### 5. Camera Hardware Fixups & Aperture Lens Map (`bf7404b`)
- **Why it differs:** `ishtar` exposes 4 rear physical lenses (UW `0.53x`, 1" main, `3x` tele, `5x` periscope) with two stock-blob regressions when run on AOSP/Lineage frameworks: SAT RAW streams lacked an explicit 4:3 aspect ratio (causing ICA crop shift), and switching `0.5x Photo -> 1x Video` left the wide OIS Hall sensor in mode-6 soft park (~1.06 s / ~75-frame jump).
- **Key changes:**
  - **Blob extraction fixups (`extract-files.py`, `camera/hall_wake_fix.py`):**
    - `fixup_camera_sat_raw_aspect`: Sets the 8 rear SAT physical RAW stream ratios in `mivivendorstreamconfig.json` from `0.0` to `4/3` (`1.3333333333333333`).
    - `fixup_camera_hall_wake`: Pins stock `.307` `camera.qcom.so` by SHA-256 and patches `CamX::OIS::ExecuteProcessRequest` to jump to a 76-byte AArch64 wake stub that transitions `camId==0` out of mode-6 soft park into mode 32 before `OnStreamOn`.
  - **Aperture & aux exposure (`overlay/ApertureOverlayIshtar`, `properties/vendor.prop`, `sepolicy/`):** Mapped `config_ignoredAuxCameraIds` (`2,6,7,8,9,10,11,12`) and 60 fps video profiles for IDs `0,1,3,4,5`; restricted `vendor.camera.aux.publicids=0,1,2,3,4,5` and `vendor.camera.aux.packagelist=com.android.camera`; added private/vendor property contexts for `vendor.camera.aux.publicids` and `vendor.miui.vcamera.state`.
- **Reviewer notes:** The binary patch in `camera/hall_wake_fix.py` is strictly SHA-256 gated against stock `.307` `camera.qcom.so` and fails loudly if an incompatible blob is supplied.

### 6. Bundled MiuiCamera Integration & Isolated SELinux Domain (`438c8d9`)
- **Why it differs:** `ishtar`'s quad-camera Leica pipeline (variable aperture, SAT zoom, Pro RAW, Dolby Vision UI) is served by bundled stock `MiuiCamera.apk` (`vendor/xiaomi/ishtar-camera`).
- **Key changes:**
  - Inherited `vendor/xiaomi/ishtar-camera/camera.mk` and added `properties/camera-system.prop` (`ro.camera.disableJpegR=true` to prevent unsupported framework Ultra HDR `JPEG_R` stream errors/SIGABRT on cams 0 and 2..5, `persist.vendor.camera.privapp.list` with `com.android.camera`, and MIUI compatibility keys).
  - Shipped `system_ext/etc/preferred-apps/ishtar-camera.xml` for the 6 standard camera/video intents and static product RRO `IshtarCameraNavigationOverlay` (`org.evolutionx.camera.navbar`) to fix the black bottom navbar panel while preserving the gesture pill.
  - Isolated `com.android.camera` into a dedicated least-privilege SELinux domain (`ishtar_miui_camera_app` via `sepolicy/{public,private,vendor}`) instead of `priv_app`/`platform_app`, omitting network, Bluetooth, radio, DRM, NFC, and PTY access while allowing `IBGService` (`vendor_hal_camerapostproc_xiaomi`) and camera vendor props.

### 7. Stock Dolby Vision Codec2 HEVC Recording (`7a058e6`)
- **Why it differs:** Stock `OS3.0.307.0` Dolby Codec2 binaries fail on Android 17 due to two ABI changes (`utils::BufferPoolSender` symbol signature in `c2.dolby.client.so` and `GraphicBuffer` growing from `256` to `3376` bytes in Android 17 `vendor/libui.so`).
- **Key changes:**
  - Imported the 11 stock Dolby Codec2 binaries/RC/libs (including decoder libs so `DolbyStore` does not loop on `dlopen` and trigger a 65 s `system_server` watchdog).
  - Built vendor shim `libcodec2_hidl_compat_ishtar` (`media/DolbyWorkBundle.cpp`) linked via `add_needed` onto `c2.dolby.client.so`, and applied a targeted `sig_replace` patch on `c2.dolby.hevc.enc.so` (`0x100 -> 0xd30` bytes) for `GraphicBuffer` allocation.
  - Registered `android.hardware.media.c2` `IComponentStore/dolby` via `DEVICE_MANIFEST_FILE` (`media/manifest_dolby_vision.xml`) and `DEVICE_FRAMEWORK_COMPATIBILITY_MATRIX_FILE`, declared `c2.dolby.encoder.hevc` in `media/media_codecs_c2.xml`, and labeled `/vendor/bin/hw/dolbycodec2` as `vendorcodec_exec`.
- **Reviewer notes:** Moving `manifest_dolby_vision.xml` to `DEVICE_MANIFEST_FILE` merges the HAL into `VENDOR/etc/vintf/manifest.xml` (`checkvintf` clean). Sequential Dolby Vision video thumbnails also rely on a companion base-layer fallback in `frameworks/av`.

### 8. Scene-Aware Thermal Controller & Staged GPU Ceilings (`3fe9b1d`)
- **Why it differs:** Stock `.307` `thermal-normal.conf` and `thermal-mgame.conf` trigger GPU throttling at `15 C` (capping GPU at 550 MHz / 475 MHz immediately at room temperature), and AOSP/EvoX lacks MIUI's foreground-game `sconfig` (`0` Normal / `19` MGAME) switcher.
- **Key changes:**
  - **System service (`thermal/`):** Added `IshtarThermalService` (`ishtar-thermal-service` + `libishtar_thermal_lifecycle`) injected via `config_deviceSpecificSystemServices` overlay (no `frameworks/base` patch required). Tracks screen, keyguard, call, battery-saver, GameSpace, `TaskStackListener`, and `IGameModeListener` to publish `0`/`19` to `sys.ishtar.thermal.profile` (100 ms debounce + bounded replay), with non-polling JNI `LifecycleWatcher` monitoring `mi_thermald` restarts.
  - **Init & SELinux (`thermal/init.*.rc`, `sepolicy/`):** Core `init` mirrors `init.svc_debug_pid.mi_thermald` to `sys.ishtar.thermal.daemon_generation` and writes `sconfig` after `sys.boot_completed=1`; added `vendor_ishtar_thermal_default_prop` so `vendor_init` sets `ro.vendor.thermal.default_profile=0` without AVC denials.
  - **Staged GPU curves (`thermal/profiles/thermal-{normal,mgame}.conf`):** Replaced only the `[MONITOR-GPU]` (`39/41/45/48/50 C` trig, `37/39/43/46/48 C` clr) and `[MGAME-MONITOR-GPU]` (`41/44/47/49/51 C` trig, `39/42/45/47/49 C` clr) sections in the AES-128-CBC encrypted profiles, mapping states `0..5` to `680 / 615 / 550 / 475 / 401 / 348 MHz`; all other sensors/weights/polling remain stock `.307`.
- **Reviewer notes:** See `thermal/README.md` for full architecture and profile details.

### 9. Documentation (`40ea2fd`)
- Replaced bring-up notes with a LineageOS-style `README.md` (hardware spec table including 5500 mAh China replacement battery and `32MP` punch-hole front camera, plus concise tree overview) and added a linked Simplified Chinese translation (`README_zh-CN.md`).

### 10. Dark-Room AOD Minimum Brightness Tuning (`e717a1e`)
- Lowered `config_dozeMinimumBrightness` in `overlay/SystemUIOverlayIshtar/res/values/config.xml` from `5` (~18.5 nits) to `2` (~6.8 nits) so dark-room AOD stays legible without flashing noticeably brighter than normal low-brightness screen usage.

### 11. Curved-Edge Mistouch Prevention (`959c006`)
- **Why it differs:** `ishtar` has a curved OLED panel with ST FTS SPI touch firmware exposing hardware grip suppression (`grip_enable`, `grip_area`), which is disabled by default (`0`) and reset across `fts_resume_work` unless re-applied.
- **Key changes:**
  - **System settings app (`edgetouch/`):** Added `IshtarEdgeTouch` (`system_ext` privileged platform app, `android:supportsRtl="true"`, `android:persistent="false"` prefs) using Material 3 Expressive `MainSwitchPreference`, `SliderPreference` (20 / 30 / 45 / 60 px), top phone-outline preview, and an AOSP `BackGestureIndicatorView`-style real-edge translucent overlay preview while dragging. A persistent receiver listens for `ACTION_SCREEN_ON` / `ACTION_USER_PRESENT` and triggers `sys.ishtar.edgetouch.sync` after TP resume.
  - **Init & SELinux (`edgetouch/init.ishtar.edgetouch.rc`, `sepolicy/`):** Follows the same Treble-compliant `system_restricted_prop` (`ishtar_edgetouch_prop`) + `vendor_init` pattern as `thermal/`. Labels ST FTS `grip_enable` and `grip_area` sysfs nodes as `vendor_sysfs_touch` in `sepolicy/vendor/genfs_contexts`, defaults to enabled (`1`) / `30` px on `boot`, and applies property changes without granting `system_app` direct vendor sysfs access.
- **Reviewer notes:** Settings entry is wired into `display_settings.xml` (`Settings → Display → Display controls`, right next to High Touch Polling Rate) via `org.evolutionx.ishtar.edgetouch.SETTINGS`. The hardware `on boot` defaults and screen-on sync work independently even on pure upstream Settings.

---

## External Repository Dependencies

| Repository | Role / Coupling |
| :--- | :--- |
| `device/xiaomi/sm8550-common` | Common SM8550 tree (`evolution.dependencies`); handles `ISHTAR_NO_EUICC`, `TARGET_HAS_UDFPS`, `vendorcodec` domain, `IBGService`, and base init/audio/sepolicy |
| `vendor/xiaomi/ishtar` | Extracted `OS3.0.307.0.WMACNXM` proprietary blobs & firmware (`evolution.dependencies`) |
| `vendor/xiaomi/ishtar-camera` | Bundled `MiuiCamera.apk` (6.4.000140.0), shim, libs, permissions, and CamX override (`evolution.dependencies`) |
| `kernel/xiaomi/sm8550-modules` | Provides `st/opensource/driver` (`stm_nfc_i2c.ko`), `qcom_pm8008-regulator.ko`, `stmvl53l5.ko` |
| `frameworks/native` | `IshtarAlsFrameHint.cpp` reads `ro.surface_flinger.ishtar_als_frame_hint` for under-OLED CWB refresh |
| `frameworks/av` | Base-layer thumbnail fallback for sequential Dolby Vision HEVC recordings |
| `lineage-sdk` | Consumes `LineageResIshtar` dual-ALS overlay symbols (`config_brightness_useassistsensor`, `config_ishtarAmbient*`) |
| `packages/apps/Settings` / `SettingsGoogle` | Optional entry in `res/xml/display_settings.xml` (`category_other`) launching `org.evolutionx.ishtar.edgetouch.SETTINGS` |
