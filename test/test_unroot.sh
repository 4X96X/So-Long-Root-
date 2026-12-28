#!/usr/bin/env bash
# Runs unroot.sh against a fake headset. Usage: test_unroot.sh [shell] [tools], e.g. mksh (Android's sh) or dash.
# tools is a folder with toybox's grep, sed, find and so on, which is what a Quest has. Its grep is pickier than Linux's.
SH=${1:-sh}; TOOLS=${2:+$2:}
SCRIPT="$(cd "$(dirname "$0")" && pwd)/../app/src/main/assets/unroot.sh"
W=$(mktemp -d); trap 'rm -rf "$W"' EXIT
export W SLR_PREFIX=$W/r PATH="$W/bin:$PATH"
R=$W/r; T=$R/data/local/tmp; ADB=$R/data/misc/adb; fail=0
check() { if eval "$2"; then echo "  ok   $1"; else echo "  FAIL $1"; fail=1; fi; }
shim() { printf '#!/usr/bin/env bash\necho "%s $*" >> "$W/log"\n%s\n' "$1" "$2" > "$W/bin/$1"; chmod +x "$W/bin/$1"; }

mkdir -p "$W/bin"
shim id 'echo "${FAKE_UID:-0}"'
shim nsenter 'shift 3; exec "$@"'
shim am '[ "$1" = get-current-user ] && echo 10'; shim pkill ''; shim sleep 'mkdir -p "$SLR_PREFIX/data/adb/ksu"; touch "$SLR_PREFIX/data/local/tmp/.tiramisu"; [ -z "$COMESBACK" ] || touch "$SLR_PREFIX/data/local/su"'; shim svc ''; shim sync ''
shim oculuspreferences 'case $1 in --getc) [ -e "$W/prefs/$2" ] && echo "[$2 : $(cat "$W/prefs/$2")] retrieved successfully" ;; --setc) [ ! -e "$W/prefs/$2" ] || echo "$3" > "$W/prefs/$2" ;; esac'
shim pm 'case "$*" in
  path*) grep -qx "$2" "$W/pkgs" ;;
  "list packages -d"*) sed "s/^/package:/" "$W/off" ;;
  "list packages") sed "s/^/package:/" "$W/pkgs" ;;
  "list packages -u") cat "$W/pkgs" "$W/ghosts" | sed "s/^/package:/" ;;
  "enable --user 10 "*) [ -n "$NOENABLE" ] || sed -i "/^$4$/d" "$W/off" ;;
  "list packages --uid 10123") echo "package:com.user.magiskapp uid:10123" ;;
  "default-state --user 0 "*/*) [ -n "$NOLOST" ] || sed -i "/^${4#*/}$/d" "$W/comps" ;;
  default-state*) sed -i "/^$4$/d" "$W/off" ;;
  uninstall*) [ "$2" = "$STAYS" ] || sed -i "/^$2$/d" "$W/pkgs" "$W/ghosts" ;;
esac'
shim settings 'case "$1" in get) cat "$W/set/$3" 2>/dev/null || echo null ;; delete) rm -f "$W/set/$3" "$W/sec/$3" ;; put) [ "$2" = global ] || echo "$4" > "$W/sec/$3" ;;
  list) [ "$2" = secure ] || exit; for f in "$W"/sec/*; do echo "${f##*/}=$(cat "$f")"; done
    # Something that puts a file back at the end of a go, as many times as TURNSUP says.
    n=$(cat "$W/turns" 2>/dev/null); [ "${n:-0}" -lt "${TURNSUP:-0}" ] && { echo $((n + 1)) > "$W/turns"; touch "$SLR_PREFIX/data/local/su"; } ;; esac'
shim magisk '[ -n "$MAGISKON" ] && { [ "$1" = --path ] || echo "uid=10123"; }'
shim ls 'case "$*" in "-Zd "*/11111111-*) echo "u:object_r:xposed_data:s0 $2" ;; "-Zd "*/22222222-*) echo "u:object_r:unlabeled:s0 $2" ;; "-Zd "*) echo "u:object_r:system_data_file:s0 $2" ;; *) exec /bin/ls "$@" ;; esac'
shim getprop '[ -n "$1" ] && { cat "$W/prop/$1" 2>/dev/null; exit; }; for f in "$W"/prop/*; do echo "[${f##*/}]: [$(cat "$f")]"; done'
shim dumpsys 'echo "      disabledComponents:"; sed "s/^/        /" "$W/comps"; echo "      enabledComponents:"; echo "        com.oculus.hlocompanion.deviceactions.DeviceLockReceiver"'
shim setprop 'printf "%s" "$2" > "$W/prop/$1"'
shim umount '[ -n "$BUSY" ] || sed -i "\\| ${2#"$SLR_PREFIX"} |d" "$SLR_PREFIX/proc/self/mountinfo"'
# rm refuses the immutable file until chattr -i has run, like the real thing
shim chattr 'for a in "$@"; do case "$a" in *adb_temp_keys.xml) rm -f "$W/immutable" ;; */.tms) rm -f "$W/locked" ;; esac; done'
shim rm 'for a in "$@"; do case "$a" in *adb_temp_keys.xml) [ -e "$W/immutable" ] && exit 1 ;; */.tms) [ -e "$W/locked" ] && exit 1 ;; esac; done; exec /bin/rm "$@"'

shim service 'echo "3 ${SERVICE:-activity}: [x.y.IZ]"'
shim ps 'printf "%s\n" NAME init com.user.game sh ${PROCS-}'
shim uname 'echo "${KERNEL:-5.10.1-android12}"'

