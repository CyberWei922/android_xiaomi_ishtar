# Ishtar scene thermal controller

Device-specific SystemService loaded through the existing device service array and
system-server classpath. No framework or QTI Power HAL source patch is needed.
The small build-time overlay is explicitly excluded from automatic RRO conversion;
the existing vendor RRO does not permit replacing the device service array.

An unlocked, interactive primary display with a visible current-user game selects
MGAME (19). Screen-off/lock, call, system saver, game battery mode, a visible non-game,
missing state or unavailable service selects normal (0). Package categories and the
existing GameSpace manual/deny/auto settings identify games. This is a limited
ishtar adaptation, not a reproduction of every PowerKeeper cloud/TGAME scenario.
Charging alone does not select a newcharger variant. Existing GameSpace mode and
performance preferences are read or left alone, never overwritten here.

`sys.ishtar.thermal.profile` is a system-owned enum 0/19 request, consumed by vendor
init. Core init publishes the daemon generation into an internal init-owned
property; system_server never reads init's private debug PID property directly.
Property publication is logged as a request, not a successful-profile acknowledgement.
Task and lifecycle events re-query the current state. A dedicated JNI daemon thread
blocks on the init-owned property's serial, including initial property creation;
it does not depend on Java's process-local property-change callback. Bounded lifecycle replay
occurs at 0/1/3 seconds; there is no periodic root loop or cooling-state reset.

device-thermal.mk installs Ishtar Normal and MGAME profiles under `profiles/`. Both
retain the factory `VIRTUAL-SENSOR0` seven-input composite model and change only
the GPU monitor trigger, clear and target arrays. Normal stages trigger at
39/41/45/48/50 C and clear at 37/39/43/46/48 C; MGAME stages trigger at
41/44/47/49/51 C and clear at 39/42/45/47/49 C. States 1..5 cap the GPU at
615/550/475/401/348 MHz; below the first clear threshold, state 0 leaves the
680 MHz ceiling available. These are ceilings, not forced clocks. CPU, charging,
BCL, backlight, torch, sensor weights and all other rules remain factory.
Runtime qualification, including 15/25/30 C ambient entry, hysteresis and
recovery, extended runtime and original 90 W charging, remains pending.
