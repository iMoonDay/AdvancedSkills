package com.imoonday.advskills_re.client

import com.imoonday.advskills_re.init.*
import com.mojang.logging.*
import dev.architectury.platform.*
import net.minecraft.client.resource.language.*
import net.minecraft.text.*

object ClientEventHandler {

    private val LOGGER = LogUtils.getLogger()

    @JvmStatic
    fun register() {
//        ClientLifecycleEvent.CLIENT_SETUP.register(ClientEventHandler::onClientSetup)
    }

    @JvmStatic
    fun onLanguageReload() {
        if (Platform.isDevelopmentEnvironment() || ClientConfig.get().developmentMode) {
            LOGGER.info("Starting checking i18n translations...")
            for (skill in Skills.getSkills()) {
                checkI18n(skill.name)
                checkI18n(skill.description)
                for (enhancement in skill.enhancements) {
                    checkI18n(enhancement.name)
                    checkI18n(enhancement.description)
                }
            }
            LOGGER.info("Finished checking i18n translations")
        }
    }

    private fun checkI18n(text: Any) {
        var missingKey: String? = null

        if (text is Text) {
            val content = text.content
            if (content is TranslatableTextContent && !I18n.hasTranslation(content.key)) {
                missingKey = content.key
            }
        } else if (text is String) {
            if (!I18n.hasTranslation(text)) {
                missingKey = text
            }
        }

        missingKey?.let { LOGGER.warn("Missing translation for $it") }
    }
}