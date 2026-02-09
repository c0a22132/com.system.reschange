// IShellService.aidl
package com.system.reschange;

interface IShellService {
    // Execute a shell command and return the result
    int exec(String command);
    
    // Destroy the service
    void destroy();
}
