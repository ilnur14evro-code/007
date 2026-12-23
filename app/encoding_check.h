// SPDX-License-Identifier: GPL-3.0-only
#pragma once
#include "vendor/src/settings/text_encoding.h"
inline bool encoding_ok(){
 using namespace vangers::settings;
 const std::string name="Фострал";
 if(cp866_to_utf8(utf8_to_cp866(name))!=name || is_valid_utf8("\xFF")) return false;
 for(int i=0;i<256;++i) if(unicode_to_cp866(cp866_to_unicode(i))!=i) return false;
 return true;
}
