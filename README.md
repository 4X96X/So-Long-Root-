<p align="center">
  <img src="images/banner.png" alt="SoLongRoot. Say goodbye to root." width="100%">
</p>

<p align="center">
  <b>Takes root off your Meta Quest and deletes what it left behind.</b><br>
  No factory reset, and your games stay. You don't even need to root again.
</p>

<p align="center">
  <a href="https://discord.gg/uwTDR8HmV3"><img src="images/button-discord.png" alt="Join our Discord" height="56"></a>
  &nbsp;
  <a href="https://github.com/4X96X/So-Long-Root-/releases/download/v1.21/SoLongRoot-1.21.apk"><img src="images/button-apk.png" alt="Get the APK" height="56"></a>
</p>

<p align="center">
  Version 1.21 &nbsp;·&nbsp; Android 10 or newer &nbsp;·&nbsp; no ads, no accounts, nothing gets sent anywhere
</p>

<p align="center">
  <a href="#pick-your-way">Pick your way</a> &nbsp;|&nbsp;
  <a href="#how-to-use-it">How to use it</a> &nbsp;|&nbsp;
  <a href="#what-it-removes">What it removes</a> &nbsp;|&nbsp;
  <a href="#whats-in-the-app">The app</a> &nbsp;|&nbsp;
  <a href="#a-game-still-says-im-rooted">Still says rooted?</a> &nbsp;|&nbsp;
  <a href="#without-root-from-a-pc">From a PC</a> &nbsp;|&nbsp;
  <a href="#build-it-yourself">Build it</a>
</p>

<p align="center">
  <img src="images/story.gif" alt="SoLongRoot finds 12 things, removes them, checks again, restarts the headset and comes back Clean" width="800">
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

## Pick your way

<p align="center">
  <img src="images/deep.png" alt="How deep each way goes. Wireless pairing gets root apps, Downloads, the temp folder and settings. With root it also gets Android's own folders and /data/adb." width="720">
</p>

| | With root | Wireless pairing |
| --- | --- | --- |
| **What you need** | To root one last time | Wi-Fi and Android 12 or newer. No root, no PC |
| **Root apps** | Gone | Gone |
| **Downloads** | Gone | Gone |
| **Temp folder and settings** | All of it | Most of it |
| **What Android kept, like crash logs** | Gone | Stays. Games can't open it |
| **`/data/adb`** | Emptied | Stays. Games can't open it |
| **Pick this if** | You want every last bit gone | You can't root any more, or don't want to |

> [!NOTE]
> Wireless pairing and the deeper removal are new. They pass every check on a pretend headset, but haven't been tried on a real Quest yet. If something looks off, [tell us on Discord](https://discord.gg/uwTDR8HmV3).

## How to use it

