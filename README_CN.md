# 高级设置
![GitHub Repo stars](https://img.shields.io/github/stars/dropwave/settingpro?style=flat)
![created](https://img.shields.io/github/created-at/DropWave/SettingPro) 
![version](https://img.shields.io/github/v/release/Dropwave/Settingpro)
![download](https://img.shields.io/github/downloads/DropWave/SettingPro/total)

通过应用活动包名，快速启动一些页面并创建快捷方式，隐启设置和高级设置Plus是依赖于此 SettingPro Project 的官方发行示例。

开发 & 设计：Haoyang

## 介绍

隐启设置（SettingPro）列出设备上安装的所有应用，并显示每个应用声明的活动（Activity），方便你打开那些在正常界面里很难找到的页面，包括开发者已经做好但隐藏起来的功能。

- **应用列表**：可按应用名或包名搜索，按名称、安装时间或更新时间排序。系统应用默认隐藏，可在"更多"菜单里显示。
- **活动详情**：点进应用可查看版本号和它声明的所有活动，未导出、已停用的活动会单独标出。点击活动即可启动，也可以复制包名和类名。
- **隐私优先**：所有信息只在本机读取和处理，不上传任何数据，应用也不需要联网。
- **HyperOS 风格**：基于 Jetpack Compose 和 [miuix](https://github.com/compose-miuix-ui/miuix) 构建，带液态玻璃底栏，支持浅色和深色主题以及中英文界面。

需要 Android 8.0 及以上。只有已导出的活动才能被其他应用启动，所以列表里的部分页面可能打不开。

## 立即使用

**1. 创建云配置**

创建一个 txt 文件，并使用以下格式创建配置：


```sh
<settingpro>
<name>标题</name>
<des>描述</des>
<pac>包名</pac>
<act>活动包名</act>
</settingpro>

<settingpro>
<name>标题</name>
<des>描述</des>
<pac>包名</pac>
<act>活动包名</act>
</settingpro>

...
```

> 请只修改中文文本内容。

`包名` 是 Android 应用包名，例如：`com.android.settings`，

而 `活动包名` 则基于 `包名`，例如：`com.android.settings.wifi.WifiConfigInfo`。

**2. 将此存储库克隆到您的本地：**
```
git clone https://github.com/Gnayoah/SettingPro.git
```

**3. 导航到项目目录：**
```
cd settingpro
```

**4. 配置编程**

将 ```main.dart``` 中的默认 ```http://example.com/xxx.txt``` 替换为您的域名和文件名。
```
Global.textContent = 'http://example.com/xxx.txt';
```

**5. 配置到程序**

将```main.dart```中默认的example.com/xxx.txt替换为您的域名和文件名。
``` 
Global.textContent = 'http://example.com/xxx.txt';
```

**3. 打包程序**

确保你已经配置了 Dart 和 Flutter 环境。如果没有，请前往 [Flutter.cn](https://docs.flutter.cn/get-started/install/)。
```
flutter build apk --release
```
这行代码用于打包 Flutter 程序，请确保你已经配置好你的应用签名，并修改了应用包名。如有疑问，请访问 [docs.flutter.cn](https://docs.flutter.cn/)。

## 示例

原则上我们不提供 Demo，但为了让你更好地了解程序的功能，我们提供了基于 Android 设置（基于 MIUI/HyperOS）的 SettingPro 示例程序。你可以使用此示例程序在某些 Android 设置中打开页面。你可以在 [Releases](https://github.com/DropWave/SettingPro/releases) 或 [应用官网](https://www.coolapk.com/apk/278849) 或 [酷安](https://www.coolapk.com/apk/278849)下载此示例。

## 许可证

本项目 **基本上** 在 AGPL-3.0 许可证下开源，**但有额外的条款** ，详情参阅 [LICENSE 文件](https://github.com/DropWave/SettingPro/blob/main/LICENSE)。

点上 Star 和帮助完善这个项目是对我们最好的捐赠


## Star 历史

[![Star History Chart](https://api.star-history.com/svg?repos=Gnayoah/SettingPro&type=Timeline)](https://star-history.com/#Gnayoah/SettingPro&Timeline)
