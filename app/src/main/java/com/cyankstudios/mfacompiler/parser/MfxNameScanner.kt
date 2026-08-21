package com.cyankstudios.mfacompiler.parser

/**
 * Escaneia um bloco de bytes procurando por referências a nomes de arquivo
 * de extensão (.mfx / .mfxc / .mfxu — CTF2.5 usa majoritariamente .mfx),
 * tanto em ASCII quanto em UTF-16LE ("wide strings", padrão Windows usado
 * pelo Fusion pra boa parte das strings internas).
 *
 * É uma abordagem heurística baseada em texto, não um parser oficial do
 * layout de objetos do Fusion (a Clickteam não documenta publicamente o
 * formato binário do .mfa) — mas funciona bem na prática porque nomes de
 * extensão aparecem como strings legíveis no arquivo, mesmo quando outros
 * dados ao redor estão comprimidos.
 */
object MfxNameScanner {

    private val EXTENSION_SUFFIXES = listOf(".mfx", ".mfxc", ".mfxu")

    private val NAME_REGEX = Regex(
        pattern = "[\\w\\-. ]{1,64}(?:" +
            EXTENSION_SUFFIXES.joinToString("|") { Regex.escape(it) } +
            ")",
        options = setOf(RegexOption.IGNORE_CASE)
    )

    fun scan(bytes: ByteArray): Set<String> {
        val found = linkedSetOf<String>()
        found += extractNames(String(bytes, Charsets.ISO_8859_1))
        found += extractNames(decodeUtf16LeLenient(bytes))
        return found
    }

    private fun decodeUtf16LeLenient(bytes: ByteArray): String {
        return try {
            String(bytes, Charsets.UTF_16LE)
        } catch (e: Exception) {
            ""
        }
    }

    private fun extractNames(text: String): Set<String> {
        val result = linkedSetOf<String>()
        for (match in NAME_REGEX.findAll(text)) {
            val cleaned = match.value.trim().filter { it.code in 0x20..0x7E }
            if (cleaned.length in 5..64 && cleaned.any { it.isLetter() }) {
                result += cleaned
            }
        }
        return result
    }
}
