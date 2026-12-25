# The Stalker — Forge 1.20.1 (47.4.10)

Port del addon Bedrock **v0.9.57** + crossover con **Peppa Maldita** y **Bluey Maldita**.

## Requisitos
- Minecraft **1.20.1**
- Forge **47.4.10**
- Java **17**
- (Opcional) mods Peppa Maldita / Bluey Maldita Cap.1 en la misma carpeta `mods`

## Qué incluye (v0.2.0)
- Entidades: `stalker`, `stalker_horned`, `tree_stalker`, `stalker_2d`
- Sonidos: `voice_hola`, `voice_corre`, ambient, footsteps
- Evento **NO SALGAS 10s** (ventana + horned)
- **Crossover**: si Peppa/Bluey están cargados, aparecen rodeando el refugio durante los 10s y se retiran juntas al llegar a 0 (o si sales)
- **EyesLayer** emisiva en stalker / horned / tree_stalker (para Hysteria Shaders)

## Compilar
```bash
# Con MDK Forge 1.20.1-47.4.10, o desde esta carpeta si tienes gradlew del MDK:
./gradlew build
```
Jar → `build/libs/thestalker-0.2.0-1.20.1.jar` → carpeta `mods`.

## Probar
```
/give @s thestalker:observer_eye
```
Dentro de casa → NO SALGAS. Afuera → contador de distancia.

## IDs de crossover
Si Peppa/Bluey no spawnean, abre `CrossoverCompat.java` y añade el entity id real de tu jar en `CANDIDATES_PEPPA` / `CANDIDATES_BLUEY`.

## Ojos brillantes
Sustituye:
- `textures/entity/thestalker_main_eyes.png`
- `textures/entity/thestalker_horned_eyes.png`
- `textures/entity/tree_stalker_eyes.png`

por mapas de ojos (blanco sobre negro/transparente) para máximo efecto con shaders.

## GitHub (CI)

Al subir el repo a GitHub:

1. **Actions → Build The Stalker** compila solo (push / PR / manual).
2. El **.jar** queda en *Artifacts* del workflow (descarga sin compilar en tu PC).
3. Tag `v0.2.0` → workflow **Release** publica el jar en Releases.

```bash
git init
git add .
git commit -m "The Stalker Forge 0.2.0 (1.20.1)"
git branch -M main
git remote add origin https://github.com/TU_USUARIO/the-stalker.git
git push -u origin main
```
