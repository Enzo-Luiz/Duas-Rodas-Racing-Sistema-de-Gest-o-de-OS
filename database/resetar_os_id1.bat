@echo off
cd /d "%~dp0"
title Reiniciar Contagem de OS (ID 1)
echo ========================================================
echo Reiniciando tabela de Ordens de Servico para comecar no ID 1
echo (Clientes, Motos e Usuarios serao mantidos!)
echo ========================================================

call "%~dp0_garantir_mysql.bat"
if errorlevel 1 goto :falha
if not defined MYSQL_CLI goto :falha

"%MYSQL_CLI%" -h 127.0.0.1 -P 3306 -u root < "resetar_os_id1.sql"
if errorlevel 1 goto :falha

echo.
echo ========================================================
echo SUCESSO: Ordens de Servico reiniciadas! A proxima OS aberta sera #1.
echo ========================================================
pause
exit /b 0

:falha
echo.
echo [ERRO] Nao foi possivel conectar ao MySQL. Verifique se o MySQL esta rodando.
pause
exit /b 1
