# cerro 重装系统后直接编译

## 1. 系统依赖（Ubuntu/Debian 示例）

```bash
sudo apt install -y git-core gnupg flex bison build-essential zip curl \
  zlib1g-dev gcc-multilib g++-multilib libc6-dev-i386 libncurses-dev \
  x11proto-core-dev libx11-dev libgl1-mesa-dev libxml2-utils xsltproc unzip \
  fontconfig python3 python3-pip rsync libssl-dev bc cpio \
  openjdk-21-jdk repo ccache
```

按 LumineDroid / Lineage 官方文档补齐依赖即可；Java 需 **17 或 21**（与当前树 lunch 一致）。

## 2. 编译（无需改代码）

```bash
cd /path/to/LumineDroid_cerro
source build/envsetup.sh
lunch cerro-bp4a-userdebug

# 内存不足时用 -j4，勿占满 CPU
mka bacon -j4
# 或
./scripts/build_lumine_cerro.sh
# 脚本内可: JOBS=4 ./scripts/build_lumine_cerro.sh
```

仅改 Settings / GameSpace 时：

```bash
mka Settings -j4
# 或
mka GameSpace -j4
```

## 3. 若 OOM / ninja exit 143

- 多为内存耗尽（SIGTERM），不是 Java 语法错误。
- `dmesg -T | grep -i oom` 确认。
- 降低并行：`mka bacon -j2` 或 `-j4`。
- 可加 swap（8–16G）。

## 4. 清理脚本（再次备份前）

```bash
./scripts/cleanup_for_backup.sh
# 预览: ./scripts/cleanup_for_backup.sh --dry-run
```

只删 `out/`，约可释放 **100G+**；**不要删 `.repo/`**（含 git 对象库，删后无法 `repo sync`/提交）。

## 5. 参考源码（可选）

原开发机上的 InfinityX 参考树路径（若仍保留）：

`/home/rong/InfinityX_cerro_src`

重装后若无此目录，以本仓库 `docs/cerro-knowledge-base.md` 为准即可。
