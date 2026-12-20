@echo off
setlocal
set "JAR=%~dp0..\target\migrationguard.jar"
if not exist "%JAR%" (
    echo Build MigrationGuard with .\mvnw.cmd clean package from the repository root first. 1>&2
    exit /b 2
)
set "JAVA=java"
if defined JAVA_HOME set "JAVA=%JAVA_HOME%\bin\java.exe"
"%JAVA%" -jar "%JAR%" %*
exit /b %ERRORLEVEL%
