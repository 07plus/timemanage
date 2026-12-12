Timemanage 发布包说明
====================

成品 APK
--------
D:\Timemanage\dist\Timemanage-v1.0.apk
包名: com.example.timemanage
版本: 1.0 (versionCode 1)
支持: Android 7.0 (API 24) 及以上
签名: 已用 release 密钥签名 (v2/v3)，可直接安装

签名密钥（务必妥善备份，丢失后将无法发布更新）
--------------------------------------------
密钥库: D:\Timemanage\release\timemanage-release.jks
别名:   timemanage
密码:   2E5j8EaXgSLWfsui
密码也保存在 release\keystore-password.txt
建议把 jks 和密码另存一份到网盘或邮箱，不要只留在这台电脑上。

以后重新打包（代码改完后）
------------------------
方法一：双击运行 release\build-release.ps1（自动构建 + 对齐 + 签名）
方法二：手动执行
  set JAVA_HOME=D:\1\jbr
  cd D:\Timemanage
  gradlew.bat assembleRelease
  然后用 SDK\build-tools\36.0.0\zipalign.exe 和 apksigner.bat 签名

注意：
1. 每次发布新版本前，把 app\build.gradle.kts 里的 versionCode 加 1
   （1 -> 2 -> 3），否则手机上无法覆盖升级。
2. 必须使用同一个 keystore 签名，否则无法覆盖安装旧版本。
3. 改了包名、签名或 versionCode 变小，都会导致"安装失败/应用未安装"。

发给朋友安装
------------
方式一：微信群 / QQ 群直接发文件（最快）
  - 把 Timemanage-v1.0.apk 拖进聊天窗口发送
  - 对方在手机上点开文件 -> 用浏览器/文件管理器安装
  - 若提示"禁止安装未知来源应用"，按提示允许当前应用安装

方式二：蒲公英（有下载页和二维码，适合多人）
  1. 打开 https://www.pgyer.com ，手机号注册登录
  2. 点"上传应用"，选择 Timemanage-v1.0.apk
  3. 上传完成后会生成短链接和二维码
  4. 把链接/二维码发到群里，朋友打开页面点"安装"

方式三：蓝奏云 / 阿里云盘 / 百度网盘
  - 上传 APK，生成分享链接发给朋友
  - 朋友下载后用文件管理器打开安装

手机上安装时可能遇到：
  - "应用未安装"：多半是已装过签名的旧版本，先卸载再装
  - 系统提示"风险应用/未备案"：选择"继续安装"即可（个人分发无需备案）
