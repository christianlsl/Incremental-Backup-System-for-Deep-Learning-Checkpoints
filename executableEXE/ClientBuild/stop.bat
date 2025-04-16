@echo off
setlocal

set java_port=35589
set netron_port=35592

for /f "tokens=5" %%p in ('netstat -ano ^| findstr ":%java_port%"') do taskkill /pid %%p /f /t >nul 2>&1
for /f "tokens=5" %%p in ('netstat -ano ^| findstr ":%netron_port%"') do taskkill /pid %%p /f /t >nul 2>&1

exit