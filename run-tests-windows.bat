@echo off
where java >nul 2>nul
if errorlevel 1 (
  echo Java is not installed. Install JDK 17 or newer first.
  exit /b 1
)
where mvn >nul 2>nul
if errorlevel 1 (
  echo Maven is not installed. Install Maven 3.9 or newer first.
  exit /b 1
)
mvn clean test %*
