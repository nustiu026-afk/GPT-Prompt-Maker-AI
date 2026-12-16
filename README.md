# GPT Prompt Maker AI

Aplicație Android Kotlin + Jetpack Compose pentru generarea de prompturi în română cu Gemini.

## Configurare
1. Creează o cheie API în Google AI Studio.
2. Instalează APK-ul și introdu cheia în aplicație.
3. Apasă „Salvează cheia”, scrie ce prompt dorești și apasă „Cercetează și generează prompt”.

Cheia este păstrată local, criptată cu Android Keystore. Nu o publica în repository. Pentru distribuție publică este recomandat un server intermediar, deoarece cheile folosite de aplicațiile client pot fi extrase de pe dispozitive compromise.

## Funcții
- Generare de prompturi structurate.
- Google Search grounding prin Gemini, cu afișarea surselor returnate.
- Build automat APK prin GitHub Actions.

## Build
La fiecare push pe `main`, GitHub Actions construiește APK-ul. Deschide Actions și descarcă artefactul `GPT-Prompt-Maker-AI-debug` din rularea reușită.

## Limitări
Această versiune nu descarcă fișiere externe și nu accesează rețele private sau conținut ilegal. Verifică sursele înainte de a te baza pe ele.
