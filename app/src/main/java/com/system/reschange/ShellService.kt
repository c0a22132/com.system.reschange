package com.system.reschange

import android.util.Log

/**
 * Shizuku UserService implementation that runs shell commands with elevated privileges.
 * This service runs in a separate process with shell (UID 2000) or root (UID 0) privileges.
 */
class ShellService : IShellService.Stub() {
    
    companion object {
        private const val TAG = "ShellService"
    }
    
    override fun exec(command: String): Int {
        return try {
            Log.d(TAG, "Executing command: $command")
            val process = Runtime.getRuntime().exec(arrayOf("sh", "-c", command))
            val exitCode = process.waitFor()
            Log.d(TAG, "Command completed with exit code: $exitCode")
            exitCode
        } catch (e: Exception) {
            Log.e(TAG, "Failed to execute command", e)
            -1
        }
    }
    
    override fun destroy() {
        Log.d(TAG, "Service destroy called")
        System.exit(0)
    }
}
