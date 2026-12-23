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

#include <SDL3/SDL.h>
#include <SDL3_net/SDL_net.h>
#include <toml.hpp>
extern "C" {
#include <libavformat/avformat.h>
#include <libavcodec/avcodec.h>
}
#include <buffer.h>
#include <vorbis/vorbisfile.h>
extern "C" JNIEXPORT jboolean JNICALL Java_org_port007_launcher_Main_checkDeps(JNIEnv*,jclass){
 ogg_sync_state stream{};
 if(ogg_sync_init(&stream)!=0) return false;
 ogg_sync_clear(&stream);
 if(!vorbis_version_string()) return false;
 clunk::Buffer audio(4096);
 audio.fill(0);
 if(!av_find_input_format("avi") || !avcodec_find_decoder(AV_CODEC_ID_CINEPAK)) return false;
 auto config=toml::parse_str("width = 320");
 if(SDL_GetVersion()<3002000 || NET_Version()<3002000) return false;
 auto* frame=SDL_CreateSurface(static_cast<int>(toml::find<int>(config,"width")),200,SDL_PIXELFORMAT_INDEX8);
 if(!frame) return false;
 bool ok=frame->pixels && frame->pitch>=320;
 SDL_DestroySurface(frame);
 return ok;
}
