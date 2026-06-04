# .justfile

# Variables globales (optionnel, peut être surchargé par les commandes)
set shell := ["bash", "-c"]

# --- Build & Clean ---

# Nettoie le projet Maven
clean:
    mvn clean

# Compile et package le projet (crée le .jar)
build:
    just clean
    mvn package -DskipTests

# Compile sans package (plus rapide pour le dev)
compile:
    mvn compile

# --- Run ---

docker-restart:
    @just docker-stop
    @just docker-start

docker-start:
    docker compose up --detach

docker-stop:
    docker compose down --volumes

docker-status:
    docker compose ps

# Lance l'application Spring Boot en mode CLI
run:
    mvn spring-boot:run

# Lance l'application avec un profil spécifique (ex: just run-with prod)
run-with profile:
    mvn spring-boot:run -Dspring-boot.run.profiles={{ profile }}

# Lance l'application en mode debug (port 5005)
debug:
    mvn spring-boot:run -Dspring-boot.run.jvmArguments="-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:5005"


# --- Info ---

# Affiche la version de Java et de Maven
info:
    @java -version
    @mvn -v

# Liste toutes les commandes disponibles
help:
    @just --list

