#!/usr/bin/env -S PYTHONPATH=../../../tools/extract-utils python3
#
# SPDX-FileCopyrightText: 2024 The LineageOS Project
# SPDX-License-Identifier: Apache-2.0
#

import extract_utils.tools
from camera.hall_wake_fix import extract_fixup as fixup_camera_hall_wake


from extract_utils.fixups_blob import (
    blob_fixup,
    blob_fixups_user_type,
)
from extract_utils.fixups_lib import (
    lib_fixups,
    lib_fixup_vendorcompat,
    lib_fixups_user_type,
    libs_proto_3_9_1,
)
from extract_utils.main import (
    ExtractUtils,
    ExtractUtilsModule,
)

def fixup_camera_sat_raw_aspect(ctx, file, file_path, *args, **kwargs):
    """Keep rear SAT RAW inputs at active-array4:3 for mixed-aspect outputs."""
    import hashlib
    from pathlib import Path

    target = 'odm/etc/camera/xiaomi/mivivendorstreamconfig.json'
    if (file.src, file.dst) != (target, target):
        raise ValueError('Refusing non-target SAT RAW configuration')
    path = Path(file_path)
    original = path.read_bytes()
    digest = hashlib.sha256(original).hexdigest()
    patched_sha = '859183f21b04c86dce423e7f6b0d02f6e55ec11ab5fec8bd9480c4b600e14a3d'
    if digest == patched_sha:
        return
    original_sha = '964742647c0f571bc182ee56477761cd412b3f2358be11171eccc237a8e585a3'
    if digest != original_sha:
        raise ValueError('Refusing unrecognized SAT RAW configuration SHA256')

    # Only CameraUser0 / VendorOpMode0x9002 / LensFacing0: four physical
    # roles in RAW10 and RAW16. All other profiles and bytes are preserved.
    result = original
    for offset in reversed((811, 1161, 1512, 1867, 2224, 2574, 2925, 3278)):
        if original[offset:offset + 3] != b'0.0':
            raise ValueError('SAT RAW ratio token did not match')
        result = result[:offset] + b'1.3333333333333333' + result[offset + 3:]
    if hashlib.sha256(result).hexdigest() != patched_sha:
        raise ValueError('SAT RAW output did not match the verified candidate')
    path.write_bytes(result)

namespace_imports = [
    'device/xiaomi/ishtar',
    'device/xiaomi/sm8550-common',
    'hardware/qcom-caf/sm8550',
    'hardware/xiaomi',
    'vendor/qcom/opensource/commonsys-intf/display',
    'vendor/xiaomi/sm8550-common',
]

def lib_fixup_odm_suffix(lib: str, partition: str, *args, **kwargs):
    return f'{lib}_odm' if partition in ('odm', 'vendor') else None

lib_fixups: lib_fixups_user_type = {
    **lib_fixups,('sqlite3'): lib_fixup_odm_suffix,
    libs_proto_3_9_1: lib_fixup_vendorcompat,
}

blob_fixups: blob_fixups_user_type = {
    # .307 constructs GraphicBuffer with a 256-byte allocation. The ishtar
    # Android 17 vendor libui needs 3376 bytes for the same constructor.
    'vendor/lib64/c2.dolby.hevc.enc.so': blob_fixup()
        .sig_replace('00 20 80 52 03 42 00 94 A4 0F 7E 29', '00 A6 81 52'),
    'vendor/lib64/c2.dolby.client.so': blob_fixup()
        .add_needed('libcodec2_hidl_compat_ishtar.so'),
    'vendor/lib64/libsnpe_config.so': blob_fixup()
        .add_needed('liblog.so'),
    'odm/lib64/libmorpho_ubwc.so': blob_fixup()
        .clear_symbol_version('AHardwareBuffer_describe'),
    # Keep the rear SAT source field of view consistent with CamX negotiation.
    'odm/etc/camera/xiaomi/mivivendorstreamconfig.json': blob_fixup()
        .call(fixup_camera_sat_raw_aspect, need_tmp_dir=False),
    # Restore the wide OIS soft-park state before first Hall polling.
    'odm/lib64/hw/camera.qcom.so': blob_fixup()
        .call(fixup_camera_hall_wake, need_tmp_dir=False),
    # The stock CIT client uses ClientImplGet, absent from the source-built
    # system-wide display client. Keep a separately named stock client for ALS.
    'odm/lib64/hw/vendor.xiaomi.sensor.citsensorservice@2.0-impl.so': blob_fixup()
        .replace_needed('libdisplayconfig.qti.so', 'libdisplayconfig.als.so'),
    (
        'odm/etc/camera/enhance_motiontuning.xml',
        'odm/etc/camera/night_motiontuning.xml',
        'odm/etc/camera/motiontuning.xml'
    ): blob_fixup()
        .regex_replace('xml=version', 'xml version'),
    (
        'odm/lib64/libcamxcommonutils.so',
        'odm/lib64/hw/com.qti.chi.override.so',
        'odm/lib64/libchifeature2.so',
        'odm/lib64/libmialgoengine.so'
    ): blob_fixup()
        .add_needed('libprocessgroup_shim.so'),
    (
        'odm/lib64/libTrueSight.so',
        'odm/lib64/libMiPhotoFilter.so',
    ): blob_fixup()
        .clear_symbol_version('AHardwareBuffer_allocate')
        .clear_symbol_version('AHardwareBuffer_describe')
        .clear_symbol_version('AHardwareBuffer_isSupported')
        .clear_symbol_version('AHardwareBuffer_lock')
        .clear_symbol_version('AHardwareBuffer_lockPlanes')
        .clear_symbol_version('AHardwareBuffer_release')
        .clear_symbol_version('AHardwareBuffer_unlock'),
    (
        'odm/lib64/libwrapper_dlengine.so',
    ): blob_fixup()
        .add_needed('liblog.so'),
    'odm/lib64/hw/camera.xiaomi.so': blob_fixup()
        .add_needed('libprocessgroup_shim.so')
        .replace_needed('libui.so', 'libui-v34.so'),
    (
        'odm/bin/hw/vendor.qti.camera.provider-service_64',
        'odm/lib64/camx.provider-impl.so',
        'odm/lib64/camera/plugins/com.xiaomi.plugin.mialgosnsc.so',
        'odm/lib64/com.qti.feature2.anchorsync.so'
    ): blob_fixup().replace_needed('libtinyxml2.so', 'libtinyxml2-v34.so'),
}

module = ExtractUtilsModule(
    'ishtar',
    'xiaomi',
    blob_fixups=blob_fixups,
    lib_fixups=lib_fixups,
    namespace_imports=namespace_imports,
    check_elf=True,
    add_firmware_proprietary_file=True,
)

if __name__ == '__main__':
    utils = ExtractUtils.device_with_common(
        module, 'sm8550-common', module.vendor
    )
    utils.run()
