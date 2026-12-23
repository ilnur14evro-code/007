// SPDX-License-Identifier: GPL-3.0-only
#include <jni.h>
#include <zlib.h>
#include <array>
extern "C" JNIEXPORT jboolean JNICALL Java_org_port007_launcher_Main_checkZlib(JNIEnv*,jclass){
 std::array<Bytef,256> src{},dst{};
 for(unsigned i=0;i<src.size();++i) src[i]=i;
 std::array<Bytef,512> compressed{};
 uLongf n=compressed.size(),m=dst.size();
 return compress(compressed.data(),&n,src.data(),src.size())==Z_OK &&
 uncompress(dst.data(),&m,compressed.data(),n)==Z_OK && m==src.size() && src==dst;
}

#include "encoding_check.h"
extern "C" JNIEXPORT jboolean JNICALL Java_org_port007_launcher_Main_checkEncoding(JNIEnv*,jclass){
 return encoding_ok();
}
