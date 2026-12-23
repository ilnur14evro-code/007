#!/usr/bin/env bash
set -euo pipefail
out="$PWD/deps/ffmpeg-arm64"
bin="${ANDROID_NDK_HOME:-$ANDROID_NDK_ROOT}/toolchains/llvm/prebuilt/linux-x86_64/bin"
cd deps/ffmpeg
./configure --prefix="$out" --target-os=android --arch=aarch64 --enable-cross-compile \
 --cc="$bin/aarch64-linux-android26-clang" --cxx="$bin/aarch64-linux-android26-clang++" \
 --ar="$bin/llvm-ar" --ranlib="$bin/llvm-ranlib" --nm="$bin/llvm-nm" --strip="$bin/llvm-strip" \
 --enable-static --disable-shared --enable-pic --extra-cflags=-fPIC --extra-asflags=-fPIC --disable-programs --disable-doc --disable-debug \
 --disable-autodetect --disable-network --disable-avdevice --disable-avfilter --disable-everything \
 --enable-protocol=file --enable-demuxer=avi,ogg,wav,mp3,mov --enable-parser=mpegaudio,mpeg4video,mjpeg \
 --enable-decoder=cinepak,msvideo1,rawvideo,mjpeg,mpeg4,pcm_u8,pcm_s16le,vorbis,mp3float,adpcm_ms
make -j2
make install
