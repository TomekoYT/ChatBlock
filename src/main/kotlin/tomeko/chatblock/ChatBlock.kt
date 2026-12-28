package tomeko.chatblock

//? if ornithe {
//import net.ornithemc.osl.entrypoints.api.ModInitializer
//?} else {
import net.fabricmc.api.ClientModInitializer
//?}
import tomeko.chatblock.chat.*
import tomeko.chatblock.commands.*
import tomeko.chatblock.config.*
import tomeko.chatblock.utils.*

class ChatBlock
//? if ornithe {
    //: ModInitializer
//?} elif fabric {
    : ClientModInitializer
//?}
{
    override
    fun
            //? if ornithe {
            //init(
        //?} else {
            onInitializeClient(
        //?}
    ) {
        Debug.forceLog("Initializing...")

        BlockReceivingMessages.register()
        BlockSendingWords.register()

        ChatBlockCommand.register()

        ChatBlockConfig.register()

        Debug.forceLog("Initialized!")
    }
}