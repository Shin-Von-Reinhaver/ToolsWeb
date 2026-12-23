package com.shintools.botmanager

/**
 * Contract between the Android UI/service and an embedded Node.js runtime.
 * A production implementation must support Node >=20 and Baileys 6.7.24,
 * isolate working/auth/data directories, and report socket state accurately.
 */
interface BotRuntime {
    fun start(instanceId: String, projectDirectory: String)
    fun stop(instanceId: String)
    fun isRunning(instanceId: String): Boolean
}

data class BotInstance(
    val id: String,
    val displayName: String,
    val projectDirectory: String,
    val authDirectory: String,
    val dataDirectory: String
)
