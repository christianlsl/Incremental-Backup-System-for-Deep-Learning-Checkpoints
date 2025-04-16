#include <iostream>
#include <cstdlib>
#include <string>
#include <winsock2.h>
#include <ws2tcpip.h>
#include <iostream>
#pragma comment(lib, "ws2_32.lib")
#pragma comment(lib, "wsock32.lib")
bool isPortOpen(int port) {
    WSADATA wsaData;
    WSAStartup(MAKEWORD(2, 2), &wsaData);
    
    SOCKET sock = socket(AF_INET, SOCK_STREAM, 0);
    sockaddr_in addr = {0};
    addr.sin_family = AF_INET;
    addr.sin_port = htons(port);
    addr.sin_addr.s_addr = inet_addr("127.0.0.1");
    
    bool open = (connect(sock, (sockaddr*)&addr, sizeof(addr)) == 0);
    closesocket(sock);
    WSACleanup();
    return open;
}

int main() {
    // 执行第一行脚本
    std::string script1 = "start /B ./app.exe> ./data/netron_log.log 2>&1 &";
    system(script1.c_str());
 
    // 执行第二行脚本
    std::string script2 = "start /b ./jre1.8.0_351/bin/javaw -jar ./increment-backup-serve-0.0.1-SNAPSHOT.jar> ./data/spring_log.log 2>&1 &";
    system(script2.c_str());
 

    std::string script3 = "start /b ./incrementBackup-win32-x64/incrementBackup.exe";


    // 等待JAR服务的端口就绪
    for (int i = 0; i < 30 && !isPortOpen(35589); ++i) {
        Sleep(1000);
    }
    
    // 执行第三行脚本
    system(script3.c_str());
 
    return 0;
}