seed() {
  /bin/rm -rf "$R" "$W/set" "$W/sec" "$W/prop" "$W/prefs" "$W/log" "$W/turns"; mkdir -p "$W/sec"
  echo "com.user.game/a:com.sukisu.nova/x:com.user.other/b" > "$W/sec/enabled_listeners"; echo com.sukisu.nova > "$W/sec/last_app"; echo "about magisk" > "$W/sec/note"
  mkdir -p "$W/set" "$W/prop" "$W/prefs" "$T/.tiramisu/fugu" "$T/.tiramisu-ux" "$ADB" "$R/proc/self" "$R/metadata/ksu" \
    "$R/metadata/vold/ksu" "$R/metadata/vold/keys" "$R/data/adb/ksu/bin" "$R/data/adb/modules/NoMeta" \
    "$R/data/adb/.tiramisu-modules-bak" "$R/data/adb/sound_overlay" "$R/data/system/package_cache/1" \
    "$R/data/media/0" "$R/data/data/t1ramisu.app/shared_prefs" "$R/data/data/t1ramisu.app/files"
  printf '%s\n' t1ramisu.app tir.am.isu com.sukisu.nova me.weishu.kernelsu com.user.game > "$W/pkgs"
  mkdir -p "$T/.tms" "$R/data/misc/profiles/ref/tir.am.isu" "$R/data/misc/profiles/ref/com.user.game" "$R/data/data/com.user.game/files" "$T/fugu" "$R/data/data/com.user.game/tiramisu_profiles/1" "$R/data/data/com.user.game/tiramisu_alts" \
    "$R/data/data/com.user.game/shared_prefs" "$R/data/adb/tiramisu/spoofer" "$R/data/media/0/Download"
  touch "$R/data/data/com.user.game/files/magisk_check.bin" "$R/data/data/com.user.game/shared_prefs/save.xml" "$T/dfpoison" "$T/left by root" \
    "$R/data/media/0/Download/Magisk v28 (1).apk" "$R/data/media/0/Download/tiramisu recipe.txt"
  printf '%s\n' com.oculus.updater com.oculus.q4b.mdm com.user.disabled > "$W/off"
  for k in ota_update_server_url ota_download_url; do echo http://127.0.0.1/ > "$W/set/$k"; done
  echo 0 > "$W/set/captive_portal_mode"
  echo 5555 > "$W/prop/persist.adb.tcp.port"
  echo 1 > "$W/prop/persist.magisk.hide"; echo 1 > "$W/prop/persist.user.thing"
  mkdir -p "$R/data/system_de/0/.nz" "$R/data/system_de/0/keep" "$R/data/data/tir.am.soundoverlay" "$R/data/system/dropbox" "$R/data/tombstones"
  echo "crash in com.sukisu.nova" > "$R/data/tombstones/tombstone_00"; echo "crash in com.user.game" > "$R/data/tombstones/tombstone_01"
  echo "tir.am.isu died" | gzip > "$R/data/system/dropbox/a.txt.gz"; echo "game died" | gzip > "$R/data/system/dropbox/b.txt.gz"
  printf 'com.oculus.hlocompanion%s\n' .deviceactions.RemoteWipeReceiver .deviceactions.DisableDeviceJobService .other.Thing > "$W/comps"
  mkdir -p "$R/data/data/com.singularity.controlleroverlay"; touch "$T/.rainbow_pid" "$T/exploit" "$T/smoke-log" "$T/sukisu.apk" "$T/frida-1a2b"
  chown 2000 "$T/.rainbow_pid" "$T/exploit" "$T/smoke-log" "$T/sukisu.apk" "$T/frida-1a2b"
  # Magisk, SuperSU, Riru and LSPosed outside /data/adb
  mkdir -p "$R/cache" "$R"/data/{cache,property,unencrypted,local/xbin,local/bin,su,busybox,misc/riru,misc/wifi,.supersu} "$R"/{metadata/magisk,metadata/watchdog/magisk,persist/magisk,persist/calibration,mnt/vendor/persist/magisk} \
    "$R/data/unencrypted/magisk" "$R/data/magisk_backup_ab12" "$R"/data/misc/{11111111,22222222,33333333}-aaaa-bbbb-cccc-dddddddddddd
  touch "$R"/cache/{su,magisk.log,.magisk,su.img,recovery.log} "$R"/data/local/{su,xbin/su,bin/magisk,xbin/mytool} "$R"/data/{magisk.img,su.img,Magisk.apk,property/persist.magisk.hide,property/persistent_properties} "$R/data/magisk_backup_ab12/boot.img.gz" "$T/busybox" \
    "$R"/data/media/0/Download/{magisk_patched-29000_abc.img,Shamiko-v1.zip,My_Module_action_log_1.log}
  mkdir "$R/data/.backup"; touch "$R/data/.backup/.magisk" "$T/magisk.apk"; chown 2000 "$T/busybox" "$T/magisk.apk"
  touch "$T/.tcmd" "$T/seed_adbkey.b64" "$T/seed_settings.xml" "$R/data/media/0/Download/magisk_log_1.log" "$R/data/media/0/Download/stock_before_magisk.img" "$R/data/media/0/Download/datapatch.zip"
  chown 2000 "$T/.tcmd" "$T/.tms" "$T"/seed_*   # so the names have to match, not just the owner
  echo t1ramisu.sukisu > "$W/ghosts"; touch "$W/locked"
  mkdir -p "$R/data/app/~~x/tir.am.isu-abc" "$R/data/app/~~y/com.user.game-abc" "$R/data/adb/modules/Other"
  echo 'touch "$W/module-cleaned"' > "$R/data/adb/modules/Other/uninstall.sh"; /bin/rm -f "$W/module-cleaned"
  touch "$T/su" "$T/.tcmd.42" "$T/.t1rami_progress.log" "$T/mine.txt" "$R/data/adb/ksud" "$W/immutable" \
    "$ADB/adb_temp_keys.xml" "$R/data/media/0/persist-backup.img" "$R/metadata/vold/keys/k"
  chown 2000 "$T/mine.txt"
  printf '%s\n' 'QQQ+/1= me@pc' 'AAA+/2= tiramisu' 'BBB+/3= unknown@unknown' > "$ADB/adb_keys"
  echo 'BBB+/3= x' > "$R/data/data/t1ramisu.app/files/adbkey.pub"
  echo '<boolean name="_applied_controller_req" value="true" />' > "$R/data/data/t1ramisu.app/shared_prefs/tiramisu_tweaks.xml"
  printf '%s\n' '1 0 254:1 / /data rw' '2 1 254:1 /adb/sound_overlay /product/overlay rw' \
    '3 1 254:1 /local/tmp/.tiramisu-ux/systemux.apk /system_ext/priv-app/SystemUX/SystemUX.apk rw' \
    '5 1 0:9 / /data/local/tmp/mnt rw' \
    '4 1 254:1 /data/com.user.game/tiramisu_profiles/a/shared_prefs /data/user/0/com.user.game/shared_prefs rw' > "$R/proc/self/mountinfo"
}
complaints() {
  if echo "$out" | grep -qE "^(/.*: )?(grep|sed|find|tr|cut|sort|sh|mksh)(\[|: )|bad regex|not found|syntax error"; then echo "  FAIL a command didn't work: $(echo "$out" | grep -E "bad regex|: " | grep -vE "^[!?]|^Left|^Deleted" | sort | uniq -c | head -n 5)"; fail=1; fi
}
run() {
  out=$(PATH="$W/bin:$TOOLS$PATH" "$SH" "$SCRIPT" "$@" 2>&1); rc=$?; complaints
}

