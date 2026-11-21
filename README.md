# IDS-Progetto-Gruppo24
Applicazione per la prenotazione di aule universitarie, sviluppata per il corso di Ingegneria del Software. 

## Gruppo 24
 --------------------  ---------------------
|        NOME        | |       RUOLO       |
|--------------------| |-------------------|
|  ANIELLO TROCCHIA  | |     PORTAVOCE     |
|  ANTONIO LUMINELLI | |       MEMBRO      |
|  GIANLUCA MEO      | |       MEMBRO      |
|  MICHELE VECCHIONE | |       MEMBRO      |
---------------------  ---------------------

## Descrizione del progetto
L'applicazione gestisce docenti, aule e relative prenotazioni per un dipartimento universitario. 

Offre un'interfaccia grafica (GUI) che permette di:
- inserire, modificare, cancellare e cercare aule (per nome, codice o capienza minima);
- inserire, modificare, cancellare e cercare docenti (per cognome o codice identificativo);
- cercare le aule disponibili in una data e fascia oraria;
- inserire prenotazioni singole o ricorrenti;
- visualizzare le prenotazioni ordinate per data e ora, filtrandole per aule o docente;
- cancellare una singola prenotazione o tutte le prenotazioni future di una serie ricorrente.

Non sono ammesse sovrapposizioni: un'aula non può essere occupata da più docenti nello stesso momento e un docente non può trovarsi in più aule contemporaneamente. 

I dati (aule, docenti, prenotazioni) vengono salvati su file.