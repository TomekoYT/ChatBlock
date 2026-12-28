package tomeko.chatblock.config

import org.polyfrost.oneconfig.api.config.v1.Config
import org.polyfrost.oneconfig.api.config.v1.annotations.*
import tomeko.chatblock.utils.Constants

object ChatBlockConfig : Config(
    "${Constants.MOD_ID}.json",
    "/assets/${Constants.MOD_ID}/icon.png",
    Constants.MOD_NAME,
    Category.UTILITY
) {
    fun register() {
        preload()
    }

    @MasterToggle
    var enabled: Boolean = true

    const val CATEGORY_BLOCK_RECEIVING = "Block Receiving Custom Messages"

    @Switch(
        title = "Case-sensitive",
        category = CATEGORY_BLOCK_RECEIVING
    )
    var blockReceivingCaseSensitive: Boolean = false

    @Switch(
        title = "Send message informing about a block",
        category = CATEGORY_BLOCK_RECEIVING
    )
    var blockReceivingInfoMessage: Boolean = false

    @StringList(
        title = "Block receiving following messages:",
        description = "Block messages below from appearing in the chat (supports Java/Kotlin regex)",
        category = CATEGORY_BLOCK_RECEIVING
    )
    var messagesToBlockReceivingStringList: String = ""

    var messagesToBlockReceiving: Array<String> = emptyArray()
    get() = messagesToBlockReceivingStringList.split("\n").filter { it.isNotBlank() }.toTypedArray()


    const val CATEGORY_BLOCK_SENDING = "Block Sending Custom Words"

    @Slider(
        title = "Similarity",
        min = 1f,
        max = 100f,
        step = 1f,
        category = CATEGORY_BLOCK_SENDING
    )
    var blockSendingSimilarity: Int = 100

    @Switch(
        title = "Send message informing about a block",
        category = CATEGORY_BLOCK_SENDING
    )
    var blockSendingInfoMessage: Boolean = true

    @StringList(
        title = "Block sending following words:",
        description = "Block words below from being sent by yourself in chat",
        category = CATEGORY_BLOCK_SENDING
    )
    var wordsToBlockSendingStringList: String = ""

    var wordsToBlockSending: Array<String> = emptyArray()
    get() = wordsToBlockSendingStringList.split(" ").filter { it.isNotBlank() }.toTypedArray()


    const val CATEGORY_DEBUG = "Debug"

    @Switch(
        title = "Debug Mode",
        category = CATEGORY_DEBUG
    )
    var debugModeEnabled = false

}