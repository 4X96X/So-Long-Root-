<p align="center">
  <img src="images/banner.png" alt="SoLongRoot. Say goodbye to root." width="100%">
</p>

<p align="center">
  <b>Takes root off your Meta Quest and deletes what it left behind.</b><br>
  You don't need a factory reset, and your games stay.
</p>

<p align="center">
  <a href="https://discord.gg/uwTDR8HmV3"><img src="images/button-discord.png" alt="Join our Discord" height="56"></a>
  &nbsp;
  <a href="SoLongRoot-1.14.apk?raw=true"><img src="images/button-apk.png" alt="Get the APK" height="56"></a>
</p>

<p align="center">
  Version 1.14 &nbsp;·&nbsp; Android 10 or newer &nbsp;·&nbsp; under 100 KB &nbsp;·&nbsp; never goes online
</p>

<p align="center">
  <a href="#how-to-use-it">How to use it</a> &nbsp;|&nbsp;
  <a href="#what-it-removes">What it removes</a> &nbsp;|&nbsp;
  <a href="#whats-in-the-app">What's in the app</a> &nbsp;|&nbsp;
  <a href="#a-game-still-says-im-rooted">Still says rooted?</a> &nbsp;|&nbsp;
  <a href="#without-root-from-a-pc">From a PC</a> &nbsp;|&nbsp;
  <a href="#build-it-yourself">Build it</a>
</p>

<p align="center">
  <img src="images/story.gif" alt="SoLongRoot finds 12 things, removes them, restarts the headset and comes back Clean" width="800">
</p>

## Why a restart isn't enough

Most Quest root switches off when you restart. Everything it put on your headset stays, and that's what games find.

| What stays | What that means |
| --- | --- |
| **Root apps** | Tiramisu, SukiSU and Magisk are still installed |
| **The root folder** | Modules and the list of who had root, in `/data/adb` |
| **The temp folder** | su, exploits and logs, in `/data/local/tmp` |
| **Downloads** | Root apps, modules and files like `magisk_log_1.log` |
| **Settings** | Meta updates blocked, ADB left open to your Wi-Fi, menus switched off |
| **Crash logs** | Root tools show up in them by name |

## How to use it

You need root to delete what root left behind, so you root one last time. The carrot shows you where it's up to.

<table>
  <tr>
    <td width="110" align="center"><img src="images/carrot-root.png" alt="" width="80"></td>
    <td><b>1. Root again</b><br>Install SoLongRoot, then root with whatever you used before.</td>
  </tr>
  <tr>
    <td width="110" align="center"><img src="images/carrot-look.png" alt="" width="80"></td>
    <td><b>2. Let it look</b><br>In SukiSU, open Superuser and turn on SoLongRoot. Magisk asks by itself. Then press <b>Check</b>.</td>
  </tr>
  <tr>
    <td width="110" align="center"><img src="images/carrot-pull.png" alt="" width="80"></td>
    <td><b>3. Remove root</b><br>Look through <b>Options</b>, then press the big button. It takes a few minutes.</td>
  </tr>
  <tr>
    <td width="110" align="center"><img src="images/carrot-restart.png" alt="" width="80"></td>
    <td><b>4. It restarts</b><br>The headset does this on its own. That's when root goes off.</td>
  </tr>
  <tr>
    <td width="110" align="center"><img src="images/carrot-clean.png" alt="" width="80"></td>
    <td><b>5. Check again</b><br>Open it one more time. Green means clean.</td>
  </tr>
</table>

To install it, [download the APK](SoLongRoot-1.14.apk?raw=true), then drag it into SideQuest or run `adb install -r SoLongRoot-1.14.apk`.

> [!TIP]
> Want to root again one day? Turn off **Meta updates back on** in Options first, because an update can patch it. Want to keep your modules? Turn off **Delete root downloads** and copy them to Downloads.

## What it removes

It knows **51 root apps** by name. It spots renamed ones too, because it looks at what's inside the app.

| Kind | Which ones |
| --- | --- |
| **Quest root tools** | Tiramisu, Singularity, EventHorizon, Rootbeer (Lantern), HorizonX, RaspSU, MetaSU, Universal LIB, vrfrida |
| **Apps that hand out root** | SukiSU, KernelSU, Magisk, APatch, SuperSU, and old ones like KingRoot. These go last, so root keeps working until everything else is gone. |
| **What they plug in** | LSPosed, Xposed, modules, Frida, and apps that hide root |
| **What they changed** | Meta updates, open ADB ports, Tiramisu's own ADB access, home screen tweaks, and Meta's remote lock and wipe for lost headsets |

> [!NOTE]
> **These stay:** your games and saves, copies of your headset's original startup files and calibration, and your own scripts in `/sdcard/vrfrida`. If you play on a spoofer profile, that profile goes and your original save comes back.

## What's in the app

