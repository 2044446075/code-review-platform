@echo off
setlocal

set "JAVA_HOME=D:\SoftWare\IntelliJ IDEA 2025.3.3\jbr"
set "MAVEN_CMD=D:\SoftWare\IntelliJ IDEA 2025.3.3\plugins\maven\lib\maven3\bin\mvn.cmd"

if not exist "%JAVA_HOME%\bin\java.exe" (
  echo [ERROR] 未找到 Java: %JAVA_HOME%\bin\java.exe
  exit /b 1
)

if not exist "%MAVEN_CMD%" (
  echo [ERROR] 未找到 Maven: %MAVEN_CMD%
  exit /b 1
)

call "%MAVEN_CMD%" %*
