#!/bin/bash
set -e
NDK=${ANDROID_NDK:-$HOME/android-sdk/ndk/25.2.9519653}
CXX=$NDK/toolchains/llvm/prebuilt/linux-x86_64/bin/aarch64-linux-android29-clang++
cd "$(dirname "$0")"
$CXX -std=c++20 -O2 -fPIC -fvisibility=hidden -shared -static-libstdc++ \
  -o libdhhorizon-standalone.so src/main.cpp \
  -Wl,-z,max-page-size=16384 -llog
~/android-sdk/ndk/25.2.9519653/toolchains/llvm/prebuilt/linux-x86_64/bin/llvm-strip libdhhorizon-standalone.so
zip -q -j DH-Horizon-standalone.zip libdhhorizon-standalone.so README.md ../DH-RenderDistance48.mcpack
echo OK
