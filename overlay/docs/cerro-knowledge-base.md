# LumineDroid cerro（努比亚 Z60 Ultra）知识库

> 从 Cursor 会话整理，便于重装系统后继续维护。详细对话见 `docs/chat-sessions/`。

## 设备与产品

| 项 | 值 |
|----|-----|
| 设备代号 | `cerro` |
| 产品 | `cerro-bp4a-userdebug` |
| 官方型号 | NX721J / PQ83A01 / nubia Z60 Ultra |
| lunch | `cerro-bp4a-userdebug` |

## 一键脚本

| 脚本 | 作用 |
|------|------|
| `scripts/setup_lumine_cerro.sh` | 初次拉取/配置树 |
| `scripts/apply_cerro_port.sh` | 应用 cerro 移植与 vendor 链接 |
| `scripts/build_lumine_cerro.sh` | 全量 `mka bacon` |
| `scripts/cleanup_for_backup.sh` | 删 `out/` 缩小体积 |
| `scripts/adb_bluetooth_diag.sh` | 蓝牙 HAL / FM 诊断 |

## 已做主要移植

### GameSpace

- **游戏内**：齿轮打开的性能面板已**移除**「超级破坏神」三个开关（避免 overlay 崩溃）。
- **系统设置 → 游戏空间**：仍保留破坏神相关开关（`SettingsFragment` / `root_preferences.xml`）。
- 删除 `GameBarSuperSettings.kt`；`panel_view.xml` 不再 include `panel_super_mode_section`。

### 蓝牙（QTI FM SONAME）

- **根因**：`vendor.bluetooth-1-1-qti` 需 `vendor.qti.hardware.fm@1.0.so`，Soong 模块名曾为 `*_vendor` 且 SONAME 被改坏。
- **修复**：`vendor/nubia/sm8650-common/Android.bp` 中 `stem: "vendor.qti.hardware.fm@1.0"`；blob `DT_SONAME` 保持 `vendor.qti.hardware.fm@1.0.so`。
- 文档：`vendor/nubia/sm8650-common/fixes/README.md`、`fixes/fix-soname.sh`。
- 刷机后验证：`ls /vendor/lib64/vendor.qti.hardware.fm@1.0.so`、`dumpsys bluetooth_manager`。

### 相机（努比亚 + AGC）

- 系统相机：`com.android.camera`（NubiaCamera priv-app）。
- AGC：`com.agc.gcam87`，`device/nubia/cerro/prebuilts/agc/AGC8.7.250.apk`。
- `PRODUCT_NO_CAMERA := true`；`PRODUCT_PACKAGES_REMOVE += Camera2`（避免与 NubiaCamera 冲突）。
- **privapp / aux 列表** 放在 `device/nubia/cerro/vendor.prop`（勿与 sm8650-common 重复，否则 build.prop 冲突）：
  - `persist.vendor.camera.privapp.list=com.android.camera,com.agc.gcam87`
  - `vendor.camera.aux.packagelist=...`
- 机型特征：`ro.vendor.feature.camera_series_info=NubiaZ60Ultra` 等。

### Lineage SDK / LineageParts

- 同步 `lineage-sdk/`；Soong 对 `org.lineageos.platform-res` 与 `framework-res` 同等处理（`build/soong/java/`）。
- `vendor/lumine/config/lineage_sdk_common.mk` + 权限 XML。
- LineageParts 修补：`AbsSeekBar.updateTouchProgress`、`LineageSettings.System.VOLUME_KEY_CURSOR_CONTROL`、`SetupActionsFragment` 锁屏检查等。

### LumineSettings / 关于页

- 贡献者数据：`packages/apps/LumineSettings/res/raw/luminedroid.json`
- **机型贡献者** 已加：`ycrrongos` → https://github.com/ycrrongos

### 其他 cerro 特性（早期会话）

- AGC 相机、Lineage 隐藏、LumineSettings 汉化、Alpha 电源/温控、NubiaParts、默认游戏 60Hz 等见 `scripts/apply_alpha_patches.sh`、`device/nubia/cerro/`。

## 编译注意

- 全量 `mka bacon` 内存峰值高（多路 R8 各 `-JXmx4096M`），建议 **`-j4`**。
- `ninja exit 143` + `action cancelled when ninja exited` → 多为 OOM 或手动中断，非模块代码错误。
- 仅验证贡献者/设置：`mka Settings -j4`。

## 备份体积说明

| 目录 | 约大小 | 重装后 |
|------|--------|--------|
| `out/` | ~116G | **可删**，再编生成 |
| `.repo/` | ~166G | **必须保留**（git 对象库） |
| `prebuilts/` | ~50G | 保留 |
| 源码树其余 | ~50G | 保留 |

删 `out/` 后树约 **~267G**；无法再缩小除非去掉 `.repo`（会失去 repo/git 能力，需重新 `repo sync`）。

## 关键路径速查

```
device/nubia/cerro/              # 机型、AGC、vendor.prop、sepolicy-hide
device/nubia/sm8650-common/      # 共用 vendor、FM 蓝牙 blob
vendor/nubia/                    # 闭源 vendor
vendor/lumine/                   # Lumine 产品配置
packages/apps/GameSpace/
packages/apps/LumineSettings/res/raw/luminedroid.json
packages/apps/LineageParts/
lineage-sdk/
frameworks/base/                 # 部分 Lineage/lumine 补丁
build/soong/java/                # platform-res Soong
```

## 刷机后建议验证

1. 蓝牙：FM so 存在，蓝牙服务不反复 CRASH。
2. 相机：无 AOSP Camera2 与 Nubia 冲突；`getprop ro.vendor.feature.camera_series_info` 为 `NubiaZ60Ultra`。
3. GameSpace：游戏内齿轮打开面板不崩溃，无破坏神开关。
4. 设置 → 扩展 → 关于 → 贡献者 → 机型贡献者可见 ycrrongos。
