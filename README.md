# Blue OS: a Windows desktop in your browser

[Start a desktop](../../actions/workflows/windows-desktop.yml) · [Get the Android app](../../releases/tag/apk-latest) · [Project page](docs/index.html)

This repo starts a real Windows machine on GitHub's servers and gives you a link to it. Open the link in the Quest browser, on an iPad, or on a phone, and you see and control the Windows desktop.

The machine is wiped every time a session ends. Nothing you install stays.

## Set it up once

1. In this repo, open **Settings**, then **Secrets and variables**, then **Actions**.
2. Choose **New repository secret**.
3. Name it `VNC_PASSWORD`. For the value, pick a password that is 6 to 8 characters long. This is the password you type to get into the desktop. Do not share it.

## Start a desktop

1. Open the **Actions** tab, choose **Windows desktop**, then **Run workflow**.
2. Pick how many minutes you want (5 to 340). You can also change:
   - **Apps:** a comma-separated list of [Chocolatey](https://community.chocolatey.org/packages) names to install. The default is `googlechrome,notepadplusplus,7zip,vscode,vlc`. Add more, like `git,python,nodejs,obs-studio,gimp,audacity`, or clear the box to install nothing. Every app adds a minute or two to the start time.
   - **Restore:** when ticked, the files you saved in `C:\work` last time come back (they are kept for 7 days).
3. Wait about 3 to 5 minutes. Open the run. In the log, or in the run's **Summary** page, you will see a line that says `OPEN THIS LINK`.
4. Open that link in the Quest browser or on your iPad. Type your `VNC_PASSWORD` when asked.

## A Mac desktop for your iPad

The **macOS desktop** workflow does the same thing with a real Mac. Run it from the **Actions** tab the same way, with the same `VNC_PASSWORD` secret, then open the printed link in Safari on your iPad. You can pick Homebrew apps to install, and files you save in `~/work` come back next session.

- **Not tested, and the riskiest part is turning on screen sharing.** Newer macOS versions can refuse remote control until a permission is granted by hand, and a script cannot grant it. If the step "Turn on screen sharing" fails, copy me the error and we will work around it.
- **Apple's rules.** This runs on GitHub's own Apple computers, which is how Apple allows macOS to be used. You cannot install it on your iPad or anywhere else.
- **iPad tips.** Safari works best. Tap to click, use two fingers to scroll, and add an on-screen or Bluetooth keyboard for typing.
- **Cost.** Public repos run free. In a private repo, Mac minutes count ten times against your free allowance.

## iPad profile (home screen icons)

`profiles/BlueOS.mobileconfig` is a configuration profile for iPad. It adds four icons to your home screen: **Blue OS** (project page), **Open desktop** (finds your running desktop and opens it), **Start Windows** and **Start Mac**. It changes no settings and installs no apps, and you can remove it any time in Settings.

1. Get the file onto the iPad. Download `BlueOS.mobileconfig` from the [Releases page](../../releases/tag/apk-latest), save it to the **Files** app, and tap it there. (Safari may not offer to install it straight from GitHub.)
2. Open **Settings**. Tap **Profile Downloaded**, then **Install**. iPadOS warns that the profile is not signed, because signing needs a paid Apple certificate. It only contains the four links.
3. Two of the icons, **Blue OS** and **Open desktop**, need GitHub Pages turned on: **Settings**, **Pages**, branch `main`, folder `/docs`. Until then they show a "not found" page. The two Start icons work right away.

To remove it, open Settings, then **General**, then **VPN & Device Management**, tap **Blue OS**, then **Remove Profile**.

## The Blue OS app (APK)

The **Build APK** workflow builds a small Android app for the headset. It opens your desktop link full screen, and it can fetch the newest link from this repo, so you do not have to type it.

1. Open the **Actions** tab, choose **Build APK**, then **Run workflow**. It also runs by itself whenever the `android` folder changes.
2. When it finishes, open **Releases** on the repo's main page. The file `BlueOS.apk` is on the `apk-latest` release.
3. Installing it on a Quest is the hard part. A Quest only accepts apps from outside the store after you turn on developer mode, and you normally install them from a PC, or an Android phone, with SideQuest. An iPad cannot install it. The app is built but I have not confirmed that it installs on your headset, or that its web view works there. The page in the Quest browser works without any of this.

The link is saved in `current-link.txt` in this repo while a desktop is running, and reset to `none` when it ends. Because the repo is public, that file is public too.

## While you are using it

- Save anything you want to keep in `C:\work`. When the session ends, that folder is uploaded to the run as an artifact called `work-folder`, kept for 7 days.
- To end early, create a file named `STOP.txt` in `C:\work`, or press **Cancel workflow** on the run.

## What to expect

- **It has not been tested yet.** I wrote it without being able to run it. If the first run fails, open the failed step in the log, copy the error, and use it to fix the step.
- **No graphics card.** These machines run Windows in software. Notepad, a browser, and Git are fine. Roblox Studio may open but run slowly or not at all. SteamVR will not work.
- **Small screen.** The desktop is a small size by default.
- **Free minutes.** In a public repo, GitHub's standard runners are free. In a private repo, the free plan gives you 2,000 minutes a month, and Windows counts double, so about 16 hours.

## Things to know before you use it

- **This repo is public.** Anyone can read the logs, including the link. Only your password stops them from getting in, so make it hard to guess. A private repo is safer. You can change that in **Settings**, then **General**, at the bottom.
- **GitHub's rules.** GitHub says Actions should be used for building, testing and publishing software. Running a remote desktop is outside that, and GitHub could limit or close an account for it. Use it for short sessions and at your own risk.
- **No sign-ins.** Do not log in to anything important on this machine. It is shared hardware that you do not control.
