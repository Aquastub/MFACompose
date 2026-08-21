package com.cyankstudios.mfacompiler.codegen

import com.cyankstudios.mfacompiler.mfa.ExtensionManifest
import com.cyankstudios.mfacompiler.mfa.MfaProject
import java.io.File

enum class CppTarget {
    GENERIC,   // portável, compila em qualquer toolchain C++
    LIBXENON   // Xbox 360 homebrew (devkitPPC + libxenon, open source)
}

/**
 * Gera um projeto C++ a partir da representação intermediária do MFA.
 *
 * TODO (próxima etapa): gerar código real de main loop, objetos e
 * eventos a partir de MfaProject; para LIBXENON, gerar também o
 * Makefile do devkitPPC.
 */
class CppGenerator(private val target: CppTarget) {

    fun generate(project: MfaProject, extensions: List<ExtensionManifest>, outputDir: File) {
        outputDir.mkdirs()

        File(outputDir, "main.cpp").writeText(
            buildString {
                appendLine("// Gerado por MFA Compiler — alvo: $target")
                appendLine("// Projeto de origem: ${project.name}.mfa")
                appendLine("// (código real do main loop entra na próxima etapa do compilador)")
                appendLine()
                appendLine("int main() {")
                appendLine("    // TODO: inicializar engine e rodar o primeiro frame")
                appendLine("    return 0;")
                appendLine("}")
            }
        )

        for (ext in extensions) {
            File(outputDir, "ext_${ext.extensionName}.h").writeText(
                buildString {
                    appendLine("// Stub gerado para a extensão: ${ext.fileName}")
                    appendLine("// Actions/Conditions/Expressions reais entram na próxima etapa.")
                }
            )
        }

        if (target == CppTarget.LIBXENON) {
            File(outputDir, "Makefile").writeText(
                buildString {
                    appendLine("# Makefile placeholder para devkitPPC + libxenon")
                    appendLine("# Preencher na etapa do gerador de código (libxenon)")
                }
            )
        }
    }
}
