# 会话摘要（cerro LumineDroid 移植）

**会话 ID**：`348e7149-94b8-46a9-9158-3596df3255eb`  
**时间范围**：2026-05-31 起  
**目标**：为努比亚 Z60 Ultra（cerro）编译 LumineDroid，参考 `InfinityX_cerro_src`

## 时间线（要点）

1. **环境与移植**：setup / apply_cerro_port、vendor、Lineage 特性、AGC 相机、GameSpace、蓝牙、汉化等。
2. **编译修复**：vendor `build.prop` 重复属性；lineage-sdk / LineageParts Soong 与 javac；`AbsSeekBar`、`LineageSettings`、锁屏 API。
3. **蓝牙**：adb 确认 `vendor.qti.hardware.fm@1.0.so` 缺失导致 `vendor.bluetooth-1-1-qti` 崩溃；FM stem + SONAME 修复。
4. **GameSpace**：齿轮崩溃 → 移除游戏内面板破坏神 UI，保留设置页破坏神。
5. **相机**：privapp 列表归位 `device/nubia/cerro/vendor.prop`；移除 Camera2 包。
6. **贡献者**：`luminedroid.json` 增加 GitHub `ycrrongos`。
7. **编译 OOM**：`ninja exit 143` 为内存/中断，建议 `mka -j4`。
8. **重装备份**：删 `out/` 缩小体积；保留 `.repo`；文档入 `docs/`。

## 用户决策记录

- 不主动 git commit（除非明确要求）。
- 全量编译用户自行执行；提供命令与 `-j4` 建议。
- 重装系统前尽可能缩小目录，但重装后无需改代码即可编译。

## 未决 / 后续

- 实机长期验证：蓝牙、相机、GameSpace 稳定性。
- 若仅改 Settings：`mka Settings -j4` 后 adb install system_ext Settings.apk。
