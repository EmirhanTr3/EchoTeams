package cat.emir.echoteams

import net.kyori.adventure.text.format.TextColor
import net.kyori.adventure.text.minimessage.tag.Tag
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver

class ColorConstants {
    companion object {
        const val PRIMARY = "F4A261"
        const val SECONDARY = "FFD59D"
        const val SUCCESS = "6EEB83"
        const val WARNING = "FFCC3F"
        const val ERROR = "F06D78"
        const val FATAL = "C2404B"

        fun resolver(name: String, color: String): TagResolver.Single {
            return TagResolver.resolver(name, Tag.styling { it.color(TextColor.fromHexString("#$color")) })
        }

        fun primary() = resolver("primary", PRIMARY)
        fun secondary() = resolver("secondary", SECONDARY)
        fun success() = resolver("success", SUCCESS)
        fun warning() = resolver("warning", WARNING)
        fun error() = resolver("error", ERROR)
        fun fatal() = resolver("fatal", FATAL)

        fun all() = TagResolver.resolver(primary(), secondary(), success(), warning(), error(), fatal())
    }
}