@echo off
echo ========================================
echo    БАНКОВСКИЙ ТЕРМИНАЛ - ПРОСТАЯ ВЕРСИЯ
echo ========================================
echo.

echo Проверка Java...
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ Java не установлена!
    echo 📥 Скачайте Java 17: https://adoptium.net/
    pause
    exit /b 1
)

echo ✅ Java найдена

echo.
echo 🚀 Компиляция и запуск банковского терминала...
echo.

cd banking-terminal-simple\src\main\java

echo Компиляция Java файлов...
javac BankingTerminal.java

if %errorlevel% neq 0 (
    echo ❌ Ошибка компиляции!
    pause
    exit /b 1
)

echo ✅ Компиляция успешна

echo.
echo 💳 Тестовые данные:
echo    Карта: 1234567890123456
echo    PIN: 1234
echo    Баланс: 50,000₽
echo.
echo    Карта: 2345678901234567
echo    PIN: 1234
echo    Баланс: 25,000₽
echo.
echo    Карта: 3456789012345678
echo    PIN: 1234
echo    Баланс: 100,000₽
echo.

echo 🚀 Запуск терминала...
java BankingTerminal

pause


