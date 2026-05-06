@echo off

echo 正在启动停车场管理系统后端服务...
echo 请稍候，启动过程可能需要1-2分钟...

cd "%~dp0"
mvn spring-boot:run

pause