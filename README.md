# Ingegneria del Software UNISA DIEM a.a 2026/2027
**Corso di Laurea in Ingegneria Informatica**  
Gruppo 11 - Membri:
* Annecchiarico Francesco 0612710933 
* Bonito Francesco 0612710265
* Bruno Alessio 0612710203
* Centore Sebastiano 0612710202
---
GitHub repository pubblicata il 13 dicembre 2026
NB: per compilare il progetto tramite maven inserire un file con le credenziali nel formato richiesto nella cartella: 
---
### Descrizione

Applicazione desktop per la prenotazione delle aule universitarie. Un operatore autenticato può gestire aule, docenti e prenotazioni (anche ricorrenti), cercare le aule disponibili in una fascia oraria e consultare l'elenco delle prenotazioni.

### Tecnologie
`Java 8 (JDK 1.8) e JavaFX 8`
`Apache Maven` (sviluppo con `NetBeans 12.4`)
`PostgreSQL` (database ospitato su Neon) tramite JDBC
`password4j` (Argon2) per la cifratura delle password
`Doxygen` per la documentazione del codice

## Credenziali del database

**NB:** per compilare il progetto tramite Maven inserire un file con le credenziali nel formato richiesto nella cartella:

```
src/main/java/it/unisa/diem/softeng/gruppo11/database/credenziali.csv
```

Il file è un CSV su un'unica riga, con i tre valori separati da punto e virgola, nell'ordine **URL;utente;password**:

```
jdbc:postgresql://HOST.neon.tech/neondb?sslmode=require;NOME_PROGETTO_NEON;PASSWORD
```

## Compilazione ed esecuzione

1. Imposta `JAVA_HOME` sul JDK 8 (esempio per macOS) e verifica la versione:

```
export JAVA_HOME=/Library/Java/JavaVirtualMachines/jdk-1.8.jdk/Contents/Home
mvn -v
```

`mvn -v` deve mostrare Java 1.8.

2. Inserisci il file delle credenziali (sezione precedente).

3. Posizionati nella cartella che contiene il `pom.xml` ed esegui:

```
mvn clean install
mvn compile exec:java
```

`install` compila ed esegue i test, `exec:java` avvia l'applicazione.

## Documentazione

* Software Design Document (SDD)
* Documentazione del codice generata con Doxygen
