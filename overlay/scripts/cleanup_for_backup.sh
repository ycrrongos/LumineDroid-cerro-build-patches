#!/usr/bin/env bash
# 重装系统前缩小树体积：只删可再生的编译产物，保留源码 / vendor / .repo。
# 用法: ./scripts/cleanup_for_backup.sh [--dry-run]
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
DRY_RUN=false
[[ "${1:-}" == "--dry-run" ]] && DRY_RUN=true

run() {
    if $DRY_RUN; then
        echo "[dry-run] $*"
    else
        echo "==> $*"
        "$@"
    fi
}

cd "$ROOT"

before=$(du -sh . 2>/dev/null | cut -f1)
echo "当前树大小: $before"
echo ""

# 可安全删除：完整 out/（下次 mka 会重建）
if [[ -d "$ROOT/out" ]]; then
    out_size=$(du -sh "$ROOT/out" 2>/dev/null | cut -f1)
    echo "将删除 out/ ($out_size)"
    if $DRY_RUN; then
        echo "[dry-run] rm -rf $ROOT/out"
    else
        rm -rf "$ROOT/out"
    fi
fi

# 可选：项目根目录下的编译日志
for f in "$ROOT"/*.log "$ROOT"/mka_*.log; do
    [[ -e "$f" ]] || continue
    run rm -f "$f"
done

# 不删除（重装后直编必需）:
# - .repo/          repo 元数据 + project-objects（约 160G+，git 工作区依赖）
# - prebuilts/      AOSP 预编译
# - vendor/ device/ frameworks/ packages/ 等源码
# - device/nubia/cerro/prebuilts/agc/
# - local_manifests 在 .repo/local_manifests/

after=$(du -sh . 2>/dev/null | cut -f1)
echo ""
echo "清理后树大小: $after（清理前: $before）"
echo "重装系统后见: docs/POST_REINSTALL_BUILD.md"