echo "== rooted headset"; seed; run; echo "$out" | sed 's/^/     /'
check "exits 0"                          '[ $rc = 0 ]'
check "/data/local/tmp/su gone"          '[ ! -e "$T/su" ]'
check "temp folder empty, folder kept"   '[ -d "$T" ] && [ -z "$(ls -A "$T")" ]'
check "unmounts inside it before that"   '[ "$(grep -n "^umount.*tmp/mnt" "$W/log" | head -n 1 | cut -d: -f1)" -lt "$(grep -n "^rm.*/local/tmp/su$" "$W/log" | head -n 1 | cut -d: -f1)" ]'
check "last look found nothing"          'echo "$out" | grep -q "^Checked everything again. Nothing left.$"'
check "/data/adb empty, folder kept"     '[ -d "$R/data/adb" ] && [ -z "$(ls -A "$R/data/adb")" ]'
check "/metadata: only ksu gone"         '[ ! -e "$R/metadata/ksu" ] && [ ! -e "$R/metadata/vold/ksu" ] && [ -e "$R/metadata/vold/keys/k" ]'
check "only the user app is left"        '[ "$(cat "$W/pkgs")" = com.user.game ]'
check "no su, magisk or busybox left"    '[ -z "$(find "$R/data" "$R/cache" "$R/metadata" "$R/persist" "$R/mnt" \( -name su -o -name magisk -o -name busybox -o -name "su.img" -o -name "*supersu*" -o -name riru -o -name .magisk \))" ]'
check "Magisk gone, boot backup and calibration kept" '[ "$(cd "$R"; /bin/ls -d data/*agisk* data/property/* cache/* cache/.m* persist/* 2>/dev/null | tr "\n" " ")" = "cache/recovery.log data/magisk_backup_ab12 data/property/persistent_properties persist/calibration " ] && [ -e "$R/data/magisk_backup_ab12/boot.img.gz" ] && ! echo "$out" | grep -q "Left alone.*magisk_backup"'
check "LSPosed folder gone, lookalike kept" '[ "$(/bin/ls -d "$R"/data/misc/*-*)" = "$R/data/misc/33333333-aaaa-bbbb-cccc-dddddddddddd" ]'
check "other tools kept"                 '[ -e "$R/data/local/xbin/mytool" ] && [ -e "$R/data/misc/wifi" ]'
check "Meta packages on, user choice kept" '[ "$(cat "$W/off")" = com.user.disabled ]'
check "settings restored"                '[ -z "$(ls "$W/set")" ]'
check "ADB port closed"                  '[ -z "$(cat "$W/prop/persist.adb.tcp.port")" ]'
check "both Tiramisu keys gone, PC kept" '[ "$(cat "$ADB/adb_keys")" = "QQQ+/1= me@pc" ]'
check "immutable file gone"              '[ ! -e "$ADB/adb_temp_keys.xml" ]'
check "unmounts before deleting"         '[ "$(grep -n "^umount" "$W/log" | tail -1 | cut -d: -f1)" -lt "$(grep -n "^rm.*sound_overlay" "$W/log" | head -1 | cut -d: -f1)" ]'
check "ksud is deleted last"             'sed "/^sleep/q" "$W/log" | grep "^rm -rf" | tail -1 | grep -q "/data/adb/ksud$"'
check "SukiSU goes after everything but its own files" '[ "$(grep -n "^pm uninstall com.sukisu.nova" "$W/log" | cut -d: -f1)" -gt "$(grep -n "^rm.*tombstone_00" "$W/log" | head -n 1 | cut -d: -f1)" ]'
check "applied tweak undone"             'grep -q "controller_requirement_enabled 1" "$W/log"'
check "unapplied tweak untouched"        '! grep -q multimodal "$W/log"'
check "game keeps its save, loses Tiramisu folders" '[ "$(ls "$R/data/data/com.user.game" | tr "\n" " ")" = "files shared_prefs " ] && [ -e "$R/data/data/com.user.game/shared_prefs/save.xml" ]'
check "sweep takes app-named folders only" '[ "$(ls "$R/data/misc/profiles/ref")" = com.user.game ]'
check "unsure file listed, not deleted"  '[ -e "$R/data/data/com.user.game/files/magisk_check.bin" ] && echo "$out" | grep -q "Left alone.*: /data/data/com.user.game/files/magisk_check.bin"'
check "NyaZygisk folder gone, rest kept" '[ "$(ls -A "$R/data/system_de/0")" = keep ]'
check "startup sound folders gone"       '[ ! -e "$R/data/data/tir.am.soundoverlay" ] && [ ! -e "$R/data/data/com.singularity.controlleroverlay" ]'
check "remote wipe on, other part kept"  '[ "$(cat "$W/comps")" = com.oculus.hlocompanion.other.Thing ]'
check "only root crash logs deleted"     '[ "$(ls "$R/data/tombstones" "$R/data/system/dropbox" | grep -c "_00\|a.txt")" = 0 ] && [ -e "$R/data/tombstones/tombstone_01" ] && [ -e "$R/data/system/dropbox/b.txt.gz" ]'
check "seed files gone"                  '[ -z "$(ls "$T" | grep seed_)" ]'
check "disk image and lookalike kept"    '[ -e "$R/data/media/0/Download/stock_before_magisk.img" ] && [ -e "$R/data/media/0/Download/datapatch.zip" ] && [ ! -e "$R/data/media/0/Download/magisk_log_1.log" ]'
check "game closed, then save uncovered, then profile deleted" 'a=$(grep -n "^am force-stop com.user.game" "$W/log" | head -n 1 | cut -d: -f1); b=$(grep -n "^umount.*com.user.game/shared_prefs" "$W/log" | head -n 1 | cut -d: -f1); c=$(grep -n "^rm.*tiramisu_profiles" "$W/log" | head -n 1 | cut -d: -f1); [ "$a" -lt "$b" ] && [ "$b" -lt "$c" ]'
check "half-uninstalled app cleared"      '[ ! -s "$W/ghosts" ]'
check "locked folder gone"               '[ ! -e "$T/.tms" ]'
check "root setting cleared, other kept" '[ -z "$(cat "$W/prop/persist.magisk.hide")" ] && [ "$(cat "$W/prop/persist.user.thing")" = 1 ]'
check "module ran its own cleanup"       '[ -e "$W/module-cleaned" ]'
check "old app folder gone, game kept"   '[ ! -e "$R/data/app/~~x/tir.am.isu-abc" ] && [ -e "$R/data/app/~~y/com.user.game-abc" ]'
check "root app out of settings, others stay in" '[ "$(cat "$W/sec/enabled_listeners")" = "com.user.game/a:com.user.other/b" ] && [ ! -e "$W/sec/last_app" ] && echo "$out" | grep -q "Left alone, a setting.*: note=about magisk"'
check "only root installers deleted"     '[ "$(ls "$R/data/media/0/Download")" = "$(printf "datapatch.zip\nstock_before_magisk.img\ntiramisu recipe.txt")" ]'
check "persist backup kept"              '[ -e "$R/data/media/0/persist-backup.img" ]'
check "restarts"                         'grep -q "^svc power reboot" "$W/log"'

