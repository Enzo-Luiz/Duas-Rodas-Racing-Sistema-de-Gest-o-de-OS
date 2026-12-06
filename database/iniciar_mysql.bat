@echo off
cd /d "%~dp0"
title Servidor MySQL - Oficina de Motos (Porta 3306)
echo ========================================================
echo Verificando se o MySQL ja esta rodando...
echo ========================================================

netstat -ano | findstr :3306 | findstr LISTENING >nul
if %errorlevel% equ 0 (
    echo.
    echo O MySQL JA ESTA EM EXECUCAO na porta 3306!
    echo Nao precisa iniciar novamente, seu banco ja esta ativo.
    echo ========================================================
    pause
    exit /b 0
)

call "%~dp0_mysql_env.bat"
if not defined MYSQLD goto :sem_mysql

rem Primeira execucao nesta maquina: cria a pasta de dados do banco
if not exist "%~dp0data\mysql" (
    echo.
    echo Primeira execucao: criando a pasta de dados do MySQL...
    echo Isso pode levar ate 1 minuto.
    "%MYSQLD%" --defaults-file="%~dp0my_oficina.ini" --initialize-insecure --console
    if errorlevel 1 goto :erro_init
)

echo MySQL encontrado em: %MYSQL_DIR%
echo Iniciando Servidor MySQL na porta 3306...
echo Mantenha esta janela aberta enquanto utiliza o sistema!
echo ========================================================
"%MYSQLD%" --defaults-file="%~dp0my_oficina.ini" --console

if %errorlevel% neq 0 (
    echo.
    echo Houve um problema ao iniciar o MySQL.
    pause
)
exit /b 0

:sem_mysql
echo.
echo [ERRO] MySQL nao encontrado nesta maquina.
echo.
echo Opcoes:
echo  1) Instale o MySQL 5.7 ou 8.x, ou o XAMPP, e rode este arquivo de novo.
echo  2) Se ja tem o MySQL em outra pasta, crie o arquivo
echo     database\mysql_path.txt com UMA linha contendo a pasta do MySQL
echo     ^(a que tem a subpasta bin^), por exemplo:
echo     C:\Program Files\MySQL\MySQL Server 8.0
echo.
pause
exit /b 1

:erro_init
echo.
echo [ERRO] Nao foi possivel criar a pasta de dados do MySQL.
echo Se existir uma pasta "database\data" incompleta, apague-a e tente de novo.
pause
exit /b 1
