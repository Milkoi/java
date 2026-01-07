@echo off
REM Run QUẢN LÝ PHÒNG TRỌ Application

cd /d "%~dp0"

echo Starting QUẢN LÝ PHÒNG TRỌ Application...

C:\Users\ADMIN\.jdk\jdk-25\bin\java.exe -Djava.library.path=lib --enable-native-access=ALL-UNNAMED -cp "build\classes;lib\*" GUI.Overview

if errorlevel 1 (
    echo.
    echo Lỗi: Ứng dụng không thể chạy.
    echo Kiểm tra:
    echo - Java 25 có được cài đặt không?
    echo - Có compile project không?
    echo - build\classes folder có tồn tại không?
    pause
)