echo "== something comes back before the restart"; seed; export COMESBACK=1; run; unset COMESBACK
check "gone at the last moment"          '[ $rc = 0 ] && [ ! -e "$R/data/local/su" ] && [ -z "$(ls -A "$R/data/adb")" ] && [ -z "$(ls -A "$T")" ]'

echo "== Fast Mode"; seed; run check fast
check "fast check only reports" '[ $rc = 0 ] && grep -qx t1ramisu.app "$W/pkgs" && [ -e "$T/mine.txt" ] && echo "$out" | grep -q "t1ramisu.app" && ! echo "$out" | grep -q "Left alone.*magisk_check.bin"'
run fast
check "fast verifies and waits two seconds" '[ $rc = 0 ] && grep -qx "sleep 2" "$W/log" && echo "$out" | grep -q "Checked everything again" && ! grep -qx t1ramisu.app "$W/pkgs"'
check "fast leaves uncertain files untouched without reporting them" '[ -e "$R/data/data/com.user.game/files/magisk_check.bin" ] && ! echo "$out" | grep -q "Left alone.*magisk_check.bin"'
seed; run fast skip-restart
check "manual restart stays manual" '[ $rc = 0 ] && ! grep -Eq "^(sleep |svc power reboot)" "$W/log"'
seed; run
check "normal countdown stays eight seconds" 'grep -qx "sleep 8" "$W/log"'

echo "== something turns up again after removing"; seed; export TURNSUP=3; run
check "goes again until it's gone"       '[ $rc = 0 ] && [ ! -e "$R/data/local/su" ] && echo "$out" | grep -q "1 more turned up, so going again" && [ "$(echo "$out" | grep -c "^Checked everything again")" = 2 ] && [ "$(grep -c "^svc power reboot" "$W/log")" = 1 ]'
seed; export TURNSUP=99; run; unset TURNSUP
check "gives up after three and says what" '[ "$(echo "$out" | grep -c "so going again")" = 2 ] && echo "$out" | grep -q "^! Still there: Leftover.*/data/local/su$" && [ "$(grep -c "^svc power reboot" "$W/log")" = 1 ]'

echo "== deeper in, where names don't help"; seed
mkdir -p "$R"/data/misc/{some,other} "$R/data/vendor/x" "$R/data/system_ce/0/shortcut_service/packages" "$R/data/dalvik-cache/arm64" "$R/data/data/com.user.game/files/kernelsu" "$R/data/system/lang"
touch "$R/data/misc/some/tiramisu_state" "$R/data/misc/other/keep" "$R/data/system/lang/su" "$R/data/system_ce/0/shortcut_service/packages"/{com.sukisu.nova,com.user.game}.xml \
  "$R/data/dalvik-cache/arm64/data@app@com.sukisu.nova-ab@base.apk@classes.dex" "$R/data/dalvik-cache/arm64/data@app@com.user.game-ab@base.apk@classes.dex" "$R/data/vendor/x/helper"
chmod 4755 "$R/data/vendor/x/helper"; echo "loads kernelsu" > "$R/data/local/bin/loader"; echo "talks to magiskd" > "$R/data/vendor/x/tool"; chmod 755 "$R/data/vendor/x/tool"
run check; run
check "Android's own folders cleared of it" '[ ! -e "$R/data/misc/some/tiramisu_state" ] && [ -e "$R/data/misc/other/keep" ] && [ -e "$R/data/system/lang/su" ]'
check "files Android named after the apps" '[ "$(ls "$R/data/system_ce/0/shortcut_service/packages" "$R/data/dalvik-cache/arm64" | grep -c sukisu)" = 0 ] && [ "$(ls "$R/data/system_ce/0/shortcut_service/packages" "$R/data/dalvik-cache/arm64" | grep -c com.user.game)" = 2 ]'
check "su under another name, and by what's inside" '[ ! -e "$R/data/vendor/x/helper" ] && [ ! -e "$R/data/local/bin/loader" ] && [ -e "$R/data/local/xbin/mytool" ]'
check "unsure ones pointed out, not deleted" '[ -e "$R/data/vendor/x/tool" ] && [ -e "$R/data/data/com.user.game/files/kernelsu" ] && echo "$out" | grep -q "mentions root: /data/vendor/x/tool" && echo "$out" | grep -q "Left alone.*com.user.game/files/kernelsu"'

echo "== a root app changed the startup image"; seed; mkdir -p "$R/dev/block/by-name"; echo stock > "$R/dev/block/by-name/boot_b"; printf 'x\0y KernelSU z' > "$R/dev/block/by-name/boot_a"; run
check "locked: says don't restart, touches nothing" '[ $rc = 1 ] && echo "$out" | grep -q "Don.t restart before" && ! grep -qE "^(rm|umount|setprop|svc|pm uninstall) " "$W/log"'
echo stock > "$R/dev/block/by-name/boot_a"; run; check "stock ones are fine" '[ $rc = 0 ]'

