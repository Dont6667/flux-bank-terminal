@echo off
chcp 65001 > nul
set "JAVA_TOOL_OPTIONS=-Dfile.encoding=UTF-8"
echo ========================================
echo    БАНКОВСКИЙ ТЕРМИНАЛ - ЗАПУСК
echo ========================================
echo.

echo Сборка Maven артефактов (если требуется)...
if exist mvnw.cmd (
  call mvnw.cmd -q -DskipTests package
) else (
  where mvn >nul 2>&1 && mvn -q -DskipTests package || echo Maven не найден в PATH
)

echo Запуск микросервисов...
docker-compose up -d --build

echo.
echo Ожидание запуска сервисов...
timeout /t 25 /nobreak > nul

echo.
echo Запуск консольного терминала...
echo.

cd banking-terminal
if exist mvnw.cmd (
  call mvnw.cmd spring-boot:run -Dspring-boot.run.jvmArguments="-Dfile.encoding=UTF-8"
) else (
  where mvn >nul 2>&1 && mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Dfile.encoding=UTF-8" || (
    echo Maven не найден. Попытка запуска через java -jar, если jar собран...
    if exist target\banking-terminal-1.0.0.jar (
      java -Dfile.encoding=UTF-8 -jar target\banking-terminal-1.0.0.jar
    ) else (
      echo JAR не найден: target\banking-terminal-1.0.0.jar
    )
  )
)

pause
