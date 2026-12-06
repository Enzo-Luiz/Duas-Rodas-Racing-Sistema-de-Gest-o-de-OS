@echo off
rem ============================================================
rem  Localiza o MySQL nesta maquina e gera o my_oficina.ini
rem  com os caminhos corretos (nada fixo de outro computador).
rem  Define: MYSQL_DIR, MYSQLD, MYSQL_CLI
rem  (ficam vazias se nenhum MySQL for encontrado)
rem
rem  Ordem de busca:
rem   1) arquivo database\mysql_path.txt (uma linha com a pasta do MySQL)
rem   2) variavel de ambiente OFICINA_MYSQL
rem   3) pasta "mysql" dentro do projeto (versao portatil)
rem   4) locais comuns: BruningSistemas, XAMPP, Laragon, WAMP, Program Files
rem ============================================================
set "DB_DIR=%~dp0"
set "MYSQL_DIR="
set "MYSQLD="
set "MYSQL_CLI="

if exist "%DB_DIR%mysql_path.txt" call :ler_txt
if defined MYSQL_DIR goto :achou

call :tenta "%OFICINA_MYSQL%"
if defined MYSQL_DIR goto :achou

for %%I in ("%DB_DIR%..\mysql") do call :tenta "%%~fI"
if defined MYSQL_DIR goto :achou

call :tenta "C:\BruningSistemas\retaguarda\mysql-5.7.26-win32"
call :tenta "C:\xampp\mysql"
call :tenta "C:\mysql"
call :tenta "C:\Program Files\MySQL\MySQL Server 8.4"
call :tenta "C:\Program Files\MySQL\MySQL Server 8.0"
call :tenta "C:\Program Files\MySQL\MySQL Server 5.7"
call :tenta "C:\Program Files (x86)\MySQL\MySQL Server 5.7"
if defined MYSQL_DIR goto :achou

for /d %%D in ("C:\laragon\bin\mysql\mysql*") do call :tenta "%%~fD"
for /d %%D in ("C:\wamp64\bin\mysql\mysql*") do call :tenta "%%~fD"
if defined MYSQL_DIR goto :achou

exit /b 0

:ler_txt
set /p MYSQL_DIR=<"%DB_DIR%mysql_path.txt"
set "MYSQL_DIR=%MYSQL_DIR:"=%"
if not exist "%MYSQL_DIR%\bin\mysqld.exe" set "MYSQL_DIR="
exit /b 0

:tenta
if "%~1"=="" exit /b 0
if defined MYSQL_DIR exit /b 0
if exist "%~1\bin\mysqld.exe" set "MYSQL_DIR=%~1"
exit /b 0

:achou
set "MYSQLD=%MYSQL_DIR%\bin\mysqld.exe"
set "MYSQL_CLI=%MYSQL_DIR%\bin\mysql.exe"
set "BD=%MYSQL_DIR:\=/%"
set "DD=%DB_DIR%data"
set "DD=%DD:\=/%"
>"%DB_DIR%my_oficina.ini" echo [mysqld]
>>"%DB_DIR%my_oficina.ini" echo basedir = "%BD%"
>>"%DB_DIR%my_oficina.ini" echo datadir = "%DD%"
>>"%DB_DIR%my_oficina.ini" echo port = 3306
>>"%DB_DIR%my_oficina.ini" echo bind-address = 127.0.0.1
>>"%DB_DIR%my_oficina.ini" echo sql-mode = "NO_ENGINE_SUBSTITUTION"
>>"%DB_DIR%my_oficina.ini" echo max_connections = 100
>>"%DB_DIR%my_oficina.ini" echo default_storage_engine = InnoDB
exit /b 0
