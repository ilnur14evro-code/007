cmake_minimum_required(VERSION 3.22)
project(port007 LANGUAGES CXX)
add_library(port007 SHARED check.cpp)
target_compile_features(port007 PRIVATE cxx_std_17)
target_link_libraries(port007 PRIVATE z)

target_sources(port007 PRIVATE vendor/src/settings/text_encoding.cpp)
