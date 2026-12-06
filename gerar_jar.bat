@echo off
cd /d "%~dp0"
title Gerar Executavel .JAR - Duas Rodas Racing
echo ========================================================
echo Gerando executavel unico: OficinaMotos.jar
echo ========================================================

set "JDK_BIN="
if exist "C:\Program Files\Java\jdk-27.0.1.0.3\bin\javac.exe" (
    set "JDK_BIN=C:\Program Files\Java\jdk-27.0.1.0.3\bin"
) else if defined JAVA_HOME (
    if exist "%JAVA_HOME%\bin\javac.exe" set "JDK_BIN=%JAVA_HOME%\bin"
)

if "%JDK_BIN%"=="" (
    set "JAVAC_CMD=javac"
    set "JAR_CMD=jar"
) else (
    set "JAVAC_CMD=%JDK_BIN%\javac.exe"
    set "JAR_CMD=%JDK_BIN%\jar.exe"
)

if exist "target\jar_stage" rmdir /s /q "target\jar_stage"
mkdir "target\jar_stage"

echo [1/4] Compilando codigo-fonte (Java 17)...
powershell -Command "& '%JAVAC_CMD%' --release 17 -encoding UTF-8 -cp 'mysql-connector-j-8.3.0.jar' -d 'target\jar_stage' (Get-ChildItem -Recurse -Filter *.java src\main\java).FullName"
if %errorlevel% neq 0 goto erro

echo [2/4] Copiando imagens e fontes...
xcopy /e /i /y "src\main\resources\*" "target\jar_stage\" >nul

echo [3/4] Incorporando driver MySQL JDBC...
pushd "target\jar_stage"
"%JAR_CMD%" xf "..\..\mysql-connector-j-8.3.0.jar"
if exist "META-INF\INDEX.LIST" del /q "META-INF\INDEX.LIST"
if exist "META-INF\MANIFEST.MF" del /q "META-INF\MANIFEST.MF"
popd

echo Main-Class: br.com.oficina.view.LoginView> "target\manifest.mf"
echo.>> "target\manifest.mf"

echo [4/4] Empacotando OficinaMotos.jar...
"%JAR_CMD%" cfm "OficinaMotos.jar" "target\manifest.mf" -C "target\jar_stage" .
if %errorlevel% neq 0 goto erro

rmdir /s /q "target\jar_stage"
echo.
echo ========================================================
echo SUCESSO: OficinaMotos.jar gerado na pasta do projeto!
echo ========================================================
if /i not "%~1"=="nopause" pause
exit /b 0

:erro
echo.
echo [ERRO] Falha ao gerar o arquivo .jar.
if /i not "%~1"=="nopause" pause
exit /b 1
