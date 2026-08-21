package com.cyankstudios.mfacompiler

import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.cyankstudios.mfacompiler.databinding.ActivityMainBinding
import com.cyankstudios.mfacompiler.parser.CompilerPipeline
import com.cyankstudios.mfacompiler.parser.ExtensionDetectionResult

/**
 * Tela única: escolher um .mfa (o app detecta sozinho quais extensões .mfx
 * ele precisa), anexar os arquivos de extensão correspondentes, e compilar
 * (CompilerPipeline ainda é um stub além da detecção — ver roadmap).
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var pipeline: CompilerPipeline

    private var mfaUri: Uri? = null
    private var extensionUris: List<Uri> = emptyList()
    private var lastDetection: ExtensionDetectionResult? = null

    private val pickMfaLauncher =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                persistPermission(uri)
                mfaUri = uri
                binding.mfaStatusText.text = uri.displayName()
                binding.pickExtensionsButton.isEnabled = true
                extensionUris = emptyList()
                binding.extensionsStatusText.text = getString(R.string.no_extensions_selected)
                runDetection(uri)
            }
        }

    private val pickExtensionsLauncher =
        registerForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
            if (uris.isNotEmpty()) {
                uris.forEach { persistPermission(it) }
                extensionUris = uris
                updateExtensionsStatus()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        pipeline = CompilerPipeline(contentResolver)

        binding.pickMfaButton.setOnClickListener {
            pickMfaLauncher.launch(arrayOf("*/*"))
        }
        binding.pickExtensionsButton.setOnClickListener {
            pickExtensionsLauncher.launch(arrayOf("*/*"))
        }
        binding.compileButton.setOnClickListener {
            runCompile()
        }
    }

    private fun persistPermission(uri: Uri) {
        contentResolver.takePersistableUriPermission(
            uri,
            android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
        )
    }

    private fun runDetection(uri: Uri) {
        binding.detectedExtensionsTitle.visibility = View.VISIBLE
        binding.detectedExtensionsText.text = "Analisando .mfa…"
        binding.compileButton.isEnabled = false

        Thread {
            val result = try {
                pipeline.detectRequiredExtensions(uri)
            } catch (e: Exception) {
                null
            }
            runOnUiThread {
                lastDetection = result
                if (result == null) {
                    binding.detectedExtensionsText.text =
                        "Não foi possível ler o arquivo selecionado."
                } else if (result.detectedNames.isEmpty()) {
                    binding.detectedExtensionsText.text =
                        "Nenhuma referência de extensão encontrada " +
                            "(${result.fileSizeBytes} bytes, " +
                            "${result.compressedStreamsFound} streams comprimidos)."
                } else {
                    binding.detectedExtensionsText.text = result.detectedNames.joinToString("\n") { "• $it" }
                }
                binding.compileButton.isEnabled = true
                updateExtensionsStatus()
            }
        }.start()
    }

    private fun updateExtensionsStatus() {
        val detected = lastDetection?.detectedNames.orEmpty()
        val attachedNames = extensionUris.map { it.displayName().lowercase() }.toSet()

        if (detected.isEmpty()) {
            binding.extensionsStatusText.text =
                if (extensionUris.isEmpty()) getString(R.string.no_extensions_selected)
                else "Anexadas: ${attachedNames.joinToString(", ")}"
            return
        }

        val missing = detected.filter { name ->
            attachedNames.none { attached -> attached.contains(name.lowercase()) || name.lowercase().contains(attached) }
        }

        val sb = StringBuilder()
        sb.append("Anexadas: ${if (attachedNames.isEmpty()) "nenhuma" else attachedNames.joinToString(", ")}\n")
        sb.append(
            if (missing.isEmpty()) "Todas as extensões detectadas foram anexadas."
            else "Faltando: ${missing.joinToString(", ")}"
        )
        binding.extensionsStatusText.text = sb.toString()
    }

    private fun runCompile() {
        val mfa = mfaUri ?: return
        val result = pipeline.compile(mfa, extensionUris, lastDetection)
        binding.logText.text = result.log.joinToString("\n")
    }

    private fun Uri.displayName(): String =
        this.lastPathSegment?.substringAfterLast('/') ?: this.toString()
}
