<div align="center"> 
  
# Popuppy

**P**ocket **O**pen **P**op-**U**p **P**rogram for **P**eripherals and **Y**ou

[![Language](https://img.shields.io/badge/Language-Pure_Kotlin-7F52FF?logo=kotlin)](https://kotlinlang.org)
![Android](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)
![License](https://img.shields.io/badge/License-GNU/GPLv3-blue)
[![Latest release](https://img.shields.io/github/v/release/milkinsidewhat/Popuppy)](https://github.com/milkinsidewhat/Popuppy/releases)

**English** | [Русский](README-ru.md)

</div>



## Features

* Open-Source alternative to "Popup Anything" and hundreds of similar proprietary apps — without ads or trackers.

* Full customization with your own local images and GIFs

* (WIP) Community-contributed device photo database (real photos only, no copyrighted promo renders) licensed under CC0

## Permissions explained

* Nearby Devices / Bluetooth (`BLUETOOTH_CONNECT`) — required to detect when headphones or other peripherals connect, read their name, and fetch the battery level *(on Android 11 and older, the system requests Location access instead)*.

* Display over other apps (`SYSTEM_ALERT_WINDOW`) — required to draw the pop-up card on top of the home screen and other running apps.
 
* Notifications (`POST_NOTIFICATIONS`) *(Recommended)* — keeps the persistent foreground service notification visible so Android doesn't kill the background listener.

---

<div align="center"> 
  
### Current state (v0.1.0-alpha)

<img width="360" height="480" alt="popup_image_alpha" src="https://github.com/user-attachments/assets/cc75758a-6bb4-4c56-92cb-7d2f117ba78d" />

<img width="360" height="480" alt="popup_gif_alpha" src="https://github.com/user-attachments/assets/d4d8f566-7dc5-471d-b472-223a3f4b8f18" />


</div>