# Magisk running from memory, EventHorizon, Quest Tweaks and the Gilla menu, all at once
seed_others() {
  seed; export MAGISKON=1; G=$R/data/data/com.playgilla.gilla/files
  printf '%s\n' com.veygax.eventhorizon com.veygax.eventhorizon.magisk com.lumi.singularity com.pxas.menu com.example.questtweaks com.user.magiskapp com.playgilla.gilla >> "$W/pkgs"
  mkdir -p "$R/debug_ramdisk/.magisk" "$R/data/adb/pxas" "$R/data/adb/service.d" "$R/data/adb/modules/questtweaks_led" "$G/gilla-menu/soundboard" "$R/data/system/hide_my_applist_x" "$T/eventhorizon"
  touch "$R/data/adb/..hidden" "$R/data/adb/service.d/pxas-launcher.sh" "$R/data/local/frida-server" "$G/save.dat" "$R/data/media/0/Download/Singularity.apk" "$R/data/media/0/Download/singularitygame.apk"
  echo 'androidboot.verifiedbootstate=green androidboot.slot=_a' > "$R/proc/cmdline"
  printf '\1\0\0\0com.example.questtweaks\0\0\3com.sukisu.nova\0u:r:su:s0\0com.gone.app\0' > "$R/data/adb/ksu/.allowlist"
  sed -n '/^UPDATES=/,/^# Meta.s remote/p' "$SCRIPT" | grep -oE 'com\.oculus\.[a-z]+/[A-Za-z0-9_.]+' | cut -d/ -f2 >> "$W/comps"
  echo false > "$W/prop/persist.ovr.ota.enabled"; echo 0 > "$W/prop/persist.ocms.post_nux_default_apps_install_enabled"
  echo false > "$W/set/settings_enable_monitor_phantom_procs"
  echo true > "$W/prefs/panel_scaling"; echo 1 > "$W/prefs/debug_navigator_state"; echo true > "$W/prefs/something_else"
}
echo "== other root tools, with Magisk running from memory"; seed_others; [ "$(wc -l < "$W/comps")" = 13 ] || echo "  FAIL seed"; run; echo "$out" | sed 's/^/     /'
check "Magisk doesn't stop it"           '[ $rc = 0 ] && echo "$out" | grep -q "^Checked everything again. Nothing left.$" && [ -z "$(ls -A "$R/data/adb")" ]'
check "root apps gone, others stay"      '[ "$(sort "$W/pkgs" | tr "\n" " ")" = "com.example.questtweaks com.playgilla.gilla com.user.game com.user.magiskapp " ]'
check "names what else had root, once"   '[ "$(echo "$out" | grep "^? On the root list" | sed "s/.*: //" | tr "\n" " ")" = "com.example.questtweaks com.user.magiskapp " ]'
check "menu gone from the game, save kept" '[ "$(ls "$G")" = save.dat ]'
check "menu's script stopped before its files go" '[ "$(grep -n "^pkill.*xas" "$W/log" | head -n 1 | cut -d: -f1)" -lt "$(grep -n "^rm.*/data/adb/pxas" "$W/log" | head -n 1 | cut -d: -f1)" ]'
check "switched-off parts back on"       '[ "$(cat "$W/comps")" = com.oculus.hlocompanion.other.Thing ]'
check "updates unblocked"                '[ -z "$(cat "$W/prop/persist.ovr.ota.enabled")" ] && [ "$(cat "$W/prop/persist.ocms.post_nux_default_apps_install_enabled")" = 1 ]'
check "home tweaks undone, others kept"  '[ "$(cat "$W/prefs/panel_scaling" "$W/prefs/debug_navigator_state" "$W/prefs/something_else" | tr "\n" " ")" = "false 0 true " ] && [ ! -e "$W/set/settings_enable_monitor_phantom_procs" ]'
check "Frida and app hider gone"         '[ ! -e "$R/data/local/frida-server" ] && [ ! -e "$R/data/system/hide_my_applist_x" ]'
check "Singularity's APK gone, lookalike kept" '[ ! -e "$R/data/media/0/Download/Singularity.apk" ] && [ -e "$R/data/media/0/Download/singularitygame.apk" ]'
seed_others; run skip-updates skip-tweaks
check "updates and tweaks can be skipped" '[ $rc = 0 ] && [ "$(wc -l < "$W/comps")" = 13 ] && [ "$(cat "$W/prop/persist.ovr.ota.enabled")" = false ] && [ "$(cat "$W/prefs/panel_scaling")" = true ]'
unset MAGISKON

echo "== downloads with other names, what modules leave, vrfrida"; D=$R/data/media/0/Download
others() {
  seed; echo -1 > "$W/prop/persist.adb.tcp.port"; echo dev.vrfrida >> "$W/pkgs"
  mkdir -p "$R/data/encore" "$R/data/local/luckys" "$R/data/system/junge"
  touch "$D/ksu_allowlist_backup (1).bin" "$D/SuSFS_Config_1.susfs_backup" "$D/thing.kpm" "$D/SukiSU_Nova_KPM_boot_1.img" "$D/SukiSU_Nova_LKM_1.img" "$D/SukiSU_boot_a_backup_1.img" "$D/broken.zip"
  python3 - "$D" <<'PY'
import sys, zipfile
for name, inside in {"LED strip v3.zip": "module.prop", "app-release (2).apk": "lib/arm64-v8a/libksud.so", "my mods.zip": "backup/module.prop", "game.apk": "lib/arm64-v8a/libunity.so"}.items():
    with zipfile.ZipFile(sys.argv[1] + "/" + name, "w") as z: z.writestr(inside, "x"); z.writestr("readme", "x")
PY
}
others; run
check "going by what's inside, original startup image kept" '[ "$(ls "$D")" = "$(printf "%s\n" broken.zip datapatch.zip game.apk "my mods.zip" stock_before_magisk.img SukiSU_boot_a_backup_1.img "tiramisu recipe.txt" | sort)" ]'
check "module leftovers and vrfrida gone" '[ $rc = 0 ] && [ ! -e "$R/data/encore" ] && [ ! -e "$R/data/local/luckys" ] && [ ! -e "$R/data/system/junge" ] && [ "$(cat "$W/pkgs")" = com.user.game ]'
check "switched-off ADB port cleared"    '[ -z "$(cat "$W/prop/persist.adb.tcp.port")" ]'
others; run skip-installers; check "downloads can be skipped" '[ $rc = 0 ] && [ -e "$D/LED strip v3.zip" ] && [ -e "$D/thing.kpm" ]'

