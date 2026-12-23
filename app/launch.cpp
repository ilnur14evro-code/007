// SPDX-License-Identifier: GPL-3.0-only
#include <cstdlib>
#include <unistd.h>
#include <android/log.h>
extern "C" int SDL_main(int,char**);
extern "C" __attribute__((visibility("default"))) int RunVangers(int argc,char** argv){
 const char* dir=std::getenv("PORT007_DATA");
 if(!dir || chdir(dir)!=0 || access("thechain/fostral",R_OK)!=0){
  __android_log_print(ANDROID_LOG_ERROR,"Port007","Game data unavailable");
  return 1;
 }
 return SDL_main(argc,argv);
}