<table>
  <tr>
    <td width="50%" valign="top"><img src="images/check.webp" alt="Check found 12 things. Games can see 3 of them, 9 are hidden."><br><b>Check</b><br>Lists everything it finds and changes nothing. You see what games can see and what's hidden from them. Without root, it can only show the first part.</td>
    <td width="50%" valign="top"><img src="images/games.webp" alt="Games shows that four of five games look for root."><br><b>Games</b><br>Shows which games look for root, what they look for, and if any of it is on your headset. It also shows which ones can ask Meta.</td>
  </tr>
  <tr>
    <td width="50%" valign="top"><img src="images/game.webp" alt="The page of one game, with switches to take things away from it."><br><b>One game</b><br>Tap a game to take things away from it, like reading files outside its own, the microphone or your room scan. You can also stop it from opening.</td>
    <td width="50%" valign="top"><img src="images/options.webp" alt="Options has seven switches, all on."><br><b>Options</b><br>Seven switches, all on to begin with. Root always goes, no matter what you pick.</td>
  </tr>
</table>

<sub>The games in the pictures are made up.</sub>

<details>
<summary><b>What every option does</b></summary>
<br>

| Option | What it does |
| --- | --- |
| Meta updates back on | Lets the headset update again. Updates can patch root. |
| Undo tweaks | Puts back what Tiramisu, Quest Tweaks and EventHorizon changed. |
| Delete root downloads | Root apps, modules, logs and backups in Downloads. |
| Empty the temp folder | Everything in `/data/local/tmp`, even files that aren't from root. |
| Delete spoofer profiles | Only old Tiramisu versions made these. Your original save comes back. |
| Forget paired PCs | The wireless debugging ones. You'll have to pair them again. |
| Restart after | You're still rooted until you restart. |

</details>

<details>
<summary><b>Undo what you changed on a game's page</b></summary>
<br>

With root, flip the switch back. Remove root also lets every game open again. Without root, do it from a PC:

| What you changed | Command |
| --- | --- |
| Stopped it from opening | `adb shell pm enable <package>` |
| Took away the microphone, cameras and so on | `adb shell pm grant <package> <permission>` |
| Took away running in the background | `adb shell appops reset <package>` |
| Took away file reading | Both `pm grant` and `appops reset`. If the game asks to open all your files, say yes again. |

</details>

## A game still says I'm rooted

Some games ask Meta instead of looking for themselves, and Meta's answer lasts [up to 24 hours](https://developers.meta.com/horizon/documentation/unity/ps-attestation-api/).

1. **Restart** and open SoLongRoot again. Make sure it's still green.
2. **Leave it a full day.** Don't root again. If you do, Meta can mark the headset as rooted again.
3. **Still there?** The game may have saved it on its own servers. Only the people who make the game can clear that, so send them a screenshot.

> [!IMPORTANT]
> SoLongRoot takes root off. It doesn't hide root or trick games, and it can't undo a ban.

## More questions

<details>
<summary><b>Do I lose my saves?</b></summary>
<br>

No, unless you're playing on a spoofer profile. That one gets deleted and your original save comes back. Turn off **Delete spoofer profiles** to keep it.

</details>

<details>
<summary><b>What does it ask for?</b></summary>
<br>

Root, and to see which apps you have. It never asks for internet access. It writes down everything it did, and you can read the last run in the app.

</details>

<details>
<summary><b>My bootloader is unlocked</b></summary>
<br>

If Magisk, SukiSU, KernelSU or APatch is built into the startup files, SoLongRoot stops, changes nothing and tells you which button to press in that app. Games can still ask Meta if the bootloader is unlocked, and SoLongRoot can't change that.

</details>

<details>
<summary><b>It got stuck</b></summary>
<br>

Look for the red lines, then press **Remove root** again. If you're still stuck, send us a picture:

<a href="https://discord.gg/uwTDR8HmV3"><img src="images/button-help.png" alt="Stuck? Ask us on Discord" height="52"></a>

</details>

## Without root, from a PC

If you can't root any more, this gets most of it:

```sh
adb push app/src/main/assets/unroot.sh /sdcard/
adb shell sh /sdcard/unroot.sh check   # only lists things
adb shell sh /sdcard/unroot.sh         # removes them
```

To leave something out, add `skip-updates`, `skip-tweaks`, `skip-installers`, `skip-temp`, `skip-profiles`, `skip-pairings` or `skip-restart` to the end.

## Build it yourself

You need JDK 17, Gradle 8.7 or newer and the Android SDK.

```sh
gradle assembleRelease
gradle testDebugUnitTest
bash test/test_unroot.sh
```

| Where | What's in it |
| --- | --- |
| [`unroot.sh`](app/src/main/assets/unroot.sh) | Everything that finds and removes root |
| [`MainActivity.java`](app/src/main/java/com/solongroot/app/MainActivity.java) | The app's screens |
| [`Carrot.java`](app/src/main/java/com/solongroot/app/Carrot.java) | The carrot and its animations |
| [`Words.java`](app/src/main/java/com/solongroot/app/Words.java) | Searches a game's files for a lot of words at once |
| [`test_unroot.sh`](test/test_unroot.sh) | 111 checks on a pretend headset |

Your build is signed with your own key, so uninstall ours before you install it. The tests don't replace a real headset, so try your changes on one too.

## License

[Apache 2.0](LICENSE). You can use it, change it and share it. If you share it, include the license and say what you changed. The Discord logo belongs to Discord.

<br>

<p align="center">
  <a href="https://discord.gg/uwTDR8HmV3"><img src="images/root-works.png" alt="Made by Root-Works. Founded by @_annoyinguser. Join us on Discord." width="100%"></a>
</p>

<p align="center"><sub>SoLongRoot isn't made by Meta, or by any of the root tools or games it knows.</sub></p>
