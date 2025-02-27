package com.imoonday.advskills_re.util

import com.imoonday.advskills_re.*
import com.imoonday.advskills_re.skill.*
import com.imoonday.advskills_re.skill.config.*
import com.mojang.logging.*
import dev.architectury.platform.*
import net.minecraft.server.*
import net.minecraft.util.*
import java.io.*
import java.nio.file.*
import kotlin.io.path.*

object SkillConfigManager {

    private val LOGGER = LogUtils.getLogger()
    private const val VERSION = 4
    private const val BACKUP_SUFFIX = ".bak"
    private val configDir = Platform.getConfigFolder().resolve("advskills_re/skills")
    private val configs: MutableMap<Identifier, SkillConfig> = mutableMapOf()

    @JvmStatic
    fun tryLoad(file: File): SkillConfig? =
        if (!file.exists()) null else SkillConfig.fromJsonWithVersion(file.readText(), VERSION)

    @JvmStatic
    fun loadFiles() {
        if (!configDir.isDirectory()) return

        configs.clear()

        val loadedCount = configDir.listAllFiles(".*\\.json").map { it.toFile() }.count { file ->
            tryLoad(file)?.let {
                if (configs.containsKey(it.id)) {
                    LOGGER.warn("Duplicate skill config found for ${it.id}, skipping")
                    false
                } else {
                    configs[it.id] = it
                    true
                }
            } ?: false
        }

        LOGGER.info("Loaded $loadedCount skill config")
    }

    @JvmStatic
    fun saveConfig(config: SkillConfig) {
        if (!checkOrCreateDirectory(configDir)) return

        val id = config.id
        val namespaceDir = getNamespaceDir(id)
        if (!checkOrCreateDirectory(namespaceDir)) return

        val file = namespaceDir.resolve("${id.path}.json")
        try {
            val json = try {
                config.toJsonWithVersion(VERSION)
            } catch (e: Exception) {
                LOGGER.error("Failed to encode skill config: $config", e)
                return
            }

            if (file.exists()) {
                tryBackupFile(file)
            }

            file.writeText(json)
        } catch (e: Exception) {
            LOGGER.error("Failed to save skill config for $id", e)
        }
    }

    @JvmStatic
    fun saveAll(skills: Collection<Skill>) {
        if (!checkOrCreateDirectory(configDir)) return
        if (skills.isEmpty()) return

        var successCount = 0

        for (skill in skills) {
            val config = skill.config
            val id = config.id
            val namespaceDir = getNamespaceDir(id)
            if (!checkOrCreateDirectory(namespaceDir, false)) {
                continue
            }

            val file = namespaceDir.resolve("${id.path}.json")
            try {
                val json = try {
                    config.toJsonWithVersion(VERSION)
                } catch (e: Exception) {
                    LOGGER.error("Failed to encode skill config: $config", e)
                    continue
                }

                if (file.exists()) {
                    tryBackupFile(file)
                }

                file.writeText(json)
                successCount++
            } catch (ignore: Exception) {
            }
        }

        LOGGER.info("Skill config saved: $successCount succeeded, ${skills.size - successCount} failed")
    }

    private fun getNamespaceDir(id: Identifier): Path =
        if (id.namespace == MOD_ID) configDir else configDir.resolve(id.namespace)

    @JvmStatic
    fun loadOrSaveFiles(skills: Collection<Skill>) {
        loadFiles()
        saveMissing(skills)
    }

    @JvmStatic
    fun loadFromServerConfig(server: MinecraftServer): Map<Identifier, SkillConfig> = buildMap {
        val serverConfigPath = server.serverConfigPath
        if (serverConfigPath.isDirectory()) {
            val skillsDir = serverConfigPath.resolve("advskills_re/skills")
            if (!skillsDir.isDirectory()) {
                runCatching {
                    skillsDir.createDirectories()
                }.onFailure {
                    LOGGER.error("Failed to create skills directory in serverconfig", it)
                }
            } else {
                skillsDir.listAllFiles(".*\\.json").map { it.toFile() }.count { file ->
                    tryLoad(file)?.also { put(it.id, it) } != null
                }.also {
                    if (it > 0) {
                        LOGGER.info("Loaded $it skill config from server config")
                    }
                }
            }
        }
    }

    @JvmStatic
    fun saveMissing(skills: Collection<Skill>) = saveAll(skills.filter { it.id !in configs })

    private fun checkOrCreateDirectory(path: Path, error: Boolean = true): Boolean {
        if (!path.isDirectory()) {
            try {
                path.createDirectories()
            } catch (e: Exception) {
                if (error) {
                    LOGGER.error("Failed to create skill config directory", e)
                }
                return false
            }
        }
        return true
    }

    @JvmStatic
    fun getConfig(id: Identifier): SkillConfig? = configs[id]

    @JvmStatic
    fun getConfig(skill: Skill): SkillConfig? = getConfig(skill.id)

    private fun tryBackupFile(file: Path) {
        try {
            val backupFile = file.resolveSibling(file.name + BACKUP_SUFFIX)
            Files.copy(file, backupFile, StandardCopyOption.REPLACE_EXISTING)
            LOGGER.info("Created backup of config file: ${backupFile.fileName}")
        } catch (e: Exception) {
            LOGGER.error("Failed to create backup for file: ${file.fileName}", e)
        }
    }
}