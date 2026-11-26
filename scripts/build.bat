@echo off
setlocal
cd /d "%~dp0.."
if not exist build\classes mkdir build\classes
if not exist build\test mkdir build\test
if not exist dist mkdir dist
javac -encoding UTF-8 -d build\classes src\main\java\*.java || exit /b 1
javac -encoding UTF-8 -cp build\classes -d build\test src\test\java\*.java || exit /b 1
java -cp "build\classes;build\test" RegressionTest || exit /b 1
jar --create --file dist\app.jar --main-class Desktop -C build\classes . || exit /b 1
