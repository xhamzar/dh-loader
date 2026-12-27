#!/bin/bash
set -e
NDK=${ANDROID_NDK:-$HOME/android-sdk/ndk/25.2.9519653}
PRELOADER=${PRELOADER_ANDROID_ROOT:-/tmp/preloader-android}
FMT=${FMT_ROOT:-/tmp/fmt}
CXX=$NDK/toolchains/llvm/prebuilt/linux-x86_64/bin/aarch64-linux-android29-clang++
cd "$(dirname "$0")"
mkdir -p build package
# stub libpreloader.so supaya DT_NEEDED tercatat (disediakan LeviLauncher runtime)
echo 'int dhhorizon_preloader_stub;' > build/stub.c
$NDK/toolchains/llvm/prebuilt/linux-x86_64/bin/aarch64-linux-android29-clang -shared -o build/libpreloader.so build/stub.c
$CXX -std=c++20 -O2 -fPIC -fvisibility=hidden -fvisibility-inlines-hidden \
  -I"$PRELOADER/include" -I"$FMT/include" \
  -shared -o package/libdhhorizon.so src/main.cpp \
  -Lbuild -Wl,--no-as-needed -lpreloader -Wl,--as-needed \
  -Wl,--unresolved-symbols=ignore-all -Wl,-z,max-page-size=16384 -llog
cd package && zip -r -q ../DH-Horizon-0.1.0.levipack manifest.json libdhhorizon.so config resources
echo "OK: DH-Horizon-0.1.0.levipack"
