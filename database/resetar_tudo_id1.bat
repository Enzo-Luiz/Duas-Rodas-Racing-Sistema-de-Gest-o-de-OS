@echo off
cd /d "%~dp0"
title Reiniciar Clientes, Motos e OS (ID 1)
echo ========================================================
echo Reiniciando Clientes, Motos e Ordens de Servico para ID 1
echo (As contas de login admin e funcionario serao mantidas!)
echo ========================================================

call "%~dp0_garantir_mysql.bat"
if errorlevel 1 goto :falha
if not defined MYSQL_CLI goto :falha

"%MYSQL_CLI%" -h 127.0.0.1 -P 3306 -u root < "resetar_tudo_id1.sql"
if errorlevel 1 goto :falha

echo.
echo ========================================================
echo SUCESSO: Clientes, Motos e OS zerados!
echo ========================================================
pause
exit /b 0

:falha
echo.
echo [ERRO] Nao foi possivel conectar ao MySQL. Verifique se o MySQL esta rodando.
pause
exit /b 1
