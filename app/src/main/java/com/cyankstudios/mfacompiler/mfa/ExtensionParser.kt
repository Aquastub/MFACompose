package com.cyankstudios.mfacompiler.mfa

import java.io.InputStream

data class ExtensionManifest(
    val fileName: String,
    val extensionName: String,
    val actions: List<String> = emptyList(),
    val conditions: List<String> = emptyList(),
    val expressions: List<String> = emptyList()
)

/**
 * Extrator/decompilador de extensões .mfx.
 *
 * TODO (próxima etapa): extrair a tabela de Actions/Conditions/Expressions
 * do binário .mfx (referência: 360Movement.mfx já usado como caso de teste)
 * e gerar o manifest usado pelo gerador de C++ para criar os stubs
 * correspondentes.
 */
class ExtensionParser {

    fun parse(input: InputStream, fileName: String): ExtensionManifest {
        input.readBytes() // placeholder — leitura real entra na próxima etapa
        return ExtensionManifest(
            fileName = fileName,
            extensionName = fileName.substringBeforeLast('.')
        )
    }
}
