# LumineDroid cerro build patches

这个仓库用于在你下载 **设备树 + 源码** 后，将我在 `LumineDroid_cerro` 上做过的“源代码/配置层面”的修改应用到你的树里，从而继续编译。

## 重要说明

1. **不包含大体积二进制产物**（例如 `AGC8.7.250.apk` 这类文件），但在 `patch-manifest.json` 里给出了校验用的 `sha256`。
2. `vendor/gms/vendorsetup.sh` 会把 `*.apk.part*` 合并成 `*.apk` 并删除 part 文件。我的本地生成产物不会直接被打包在补丁里；你在编译前按仓库文档执行相同步骤即可。
3. 构建输出是否能做到“字节级完全一致”，还取决于你的编译机环境（时间戳、签名、并行度等）。本仓库保证的是**代码/配置一致**，以及必要的构建前置步骤一致。

## 使用方法

假设你的源码根目录是 `ROOT`（例如 `/home/rong/LumineDroid_cerro`）：

```bash
cd ROOT

# 拉取补丁仓库（第一次）
git clone https://github.com/ycrrongos/LumineDroid-cerro-build-patches.git

# 应用覆盖式补丁（会复制 overlay/ 里的文件，并按 manifest 删除标记的文件）
./LumineDroid-cerro-build-patches/apply-patches.sh ./

# GMS 合并（如你下载后的树仍包含 *.apk.part*）
./vendor/gms/vendorsetup.sh || true

# 编译（建议 -j4 降低内存峰值）
source build/envsetup.sh
lunch cerro-bp4a-userdebug
mka bacon -j4
```

## 依赖文件（必须本地已具备）

`patch-manifest.json` 里会列出需要提前准备的大体积文件。当前已排除的重点是：

- `device/nubia/cerro/prebuilts/agc/AGC8.7.250.apk`

如果你的基础下载里没有这个文件，请从你原始材料中拷贝到相同路径后再应用补丁并编译。

