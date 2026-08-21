package com.cyankstudios.mfacompiler.mfa

import java.io.InputStream

/**
 * Representação intermediária de um projeto MFA.
 * Preenchida etapa por etapa (frames, objetos, eventos...).
 */
data class MfaProject(
    val name: String,
    val frameCount: Int = 0,
    val extensionsUsed: List<String> = emptyList(),
    val rawSizeBytes: Long = 0L
)

/**
 * Parser de arquivos .mfa (Clickteam Fusion 2.5).
 *
 * TODO (próxima etapa): implementar leitura real do formato MFA
 * (header, compressão, chunks de frame/objeto/evento), usando o
 * decompilador NebulaFD como referência, conforme já mapeado no
 * GEE / SiteWright Game Engine.
 */
class MfaParser {

    fun parse(input: InputStream, fileName: String): MfaProject {
        val bytes = input.readBytes()
        // Placeholder: apenas identifica o arquivo por enquanto.
        // A leitura real do header/chunks entra na próxima etapa.
        return MfaProject(
            name = fileName.substringBeforeLast('.'),
            rawSizeBytes = bytes.size.toLong()
        )
    }
}
