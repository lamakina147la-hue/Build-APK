# IPTV Player (esqueleto)

Player de listas M3U para Android e Android TV. O app não traz conteúdo:
o usuário informa a própria lista (URL ou arquivo).

## Recursos desta versão
- Importar M3U por URL ou arquivo (SAF), com parser em streaming
- Classificação automática: ao vivo, filmes e séries
- Busca e filtro por tipo (Room)
- Player Media3/ExoPlayer (HLS, DASH, TS, MP4, MKV)
- Navegação por D-Pad (Android TV)

## Compilar o APK
**GitHub Actions:** suba este projeto para um repositório, abra a aba *Actions*,
execute *Build APK* (ou faça push na branch main) e baixe o artefato `app-debug-apk`.

**Android Studio:** abra a pasta e use Build > Build APK(s).

**Linha de comando (com Gradle 8.7 e Android SDK 34):** `gradle assembleDebug`
