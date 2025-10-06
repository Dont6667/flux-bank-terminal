@echo off
echo ========================================
echo    БАНКОВСКИЙ ТЕРМИНАЛ - ПРОСТОЙ ЗАПУСК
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

cd banking-terminal

echo Компиляция Java файлов...
javac -cp "src\main\java" -d "target\classes" src\main\java\com\banking\terminal\*.java src\main\java\com\banking\terminal\**\*.java 2>nul

if %errorlevel% neq 0 (
    echo ❌ Ошибка компиляции!
    echo 📥 Установите Maven для автоматической сборки
    echo 💡 Или используйте IDE (IntelliJ IDEA, Eclipse, VS Code)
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

echo 🚀 Запуск терминала...
java -cp "target\classes" com.banking.terminal.BankingTerminalApplication

pause


