package com.shintools.botmanager

import android.content.Context
import java.io.File
import java.util.UUID

/** Private storage roots for each independent bot instance. */
class InstanceStore(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences("bot_instances", Context.MODE_PRIVATE)
    private val root = File(appContext.filesDir, "bots")

    @Synchronized
    fun create(displayName: String): BotInstance {
        require(displayName.isNotBlank()) { "Nama instance tidak boleh kosong" }
        val id = "bot-" + UUID.randomUUID().toString()
        val base = File(root, id)
        val project = File(base, "project")
        val auth = File(base, "auth")
        val data = File(base, "data")
        val logs = File(base, "logs")
        listOf(project, auth, data, logs).forEach { directory ->
            check(directory.mkdirs() || directory.isDirectory) { "Gagal membuat direktori " + directory.name }
        }
        val ids = prefs.getStringSet(KEY_IDS, emptySet()).orEmpty().toMutableSet()
        ids.add(id)
        prefs.edit().putStringSet(KEY_IDS, ids).putString("name:$id", displayName.trim()).apply()
        return BotInstance(id, displayName.trim(), project.absolutePath, auth.absolutePath, data.absolutePath)
    }

    @Synchronized
    fun list(): List<BotInstance> = prefs.getStringSet(KEY_IDS, emptySet()).orEmpty()
        .mapNotNull { id ->
            if (!ID_PATTERN.matches(id)) return@mapNotNull null
            val base = File(root, id)
            BotInstance(id, prefs.getString("name:$id", id) ?: id,
                File(base, "project").absolutePath, File(base, "auth").absolutePath, File(base, "data").absolutePath)
        }.sortedBy { it.displayName.lowercase() }

    @Synchronized
    fun delete(instanceId: String): Boolean {
        require(ID_PATTERN.matches(instanceId)) { "ID instance tidak valid" }
        val base = File(root, instanceId)
        val deleted = !base.exists() || base.deleteRecursively()
        if (deleted) {
            val ids = prefs.getStringSet(KEY_IDS, emptySet()).orEmpty().toMutableSet()
            ids.remove(instanceId)
            prefs.edit().putStringSet(KEY_IDS, ids).remove("name:$instanceId").apply()
        }
        return deleted
    }

    companion object {
        private const val KEY_IDS = "ids"
        private val ID_PATTERN = Regex("bot-[0-9a-fA-F-]{36}")
    }
}