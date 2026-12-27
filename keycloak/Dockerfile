# Immagine nexus-keycloak: Keycloak ufficiale (ultima versione, EN-6) con il tema di accesso "nexus", l'elenco delle
# password comuni (EN-7) e l'estensione con reCAPTCHA (US-1316).
FROM quay.io/keycloak/keycloak:26.8.4 AS keycloak

# US-1316: l'estensione si compila contro i jar di questa stessa immagine, senza scaricare Keycloak da Maven Central.
# Keycloak gira su Java 21: il codice si compila per Java 21. Le prove unitarie le fa la CI (job «Tema di Keycloak»).
FROM eclipse-temurin:25.0.5.1_2-jdk-alpine AS extension
COPY --from=keycloak /opt/keycloak/lib/lib/ /keycloak-lib/
COPY extension/src/main/ /src/
RUN javac --release 21 -proc:none -encoding UTF-8 -cp '/keycloak-lib/main/*:/keycloak-lib/boot/*' -d /classes \
        $(find /src/java -name '*.java') \
    && cp -R /src/resources/. /classes/ \
    && jar --create --file /nexus-keycloak-extension.jar -C /classes .

FROM keycloak
LABEL org.opencontainers.image.source="https://github.com/maubernardi/nexus" \
      org.opencontainers.image.title="nexus-keycloak" \
      org.opencontainers.image.description="NEXUS — Keycloak con il tema di accesso"
COPY themes/nexus /opt/keycloak/themes/nexus
# EN-7: password comuni rifiutate dalla policy passwordBlacklist(nexus-common-passwords.txt)
# (tools/keycloak/update-password-blacklist.sh)
COPY password-blacklists/nexus-common-passwords.txt /opt/keycloak/data/password-blacklists/nexus-common-passwords.txt
# Email di sicurezza (US-1308): l'ascoltatore "email" degli eventi, attivo nel realm, scrive all'utente solo quando cambia
# la password; senza questo filtro scriverebbe anche a ogni password sbagliata.
ENV KC_SPI_EVENTS_LISTENER__EMAIL__INCLUDE_EVENTS=UPDATE_CREDENTIAL
# US-1316: reCAPTCHA sulla pagina di accesso e su «Password dimenticata»; spento senza NEXUS_RECAPTCHA_SITE_KEY e
# NEXUS_RECAPTCHA_SECRET_KEY
COPY --from=extension /nexus-keycloak-extension.jar /opt/keycloak/providers/nexus-keycloak-extension.jar
