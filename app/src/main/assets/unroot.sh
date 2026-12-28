#!/system/bin/sh
# Takes root off a Quest, whichever tool put it there, along with what it left behind. Then restarts the headset.
# Needs root to do all of it. From a plain `adb shell`, or through wireless pairing in the app, it does what it can.
# Arguments: check to list what it would remove and change nothing,
# fast to omit the advisory name report and shorten the restart countdown,
# skip-updates skip-tweaks skip-pairings skip-installers skip-profiles skip-temp skip-restart,
# enable-<package> for each game to switch back on, plus the package names of any renamed root apps.
# It checks first, removes, then checks again and goes again if anything turns up, three times at most.
# The app puts wireless first when it runs this through wireless debugging. There's no script file then, it's a function called slr.
# Exit: 0 done, 1 something is stuck (root still works, so try again), 3 nothing to remove.

P=${SLR_PREFIX:-}   # only set by test/test_unroot.sh
T=$P/data/local/tmp
ADB=$P/data/misc/adb

ROOT=0; [ "$(id -u)" = 0 ] && ROOT=1
WIRELESS=0; [ "$1" = wireless ] && { WIRELESS=1; shift; }
# Which go this is. Only set when it runs itself.
PASS=${SLR_PASS:-1}
# The same files either way, but without root there's only this way in, and only for the main user.
if [ $ROOT = 1 ]; then M=$P/data/media/0; SD=$P/data/media; NAMED=$P/data
else M=$P/storage/emulated/0; SD=$M; NAMED=$M/Android; fi
# An app's su gets its own copy of the mounts, so work from init's view instead.
if [ $ROOT = 1 ] && [ $WIRELESS = 0 ] && [ -z "$SLR_NS" ] && nsenter -t 1 -m true 2>/dev/null; then
  export SLR_NS=1
  exec nsenter -t 1 -m sh "$0" "$@"
fi

SKIP=" "; GAMES=; HIDDEN=; CHECK=0; FAST=0; ARGS=$*
for a in "$@"; do
  case $a in fast) FAST=1 ;; check) CHECK=1 ;; skip-*) SKIP="$SKIP$a " ;; enable-*) GAMES="$GAMES ${a#enable-}" ;; *) HIDDEN="$HIDDEN $a" ;; esac
done
# tir.am.isu is what every release up to 20 Dec 2026 installed as. The rename came later.
TIRAMISU="t1ramisu.app tir.am.isu com.justbytee.tiramisu"
# Where you pick which apps get root. These go last, so whatever you switched on there keeps working until the rest is done.
SU_APPS="com.sukisu.nova t1ramisu.sukisu com.sukisu.ultra com.resukisu.resukisu me.weishu.kernelsu com.rifsxd.ksunext me.bmax.apatch
com.topjohnwu.magisk io.github.vvb2060.magisk io.github.vvb2060.magisk.lite io.github.huskydg.magisk com.singularity.magisk com.veygax.eventhorizon.magisk
eu.chainfire.supersu eu.chainfire.supersu.pro com.noshufou.android.su com.noshufou.android.su.elite com.koushikdutta.superuser com.thirdparty.superuser
com.yellowes.su me.phh.superuser com.kingroot.kinguser com.kingo.root com.kingouser.com$HIDDEN"
ROOTERS="com.lumi.singularity com.lumince.singularity com.veygax.eventhorizon com.rootbeergroup.rootbeer com.buffter.quest3sroot com.jamman.horizonx com.raspsu.app
com.blobraccoon.universallib.launcher app.metasu.demo com.pxas.menu dev.vrfrida com.smedialink.oneclickroot com.zhiqupk.root.global com.alephzain.framaroot
org.lsposed.manager org.matrix.vector.manager de.robv.android.xposed.installer org.meowcat.edxposed.manager com.solohsu.android.edxp.manager
com.tsng.hidemyapplist org.frknkrc44.hma_oss com.formyhm.hideroot com.formyhm.hiderootPremium com.amphoras.hidemyroot com.amphoras.hidemyrootadfree
com.devadvance.rootcloak com.devadvance.rootcloakplus com.saurik.substrate com.zachspong.temprootremovejb com.fox2code.mmm com.dergoogler.mmrl io.github.a13e300.ksuwebui"
MANAGERS="$SU_APPS $ROOTERS"
# Tiramisu's startup sound, new and old. Only there while it's mounted, so it can't be uninstalled, but it can leave folders.
SOUND="tir.am.soundoverlay com.singularity.controlleroverlay"
NAMES='tiramisu|t1rami|tir\.am\.|sukisu|kernelsu|ksunext|magisk|zygisk|susfs|lsposed|lumi(nce)?\.singularity|veygax|rootbeer|buffter|jamman\.horizonx|pxas|vrfrida'
NOMETA="com.oculus.updater com.oculus.nux.ota com.oculus.ovrmonitormetricsservice
com.oculus.devicecheckinservice com.oculus.bugreportuploader com.oculus.bugreportservice
com.meta.federatedcomputing.oculus com.oculus.q4b.mdm com.oculus.q4bservice
com.oculus.companion.server com.oculus.panelapp.devicepairing com.meta.horizonadidservice"
# Single parts of Meta's apps that root tools switch off.
# Updates, by EventHorizon.
UPDATES="com.oculus.ocms/com.oculus.ocms.defaultapps.DefaultAppsNuxOtaReceiver com.oculus.ocms/com.oculus.ocms.library.service.BinaryCheckUpdateIntentService
com.oculus.ocms/com.oculus.ocms.updates.auto.AutoUpdateOnScreenOffAlarmReceiver com.oculus.ocms/com.oculus.ocms.installer2.service.Installer2StatusReceiver"
# Bits of the home screen, by EventHorizon, Quest Tweaks and FreeXR's guide.
HOME_PARTS="com.oculus.vrshell/com.oculus.panelapp.controlbar.ControlBarActivity com.oculus.vrshell/com.oculus.panelapp.controlbar.ControlBarPanelService
com.oculus.systemux/com.oculus.panelapp.bugreporter.BugReporterActivity com.oculus.socialplatform/com.oculus.panelapp.people.PeopleShelfActivity
com.oculus.explore/com.oculus.explore.ExploreActivity com.oculus.explore/com.oculus.explore.EventsActivity"
# Meta's remote lock and remote wipe for lost headsets, by early Tiramisu versions.
A=com.oculus.hlocompanion; LOST="$A/$A.deviceactions.RemoteWipeReceiver $A/$A.deviceactions.DeviceLockReceiver $A/$A.deviceactions.DisableDeviceJobService"