echo "== check only lists things"
# Everything on the fake headset, contents included.
state() { (cd "$W" && find r set sec prop prefs pkgs off ghosts comps immutable locked -type f -exec md5sum {} +; find r set sec prop prefs -printf '%p %y %U %T@\n') | sort; }
seed_others; before=$(state); run check; after=$(state); unset MAGISKON
check "other tools: changes nothing"     '[ $rc = 0 ] && [ "$before" = "$after" ]'
check "other tools: lists them"          '[ "$(echo "$out" | cut -f 2 | grep -cxE "Magisk\\. Restart before you open a game|com\.lumi\.singularity|com\.pxas\.menu|/data/data/com\.playgilla\.gilla/files/gilla-menu|persist\.ovr\.ota\.enabled|panel_scaling|com\.oculus\.explore\.EventsActivity")" = 7 ]'
seed
before=$(state); run check enable-com.user.game skip-restart; after=$(state)
check "changes nothing"                  '[ $rc = 0 ] && [ "$before" = "$after" ] && ! grep -qE "^(rm|chattr|umount|setprop|svc|pkill|oculuspreferences --set.*|sync|sleep|settings (put|delete)|am (force-stop|broadcast)|pm (uninstall|enable|default-state))( |$)" "$W/log"'
listed=$(echo "$out" | grep "$(printf '\t')"); echo "$listed" | sed 's/^/     /'
for p in /data/local/tmp/su /data/local/tmp/mine.txt /data/adb/ksud NoMeta com.sukisu.nova t1ramisu.sukisu /metadata/ksu com.oculus.updater "port 5555" persist.magisk.hide "/data/media/0/Download/Magisk v28 (1).apk" /data/com.user.nothing; do
  case $p in */data/com.user.nothing) w=0 ;; *) w=1 ;; esac
  check "lists $p: $w"                   '[ "$(echo "$listed" | cut -f 2 | grep -cxF "$p")" = $w ]'
done
check "lists nothing twice"              '[ -z "$(echo "$listed" | sort | uniq -d)" ]'
run; left=$(echo "$listed" | cut -f 2 | grep "^/" | grep -v "adb_keys$\\|^/product\\|^/system_ext\\|shared_prefs$" | while read -r p; do [ -e "$R$p" ] && echo "$p"; done)
check "Remove root then takes all of it" '[ $rc = 0 ] && [ "$(echo "$listed" | grep -c "	/")" -gt 40 ] && [ -z "$left" ]'

echo "== what's running, and what's hiding deeper"; seed; export PROCS="[sukisu-daemon] magiskd zygiskd64 com.sukisu.nova rb_daemon" KERNEL=5.10.1-SukiSU
mkdir -p "$R/system/bin" "$R/system/app/SuperSU" "$R/sys/module/kernelsu" "$R/data/media/0/a/b/c/d" "$R/data/media/0/Android/data/com.user.game/files"
touch "$R/system/bin/su" "$R/system/bin/sum" "$R/data/media/0/a/b/c/d/Magisk-v29.apk" "$R/data/media/0/a/b/c/d/magisk boot backup.7z" "$R/data/media/0/Android/data/com.user.game/files/magisk.zip"
echo stopped > "$W/prop/init.svc.zygisk_x"; echo Tiramisu > "$W/prop/ro.build.version.known_codenames"
run check; deep=$(echo "$out" | grep -E "^(Running right now|In the kernel|On the system|Set since startup)" | sed "s/.*$(printf '\t')//" | tr "\n" " ")
check "lists all of it, nothing extra"   '[ "$deep" = "[sukisu-daemon] magiskd rb_daemon zygiskd64 /sys/module/kernelsu 5.10.1-SukiSU init.svc.zygisk_x /system/bin/su /system/app/SuperSU " ]'
run
check "last look doesn't mind what a restart clears" '[ $rc = 0 ] && echo "$out" | grep -q "^Checked everything again. Nothing left.$"'
check "download gone from a deep folder, backup and game files kept" '[ "$(ls "$R/data/media/0/a/b/c/d")" = "magisk boot backup.7z" ] && [ -e "$R/data/media/0/Android/data/com.user.game/files/magisk.zip" ] && echo "$out" | grep -q "^? Left alone.*magisk boot backup.7z"'
unset PROCS KERNEL

echo "== BUFFTER temp root"; seed; printf '%s\n' com.buffter.quest3sroot > "$W/pkgs"; export PROCS="rb_daemon rb_su"
touch "$T/rb_su" "$T/rb_daemon" "$T/librootbeer_su.so" "$T/guard.sh"; run check
check "names the running backend"        'echo "$out" | grep -qE "Running right now	.*rb_daemon"'
run
check "uninstalls the BUFFTER app"       '[ $rc = 0 ] && ! grep -qx com.buffter.quest3sroot "$W/pkgs" && echo "$out" | grep -q "Uninstalled BUFFTER"'
check "clears its temp files"            '[ ! -e "$T/rb_su" ] && [ ! -e "$T/rb_daemon" ] && [ ! -e "$T/librootbeer_su.so" ]'
unset PROCS

echo "== second run"; seed; run; run
check "finds nothing, exits 3"           '[ $rc = 3 ]'

echo "== only key in adb_keys is Tiramisu's"; seed; echo 'AAA= tiramisu' > "$ADB/adb_keys"; run
check "file emptied"                     '[ $rc = 0 ] && [ ! -s "$ADB/adb_keys" ]'

echo "== an uninstall fails"; seed; export STAYS=com.sukisu.nova; run; unset STAYS
check "exits 1, root kept, no restart"   '[ $rc = 1 ] && [ -e "$R/data/adb/ksud" ] && ! grep -q "^svc" "$W/log"'
run; check "retry finishes"              '[ $rc = 0 ] && [ ! -e "$R/data/adb/ksud" ]'

