@REM *******************************************************************************
@REM Copyright (c) 2026, 2026 Hannes Wellmann and others.
@REM
@REM This program and the accompanying materials
@REM are made available under the terms of the Eclipse Public License 2.0
@REM which accompanies this distribution, and is available at
@REM https://www.eclipse.org/legal/epl-2.0/
@REM
@REM SPDX-License-Identifier: EPL-2.0
@REM
@REM Contributors:
@REM     Hannes Wellmann - initial API and implementation
@REM ******************************************************************************/
@echo off

@REM Determine host architecture
if "%PROCESSOR_ARCHITECTURE%"=="AMD64" (
  set "ARCH=x86_64"
  set "VC_ARCH=x64"
) else if "%PROCESSOR_ARCHITECTURE%"=="ARM64" (
  set "ARCH=aarch64"
  set "VC_ARCH=arm64"
) else (
  call :echo "ERROR: Unknown host architecture: %PROCESSOR_ARCHITECTURE%."
  exit /b 1
)

echo CPU arch: %ARCH%

if "%~1"=="clean" (
	pushd ..\..\..\..\binaries\org.eclipse.swt.win32.win32.%ARCH%
	call mvn cleanup:remove-unused-code -Dclean.sourceFolder=..\..\bundles\org.eclipse.swt\src-gen\win32 -e
	popd
	exit /b 1
)

if not defined MSVC_HOME (
	@REM Call before this script e.g.:
	@REM set "MSVC_HOME=C:\Program Files\Microsoft Visual Studio\18\Community"
	>&2 echo Error: MSVC_HOME is not set.
	exit /b 1
)

call "%MSVC_HOME%\VC\Auxiliary\Build\vcvarsall.bat" %VC_ARCH%
@echo on

@REM Windows OS information
call jextract --output . ^
         --include-struct _OSVERSIONINFOW ^
         --include-typedef RTL_OSVERSIONINFOW ^
         --target-package com.microsoft.windows ^
         --header-class-name Windows ^
         --include-dir "%INCLUDE%" ^
         "Windows.h"

@REM Windows OpenGL
call jextract --output . ^
         --include-struct tagPIXELFORMATDESCRIPTOR ^
         --include-typedef PIXELFORMATDESCRIPTOR ^
         --include-function ChoosePixelFormat ^
         --include-function DescribePixelFormat ^
         --include-function SetPixelFormat ^
         --include-function SwapBuffers ^
         --include-function wglCreateContext ^
         --include-function wglDeleteContext ^
         --include-function wglGetCurrentContext ^
         --include-function wglMakeCurrent ^
         --include-function wglShareLists ^
         --library Gdi32 ^
         --library Opengl32 ^
         --target-package com.microsoft.windows ^
         --header-class-name WinGDI ^
         --include-dir "%INCLUDE%" ^
         "Windows.h"

@REM Inline the to-be-used definition of type-defs
pushd ..\..\..\..\binaries\org.eclipse.swt.win32.win32.%ARCH%
call mvn cleanup:inline-typedefs -Dclean.types=^
com.microsoft.windows.RTL_OSVERSIONINFOW,^
com.microsoft.windows.PIXELFORMATDESCRIPTOR,^
 
popd
