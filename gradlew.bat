@echo off
setlocal
set GRADLE_VERSION=9.3.1
set GRADLE_HOME=%USERPROFILE%\.gradle\bootstrap\gradle-%GRADLE_VERSION%
if not exist "%GRADLE_HOME%\bin\gradle.bat" (
  if not exist "%USERPROFILE%\.gradle\bootstrap" mkdir "%USERPROFILE%\.gradle\bootstrap"
  powershell -NoProfile -Command "Invoke-WebRequest -Uri https://services.gradle.org/distributions/gradle-%GRADLE_VERSION%-bin.zip -OutFile '%USERPROFILE%\.gradle\bootstrap\gradle-%GRADLE_VERSION%-bin.zip'"
  powershell -NoProfile -Command "Expand-Archive -Force '%USERPROFILE%\.gradle\bootstrap\gradle-%GRADLE_VERSION%-bin.zip' '%USERPROFILE%\.gradle\bootstrap'"
)
call "%GRADLE_HOME%\bin\gradle.bat" -p "%~dp0" %*
