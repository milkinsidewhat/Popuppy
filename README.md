<div align="center"> 
  
# Popuppy

**P**ocket **O**pen **P**op-**U**p **P**rogram for **P**eripherals and **Y**ou

[![Language](https://img.shields.io/badge/Language-Pure_Kotlin-7F52FF?logo=kotlin)](https://kotlinlang.org)
![Android](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)
![License](https://img.shields.io/badge/License-GNU/GPLv3-blue)
[![Latest release](https://img.shields.io/github/v/release/milkinsidewhat/Popuppy)](https://github.com/milkinsidewhat/Popuppy/releases)
[![Get it on Obtainium](https://img.shields.io/badge/Get_it_on-Obtainium-673AB7?logo=android&logoColor=white)](https://apps.obtainium.imranr.dev/redirect?r=obtainium://app/%7B%22id%22%3A%22com.milkinsidewhat.popuppy%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2Fmilkinsidewhat%2FPopuppy%22%2C%22author%22%3A%22milkinsidewhat%22%2C%22name%22%3A%22Popuppy%22%2C%22additionalSettings%22%3A%22%7B%5C%22includePrereleases%5C%22%3Atrue%7D%22%7D)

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
  
### Current state (v0.3.0-beta)
<table>
  <tr>
    <td align="center"><b>Bottom</b></td>
    <td align="center"><b>Center</b></td>
    <td align="center"><b>Top</b></td>
  </tr>
  <tr>
    <td><img width="250" alt="Bottom position" src="https://github.com/user-attachments/assets/eed32fc9-fb7f-4a47-b349-a44164e1223c" /></td>
    <td><img width="250" alt="Center position" src="https://github.com/user-attachments/assets/e7c75096-59d8-493b-9d98-c179cb32d1e9" /></td>
    <td><img width="250" alt="Up position" src="https://github.com/user-attachments/assets/358e9ba7-a3e0-472a-8726-3517d17cf431" /></td>
  </tr>
</table>




</div>
