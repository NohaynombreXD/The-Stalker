# The Stalker — Forge (Java)

Port a **Minecraft Java + Forge** del addon Bedrock **The Stalker v0.9.57**.

| Campo | Valor |
|--------|--------|
| Minecraft | **26.1.2** |
| Forge | **64.1.8** |
| Mod ID | `thestalker` |
| Versión del mod | **0.1.0** (fase 1) |

## Qué trae esta fase (0.1.0)

- **Ojo del Observador** (`observer_eye`)
  - Dentro de casa → escena **NO SALGAS** + Stalker con cuernos en ventana
  - Afuera → evento de distancia (contador desde 500)
- **Stalker** (caza) y **Stalker con cuernos** (ventana / susto)
- Mensajes en español/inglés
- Detección de techo (incluye losas/escaleras)

Aún **no** portado: corridor, gema (eventos), antorchas, tree stalker, 4 días, cama, música, modelos 3D del Bedrock.

El `.jar` va en la carpeta `mods` del cliente con **Forge 64.1.8** para **MC 26.1.2**.

> Si Gradle falla por paquetes renombrados en 26.x, abre el MDK oficial de 26.1.2 y mueve estas clases ahí; la lógica del Stalker es la misma.

## Cómo probar

1. Mundo con trucos.
2. `/give @s thestalker:observer_eye`
3. **Dentro de una casa** → usa el ojo → golpes + NO SALGAS.
4. Si sales durante la cuenta → “Hola… / Corre” y caza.
5. **Afuera** → contador de distancia.

## Créditos

- Diseño: **Taphmilanesa812**
- Bedrock: Grok, Claude, ChatGPT, Meta AI
- Port Forge 0.1.0 (MC 26.1.2): Grok
