cmake_minimum_required(VERSION 3.22.1)
project(ffcheat)

add_library(ffcheat SHARED libffcheat.cpp)

target_compile_options(ffcheat PRIVATE -O2 -fvisibility=hidden)

find_library(log-lib log)
target_link_libraries(ffcheat ${log-lib} dl)
