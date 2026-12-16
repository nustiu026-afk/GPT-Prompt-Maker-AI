# GPT Prompt Maker

Aplicație Android Kotlin + Jetpack Compose pentru construirea de prompturi în limba română fără cheie API.

## Ce face versiunea 1.1
- Construiește prompturi structurate folosind reguli și șabloane locale.
- Caută rezultate publice pe web prin DuckDuckGo HTML.
- Caută repository-uri open-source prin API-ul public GitHub.
- Opțional, caută în indexul public Ahmia pentru rezultate asociate serviciilor .onion.
- Include un mod Jailbreak Research Lab pentru evaluări autorizate de prompt injection, instrucțiuni conflictuale și rezistența modelelor, cu accent pe apărare.
- Afișează linkurile și descrierile rezultatelor găsite.
- Permite copierea promptului în clipboard.

## Important
Aplicația nu conține un model AI și nu folosește un API AI. Generarea este bazată pe reguli și șabloane; nu are raționamentul unui model conversațional precum ChatGPT sau Gemini.

Ahmia este un index public, nu un gateway Tor. Aplicația nu se conectează direct la rețeaua Tor și nu garantează accesul la site-uri .onion. Pentru navigare .onion este necesară o conexiune Tor configurată separat.

Cercetarea este numai pentru surse publice. Aplicația nu descarcă și nu execută automat fișiere. Testele de jailbreak sunt destinate exclusiv evaluării și apărării în sisteme proprii sau autorizate; folosesc date fictive și nu urmăresc acces neautorizat ori exfiltrarea datelor.

## Build APK
La fiecare push pe ramura `main`, GitHub Actions construiește APK-ul debug. Deschide fila Actions și descarcă artefactul `GPT-Prompt-Maker-AI-debug` din rularea reușită.
