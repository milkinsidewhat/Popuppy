<div align="center"> 
  
# Popuppy

**P**ocket **O**pen **P**op-**U**p **P**rogram for **P**eripherals and **Y**ou

**English** | [Русский](README-ru.md)

</div>



## Features

* **Open-Source alternative to "Popup Anything"** and hundreds of similar proprietary apps — without ads or trackers.

* **Full customization with your own local images and GIFs**

* (WIP) **Community-contributed device photo database** (real photos only, no copyrighted promo renders) licensed under CC0

## Permissions explained

* **Nearby Devices / Bluetooth (`BLUETOOTH_CONNECT`)** — required to detect when headphones or other peripherals connect, read their name, and fetch the battery level *(on Android 11 and older, the system requests Location access instead)*.

* **Display over other apps (`SYSTEM_ALERT_WINDOW`)** — required to draw the pop-up card on top of the home screen and other running apps.
 
* **Notifications (`POST_NOTIFICATIONS`)** *(Recommended)* — keeps the persistent foreground service notification visible so Android doesn't kill the background listener.

---

<div align="center"> 
  
### Current state (v0.1 WIP)

<img width="360" height="540" alt="popup_demo" src="https://github.com/user-attachments/assets/1a79fb91-cb1e-44e7-b7b5-6f1265e815cc" />

</div>
