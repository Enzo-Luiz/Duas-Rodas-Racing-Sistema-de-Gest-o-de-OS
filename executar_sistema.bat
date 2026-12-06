@echo off
cd /d "%~dp0"
title Sistema Oficina de Motos - Duas Rodas Racing
echo ========================================================
echo Iniciando Sistema da Oficina de Motos (Duas Rodas Racing)...
echo ========================================================

rem ---- 1) MySQL: inicia se nao estiver rodando ----
call "%~dp0database\_garantir_mysql.bat"
if errorlevel 1 (
    echo.
    echo [AVISO] Sem MySQL ativo o sistema nao conseguira acessar o banco.
)

rem ---- 2) Cria o banco/tabelas automaticamente se ainda nao existirem ----
if defined MYSQL_CLI (
    "%MYSQL_CLI%" -h 127.0.0.1 -P 3306 -u root -e "SELECT 1 FROM oficina_motos.usuario LIMIT 1" >nul 2>&1
    if errorlevel 1 (
        echo Banco oficina_motos nao encontrado. Criando tabelas e dados iniciais...
        call "%~dp0database\executar_scripts.bat" auto
    )
)

rem ---- 3) Localiza o Java (JAVA_HOME, PATH ou locais comuns) ----
set "JAVA_CMD="
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" set "JAVA_CMD=%JAVA_HOME%\bin\java.exe"
if not defined JAVA_CMD where java >nul 2>&1 && set "JAVA_CMD=java"
if not defined JAVA_CMD for /d %%D in ("C:\Program Files\Java\*" "C:\Program Files\Eclipse Adoptium\*" "C:\Program Files\Microsoft\*") do if exist "%%~D\bin\java.exe" set "JAVA_CMD=%%~D\bin\java.exe"
if not defined JAVA_CMD (
    echo [ERRO] Java nao encontrado. Instale o JDK/JRE 17 ou superior.
    pause
    exit /b 1
)

rem ---- 4) Compila se a pasta target\classes nao existir (ex.: projeto baixado do Git) ----
if exist "target\classes\br\com\oficina\view\LoginView.class" goto :executar

echo Compilando o sistema pela primeira vez...
set "JAVAC_CMD="
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javac.exe" set "JAVAC_CMD=%JAVA_HOME%\bin\javac.exe"
if not defined JAVAC_CMD for %%I in ("%JAVA_CMD%") do if exist "%%~dpIjavac.exe" set "JAVAC_CMD=%%~dpIjavac.exe"
if not defined JAVAC_CMD where javac >nul 2>&1 && set "JAVAC_CMD=javac"
if not defined JAVAC_CMD goto :sem_jdk

if not exist target\classes mkdir target\classes
dir /s /b src\main\java\*.java > "%TEMP%\oficina_fontes.txt"
"%JAVAC_CMD%" -encoding UTF-8 -d target\classes -cp "mysql-connector-j-8.3.0.jar" @"%TEMP%\oficina_fontes.txt"
if errorlevel 1 goto :erro_compilar
xcopy /e /i /y /q "src\main\resources\*" "target\classes\" >nul

:executar
rem ---- 5) Executa ----
"%JAVA_CMD%" -cp "target\classes;mysql-connector-j-8.3.0.jar" br.com.oficina.view.LoginView

if %errorlevel% neq 0 (
    echo.
    echo Ocorreu um erro ao iniciar a aplicacao.
    pause
)
exit /b 0

:sem_jdk
echo [ERRO] O JDK ^(com o programa javac^) nao foi encontrado. Instale o JDK 17 ou superior
echo e rode este arquivo de novo. Apenas o JRE nao e suficiente para compilar.
pause
exit /b 1

:erro_compilar
echo [ERRO] Falha ao compilar o sistema. Mande um print desta janela.
pause
exit /b 1
