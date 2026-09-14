@echo off
if not defined MSVC_HOME (
    @REM Call before this script e.g.:
    @REM set "MSVC_HOME=C:\Program Files\Microsoft Visual Studio\18\Community"
    >&2 echo Error: MSVC_HOME is not set.
    exit /b 1
)

call "%MSVC_HOME%\VC\Auxiliary\Build\vcvarsall.bat" x64
@echo on

@REM Windows OS information
call jextract --output . ^
         --include-struct _OSVERSIONINFOW ^
         --include-typedef RTL_OSVERSIONINFOW ^
         --target-package com.microsoft.windows ^
         --header-class-name Windows ^
         --include-dir "%INCLUDE%" ^
         "Windows.h"
