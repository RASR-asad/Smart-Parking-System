@echo off

echo 正在安装前端依赖...
cd src\main\resources\admin\admin
npm install

echo 安装完成，正在构建前端项目...
npm run build

echo 前端构建完成！
pause