To install it, [download the APK](https://github.com/4X96X/So-Long-Root-/releases/download/v1.21/SoLongRoot-1.21.apk), then drag it into SideQuest or run `adb install -r SoLongRoot-1.21.apk`. Then follow the carrot:

<table>
  <tr>
    <td width="110" align="center"><img src="images/carrot-root.png" alt="" width="80"></td>
    <td><b>1. Get it ready</b><br><b>With root:</b> root with whatever you used before. In SukiSU, open Superuser and turn on SoLongRoot. Magisk asks by itself.<br><b>Without:</b> just open the app.</td>
  </tr>
  <tr>
    <td width="110" align="center"><img src="images/carrot-look.png" alt="" width="80"></td>
    <td><b>2. Let it look</b><br>Press <b>Check</b>. It only looks and changes nothing.</td>
  </tr>
  <tr>
    <td width="110" align="center"><img src="images/carrot-pull.png" alt="" width="80"></td>
    <td><b>3. Remove root</b><br>Look through <b>Options</b>, then press the big button. No root? Press <b>Use wireless pairing</b> when it asks. It can take 10 minutes, so keep the headset on.</td>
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

<details>
<summary><b>Wireless pairing, step by step</b></summary>
<br>

<img src="images/pair.webp" alt="The Wireless pairing page: open developer settings, press Pair device with pairing code, type the 6 digits." width="640">

1. Press **Open developer settings** and turn on **Wireless debugging**. If you get a long list, look for it there and press its name.
2. Press **Pair device with pairing code**. A box with 6 digits comes up. Leave it open, or the code stops working.
3. Put SoLongRoot next to Settings, type the 6 digits and press **Pair and remove root**.

You need to be on Wi-Fi. If Settings shows your About page, press **Build number** 7 times first. That turns on developer options.

</details>

> [!TIP]
> Want to root again one day? Turn off **Meta updates back on** in Options first, because an update can patch it. Want to keep your modules? Turn off **Delete root downloads** and copy them to Downloads.

## What it removes

It checks everything, removes what it found, then checks everything again. If something turns up, it goes again, up to three times.

It knows **61 root apps** by name. It spots renamed ones too, because it looks at what's inside. With root it also finds a renamed `su`, by its permissions.

| Kind | Which ones |
| --- | --- |
| **Quest root tools** | Tiramisu, Singularity, EventHorizon, BUFFTER, Rootbeer (Lantern), HorizonX, RaspSU, MetaSU, Universal LIB, vrfrida |
| **Apps that hand out root** | SukiSU, KernelSU, Magisk, APatch, SuperSU, and old ones like KingRoot. These go last, so root keeps working until everything else is gone. |
| **What they plug in** | LSPosed, Xposed, modules, Frida, and apps that hide root |
| **What they changed** | Meta updates, open ADB ports, Tiramisu's own ADB access, home screen tweaks, and Meta's remote lock and wipe for lost headsets |
| **What Android kept about them** | Shortcuts, app caches, crash logs, and their spot in lists like the apps that can read your notifications |

> [!NOTE]
> **These stay:** your games and saves, copies of your headset's original startup files and calibration, and your own scripts in `/sdcard/vrfrida`. If you play on a spoofer profile, that profile goes and your original save comes back.

## What's in the app

<table>
  <tr>
    <td width="50%" valign="top"><img src="images/check.webp" alt="Check found 12 things. Games can see 3 of them, 9 are hidden."><br><b>Check</b><br>Lists everything it finds and changes nothing. You see what games can see and what's hidden from them. Without root, press <b>Check deeper</b> to see more through wireless pairing.</td>
    <td width="50%" valign="top"><img src="images/games.webp" alt="Games shows that four of five games look for root."><br><b>Games</b><br>Shows which games look for root, what they look for, and if any of it is on your headset. It also shows which ones can ask Meta.</td>
  </tr>
  <tr>
    <td width="50%" valign="top"><img src="images/game.webp" alt="The page of one game, with switches to take things away from it."><br><b>One game</b><br>Tap a game to take things away from it, like reading files outside its own, the microphone or your room scan. You can also stop it from opening.</td>
    <td width="50%" valign="top"><img src="images/options.webp" alt="Cleanup options in version 1.19."><br><b>Options</b><br>Fast Mode is off by default. Turn it on for faster checks and removal. You’ll get a warning before either starts. Fast Mode skips the extra file report and waits two seconds before restarting.</td>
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

Root if you have it, and to see which apps you have.

It also has internet access, but only for wireless pairing. Android has no smaller permission for that. It only ever talks to your own headset, and you can read how in [`Wireless.java`](app/src/main/java/com/solongroot/app/Wireless.java).

It writes down everything it did, and you can read the last run in the app.

</details>

<details>
<summary><b>My bootloader is unlocked</b></summary>
<br>

If Magisk, SukiSU, KernelSU or APatch is built into the startup files, SoLongRoot stops, changes nothing and tells you which button to press in that app. If your bootloader is locked and the startup files were changed anyway, it warns you not to restart yet, because the headset might not turn on again. Games can still ask Meta if the bootloader is unlocked, and SoLongRoot can't change that.

</details>

<details>
<summary><b>The code doesn't work</b></summary>
<br>

Keep the box with the 6 digits open while you type. If you close it or wait too long, press **Pair device with pairing code** again for a new one. If SoLongRoot can't find the box, it asks for the port too. That's the number after the `:` in the box.

</details>

<details>
<summary><b>It got stuck</b></summary>
<br>

Look for the red lines, then press **Remove root** again. If you're still stuck, send us a picture:

<a href="https://discord.gg/uwTDR8HmV3"><img src="images/button-help.png" alt="Stuck? Ask us on Discord" height="52"></a>

</details>

## Without root, from a PC

This gets the same as wireless pairing, for when that won't work:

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
| [`Wireless.java`](app/src/main/java/com/solongroot/app/Wireless.java) | Wireless pairing, with [`Adb.java`](app/src/main/java/com/solongroot/app/Adb.java) and [`Spake.java`](app/src/main/java/com/solongroot/app/Spake.java) |
| [`MainActivity.java`](app/src/main/java/com/solongroot/app/MainActivity.java) | The app's screens |
| [`Carrot.java`](app/src/main/java/com/solongroot/app/Carrot.java) | The carrot and its animations |
| [`Words.java`](app/src/main/java/com/solongroot/app/Words.java) | Searches a game's files for a lot of words at once |
| [`test_unroot.sh`](test/test_unroot.sh) | 133 checks on a pretend headset |

Your build is signed with your own key, so uninstall ours before you install it. The tests don't replace a real headset, so try your changes on one too.

## License

[Apache 2.0](LICENSE). You can use it, change it and share it. If you share it, include the license and say what you changed. The Discord logo belongs to Discord.

<br>

<p align="center">
  <a href="https://discord.gg/uwTDR8HmV3"><img src="images/root-works.png" alt="Made by Root-Works. Founded by @_annoyinguser. Join us on Discord." width="100%"></a>
</p>

<p align="center"><sub>SoLongRoot isn't made by Meta, or by any of the root tools or games it knows.</sub></p>
