@echo off
cd /d "%~dp0"
title Criar e Popular Banco oficina_motos
echo ========================================================
echo Criando tabelas e inserindo dados de teste...
echo ========================================================

call "%~dp0_garantir_mysql.bat"
if errorlevel 1 goto :falha
if not defined MYSQL_CLI goto :sem_cli

"%MYSQL_CLI%" -h 127.0.0.1 -P 3306 -u root < "01_schema.sql"
if errorlevel 1 goto :falha

"%MYSQL_CLI%" -h 127.0.0.1 -P 3306 -u root < "02_seed.sql"
if errorlevel 1 goto :falha

echo.
echo ========================================================
echo SUCESSO: Banco oficina_motos criado e populado!
echo ========================================================
if /i not "%~1"=="auto" pause
exit /b 0

:sem_cli
echo [ERRO] mysql.exe nao encontrado. Execute 01_schema.sql e 02_seed.sql manualmente no seu cliente MySQL.
if /i not "%~1"=="auto" pause
exit /b 1

:falha
echo.
echo [ERRO] Falha ao criar o banco. Verifique se o MySQL esta rodando
echo e se o usuario root esta sem senha ^(ou ajuste ConnectionFactory.java^).
if /i not "%~1"=="auto" pause
exit /b 1
