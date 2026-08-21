# MFA Compiler

App Android que decompila arquivos `.mfa` (Clickteam Fusion 2.5) e recompila
para C++ — alvo padrão: **libxenon** (Xbox 360 homebrew, open source).

## Status atual (esqueleto)

- [x] App Android: seleciona `.mfa` + extensões `.mfx`, roda o pipeline, exporta `.zip`
- [x] Workflow do GitHub Actions: builda a APK sem precisar de PC
- [ ] Parser real do formato `.mfa` (`MfaParser.kt` — hoje é placeholder)
- [ ] Extrator real de extensões `.mfx` (`ExtensionParser.kt` — hoje é placeholder)
- [ ] Codegen C++ real (`CppGenerator.kt` — hoje só gera stubs)

## Como gerar a APK sem PC

1. Suba esta pasta para um repositório no GitHub (pelo próprio app do GitHub
   no celular, ou pela interface web — dá pra fazer upload de arquivos direto
   pelo navegador do Android).
2. Vá em **Actions** → workflow **Build APK** → **Run workflow** (ou apenas
   dê push na branch `main`, o workflow roda sozinho).
3. Quando terminar, abra a execução do workflow e baixe o artifact
   `MFACompiler-debug-apk` — é a APK, direto do celular.

## Estrutura

```
app/src/main/java/com/cyankstudios/mfacompiler/
  MainActivity.kt              — UI e orquestração do pipeline
  mfa/MfaParser.kt             — parser do .mfa (placeholder)
  mfa/ExtensionParser.kt       — decompilador de .mfx (placeholder)
  codegen/CppGenerator.kt      — gerador de C++ (placeholder, alvo libxenon/genérico)
.github/workflows/build-apk.yml — build automático da APK
```

## Nota sobre Xbox 360

Este projeto usa **libxenon** (SDK homebrew open source / GPL, engenharia
reversa independente), não o XDK oficial da Microsoft — que é proprietário
e não é usado nem referenciado aqui. Compilar o C++ gerado com o toolchain
libxenon (devkitPPC) requer um console em modo homebrew (JTAG/RGH).
