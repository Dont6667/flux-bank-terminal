@echo off
echo ========================================
echo    БАНКОВСКИЙ ТЕРМИНАЛ - ЗАПУСК БЕЗ DOCKER
echo ========================================
echo.

echo Проверка Java...
java -version
if %errorlevel% neq 0 (
    echo ОШИБКА: Java не установлена!
    echo Установите Java 17 или выше
    pause
    exit /b 1
)

echo.
echo Проверка Maven...
mvn -version
if %errorlevel% neq 0 (
    echo ОШИБКА: Maven не установлен!
    echo Установите Apache Maven
    pause
    exit /b 1
)

echo.
echo Сборка проекта...
call mvn clean compile -q

echo.
echo Запуск консольного терминала (без микросервисов)...
echo ВНИМАНИЕ: Для полной функциональности нужны микросервисы!
echo.

cd banking-terminal
mvn spring-boot:run

pause


