@echo off
echo ========================================
echo    БАНКОВСКИЙ ТЕРМИНАЛ - БЫСТРЫЙ СТАРТ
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
echo Проверка Maven Wrapper...
if not exist "mvnw.cmd" (
    echo ❌ Maven Wrapper не найден!
    echo 📥 Создайте Maven Wrapper или установите Maven
    pause
    exit /b 1
)

echo ✅ Maven Wrapper найден

echo.
echo 🚀 Запуск банковского терминала...
echo.
echo 💳 Тестовые данные:
echo    Карта: 1234567890123456
echo    PIN: 1234
echo    Баланс: 50,000₽
echo.

cd banking-terminal
..\mvnw.cmd spring-boot:run

pause
