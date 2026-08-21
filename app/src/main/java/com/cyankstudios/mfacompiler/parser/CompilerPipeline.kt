package com.cyankstudios.mfacompiler.parser

import android.content.ContentResolver
import android.net.Uri

/**
 * Resultado de uma tentativa de compilação.
 */
data class CompileResult(
    val success: Boolean,
    val log: List<String>
)

/**
 * Ponto de extensão central do app.
 *
 * O que já funciona:
 *   - detectRequiredExtensions(): lê o .mfa e descobre quais .mfx ele
 *     referencia (ver ExtensionDetector).
 *
 * O que ainda falta (próximas etapas do roadmap):
 *   1. Parser completo do .mfa → estrutura intermediária (frames, objetos,
 *      eventos, propriedades). Referência: decompilador NebulaFD (ver área
 *      "sitewright-game-engine").
 *   2. Pra cada extensão anexada e detectada, extrair o manifesto de
 *      ações/condições/expressões que ela expõe, e gerar um stub de C++
 *      correspondente.
 *   3. Traduzir a estrutura intermediária pra C++ genérico/portável.
 *   4. Alvo opcional libxenon (Xbox 360 homebrew) como camada de
 *      plataforma separada.
 */
class CompilerPipeline(private val contentResolver: ContentResolver) {

    fun detectRequiredExtensions(mfaUri: Uri): ExtensionDetectionResult {
        val bytes = contentResolver.openInputStream(mfaUri)?.use { it.readBytes() }
            ?: ByteArray(0)
        return ExtensionDetector.detect(bytes)
    }

    fun compile(
        mfaUri: Uri,
        extensionUris: List<Uri>,
        detection: ExtensionDetectionResult?
    ): CompileResult {
        val log = mutableListOf<String>()
        log += "MFA selecionado: $mfaUri"

        if (detection != null) {
            log += ""
            log += "Extensões detectadas no .mfa (${detection.detectedNames.size}):"
            if (detection.detectedNames.isEmpty()) {
                log += " (nenhuma referência de .mfx encontrada)"
            } else {
                detection.detectedNames.forEach { log += " - $it" }
            }
        }

        log += ""
        log += "Extensões anexadas: ${extensionUris.size}"
        extensionUris.forEach { log += " - $it" }

        log += ""
        log += "[stub] Parser completo de .mfa ainda não implementado."
        log += "[stub] Codegen C++ ainda não implementado."
        log += "Ver roadmap no README do projeto."

        return CompileResult(success = false, log = log)
    }
}
