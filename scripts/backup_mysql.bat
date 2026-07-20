@echo off
if "%DB_HOST%"=="" set DB_HOST=localhost
if "%DB_PORT%"=="" set DB_PORT=3306
if "%DB_USER%"=="" set DB_USER=root
if "%DB_NAME%"=="" set DB_NAME=abarrotes_db
if not exist backups mkdir backups
for /f "tokens=1-3 delims=/ " %%a in ('date /t') do set FECHA=%%c%%b%%a
for /f "tokens=1-2 delims=: " %%a in ('time /t') do set HORA=%%a%%b
mysqldump -h %DB_HOST% -P %DB_PORT% -u %DB_USER% -p %DB_NAME% > backups\%DB_NAME%_%FECHA%_%HORA%.sql
