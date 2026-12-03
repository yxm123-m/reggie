@echo off
chcp 65001 >nul
setlocal
set "MYSQLD=C:\Program Files\MySQL\MySQL Server 8.4\bin\mysqld.exe"
set "DATADIR=C:\Users\YXM\reggie-mysql\data"
set "ERRLOG=C:\Users\YXM\reggie-mysql\err.log"

if not exist "%MYSQLD%" (
    echo 未找到 mysqld.exe，请确认 MySQL 8.4 安装路径
    pause
    exit /b 1
)
if not exist "%DATADIR%" (
    echo 数据目录不存在：%DATADIR%
    pause
    exit /b 1
)

echo 启动本地 MySQL 实例（端口 3306，账号 root / 123456）...
start "reggie-mysql" /min "%MYSQLD%" --basedir="C:\Program Files\MySQL\MySQL Server 8.4" --datadir="%DATADIR%" --port=3306 --mysqlx=0 --log-error="%ERRLOG%"
echo 已启动，等待 3 秒后可直接运行 run-mysql.bat
timeout /t 3 >nul
endlocal