STUCK=0
stuck() { echo "! $1"; STUCK=1; }
skip() { case $SKIP in *" skip-$1 "*) return 0 ;; esac; return 1; }
# In check mode, says what's there and returns 0, so `found ... || change it` never changes anything.
found() { [ $CHECK = 1 ] && printf '%s\t%s\n' "$1" "$2"; }
kind() {
  case $1 in
    "$T"/*) echo "Temp folder" ;;
    "$P"/data/adb/*) echo "Root folder" ;;
    "$P"/data/media/*|"$P"/storage/emulated/*) echo "Downloads" ;;
    "$P"/data/tombstones/*|"$P"/data/vendor/tombstones/*|"$P"/data/misc/logd/*|"$P"/cache/recovery/*|"$P"/data/anr/*|"$P"/data/system/dropbox/*) echo "Crash log" ;;
    */tiramisu_profiles|*/tiramisu_alts) echo "Spoofer profiles" ;;
    */gilla-menu) echo "Mod menu files" ;;
    *) echo "Leftover" ;;
  esac
}
installed() { pm path "$1" >/dev/null 2>&1; }
# -u also lists apps that are gone but whose data Android kept, or that only another user has.
packages() { pm list packages -u; pm list packages; }
known() { echo "$ALL" | grep -qxF "package:$1"; }
name_of() {
  case $1 in
    t1ramisu.app|tir.am.isu|com.justbytee.tiramisu) echo Tiramisu ;;
    com.sukisu.*|t1ramisu.sukisu|com.resukisu.*) echo SukiSU ;;
    me.weishu.kernelsu|com.rifsxd.ksunext) echo KernelSU ;;
    com.topjohnwu.magisk|io.github.*.magisk*|com.singularity.magisk|com.veygax.eventhorizon.magisk) echo Magisk ;;
    com.lumi.singularity|com.lumince.singularity) echo Singularity ;;
    com.veygax.eventhorizon) echo EventHorizon ;;
    com.rootbeergroup.rootbeer) echo Rootbeer ;;
    com.buffter.quest3sroot) echo BUFFTER ;;
    com.jamman.horizonx) echo HorizonX ;;
    com.pxas.menu) echo "pxas mod menu" ;;
    dev.vrfrida) echo vrfrida ;;
    me.bmax.apatch) echo APatch ;;
    org.lsposed.manager|org.matrix.vector.manager) echo LSPosed ;;
    eu.chainfire.supersu) echo SuperSU ;;
    *) echo "root app" ;;
  esac
}
# Which of these packages' parts are switched off.
off_parts() {
  for c in "$@"; do
    dumpsys package "${c%%/*}" | sed -n '/disabledComponents:/,/enabledComponents:/s/^ *//p' | grep -qxF "${c#*/}" && echo "$c"
  done
}
turn_on() {
  for c in "$@"; do pm default-state --user 0 "$c" >/dev/null 2>&1 || pm enable --user 0 "$c" >/dev/null 2>&1; done
}
# One part of an app. Android only lets root do that.
back_on() {
  turn_on "$1"
  [ -z "$(off_parts "$1")" ] && return 0
  echo "? Couldn't switch ${1##*.} back on$([ $ROOT = 1 ] || echo ", that takes root")"
  return 1
}
applied() {
  for a in $TIRAMISU; do
    grep -q "name=\"_applied_$1\" value=\"true\"" "$P/data/data/$a/shared_prefs/tiramisu_tweaks.xml" 2>/dev/null && return 0
  done
  return 1
}
# What check mode has listed so far. Each ends in a slash, so /data/su doesn't also match /data/sukisu.
SEEN=//
wipe() {
  for f in "$@"; do
    [ -e "$f" ] || [ -L "$f" ] || continue
    if [ "$FAST" = 0 ] || [ "$CHECK" = 1 ]; then
    # Once a folder is listed, everything in it is too.
    d=$f
    while [ -n "$d" ]; do
      case "
$SEEN
" in *"
$d/
"*) continue 2 ;; esac
      d=${d%/*}
    done
    if found "$(kind "$f")" "${f#"$P"}"; then SEEN="$SEEN
$f/"; continue; fi
    fi
    rm -rf "$f" 2>/dev/null
    # Tiramisu locks some files so that even root can't delete them.
    [ -e "$f" ] && chattr -R -i "$f" 2>/dev/null && rm -rf "$f" 2>/dev/null
    if [ -e "$f" ] || [ -L "$f" ]; then stuck "Couldn't delete ${f#"$P"}"; else echo "Deleted ${f#"$P"}"; fi
  done
}
# Same, for a list with one name per line. Names can have spaces in them.
wipe_list() {
  IFS='
'
  set -f
  # shellcheck disable=SC2086
  wipe $1
  set +f
  unset IFS
}
# Everywhere games look for su that isn't on the read-only system.
su_files() {
  for d in "$T" "$P/data/local" "$P/data/local/bin" "$P/data/local/xbin" "$P/data" "$P/cache"; do
    for n in su magisk busybox; do echo "$d/$n"; done
  done
}
# Mounts that show a file or folder we're about to delete, and anything else from /data that's put over the system.
our_mounts() {
  DATA=none
  while read -r _ _ dev src mnt _; do
    [ "$src $mnt" = "/ /data" ] && DATA=$dev
    case "$dev $mnt" in "$DATA /system"/*|"$DATA /vendor"/*|"$DATA /product"/*|"$DATA /system_ext"/*|"$DATA /odm"/*) echo "$mnt"; continue ;; esac
    case "$src $mnt" in /adb/*|/local/tmp/*|*" /data/adb/"*|*" /data/local/tmp"|*" /data/local/tmp/"*|*/tiramisu_profiles/*|*/tiramisu_alts/*) echo "$mnt" ;; esac
  done < "$P/proc/self/mountinfo"
}
# Stock headsets have nothing in /data/adb. ksud goes last, because su stops working without it.
empty_adb() {
  wipe_list "$(find "$P/data/adb" -mindepth 1 -maxdepth 1 ! -name ksud 2>/dev/null)"
  [ $STUCK = 0 ] && wipe "$P/data/adb/ksud"
}
empty_temp() { skip temp || wipe_list "$(find "$T" -mindepth 1 -maxdepth 1 2>/dev/null)"; }
# Every file with one of these names, in any folder of yours. Not in Android/, those folders belong to the apps.
downloads() {
  find "$SD" \( -path "$SD/Android" -o -path "$SD/[0-9]/Android" -o -path "$SD/[0-9][0-9]/Android" \) -prune -o -type f \( "$@" \) -print 2>/dev/null
}
# Anything with a root tool in its name.
named() {
  find "$@" \( -path "$P/data/app" -o -path "$T" -o -name tiramisu_profiles -o -name tiramisu_alts -o -name 'magisk_backup_*' \) -prune -o \
    \( -iname '*tiramisu*' -o -iname '*t1rami*' -o -iname '*tir.am.*' -o -iname '*sukisu*' -o -iname '*kernelsu*' \
       -o -iname '*magisk*' -o -iname '*zygisk*' -o -iname '*susfs*' -o -iname '*lsposed*' \
       -o -iname '*supersu' -o -iname '*supersu[!a-z]*' -o -iname '*frida*' -o -iname '*veygax*' -o -name su -o -name busybox \) \
    -print 2>/dev/null
}
# Root apps and modules in Downloads.
root_downloads() {
  if skip installers; then
    echo "Skipped root downloads"
  else
    set --
    for n in '*tiramisu*' '*t1ramisu*' '*sukisu*' '*kernelsu*' '*magisk*' '*zygisk*' '*susfs*' '*lsposed*' '*shamiko*' '*_action_log_*' 'apatch*' \
             singularity 'singularity[-_]*' 'eventhorizon[-_]*' 'rootbeer[-_]*' 'horizonx[-_]*' 'metasu[-_]*' 'raspsu*'; do
      # No .img: that could be someone's only backup.
      for x in apk apks apkm xapk zip tar.gz ko log; do set -- "$@" -o -iname "$n.$x"; done
    done
    # Except the ones root made: those are the rooted copy, not the backup.
    for n in 'magisk_patched*' 'kernelsu_patched*' 'kernelsu_next_patched*' 'apatch_patched*' 'SukiSU*_KPM_boot_*' 'SukiSU*_LKM_*'; do set -- "$@" -o -iname "$n.img"; done
    # SukiSU's backups of who had root and what to hide, and its kernel add-ons.
    set -- "$@" -o -iname 'ksu_allowlist_backup*.bin' -o -iname '*.susfs_backup' -o -iname '*.kpm'
    shift
    wipe_list "$(downloads "$@")"
    # The ones with some other name, going by what's inside. Every module has a module.prop, and root apps can't do without these files.
    wipe_list "$(downloads -iname '*.zip' -o -iname '*.apk' | while read -r f; do
      unzip -l "$f" 2>/dev/null | grep -qE ' (module\.prop|lib/arm64-v8a/lib(ksud|kernelsu|apd|magiskboot|magiskinit)\.so)$' && echo "$f"
    done)"
  fi
}
games_back_on() {
  # Games switched off in the app. Has to happen before root goes, in case only root can undo it.
  if [ $STUCK = 0 ] && [ $CHECK = 0 ] && [ -n "$GAMES" ]; then
    U=$(am get-current-user 2>/dev/null); U=${U:-0}
    for g in $GAMES; do
      pm enable --user "$U" "$g" >/dev/null 2>&1
      if pm list packages -d --user "$U" | grep -qxF "package:$g"; then stuck "Couldn't switch $g back on"; else echo "Switched $g back on"; fi
    done
  fi
}
# A pattern that matches any of our apps that aren't installed any more. In check mode, all of them.
gone() {
  for p in $TIRAMISU $MANAGERS $SOUND; do if [ $CHECK = 1 ] || ! installed "$p"; then echo "$p"; fi; done | sed 's/\./\\./g' | tr '\n' '|' | sed 's/|$//'
}
# Anything named after one of them, all the way down. Android names some of it package.xml, package_-_screen.xml or data@app@package-code.
named_after_apps() {
  G=$(gone); [ -n "$G" ] || return
  wipe_list "$(find "$NAMED" -print 2>/dev/null | grep -E "/([^/]*@)?($G)(\.xml|[-_][^/]*)?$")"
}
# Settings that list one of them, like who may read your notifications. Those have a : between the apps.
clean_settings() {
  G=$(gone)
  for s in global secure system; do
    settings list $s 2>/dev/null | grep -iE "$NAMES|$G" | while IFS= read -r l; do
      k=${l%%=*}; v=${l#*=}
      if ! echo "$v" | tr ':' '\n' | grep -qE "^($G)(/|$)"; then echo "? Left alone, a setting with a root app in it: $l"; continue; fi
      found "Setting with a root app in it" "$k" && continue
      v=$(echo "$v" | tr ':' '\n' | grep -vE "^($G)(/|$)" | tr '\n' ':' | sed 's/:$//')
      if [ -n "$v" ]; then settings put $s "$k" "$v"; else settings delete $s "$k"; fi </dev/null >/dev/null 2>&1
      echo "Took a root app out of $k"
    done
  done
}
# Everything that was ever given root. It may have left something we've never heard of.
had_root() {
  for u in $(magisk --sqlite 'SELECT uid FROM policies WHERE policy=2' 2>/dev/null | sed -n 's/^uid=//p'); do
    pm list packages --uid "$u" | sed 's/^package://;s/ .*//'
  done
  # KernelSU and SukiSU, then APatch. The first one isn't text, so keep whatever looks like a package name.
  cat "$P/data/adb/ksu/.allowlist" "$P/data/adb/ap/package_config" 2>/dev/null | tr -c 'A-Za-z0-9._' '\n' | grep -E '^[A-Za-z][A-Za-z0-9_]*([.][A-Za-z0-9_]+)+$'
}
# These can't be deleted, but they're gone after the restart.
LIVE="Root is on|Running right now|In the kernel|Set since startup|On the system"
live() {
  # The shell running this has the whole script on its command line, so go by the short names.
  # shellcheck disable=SC2009
  for n in $(ps -A -o NAME 2>/dev/null | grep -iE "$NAMES|frida|supersu|daemonsu|^(ksud|apd|lspd|rb_su|rb_daemon)$" | sort -u); do
    known "$n" || found "Running right now" "$n"
  done
  for f in "$P"/sys/module/kernelsu "$P"/sys/module/sukisu "$P"/sys/module/ksu "$P"/sys/kernel/ksu "$P"/sys/module/susfs; do [ -e "$f" ] && found "In the kernel" "${f#"$P"}"; done
  uname -r | grep -iE 'kernelsu|sukisu|susfs|apatch|[-_.]ksu' | while read -r k; do found "In the kernel" "$k"; done
  # Tiramisu is also what Google called Android 13. The ones that survive a restart are handled with the other settings.
  getprop | sed -n 's/^\[\([^]]*\)\]: \[..*\]$/\1/p' | grep -iE "$NAMES|frida|supersu" | grep -vE '^persist\.|known_codenames|codename' | while read -r k; do found "Set since startup" "$k"; done
  service list 2>/dev/null | grep -iE "$NAMES|frida" | while read -r _ k _; do found "Running right now" "the service $k"; done
  grep -aoiE "@[^ ]*($NAMES|lspd|frida)[^ ]*" "$P/proc/net/unix" 2>/dev/null | sort -u | while read -r k; do found "Running right now" "$k"; done
  grep -oiE '^(kernelsu|sukisu|ksu|susfs|kpatch)[^ ]*' "$P/proc/modules" 2>/dev/null | while read -r k; do found "In the kernel" "$k"; done
  while read -r _ _ _ _ mnt rest; do
    case "$mnt $rest" in /system/*" - tmpfs "*|/system/*" - overlay "*|/vendor/*" - tmpfs "*|/vendor/*" - overlay "*|/product/*" - tmpfs "*|/product/*" - overlay "*|/system_ext/*" - tmpfs "*|/system_ext/*" - overlay "*)
      echo "? Something's mounted over part of the system. Root modules do that: $mnt" ;; esac
  done < "$P/proc/self/mountinfo"
  find "$P/system/bin" "$P/system/xbin" "$P/system/sbin" "$P/system/app" "$P/system/priv-app" "$P/system_ext/bin" "$P/product/bin" "$P/vendor/bin" "$P/vendor/xbin" "$P/odm/bin" \
       "$P/sbin" "$P/su" "$P/debug_ramdisk" -maxdepth 2 \( -name su -o -name busybox -o -name ksud -o -name supolicy -o -name resetprop -o -name daemonsu -o -iname 'magisk*' -o -iname '*zygisk*' \
       -o -iname '*supersu*' -o -iname 'superuser*' -o -iname '*frida*' -o -iname '*susfs*' -o -iname '*kernelsu*' -o -iname '*sukisu*' \) 2>/dev/null | while read -r f; do found "On the system" "${f#"$P"}"; done
}
again() { if [ $WIRELESS = 1 ]; then slr wireless "$@"; else sh "$0" "$@"; fi; }
TAB=$(printf '\t')
# What a check finds now, without the things that only a restart clears.
left() {
  # shellcheck disable=SC2086
  # shellcheck disable=SC2030
  (export SLR_PASS="$PASS"; again check $ARGS) | grep "$TAB" | grep -vE "^($LIVE)$TAB"
}

# The app waits for this line to know that root said yes.
[ "$PASS" -gt 1 ] || echo "Starting"

# --- Check everything first, and leave the headset alone if there's nothing to do ---
ALL=$(packages)
# What this can't do anything about.
CANT="On the system"
[ $ROOT = 1 ] || CANT="$CANT|Remote lock or wipe is off|Part of Meta updates is off|Part of the home screen is off"
LIVE="$LIVE|$CANT"
if [ $CHECK = 0 ] && [ "$PASS" = 1 ]; then
  # shellcheck disable=SC2030,SC2031,SC2086
  N=$( (export SLR_PASS=1; again check $ARGS) | grep "$TAB" | grep -vcE "^($CANT)$TAB")
  if [ "$N" = 0 ]; then
    [ $ROOT = 1 ] || echo "Not rooted, so it couldn't look in /data/adb. Games can't either."
    echo "No root here. Nothing changed."; exit 3
  fi
  echo "Found $N to remove"
fi
# Most Quest tools start Magisk after the headset has booted, so it's gone after a restart like the rest. With an unlocked
# bootloader it can be in the startup files instead, and deleting files won't get rid of that.
# Modules can fake this in getprop, but not in what the bootloader passed on.
UNLOCKED=0
{ cat "$P/proc/cmdline" "$P/proc/bootconfig"; echo "verifiedbootstate=$(getprop ro.boot.verifiedbootstate)"; } 2>/dev/null \
  | grep -qE 'verifiedbootstate *= *"?orange' && UNLOCKED=1
MAGISK=0; { [ -e "$P/debug_ramdisk/.magisk" ] || magisk --path >/dev/null 2>&1; } && MAGISK=1
[ $MAGISK = 1 ] && found "Root is on" "Magisk. Restart before you open a game"
# With a locked one, nobody could have started from an image that's been changed. But a root app's Install button can still
# change it, and then the headset won't start again. So look inside too, once: it's a lot to read.
CHANGED=
# shellcheck disable=SC2031
if [ $ROOT = 1 ] && [ -z "$SLR_PASS" ]; then
  for f in "$P"/dev/block/by-name/boot* "$P"/dev/block/by-name/init_boot* "$P"/dev/block/by-name/vendor_boot*; do
    [ -e "$f" ] || continue
    if grep -qaF -e overlay.d/sbin/magisk "$f" 2>/dev/null; then CHANGED=Magisk
    elif grep -qaF -e kernelsu.ko -e KernelSU "$f" 2>/dev/null; then CHANGED=KernelSU; fi
  done
fi
INSIDE=; UNDO=
case $CHANGED in Magisk) MAGISK=1 ;; KernelSU) INSIDE="SukiSU or KernelSU"; UNDO="Settings, then Uninstall, then Uninstall permanently" ;; esac
if [ $UNLOCKED = 1 ] || [ -n "$CHANGED" ]; then
  if [ $MAGISK = 1 ]; then INSIDE=Magisk; UNDO="Uninstall Magisk, then Complete uninstall"; fi
  [ -e "$P/data/adb/ap" ] && INSIDE=APatch && UNDO="Uninstall, then Uninstall all"
  # The headset's original startup files. This is the only copy, so it can't just be deleted with the rest.
  for f in "$P"/data/adb/ksu/ksu_backup_* "$P"/data/user_de/*/*/boot_backup/ksu_backup_*; do
    [ -e "$f" ] && INSIDE="SukiSU or KernelSU" && UNDO="Settings, then Uninstall, then Uninstall permanently"
  done
fi
if [ $UNLOCKED = 1 ]; then echo "? The bootloader is unlocked. Games can ask Meta about that, and nothing here can change it."; fi
if [ $ROOT = 1 ] && [ -n "$INSIDE" ]; then
  if ! found "$INSIDE is built into the startup" "Only its own uninstall can take it out"; then
    echo "! $INSIDE is built into the headset's startup, so only its own app can take it out. Nothing changed."
    echo "Open $INSIDE, tap $UNDO. Don't tap Install. That can break a Quest for good."
    [ $UNLOCKED = 1 ] || echo "! Don't restart before that's done. This headset's bootloader is locked, so it might not start again."
    exit 1
  fi
fi
[ $ROOT = 1 ] || echo "Not rooted, so only some of this will work."
[ $CHECK = 1 ] && live

# --- Stop the root tools, or they put things back while we take them out ------
HAD=$([ $ROOT = 1 ] && had_root | sort -u)
if [ $CHECK = 0 ]; then
  for p in $TIRAMISU $ROOTERS; do known "$p" && am force-stop "$p" >/dev/null 2>&1; done
  # The Gilla menu keeps a script running that puts its files back.
  pkill -9 -f '/data/adb/[p]xas/' 2>/dev/null
  pkill -9 -f '/data/adb/[e]venthorizon/' 2>/dev/null
  pkill -9 -f '/data/adb/[s]ervice\.d/' 2>/dev/null
  pkill -9 -f '[f]rida-(inject|server)' 2>/dev/null
  # vrfrida's keep going without the app.
  pkill -9 -f '/[d]ev\.vrfrida/' 2>/dev/null
  pkill -9 -f '[n]ometa\.sh' 2>/dev/null
  pkill -9 -f '[N]oMeta/service\.sh' 2>/dev/null
  pkill -9 -f '/data/local/tmp/[.]ti' 2>/dev/null
fi

# --- Settings that survive a restart ------------------------------------------
if skip updates; then
  echo "Skipped Meta updates"
else
  NM=0; [ $CHECK = 0 ] && applied no_meta && NM=1
  N=0; OFF=$(pm list packages -d)
  for p in $NOMETA; do
    echo "$OFF" | grep -qxF "package:$p" || continue
    # Meta ships some of them switched off.
    dumpsys package "$p" | grep "User 0:" | grep -q "enabled=0 " && continue
    found "Meta app that's off" "$p" && continue
    NM=1
    turn_on "$p"
    pm list packages -d | grep -qxF "package:$p" || N=$((N + 1))
  done
  [ $N = 0 ] || echo "$N Meta apps back on"
  for k in ota_update_server_url ota_download_url; do
    [ "$(settings get global $k)" = "http://127.0.0.1/" ] || continue
    found "Meta updates blocked" "$k" && continue
    NM=1; settings delete global $k >/dev/null
  done
  # shellcheck disable=SC2086
  for c in $(off_parts $UPDATES); do
    found "Part of Meta updates is off" "${c#*/}" && continue
    if back_on "$c"; then NM=1; fi
  done
  # Quest Tweaks and EventHorizon. These two go back to what those apps themselves call normal.
  [ "$(getprop persist.ovr.ota.enabled)" = false ] && ! found "Meta updates blocked" "persist.ovr.ota.enabled" && { NM=1; setprop persist.ovr.ota.enabled ""; }
  k=persist.ocms.post_nux_default_apps_install_enabled
  [ "$(getprop $k)" = 0 ] && ! found "Meta updates blocked" "$k" && { NM=1; setprop $k 1; }
  if [ $NM = 1 ]; then
    oculuspreferences --setc auto_up_defer_time_ms 0 >/dev/null 2>&1
    oculuspreferences --setc app_auto_updates_enabled 1 >/dev/null 2>&1
    oculuspreferences --setc update_before_shutdown_enabled 1 >/dev/null 2>&1
    echo "Meta updates back on"
  fi
fi
if skip tweaks; then
  echo "Skipped tweaks"
else
  if [ "$(settings get global captive_portal_mode)" = 0 ] && ! found "Wi-Fi sign-in check is off" "captive_portal_mode"; then
    settings delete global captive_portal_mode >/dev/null
    settings delete global captive_portal_detection_enabled >/dev/null
    echo "Wi-Fi sign-in check back on"
  fi
  if [ $CHECK = 0 ]; then
  if applied gamepad || applied multimodal; then oculuspreferences --set multimodal_hands_and_controllers_enabled 0 >/dev/null 2>&1; fi
  applied controller_req && oculuspreferences --set controller_requirement_enabled 1 >/dev/null 2>&1
  applied proximity && am broadcast -a com.oculus.vrpowermanager.prox_open >/dev/null 2>&1
  [ "$(getprop persist.sys.usb.config)" = "mtp,adb" ] && setprop persist.sys.usb.config adb
  fi
  # shellcheck disable=SC2086
  OFF=$(off_parts $LOST)
  for c in $OFF; do found "Remote lock or wipe is off" "${c#*/}" && OFF=; done
  if [ -n "$OFF" ] && [ $ROOT = 0 ]; then
    echo "? Remote lock and wipe are off. Only root can switch them back on"
  elif [ -n "$OFF" ]; then
    # shellcheck disable=SC2086
    turn_on $OFF
    # shellcheck disable=SC2086
    if [ -n "$(off_parts $LOST)" ]; then stuck "Couldn't switch remote lock and wipe back on"; else echo "Remote lock and wipe back on, for if you lose the headset"; fi
  fi
  # shellcheck disable=SC2086
  for c in $(off_parts $HOME_PARTS); do
    found "Part of the home screen is off" "${c#*/}" && continue
    back_on "$c" && echo "Switched ${c##*.} back on"
  done
  if [ "$(settings get global settings_enable_monitor_phantom_procs)" = false ] && ! found "Background app limit is off" "settings_enable_monitor_phantom_procs"; then
    settings delete global settings_enable_monitor_phantom_procs >/dev/null; echo "Background app limit back on"
  fi
  # Meta could make any of these the default one day, so only touch them if one of the apps that sets them was here.
  if known com.example.questtweaks || known com.veygax.eventhorizon || known com.lumi.singularity || known com.lumince.singularity; then
    for k in shell_teleport_anywhere debug_infinite_spatial_panels_enabled ocui_hulk_ui_enabled navigator_background_disabled \
             shell_immersive_transitions_enabled panel_scaling vrshell_skip_launchcheck_requires_controllers_enabled \
             debug_enable_boot_configuration_overrides debug_navigator_state debug_navigator_state_v1; do
      case "$(oculuspreferences --getc $k 2>/dev/null)" in *"$k : true]"*) v=false ;; *"$k : 1]"*) v=0 ;; *) continue ;; esac
      found "Home screen tweak" "$k" && continue
      oculuspreferences --setc $k "$v" >/dev/null 2>&1; echo "Undid $k"
    done
  fi
