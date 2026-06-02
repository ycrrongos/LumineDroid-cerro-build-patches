#!/bin/bash
#
# Ensure vendor.qti.hardware.fm@1.0.so keeps stock SONAME for Bluetooth HAL.
#
# Soong module is vendor.qti.hardware.fm@1.0_vendor (avoids duplicate with system_ext),
# but stem installs as vendor.qti.hardware.fm@1.0.so — DT_SONAME must stay
# vendor.qti.hardware.fm@1.0.so (what android.hardware.bluetooth@1.1-service-qti needs).
#
# Do NOT patchelf to *_vendor.so; that breaks Bluetooth on device.
#
# Usage:
#   cd vendor/nubia/sm8650-common
#   bash fixes/fix-soname.sh

set -e

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
VENDOR_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"
cd "$VENDOR_DIR"

FILE="proprietary/vendor/lib64/vendor.qti.hardware.fm@1.0.so"
EXPECTED_SONAME="vendor.qti.hardware.fm@1.0.so"
BAK="${FILE}.bak"

if [ ! -f "$FILE" ]; then
    echo "ERROR: $FILE not found"
    exit 1
fi

CURRENT=$(readelf -d "$FILE" 2>/dev/null | grep SONAME | sed 's/.*\[\(.*\)\].*/\1/')

if [ "$CURRENT" = "$EXPECTED_SONAME" ]; then
    echo "OK: SONAME is $EXPECTED_SONAME"
    exit 0
fi

if [ -f "$BAK" ]; then
    BAK_SONAME=$(readelf -d "$BAK" 2>/dev/null | grep SONAME | sed 's/.*\[\(.*\)\].*/\1/')
    if [ "$BAK_SONAME" = "$EXPECTED_SONAME" ]; then
        cp "$BAK" "$FILE"
        echo "RESTORED: $FILE from .bak (SONAME $EXPECTED_SONAME)"
        exit 0
    fi
fi

if command -v patchelf >/dev/null 2>&1; then
    patchelf --set-soname "$EXPECTED_SONAME" "$FILE"
    VERIFY=$(readelf -d "$FILE" 2>/dev/null | grep SONAME | sed 's/.*\[\(.*\)\].*/\1/')
    if [ "$VERIFY" = "$EXPECTED_SONAME" ]; then
        echo "FIXED: patchelf SONAME -> $EXPECTED_SONAME"
        exit 0
    fi
fi

echo "ERROR: SONAME is '$CURRENT', expected '$EXPECTED_SONAME'"
echo "Restore stock blob or run: patchelf --set-soname $EXPECTED_SONAME $FILE"
exit 1
