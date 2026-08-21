# MFA Compiler (Cyank Studios)

Skeleton do app Android que vai decompilar/recompilar arquivos `.mfa`
(Clickteam Fusion 2.5) — incluindo extensões `.mfx` anexadas — para C++.

Esta etapa entrega **apenas a estrutura do app + build automático**. O
parser de `.mfa` e o gerador de código C++ ainda não existem — ver
`app/src/main/java/.../parser/CompilerPipeline.kt`, que documenta o que
cada próxima etapa precisa fazer.

## O que já funciona

- Tela única: escolher um `.mfa` → o app **detecta sozinho** quais
  extensões `.mfx` ele referencia (ver
  `parser/ExtensionDetector.kt`) → você anexa só as que faltam →
  botão "Compilar" (hoje o parser em si ainda é um stub, ver abaixo).

### Como funciona a auto-detecção

Não existe documentação pública do layout binário do `.mfa`, então a
detecção usa duas técnicas combinadas, sem depender de acertar o mapa
exato de chunks:

1. `MfxNameScanner` — varre o arquivo procurando texto que termine em
   `.mfx`/`.mfxc`/`.mfxu`, tanto em ASCII quanto em UTF-16LE (o Fusion
   guarda várias strings como "wide strings" no padrão Windows).
2. `MfaChunkReader` — como parte dos dados vem comprimida em zlib, ele
   procura assinaturas de stream zlib em qualquer offset do arquivo,
   tenta inflar a partir dali, e manda o resultado pro scanner acima
   também. Falsos positivos (um byte `0x78` solto) simplesmente falham
   ao inflar e são ignorados.

Isso é heurístico — funciona bem pra achar os nomes, mas não é (ainda)
um parser completo da estrutura de objetos. Vale testar contra o
`leeadventures.mfa` real do projeto SiteWright pra calibrar.
- Workflow do GitHub Actions (`.github/workflows/build-apk.yml`) que:
  - builda a APK debug em todo push/PR para `main`;
  - deixa a APK disponível como *artifact* do workflow (baixável direto
    pelo navegador/celular, sem precisar de PC);
  - em uma tag `v*` (ex: `v0.1.0`), também builda a release (não
    assinada) e cria um GitHub Release já anexando as APKs.

## Como gerar a APK sem PC

1. Suba esta pasta como um repositório no GitHub (pelo app do GitHub,
   pelo `git` no Termux, ou por upload direto pela interface web).
2. Vá em **Actions** → o workflow "Build APK" roda sozinho a cada push.
   Se quiser forçar manualmente, use o botão "Run workflow"
   (`workflow_dispatch`).
3. Quando terminar, abra o run finalizado → **Artifacts** →
   `mfa-compiler-debug-apk` → baixe o `.apk` e instale.
4. Para gerar um Release com o arquivo já anexado, crie e envie uma tag:
   `git tag v0.1.0 && git push origin v0.1.0`.

> A build de *release* sai sem assinatura própria (sem keystore
> configurado). Para instalar no dia a dia, use a APK *debug*, que já
> vem assinada automaticamente com a chave de debug do Android.

## Roadmap (próximas etapas, cada uma isolada)

- [x] **Auto-detecção de extensões necessárias** — feito (ver acima).
- [ ] **Parser MFA → estrutura intermediária** — ler o binário do `.mfa`
  e montar frames/objetos/eventos em memória, com base na abordagem do
  decompilador NebulaFD já usado no `sitewright-game-engine`.
- [ ] **Extrator/decompilador de extensões (`.mfx`)** — reaproveitar o
  extrator testado com `360Movement.mfx` para gerar um manifesto de
  ações/condições/expressões, e um stub `.cpp`/`.h` por extensão.
- [ ] **Codegen C++ genérico** — traduzir a estrutura intermediária para
  C++ portável (lógica pura de jogo, sem dependência de plataforma).
- [ ] **Alvo libxenon (Xbox 360 homebrew)** — camada de plataforma opcional
  usando o SDK aberto libxenon (JTAG/RGH), separada do codegen
  genérico. *Não* usa e não incorpora o XDK oficial da Microsoft.