fi
if [ "$(getprop persist.adb.tcp.port)" = 5555 ] && ! found "ADB is open to your Wi-Fi" "port 5555"; then
  setprop persist.adb.tcp.port "" 2>/dev/null
  if [ "$(getprop persist.adb.tcp.port)" = 5555 ]; then stuck "ADB is still open to your Wi-Fi (port 5555)"
  else echo "Closed ADB port 5555. Tiramisu left it open to your Wi-Fi"; fi
fi
# What Tiramisu's ADB switch leaves there once you turn it off again.
if [ "$(getprop persist.adb.tcp.port)" = -1 ] && ! found "System setting" "persist.adb.tcp.port"; then
  setprop persist.adb.tcp.port ""; echo "Cleared persist.adb.tcp.port"
fi
for k in $(getprop | sed -n 's/^\[\(persist\.[^]]*\)\]: \[..*\]$/\1/p' | grep -iE "$NAMES"); do
  found "System setting" "$k" && continue
  setprop "$k" "" 2>/dev/null
  if [ -n "$(getprop "$k")" ]; then stuck "Couldn't clear $k"; else echo "Cleared $k"; fi
done

# --- The ADB key Tiramisu approved for itself ---------------------------------
# Has to happen before the app goes: the key may be saved under another label.
set -- -e ' tiramisu[^ ]*$'
for f in "$T/seed_adbkey.pub" "$P"/data/data/t1ramisu.app/files/adbkey.pub "$P"/data/data/t1ramisu.app/files/adbhome/.android/adbkey.pub \
         "$P"/data/data/tir.am.isu/files/adbkey.pub "$P"/data/data/tir.am.isu/files/adbhome/.android/adbkey.pub; do
  key=$(cut -d' ' -f1 "$f" 2>/dev/null | head -n 1)
  [ -n "$key" ] && set -- "$@" -e "^$key"
