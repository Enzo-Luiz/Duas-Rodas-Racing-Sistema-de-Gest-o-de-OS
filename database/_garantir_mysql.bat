@echo off
rem Garante que o MySQL esteja rodando na porta 3306 (inicia se preciso).
rem Retorna 0 = pronto, 1 = nao foi possivel.
call "%~dp0_mysql_env.bat"

netstat -ano | findstr :3306 | findstr LISTENING >nul
if %errorlevel% equ 0 exit /b 0

if not defined MYSQLD goto :sem_mysql

echo [AVISO] O MySQL nao esta rodando na porta 3306.
echo Iniciando o MySQL automaticamente ^(MySQL em: %MYSQL_DIR%^)...
start "Servidor MySQL - Oficina" "%~dp0iniciar_mysql.bat"

set /a TENT=0
:espera
netstat -ano | findstr :3306 | findstr LISTENING >nul
if %errorlevel% equ 0 goto :pronto
set /a TENT+=1
if %TENT% geq 60 goto :demorou
timeout /t 2 /nobreak >nul
goto :espera

:pronto
echo MySQL pronto.
exit /b 0

:demorou
echo [ERRO] O MySQL nao respondeu na porta 3306. Veja a janela "Servidor MySQL - Oficina".
exit /b 1

:sem_mysql
echo [ERRO] MySQL nao encontrado nesta maquina e nenhum servidor ativo na porta 3306.
echo Instale o MySQL ^(ou XAMPP^) ou crie database\mysql_path.txt apontando para a pasta dele.
exit /b 1
