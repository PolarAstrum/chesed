package com.mcstarrysky.chesed.library.parrotx.config.advance

import com.google.common.collect.BiMap
import com.google.common.collect.HashBiMap
import com.mcstarrysky.chesed.library.parrotx.config.MenuConfiguration
import com.mcstarrysky.chesed.library.parrotx.config.MenuSection
import com.mcstarrysky.chesed.library.parrotx.feature.FunctionalFeature
import taboolib.common.platform.function.info
import taboolib.common.util.t

@Suppress("MemberVisibilityCanBePrivate", "unused")
class KeywordConfiguration(val holder: MenuConfiguration) {

    private val keywords: BiMap<String, Char> by lazy {
        HashBiMap.create<String, Char>().apply {
            holder.templates.forEach { char, (_, _, features) ->
                for (extra in features[FunctionalFeature.name] ?: return@forEach) {
                    runCatching {
                        val keyword = FunctionalFeature.keyword(extra)
                        require(keyword !in this) { """
                            存在重复的 Functional 关键词: $keyword@${this[keyword]}, $char
                            There are duplicate Functional keywords: $keyword@${this[keyword]}, $char
                        """.t() }
                        this[keyword] = char
                    }.onFailure {
                        MenuSection.TEMPLATE incorrect ("""
                            获取字符 $char 对应模板的 Functional 关键词时遇到错误。
                            Encountered an error while obtaining the Functional keyword for the template corresponding to the character $char.
                        """.t() to it)
                    }
                }
            }

            if (holder.isDebug) {
                info("""
                    已加载的关键词: $this
                    Loaded keywords: $this
                """.t())
            }
        }
    }

    operator fun get(slot: Int): String? = get(holder.shape[slot])

    operator fun get(char: Char): String? = keywords.inverse()[char]

    operator fun get(keyword: String): Char? = keywords[keyword]

    fun require(keyword: String): Char = get(keyword) ?: (MenuSection.TEMPLATE incorrect """
        缺少与 Functional 关键词 $keyword 相关联的模版。
        Missing template associated with the Functional keyword $keyword.
    """.t())

}