echo "== something else won't uninstall"; seed; echo com.lumi.singularity >> "$W/pkgs"; export STAYS=com.lumi.singularity; run; unset STAYS
check "SukiSU stays, so you can still grant su" '[ $rc = 1 ] && grep -qx com.sukisu.nova "$W/pkgs" && ! grep -q "^am force-stop com.sukisu" "$W/log" && [ -e "$R/data/adb/ksud" ]'
run; check "retry finishes"              '[ $rc = 0 ] && [ ! -e "$R/data/adb/ksud" ] && [ "$(cat "$W/pkgs")" = com.user.game ]'

echo "== a game was switched off"; seed; echo com.user.game >> "$W/off"; run enable-com.user.game
check "back on before root goes"         '[ $rc = 0 ] && ! grep -qx com.user.game "$W/off" && [ "$(grep -n "^pm enable --user 10 com.user.game" "$W/log" | cut -d: -f1)" -lt "$(grep -n "^rm.*/data/adb/ksud$" "$W/log" | head -n 1 | cut -d: -f1)" ]'
seed; echo com.user.game >> "$W/off"; export NOENABLE=1; run enable-com.user.game; unset NOENABLE
check "root kept if it won't come on"    '[ $rc = 1 ] && [ -e "$R/data/adb/ksud" ] && ! grep -q "^svc" "$W/log"'

echo "== remote wipe will not switch on"; seed; export NOLOST=1; run
check "root kept"                        '[ $rc = 1 ] && [ -e "$R/data/adb/ksud" ]'
run skip-tweaks; unset NOLOST
check "can be skipped"                   '[ $rc = 0 ] && [ ! -e "$R/data/adb/ksud" ]'

echo "== Magisk is in the boot image"; seed; export MAGISKON=1
printf 'androidboot.verifiedbootstate = "orange"\n' > "$R/proc/bootconfig"; echo green > "$W/prop/ro.boot.verifiedbootstate"; run
check "says so and touches nothing"      '[ $rc = 1 ] && echo "$out" | grep -q "Complete uninstall" && ! grep -qE "^(rm|umount|setprop|svc|pm uninstall) " "$W/log"'

/bin/rm "$R/proc/bootconfig"; echo orange > "$W/prop/ro.boot.verifiedbootstate"; run; unset MAGISKON
check "same if only getprop says so"     '[ $rc = 1 ] && echo "$out" | grep -q "Complete uninstall"'
echo "== unlocked, but no Magisk"; seed; echo orange > "$W/prop/ro.boot.verifiedbootstate"; run
check "goes ahead, and says it's unlocked" '[ $rc = 0 ] && echo "$out" | grep -q "^? The bootloader is unlocked"'

echo "== SukiSU is in the startup image"; seed; echo orange > "$W/prop/ro.boot.verifiedbootstate"; touch "$R/data/adb/ksu/ksu_backup_ab12"; run
check "says so, original image kept"     '[ $rc = 1 ] && echo "$out" | grep -q "Uninstall permanently" && [ -e "$R/data/adb/ksu/ksu_backup_ab12" ] && ! grep -qE "^(rm|umount|setprop|svc|pm uninstall) " "$W/log"'
run check; check "check says so too"     '[ $rc = 0 ] && echo "$out" | grep -q "^SukiSU or KernelSU is built into the startup"'
echo green > "$W/prop/ro.boot.verifiedbootstate"; run
check "a locked headset can't have it"   '[ $rc = 0 ] && [ -z "$(ls -A "$R/data/adb")" ]'

echo "== a mount will not let go"; seed; export BUSY=1; run; unset BUSY
check "exits 1 and deletes no files"     '[ $rc = 1 ] && [ -e "$R/data/adb/sound_overlay" ] && [ -e "$T/su" ]'

echo "== root already lost (adb shell)"; SDCARD=$R/storage/emulated/0
noroot() {
  seed; mkdir -p "$SDCARD/Download" "$SDCARD/Android/data/com.topjohnwu.magisk/files" "$SDCARD/Android/data/com.user.game"
  touch "$SDCARD/Download/Magisk v28 (1).apk" "$SDCARD/Download/mine.zip"; echo com.user.game >> "$W/off"
}
noroot; export FAKE_UID=2000; run enable-com.user.game
check "clears su and apps"               '[ $rc = 0 ] && [ ! -e "$T/su" ] && [ "$(cat "$W/pkgs")" = com.user.game ]'
check "leaves root-only files"           '[ -e "$R/data/adb/ksud" ] && [ -e "$R/data/media/0/Download/magisk_log_1.log" ]'
check "Downloads and app folders too, yours stay" '[ "$(ls "$SDCARD/Download"; ls "$SDCARD/Android/data")" = "$(printf "mine.zip\ncom.user.game")" ]'
check "game back on, then restarts"      '! grep -qx com.user.game "$W/off" && grep -q "^svc power reboot" "$W/log" && echo "$out" | grep -q "^Checked everything again. Nothing left.$"'
noroot; mkdir -p "$SDCARD/x"; touch "$SDCARD/x/my magisk notes.txt"; export PROCS=magiskd; run check; unset PROCS
check "check sees the temp folder, Downloads and what's running" '[ "$(echo "$out" | cut -f 2 | grep -cxE "/data/local/tmp/mine.txt|/storage/emulated/0/Download/Magisk v28 .1..apk|magiskd|com.sukisu.nova")" = 4 ] && echo "$out" | grep -q "^? Left alone.*my magisk notes.txt" && [ -e "$T/mine.txt" ]'
noroot; run skip-installers skip-restart
check "Downloads and the restart can be skipped" '[ $rc = 0 ] && [ -e "$SDCARD/Download/Magisk v28 (1).apk" ] && ! grep -q "^svc" "$W/log"'
noroot; export STAYS=tir.am.isu; run; unset STAYS
check "one stuck app doesn't keep SukiSU" '[ $rc = 1 ] && [ "$(sort "$W/pkgs" | tr "\n" " ")" = "com.user.game tir.am.isu " ] && echo "$out" | grep -q "needs root" && ! grep -q "^svc" "$W/log"'

