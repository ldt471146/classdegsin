@echo off
cd /d "%~dp0"
set "JAVA_HOME=C:\PROGRA~1\MICROS~1\JDK-17~1.8-H"
set "PATH=%JAVA_HOME%\bin;C:\ProgramData\chocolatey\lib\maven\apache-maven-3.9.12\bin;%PATH%"
echo JAVA_HOME=%JAVA_HOME%
call mvn -version
call mvn org.springframework.boot:spring-boot-maven-plugin:3.2.0:run -DskipTests
