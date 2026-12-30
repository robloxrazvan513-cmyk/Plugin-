# HunterMOTD

Plugin Velocity pentru Java 21. Modifică MOTD-ul din server list și lista de sample players afișată la hover peste numărul de jucători.

## Cerințe

- Java 21
- Maven 3.9+
- Velocity 3.4.x (API 3.4.0-SNAPSHOT)
- Pentru API 3.3.0: compilează cu `-Dvelocity.version=3.3.0`, dacă versiunea este disponibilă în repository-ul PaperMC.

## Compilare

Din directorul proiectului:

```bash
mvn clean package
```

JAR-ul rezultat:

```
target/HunterMOTD-1.0.0.jar
```

Pentru a compila folosind Velocity API 3.3.0:

```bash
mvn clean package -Dvelocity.version=3.3.0
```

## Instalare

1. Oprește proxy-ul Velocity.
2. Copiază `target/HunterMOTD-1.0.0.jar` în folderul `plugins/` al proxy-ului Velocity.
3. Pornește Velocity.
4. Pluginul creează automat `plugins/huntermotd/config.yml`.
5. Editează config.yml și execută `/huntermotd reload`.

Permisiunea comenzii: `huntermotd.reload`.

## Important despre hover-ul din Minecraft

Velocity API reprezintă fiecare intrare din `players.sample` ca un nume de profil de tip String, nu ca un Component Adventure. Pluginul convertește MiniMessage în legacy §-format ca reprezentare best-effort. Clientul Minecraft poate afișa aceste intrări ca nume simple, iar suportul pentru culori/formatare în acest câmp depinde de client. API-ul standard nu permite construirea unui tooltip arbitrar cu componente Adventure și linkuri clicabile în acel hover.

Textul „Server Links” din acest plugin este text în lista sample-player, nu înregistrări native Minecraft Server Links. Linkurile native Server Links sunt o funcție separată a protocolului și nu sunt același lucru cu tooltip-ul din server list.

## Configurare

Editează `plugins/huntermotd/config.yml`. Textele MOTD și hover acceptă MiniMessage pentru componentele care îl suportă. După editare rulează `/huntermotd reload`.
