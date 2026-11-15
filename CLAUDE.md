# Corrida Particular — app Android

App para motorista particular: taxímetro por GPS (roda em segundo plano), orçamento com trânsito (TomTom), agenda, clientes, recibo por WhatsApp (texto/PDF) e backup.
Dono: Roberto. Repositório: github.com/robertobegood-jpg/Corrida-Particular-app-Android (público, GPL-3.0).

## Como trabalhar comigo
- Responda e escreva tudo em **português do Brasil** (código pode ter nomes em português, como o resto do projeto).
- **Antes de começar, rode `git pull`**: a cópia do PC pode estar atrás do GitHub.
- **Teste antes de entregar.** Compile (`./gradlew assembleDebug`) e corrija todos os erros antes de dizer que terminou. Não deixe o Roberto achar os erros.
- Explique o que mudou em linguagem simples, sem jargão.
- Peça confirmação antes de: apagar arquivos, mudar o `applicationId`, mexer na assinatura ou dar `git push`.

## Stack
- Kotlin + Jetpack Compose (Material 3), Gradle Kotlin DSL, JDK 17
- `applicationId` / `namespace`: `com.corridaparticular.app` — minSdk 26, target/compileSdk 35
- Pacotes: `agenda`, `data` (Modelos.kt, Repo.kt), `net` (TomTom), `share` (WhatsApp/PDF), `taximetro`, `ui`, `util`
- Rotas e trânsito: API da TomTom (a chave é digitada pelo usuário no app, nunca fica no código)

## Comandos
- Compilar debug: `./gradlew assembleDebug` → `app/build/outputs/apk/debug/app-debug.apk`
- Release assinado: `./gradlew assembleRelease` (precisa da keystore local)
- Windows: use `gradlew.bat` no lugar de `./gradlew`

## Publicação
- GitHub Actions (`.github/workflows/`) gera o APK a cada push na `main`; tags `v*` publicam Release.
- Ao lançar versão: aumente `versionCode` e `versionName` em `app/build.gradle.kts`.
- Secrets de assinatura ficam no GitHub (KEYSTORE_BASE64, KEYSTORE_PASSWORD). A mesma keystore serve para todos os apps do Roberto.

## Regras importantes
- **NUNCA** commitar `*.jks`, `*.keystore`, `keystore.properties`, `app/assinatura/` ou `local.properties`.
- Visual no **design system Oficina** (mesmo dos outros apps do Roberto), com toque de **amarelo táxi** no valor do taxímetro e no ícone.
- Manter o botão "cafezinho" (doação via Pix ao desenvolvedor).
- Espera estilo Uber: minutos grátis + valor por minuto.
- O taxímetro precisa continuar funcionando com a tela bloqueada e em outro app (serviço em primeiro plano + notificação).
