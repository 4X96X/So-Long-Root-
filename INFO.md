# SoLongRoot

Say goodbye to root. SoLongRoot takes root off your Quest and deletes what it left behind. No factory reset, and your games stay.

![SoLongRoot checking a headset, then the Games page](preview.gif)

Get the APK from our [Discord](https://discord.gg/uwTDR8HmV3).

## How to use it

Restarting turns root off, but the files stay, and you need root to delete them. So you root one last time:

1. Install SoLongRoot: `adb install -r SoLongRoot-1.14.apk`, or drag it into SideQuest.
2. Root the headset with whatever you used before.
3. Let SoLongRoot use it. In SukiSU that's **Superuser**, then turn on SoLongRoot. Magisk asks by itself.
4. Open SoLongRoot, look through **Options**, then press **Remove root**. It takes a few minutes and restarts the headset.
5. Open it again after the restart. Green means clean.

## What it removes

- **Root apps:** Tiramisu, SukiSU, KernelSU, Magisk, APatch, SuperSU, Singularity, EventHorizon, Rootbeer (Lantern), HorizonX, RaspSU, LSPosed, vrfrida and more. Renamed ones too, because it looks at what's inside the app.
- **Files:** su, modules, the temp folder, root logs, and root apps and modules in Downloads.
- **Settings they changed:** blocked Meta updates, open ADB ports, Tiramisu's own ADB access and most of the tweaks.

It keeps copies of your headset's original startup files and calibration. If something goes wrong one day, you'll want those. It also keeps your own scripts in `/sdcard/vrfrida`.

## Options

They're all on to begin with. Root always goes, no matter what you pick.

| Option | What it does |
| --- | --- |
| Meta updates back on | Turn this off if you want to root again later. Updates can patch it. |
| Undo tweaks | Puts back what Tiramisu, Quest Tweaks and EventHorizon changed. |
| Delete root downloads | Root apps, modules, logs and backups in Downloads. |
| Empty the temp folder | Everything in `/data/local/tmp`, even files that aren't from root. |
| Delete spoofer profiles | Only old Tiramisu versions made these. Your original save comes back. |
| Forget paired PCs | The wireless debugging ones. You'll have to pair them again. |
| Restart after | You're still rooted until you restart. |

## Check and Games

**Check** lists everything it finds and changes nothing. With root on, it goes through every folder. Without root, it only shows what games can see.

**Games** shows which games look for root, and if anything they look for is on your headset. Pick a game to take things away from it, like reading files outside its own, the microphone or the cameras. You can also stop it from opening. Changing these needs root, and they stay that way after root is gone. Remove root lets every game open again.

To undo one without root, from a PC:

| What you changed | Command |
| --- | --- |
| Stopped it from opening | `adb shell pm enable <package>` |
| Took away the microphone, cameras and so on | `adb shell pm grant <package> <permission>` |
| Took away running in the background | `adb shell appops reset <package>` |
| Took away file reading | Both of the last two. If the game asks to open all your files, say yes again. |

## Questions

**Do I lose my saves?**
No, unless you're playing on a spoofer profile. That one gets deleted and your original save comes back. Turn off "Delete spoofer profiles" to keep it.

**It says Clean, but a game still says I'm rooted.**
Some games ask Meta instead of looking for themselves, and Meta's answer can be up to a day old. Don't root again, and try the next day. If it still says it, the game may have saved it on its own servers, and only the people who make it can clear that.

**Does it hide root or get me unbanned?**
No. It removes root. It doesn't trick any game, and it can't undo a ban.

**My bootloader is unlocked.**
If Magisk, SukiSU, KernelSU or APatch is built into the startup files, SoLongRoot stops, changes nothing and tells you which button to press in that app. Games can still ask Meta if the bootloader is unlocked, and SoLongRoot can't change that.

**It got stuck.**
Look for the red lines, then press Remove root again. If you're still stuck, send us a picture on [Discord](https://discord.gg/uwTDR8HmV3).

## If you can't root any more

This gets most of it from a PC:

    adb push app/src/main/assets/unroot.sh /sdcard/
    adb shell sh /sdcard/unroot.sh check
    adb shell sh /sdcard/unroot.sh

The one with `check` only lists things. The last one removes them. To leave something out, add `skip-updates`, `skip-tweaks`, `skip-installers`, `skip-temp`, `skip-profiles`, `skip-pairings` or `skip-restart` to the end.

## Build it yourself

You need JDK 17, Gradle 8.7 or newer and the Android SDK.

    gradle assembleRelease
    gradle testDebugUnitTest
    bash test/test_unroot.sh

Your build is signed with your own key, so uninstall ours before you install it. The tests use a pretend headset, so try your changes on a real one too.

---

Made by Root-Works · Founded by @_annoyinguser
