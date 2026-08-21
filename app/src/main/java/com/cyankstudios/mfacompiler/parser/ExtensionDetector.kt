package com.cyankstudios.mfacompiler.parser

data class ExtensionDetectionResult(
    val detectedNames: Set<String>,
    val fileSizeBytes: Int,
    val compressedStreamsFound: Int
)

/**
 * Detecta automaticamente quais arquivos de extensão (.mfx) um .mfa
 * referencia, combinando:
 *   1. varredura direta no arquivo bruto (nomes que aparecem sem compressão)
 *   2. varredura dentro de streams zlib recuperados do arquivo (ver
 *      [MfaChunkReader])
 *
 * Ver o comentário em [MfaChunkReader] sobre os limites dessa abordagem
 * heurística.
 */
object ExtensionDetector {

    fun detect(mfaBytes: ByteArray): ExtensionDetectionResult {
        val found = linkedSetOf<String>()
        found += MfxNameScanner.scan(mfaBytes)

        val streams = MfaChunkReader.extractDecompressedStreams(mfaBytes)
        streams.forEach { found += MfxNameScanner.scan(it) }

        return ExtensionDetectionResult(
            detectedNames = found,
            fileSizeBytes = mfaBytes.size,
            compressedStreamsFound = streams.size
        )
    }
}
