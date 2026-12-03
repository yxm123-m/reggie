@echo off
chcp 65001 >nul
setlocal
set "JAVA_HOME=C:\Users\YXM\.jdks\ms-17.0.18"
set "PATH=%JAVA_HOME%\bin;%PATH%"

where mvn >nul 2>nul
if %errorlevel%==0 (
    mvn spring-boot:run -Dspring-boot.run.profiles=h2
) else (
    set "MVN=C:\Users\YXM\.m2\wrapper\dists\apache-maven-3.10.1\0533dd77e4cdfed563aa13aebe806065f2920a12f2ab9be1d5ecae2042eae982\bin\mvn.cmd"
    call "%MVN%" spring-boot:run -Dspring-boot.run.profiles=h2
)
endlocal