done
if grep -q "$@" "$ADB/adb_keys" 2>/dev/null && ! found "Tiramisu can use ADB" "/data/misc/adb/adb_keys"; then
  rest=$(grep -v "$@" "$ADB/adb_keys")
  # Written in place so the file keeps its owner and SELinux label.
  if [ -n "$rest" ]; then printf '%s\n' "$rest" > "$ADB/adb_keys"; else : > "$ADB/adb_keys"; fi
  if grep -q "$@" "$ADB/adb_keys"; then stuck "Tiramisu can still use ADB"; else echo "Tiramisu can't use ADB any more"; fi
fi

# --- Apps ---------------------------------------------------------------------
# Tiramisu's wrapper ignores the uninstall button inside SukiSU, so it's done here.
uninstall() {
  for p in "$@"; do
    known "$p" || continue
    found "$(name_of "$p")" "$p" && continue
    pm uninstall "$p" >/dev/null 2>&1; ALL=$(packages)
    if known "$p"; then
      for u in $(pm list users 2>/dev/null | sed -n 's/.*{\([0-9]*\):.*/\1/p'); do pm uninstall --user "$u" "$p" >/dev/null 2>&1; done
      ALL=$(packages)
    fi
    if installed "$p"; then stuck "Couldn't uninstall $(name_of "$p") ($p)"
    elif known "$p"; then echo "? $(name_of "$p") is gone but still in Android's app list ($p)"
    else echo "Uninstalled $(name_of "$p") ($p)"; fi
  done
}
# shellcheck disable=SC2086
uninstall $TIRAMISU $ROOTERS
for p in $HAD; do
  case $p in com.solongroot.app|com.android.shell) continue ;; esac
  # shellcheck disable=SC2086
  known "$p" && ! printf '%s\n' $TIRAMISU $MANAGERS | grep -qxF "$p" && echo "? On the root list, and still installed: $p"
