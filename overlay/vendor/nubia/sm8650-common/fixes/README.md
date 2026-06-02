# vendor/nubia/sm8650-common fixes

## Bluetooth: `vendor.qti.hardware.fm@1.0.so`

**Symptom:** Bluetooth toggles on then immediately off; logcat shows:

```text
linker: CANNOT LINK ... android.hardware.bluetooth@1.1-service-qti:
  library "vendor.qti.hardware.fm@1.0.so" not found
```

**Cause:** Soong module was renamed to `vendor.qti.hardware.fm@1.0_vendor` to avoid a duplicate with system_ext, but the blob was installed / patched as `*_vendor.so`. The QTI Bluetooth HAL always loads `vendor.qti.hardware.fm@1.0.so`.

**Fix in tree:**

1. `Android.bp`: `stem: "vendor.qti.hardware.fm@1.0"` on module `vendor.qti.hardware.fm@1.0_vendor` (install path stays `vendor.qti.hardware.fm@1.0.so`).
2. Blob `DT_SONAME` must remain `vendor.qti.hardware.fm@1.0.so` (run `fixes/fix-soname.sh` after extract-files if needed).

**Do not** `patchelf --set-soname vendor.qti.hardware.fm@1.0_vendor.so`.
