# CraftView Desktop Control Centre

UI-only JavaFX implementation of the CraftView Advanced AI Surveillance System desktop control centre,
styled with AtlantaFX and aligned with the local `design` specification.

The responsive light interface follows application-shell and component patterns researched from
[KickstartFX](https://github.com/xpipe-io/kickstartfx). KickstartFX itself is an application template
for JDK 25+ rather than a published library, so this Java 21 project does not copy or depend on its
GPL-licensed source.

## Requirements

- JDK 21 or newer
- Maven 3.9+

## Run

```shell
mvn clean javafx:run
```

All displayed data and actions are presentation-only. The project intentionally contains no RTSP,
ONVIF, AI, persistence, evidence, notification, authentication, or other backend implementation.