done

# --- Files --------------------------------------------------------------------
if [ $ROOT = 1 ]; then
  # Deleting something while it's mounted pulls it out from under the system.
  for m in $(our_mounts); do
    found "Swapped system file" "$m" && continue
    # The spoofer puts its profile over a game's real save. Close the game first or it writes one into the other.
    case $m in */shared_prefs) g=${m%/shared_prefs}; am force-stop "${g##*/}" >/dev/null 2>&1; echo "Put the original save back for ${g##*/}" ;; esac
    umount -l "$P$m" 2>/dev/null
  done
  LEFT=$(our_mounts)
  if [ -n "$LEFT" ] && [ $CHECK = 0 ]; then
    echo "! No files deleted, still in use: $(echo "$LEFT" | tr '\n' ' ')"
    echo "Restart, root again and have another go."
    exit 1
  fi
  # Modules can bring their own cleanup. A root app would run it, so we do too.
  for u in "$P"/data/adb/modules/*; do
    [ -d "$u" ] && found "Module" "${u##*/}" && continue
    [ -f "$u/uninstall.sh" ] && timeout 10 sh "$u/uninstall.sh" </dev/null >/dev/null 2>&1
  done
fi
# These survive restarts and every app can see them.
wipe_list "$(su_files)"
wipe "$T/tiramisu" "$T"/.tiramisu* "$T"/.tms* "$T"/.tcmd* "$T"/.t1rami* "$T"/.q2x* "$T/q2.log" "$T/tir-q2.log" \
     "$T"/frida-* "$T/re.frida.server" "$T/meta-horizonos.glb" "$T/bootanimation.sh" \
     "$T/StartupSoundOverlay.apk" "$T/ba_mnt_err" "$T/ba_sound_mnt_err" \
     "$T"/tiramisu-* "$T"/q2root-*.log "$T/tir-q2.out" "$T/run-out.txt" "$T/fugu" "$T/dfpoison" "$T/e2e.dex" "$T/uv.ko" \
     "$T/.rainbow_pid" "$T/exploit" "$T/smoke-log" "$T/sukisu.apk" "$T/magisk.apk" "$T"/seed_adbkey.* "$T/seed_settings.xml" "$T"/.susfs_probe_*