echo "== through wireless pairing, the way Wireless.java hands it over"
wireless() { out=$(PATH="$W/bin:$TOOLS$PATH" "$SH" -c "slr() (
$(cat "$SCRIPT")
)
slr wireless $* </dev/null 2>&1"); rc=$?; complaints; }
noroot; export PROCS="[sukisu-daemon]"; wireless enable-com.user.game; unset PROCS
check "same as adb shell"                '[ $rc = 0 ] && [ ! -e "$T/su" ] && [ "$(cat "$W/pkgs")" = com.user.game ] && [ ! -e "$SDCARD/Download/Magisk v28 (1).apk" ] && grep -q "^svc power reboot" "$W/log"'
check "never switches off what it runs through" '! grep -q "adb_wifi_enabled" "$W/log"'
check "checks itself again"              'echo "$out" | grep -q "^Checked everything again. Nothing left.$"'
/bin/rm -r "$T/.tiramisu"; wireless; check "nothing left: says so, exits 3" '[ $rc = 3 ] && echo "$out" | grep -q "^Starting$"'
unset FAKE_UID; seed; wireless skip-pairings
check "works if ADB already has root"    '[ $rc = 0 ] && [ -z "$(ls -A "$R/data/adb")" ] && ! grep -qE "^nsenter|adb_wifi_enabled" "$W/log"'
# The whole script is on its own command line then, so none of these can match the script itself.
check "doesn't kill itself"              '[ "$(grep -c "pkill -9 -f" "$SCRIPT")" -gt 6 ] && ! grep -o "pkill -9 -f .[^ ]*. 2" "$SCRIPT" | cut -d" " -f4 | tr -d "\047" | while read -r p; do tr "\n" " " < "$SCRIPT" | grep -qE -e "$p" && echo "$p"; done | grep .'

clean() { seed; /bin/rm -rf "$R/data/system_de/0/.nz" "$T"/* "$T"/.[!.]* "$R/data/adb"/* "$R/data/adb"/.[!.]* "$R"/data/data/*/tiramisu_* "$R"/data/{su,busybox,local/su,local/xbin/su,local/bin/magisk} "$R/cache/su" "$T/busybox" "$W/set"; echo com.user.game > "$W/pkgs"; : > "$W/ghosts"; : > "$W/comps"; }
echo "== every option switched off"; seed; run skip-updates skip-tweaks skip-pairings skip-installers skip-profiles skip-temp skip-restart
check "temp folder: Tiramisu's go, yours stay" '[ "$(ls -A "$T")" = mine.txt ]'
check "root still goes"                  '[ $rc = 0 ] && [ -z "$(ls -A "$R/data/adb")" ] && [ ! -e "$T/su" ] && [ "$(cat "$W/pkgs")" = com.user.game ]'
check "ADB port and key still go"        '[ -z "$(cat "$W/prop/persist.adb.tcp.port")" ] && [ "$(cat "$ADB/adb_keys")" = "QQQ+/1= me@pc" ]'
check "updates stay blocked"             'grep -qx com.oculus.updater "$W/off" && [ -e "$W/set/ota_update_server_url" ]'
check "tweaks stay"                      '[ "$(cat "$W/set/captive_portal_mode")" = 0 ] && ! grep -q "^oculuspreferences" "$W/log"'
check "pairings stay, but unlocked"      '[ -e "$ADB/adb_temp_keys.xml" ] && [ ! -e "$W/immutable" ]'
check "installers and profiles stay"     '[ -e "$R/data/media/0/Download/Magisk v28 (1).apk" ] && [ -e "$R/data/data/com.user.game/tiramisu_profiles" ]'
check "no restart"                       '! grep -q "^svc" "$W/log"'

echo "== only Tiramisu's old app is left"; clean; echo tir.am.isu >> "$W/pkgs"; run
check "removed"                          '[ $rc = 0 ] && [ "$(cat "$W/pkgs")" = com.user.game ]'
echo "== renamed root manager, passed in by the app"; clean; echo x.hidden >> "$W/pkgs"; run x.hidden
check "removed"                          '[ $rc = 0 ] && [ "$(cat "$W/pkgs")" = com.user.game ]'
echo "== only a stray su is left"; clean; touch "$R/data/local/xbin/su"; run
check "removed"                          '[ $rc = 0 ] && [ ! -e "$R/data/local/xbin/su" ]'
echo "== only something in the temp folder"; clean; touch "$T/thing"; chown 2000 "$T/thing"; run
check "removed"                          '[ $rc = 0 ] && [ -z "$(ls -A "$T")" ]'
echo "== only the update block is left"; clean; echo false > "$W/prop/persist.ovr.ota.enabled"; run
check "removed"                          '[ $rc = 0 ] && [ -z "$(cat "$W/prop/persist.ovr.ota.enabled")" ]'
echo "== only remote wipe is off"; clean; echo com.oculus.hlocompanion.deviceactions.RemoteWipeReceiver > "$W/comps"; run
check "back on"                          '[ $rc = 0 ] && [ ! -s "$W/comps" ]'
echo "== headset without root leftovers"; clean; echo true > "$W/prop/persist.ovr.ota.enabled"; run; : > "$W/log"; run
check "changes nothing, exits 3"         '[ $rc = 3 ] && grep -q com.user.game "$W/pkgs" && ! grep -qE "^(rm|umount|setprop|svc) " "$W/log"'

echo "== options in the app"
JAVA="$(dirname "$SCRIPT")/../java/com/solongroot/app/MainActivity.java"
# shellcheck disable=SC2034
names=$(sed -n '/OPTIONS = {/,/};/s/^ *{"\([a-z]*\)".*/\1/p' "$JAVA" | sort)
check "app and script agree on line 1"   'echo "$out" | head -n 1 | grep -qxF "$(sed -n "s/.*STARTED = \"\(.*\)\";/\1/p" "$JAVA")"'
check "app knows every root app the script removes" 'for p in $(sed -n "/^TIRAMISU=/,/^# Tiramisu.s startup/p" "$SCRIPT" | grep -v "^#" | grep -oE "[a-z0-9_]+(\.[a-z0-9_]+)+"); do grep -qF "{\"$p\"," "$JAVA" || { echo "$p"; false; break; }; done'
check "all of them work in the script"   '[ -n "$names" ] && [ "$names" = "$(grep -oE "\bskip [a-z]+" "$SCRIPT" | sed "s/skip //" | sort -u)" ]'

[ $fail = 0 ] && echo "ALL PASS ($SH)" || echo "FAILED ($SH)"
exit $fail
