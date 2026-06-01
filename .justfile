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

# Lance l'application Spring Boot en mode CLI
run:
    mvn spring-boot:run

# Lance l'application avec un profil spécifique (ex: just run-with prod)
run-with profile:
    mvn spring-boot:run -Dspring-boot.run.profiles={{profile}}

# Lance l'application en mode debug (port 5005)
debug:
    mvn spring-boot:run -Dspring-boot.run.jvmArguments="-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:5005"

# --- Database & Tools ---

# Ouvre la console H2 (URL par défaut configurée dans application.properties)
h2:
    @echo "Ouvrez votre navigateur à : http://localhost:8080/h2-console"
    @echo "JDBC URL: jdbc:h2:mem:testdb"
    @echo "Username: sa"
    @echo "Password: (vide)"

# Exécute les tests unitaires
test:
    mvn test

# --- Info ---

# Affiche la version de Java et de Maven
info:
    @java -version
    @mvn -v

# Liste toutes les commandes disponibles
help:
    @just --list

default:
    @just help