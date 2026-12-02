@echo off
chcp 65001 >nul
echo Smart Dine 前端启动
echo.
where node >nul 2>nul
if errorlevel 1 (
  echo 未检测到 Node.js，请先安装 Node.js LTS：https://nodejs.org/
  pause
  exit /b 1
)
if not exist node_modules (
  echo 正在安装依赖...
  call npm install
  if errorlevel 1 (
    echo 依赖安装失败，请检查网络或 npm 配置。
    pause
    exit /b 1
  )
)
call npm run dev
pause
