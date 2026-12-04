# Xiaomi 13 Ultra (ishtar)

Evolution X 12.4 / Android 17 device configuration, ported from the LineageOS
Xiaomi 13 Pro (nuwa) lineage-24.0 tree at `8e2b6ca4375919035587115189760eed64f14b8d`.
The device-specific configuration is based on the November 27 ishtar 12.4
sources, using the rootless candidate board configuration.

Place this repository at `device/xiaomi/ishtar`. The matching build uses the
project’s modified SM8550 common tree, kernel, modules, DTS, platform patches
and both the ishtar and ishtar-camera vendor trees. The device extraction list
targets `OS3.0.307.0.WMACNXM`. The separate camera vendor package is an
additional input. The product is `lineage_ishtar-userdebug`.

Ishtar is built without built-in eUICC support. The Xiaomi 13 Ultra global
specification lists two physical nano-SIM slots and Xiaomi does not list this
model in its eSIM compatibility list. No eUICC package, permission,
capability declaration, slot mapping, or region-specific hiding rule is
included. The common tree skips its legacy eUICC switcher when
`ISHTAR_NO_EUICC` is set, and the Ishtar vendor manifest no longer selects the
Google LPA package.
