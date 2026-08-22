package com.cyankstudios.mfacompiler.parser

import java.io.ByteArrayOutputStream
import java.util.zip.Inflater

/**
 * MFA/CCN (Clickteam Fusion) é um formato baseado em blocos ("chunks"), com
 * várias seções comprimidas individualmente em zlib/deflate. Como a
 * Clickteam não documenta publicamente o mapa de chunk IDs do container,
 * a estratégia usada aqui é: procurar assinaturas de stream zlib
 * (byte 0x78 + segundo byte típico de nível de compressão) em qualquer
 * offset do arquivo, e tentar inflar a partir dali. Isso recupera a maior
 * parte do conteúdo comprimido "às cegas", sem depender de acertar o
 * layout exato do container — falsos positivos (um 0x78 solto que não é
 * início de stream) simplesmente falham ao inflar e são descartados.
 *
 * Isso é suficiente pro objetivo atual (achar nomes de extensão dentro de
 * seções comprimidas), mas não substitui um parser completo de objetos —
 * esse é o passo seguinte do roadmap.
 */
object MfaChunkReader {

    // Segundo byte típico de um cabeçalho zlib válido (nível de compressão).
    // Comparado como Int (0-255) em vez de Byte pra evitar o erro clássico
    // de "literal fora do intervalo de Byte" com valores >= 128 (0x9C, 0xDA).
    private val ZLIB_SECOND_BYTE_CANDIDATES = intArrayOf(0x01, 0x5E, 0x9C, 0xDA)
    private const val MAX_STREAM_BYTES = 32 * 1024 * 1024 // limite de segurança por stream

    fun extractDecompressedStreams(bytes: ByteArray): List<ByteArray> {
        val streams = mutableListOf<ByteArray>()
        var offset = 0
        while (offset < bytes.size - 1) {
            val first = bytes[offset]
            val secondUnsigned = bytes[offset + 1].toInt() and 0xFF
            if (first == 0x78.toByte() && ZLIB_SECOND_BYTE_CANDIDATES.contains(secondUnsigned)) {
                val inflated = tryInflate(bytes, offset)
                if (inflated != null && inflated.isNotEmpty()) {
                    streams += inflated
                }
            }
            offset++
        }
        return streams
    }

    private fun tryInflate(bytes: ByteArray, offset: Int): ByteArray? {
        val inflater = Inflater()
        return try {
            inflater.setInput(bytes, offset, bytes.size - offset)
            val out = ByteArrayOutputStream()
            val buf = ByteArray(8192)
            while (!inflater.finished()) {
                val n = inflater.inflate(buf)
                if (n == 0 && (inflater.needsInput() || inflater.needsDictionary())) break
                out.write(buf, 0, n)
                if (out.size() > MAX_STREAM_BYTES) break
            }
            if (out.size() > 0) out.toByteArray() else null
        } catch (e: Exception) {
            null
        } finally {
            inflater.end()
        }
    }
}
