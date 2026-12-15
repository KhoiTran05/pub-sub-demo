@echo off
chcp 65001 >nul
java -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp "%~dp0target\pubsub.jar" %*
