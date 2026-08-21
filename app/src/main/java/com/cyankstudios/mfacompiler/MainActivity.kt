package com.cyankstudios.mfacompiler

import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import com.cyankstudios.mfacompiler.codegen.CppGenerator
import com.cyankstudios.mfacompiler.codegen.CppTarget
import com.cyankstudios.mfacompiler.databinding.ActivityMainBinding
import com.cyankstudios.mfacompiler.mfa.ExtensionManifest
import com.cyankstudios.mfacompiler.mfa.ExtensionParser
import com.cyankstudios.mfacompiler.mfa.MfaParser
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private var mfaUri: Uri? = null
    private val extensionUris = mutableListOf<Uri>()
    private var outputZip: File? = null

    private val pickMfa = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            mfaUri = uri
            binding.txtMfaPath.text = uri.lastPathSegment ?: uri.toString()
        }
    }

    private val pickExtensions = registerForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
        extensionUris.addAll(uris)
        binding.txtExtCount.text = "${extensionUris.size} extensões adicionadas"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnPickMfa.setOnClickListener { pickMfa.launch("*/*") }
        binding.btnPickExtensions.setOnClickListener { pickExtensions.launch("*/*") }
        binding.btnCompile.setOnClickListener { runCompile() }
        binding.btnShareOutput.setOnClickListener { shareOutput() }
    }

    private fun log(msg: String) {
        binding.txtLog.append("\n$msg")
    }

    private fun runCompile() {
        val mfa = mfaUri
        if (mfa == null) {
            Toast.makeText(this, "Selecione um arquivo .mfa primeiro", Toast.LENGTH_SHORT).show()
            return
        }

        binding.txtLog.text = "Iniciando compilação..."
        try {
            // 1. Parse do .mfa
            val project = contentResolver.openInputStream(mfa)?.use { stream ->
                MfaParser().parse(stream, mfa.lastPathSegment ?: "projeto.mfa")
            } ?: throw IllegalStateException("Não foi possível abrir o .mfa")
            log("MFA lido: ${project.name} (${project.rawSizeBytes} bytes)")

            // 2. Parse das extensões
            val manifests = mutableListOf<ExtensionManifest>()
            for (uri in extensionUris) {
                contentResolver.openInputStream(uri)?.use { stream ->
                    val manifest = ExtensionParser().parse(stream, uri.lastPathSegment ?: "ext.mfx")
                    manifests.add(manifest)
                    log("Extensão processada: ${manifest.extensionName}")
                }
            }

            // 3. Geração do C++ (alvo libxenon por padrão)
            val outDir = File(cacheDir, "mfa_output/${project.name}")
            outDir.deleteRecursively()
            CppGenerator(CppTarget.LIBXENON).generate(project, manifests, outDir)
            log("Código C++ gerado em: ${outDir.path}")

            // 4. Empacota em .zip pra exportar
            val zipFile = File(cacheDir, "mfa_output/${project.name}.zip")
            zipDirectory(outDir, zipFile)
            outputZip = zipFile
            binding.btnShareOutput.isEnabled = true
            log("Pronto! Toque em 'Exportar' para compartilhar o projeto C++.")

        } catch (e: Exception) {
            log("Erro: ${e.message}")
        }
    }

    private fun zipDirectory(sourceDir: File, zipFile: File) {
        zipFile.parentFile?.mkdirs()
        ZipOutputStream(zipFile.outputStream()).use { zos ->
            sourceDir.walkTopDown().filter { it.isFile }.forEach { file ->
                val entryName = file.relativeTo(sourceDir).path
                zos.putNextEntry(ZipEntry(entryName))
                file.inputStream().use { it.copyTo(zos) }
                zos.closeEntry()
            }
        }
    }

    private fun shareOutput() {
        val zip = outputZip ?: return
        val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", zip)
        val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
            type = "application/zip"
            putExtra(android.content.Intent.EXTRA_STREAM, uri)
            addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(android.content.Intent.createChooser(intent, "Exportar projeto C++"))
    }
}
