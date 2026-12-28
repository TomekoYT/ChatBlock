package tomeko.chatblock.utils

import tomeko.chatblock.config.ChatBlockConfig

import org.slf4j.Logger
import org.slf4j.LoggerFactory

object Debug {
    private val LOGGER: Logger = LoggerFactory.getLogger(Constants.MOD_ID)

    fun log(message: String) {
        if (!ChatBlockConfig.debugModeEnabled) return

        forceLog(message)
    }

    fun forceLog(message: String) {
        LOGGER.info("[${Constants.MOD_NAME}] $message")
    }
}