empty_temp
# With skip-temp, still take what root owns. A stock headset never has any of that in here.
wipe_list "$(find "$T" -mindepth 1 -maxdepth 1 -user root 2>/dev/null)"

if [ $ROOT = 1 ]; then
  wipe "$P/metadata/ksu" "$P/metadata/vold/ksu" "$P/metadata/watchdog/ksu" \
       "$P/data/system/nyazygisk" "$P/data/system_de/nyazygisk" "$P/data/system_de/0/.nz"
  # What Magisk's own uninstaller deletes outside /data/adb, plus SuperSU and Riru.
  wipe "$P"/cache/*magisk* "$P/cache/.magisk" "$P/cache/unblock" "$P/cache/data_adb" "$P"/data/cache/*magisk* "$P"/data/property/*magisk* \
       "$P/data/.magisk" "$P/data/.backup/.magisk" "$P/data/Magisk.apk" "$P/data/custom_ramdisk_patch.sh" "$P/data/unencrypted/magisk" \
       "$P/metadata/magisk" "$P/metadata/watchdog/magisk" "$P/persist/magisk" "$P/mnt/vendor/persist/magisk" \
       "$P"/cache/su.img "$P/cache/.supersu" "$P/cache/supersu_install" "$P/cache/Superuser.apk" \
       "$P/data/su.img" "$P/data/.supersu" "$P/data/supersu_install" "$P/data/misc/riru"
  # Xposed, app hiders and Frida.
  wipe "$P/cache/recovery/xposed.zip" "$P/cache/.disable_magisk" "$P"/data/local/*frida* \
       "$P/data/system/xlua" "$P/data/system/xedge" "$P/data/system/cn.geektang.privacyspace" "$P"/data/system/hide_my_applist* "$P"/data/misc/hide_my_applist*
  # Left by modules, going by SukiSU Nova's own list. Only root can write in these places.
  wipe "$P/data/local/stryker" "$P/data/local/MIO" "$P/data/local/luckys" "$P/data/DNA" "$P/data/encore" "$P/data/swap_config.conf" \
       "$P/data/gpu_freq_table.conf" "$P/data/system/AppRetention" "$P/data/system/junge"
  # What the Gilla menu put in the game. The rest of that folder is the game's own, so it's left alone.
  wipe "$P"/data/data/*/files/gilla-menu
  for f in "$P"/data/*magisk*; do
    case $f in
      */magisk_backup_*) echo "Kept ${f#"$P"}. It's a copy of the headset's original startup files." ;;
      *) wipe "$f" ;;
    esac
  done
  # LSPosed hides a folder behind a random name. Only its label gives it away, or having none once LSPosed is gone.
  for f in "$P"/data/misc/????????-????-????-????-????????????; do
    case $(ls -Zd "$f" 2>/dev/null) in *:xposed_data:*|*:unlabeled:*) wipe "$f" ;; esac
  done
  # The old spoofer kept its profiles inside each game's own folder.
  if skip profiles; then echo "Skipped spoofer profiles"
  else wipe "$P"/data/data/*/tiramisu_profiles "$P"/data/data/*/tiramisu_alts; fi
  root_downloads
  # Crash reports that name any of it.
  wipe_list "$(grep -rliE "$NAMES" "$P/data/tombstones" "$P/data/vendor/tombstones" "$P/data/anr" "$P/data/misc/logd" "$P/data/system/dropbox" "$P/cache/recovery" 2>/dev/null)"
  for f in "$P"/data/system/dropbox/*.gz; do
    gzip -dc "$f" 2>/dev/null | grep -qiE "$NAMES" && wipe "$f"
  done
  wipe "$ADB/adb_temp_keys.xml.tms.tmp"
  if [ $CHECK = 0 ]; then
    # Android may have cached details of Tiramisu's replacement SystemUX. It rebuilds this on startup.
    rm -rf "$P"/data/system/package_cache/*
    # That would cut us off if we're running through it. The app does it after.
    [ $WIRELESS = 1 ] || settings put global adb_wifi_enabled 0
    # Tiramisu locked this file. It only holds wireless debugging approvals.
    chattr -i "$ADB/adb_temp_keys.xml" 2>/dev/null
    if skip pairings; then echo "Skipped paired PCs"; else wipe "$ADB/adb_temp_keys.xml"; fi
  fi

  # Android's own folders. No game keeps anything here, so with a name like that it's from root.
  # Not su or busybox by name alone: su is also a language.
  wipe_list "$(for d in system system_ce system_de misc misc_ce misc_de vendor vendor_ce vendor_de local property cache dalvik-cache resource-cache unencrypted backup; do
    [ "$P/data/$d" = "$P/data/local" ] || named "$P/data/$d" | grep -vE '/(su|busybox)$'; done; named "$P/data/local" "$P/cache")"
  # A program that makes you root, whatever it's called. Android never has one on /data.
  wipe_list "$(find "$P/data" "$P/cache" "$P/metadata" "$P/persist" "$P/mnt/vendor/persist" \( -path "$P/data/media" -o -path "$P/data/adb" \) -prune -o -type f -perm -4000 -user root -print 2>/dev/null)"
  # Going by the label Magisk, KernelSU or LSPosed put on it.
  if [ "$FAST" = 1 ]; then
    # One traversal with the same eight label predicates.
    wipe_list "$(find "$P/data" "$P/cache" "$P/metadata" -path "$P/data/adb" -prune -o \
      \( -context '*:magisk_file:*' -o -context '*:magisk_log_file:*' -o -context '*:ksu_file:*' -o -context '*:su_file:*' -o \
         -context '*:xposed_data:*' -o -context '*:xposed_file:*' -o -context '*:lsposed_file:*' -o -context '*:zygisk_file:*' \) -print 2>/dev/null)"
  else
    for l in magisk_file magisk_log_file ksu_file su_file xposed_data xposed_file lsposed_file zygisk_file; do
      wipe_list "$(find "$P/data" "$P/cache" "$P/metadata" -path "$P/data/adb" -prune -o -context "*:$l:*" -print 2>/dev/null)"
    done
  fi
  # Next to the temp folder, going by what's inside.
  wipe_list "$(find "$P/data/local" -path "$T" -prune -o -type f -print 2>/dev/null | while read -r f; do grep -qaiE "$NAMES" "$f" 2>/dev/null && echo "$f"; done)"
  # Programs in Android's folders that mention root under some other name. Could be anything, so they're only pointed out.
  find "$P/data/misc" "$P/data/vendor" "$P/data/system" "$P/data/system_de" -type f -perm /111 -size -40000 2>/dev/null | head -n 500 | while read -r f; do
    grep -qaiE "$NAMES" "$f" 2>/dev/null && echo "? Left alone, a program that mentions root: ${f#"$P"}"
  done

  games_back_on
  # shellcheck disable=SC2086
  [ $STUCK = 0 ] && uninstall $SU_APPS

  named_after_apps

  [ $STUCK = 0 ] && empty_adb
fi
if [ $ROOT = 0 ]; then
  root_downloads
  games_back_on
  # Nothing here runs on their root, so they can go even if something else is stuck.
  # shellcheck disable=SC2086
  uninstall $SU_APPS
  named_after_apps
fi
if [ "$FAST" = 0 ]; then
  # Every folder that can be written to, all the way down. These could belong to a game, so they're only pointed out.
  set -- "$P/data" "$P/cache" "$P/metadata" "$P/persist" "$P/mnt/vendor/persist"
  [ $ROOT = 1 ] || set -- "$SD" "$P/data/local"
  named "$@" | sed 's|$|/|' | grep -vF "$SEEN" | sed 's|/$||' | head -n 40 | while read -r f; do echo "? Left alone, might be from a game: ${f#"$P"}"; done
fi
for f in "$T"/* "$T"/.[!.]*; do
  [ -e "$f" ] && [ $STUCK = 0 ] && skip temp && echo "? Left alone, not from a root tool we know: ${f#"$P"}"
done
clean_settings

[ $CHECK = 1 ] && exit 0
[ -e "$M/persist-backup.img" ] && echo "Kept persist-backup.img. Hang on to it, it's a copy of your headset's calibration."
if [ $STUCK = 1 ] && [ $ROOT = 0 ]; then echo "Not finished. What's left needs root."; exit 1; fi
if [ $STUCK = 1 ]; then echo "Not finished. You're still rooted, so run it again."; exit 1; fi

# --- Check everything again, and go again for whatever turned up ---------------
if [ $ROOT = 1 ]; then empty_adb; empty_temp; fi
LEFT=$(left)
if [ -z "$LEFT" ]; then
  echo "Checked everything again. Nothing left."
elif [ "$PASS" -lt 3 ]; then
  echo "Checked everything again. $(echo "$LEFT" | grep -c .) more turned up, so going again."
  # shellcheck disable=SC2031
  export SLR_PASS=$((PASS + 1))
  # shellcheck disable=SC2086
  again $ARGS
  exit $?
else
  echo "$LEFT" | while read -r l; do echo "! Still there: $l"; done
fi
[ $ROOT = 1 ] || echo "/data/adb couldn't be checked without root, but games can't see in there either."
if skip restart; then
  if [ $ROOT = 1 ]; then empty_adb; echo "Done. Restart before you open a game, root isn't fully off until then."
  else echo "Done, as far as it goes without root. Restart the headset."; fi
  sync; exit 0
fi
delay=8
[ "$FAST" = 1 ] && delay=2
echo "Done. Restarting in $delay seconds."
sleep "$delay"
# Root is still running until the restart and can write its files again, so take those out at the last moment.
if [ $ROOT = 1 ]; then empty_adb; empty_temp; wipe_list "$(su_files)"; wipe "$T"/.tiramisu* "$T"/.tms*; fi
sync
svc power reboot || reboot
