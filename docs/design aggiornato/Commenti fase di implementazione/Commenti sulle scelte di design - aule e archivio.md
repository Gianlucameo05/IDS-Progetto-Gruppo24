# COMMENTI SULLE SCELTE DI DESIGN - AULE, ARCHIVIO E COORDINAMENTO

## Coesione

Ogni classe ha un compito solo:
- `Aula` contiene esclusivamente i dati di un'aula (codice, nome, edificio, piano, capienza); l'edificio è un valore dell'enum `Edificio`.
- `GestoreAule` gestisce l'elenco delle aule: inserimento, modifica, eliminazione e ricerca per codice, nome e per capienza minima. Non si occupa di docenti, prenotazioni, file o interfaccia grafica.
- `Archivio` si occupa solo di leggere e scrivere il file di testo; il formato del file (RNF-03) è noto soltanto a questa classe.
- `DatiArchivio` serve a restituire in un solo oggetto le tre liste lette dal file (aule, docenti, prenotazioni).
- `Applicazione` coordina le operazioni dell'utente.

Una modifica al formato del file tocca quindi solo `Archivio` e una modifica alle regole sulle aule tocca solo `GestoreAule`.

## Accoppiamento

I tre gestori non si conoscono tra loro: nessun gestore chiama un altro gestore. Il coordinamento è affidato ad `Applicazione`, che contiene i tre gestori e l'archivio e offre all'interfaccia un metodo per ogni operazione dell'utente. L'interfaccia grafica dipende quindi da una sola classe e non dalla struttura interna del modello: per leggere e modificare i dati i controller passano solo da `Applicazione`, senza usare direttamente i gestori o l'archivio.

Prima di eliminare un'aula è `Applicazione` a chiedere a `GestorePrenotazioni` se esistono prenotazioni (`haPrenotazioni`) e, in quel caso, a lanciare `AulaInUsoException`. Se il controllo stesse in `GestoreAule`, questo dovrebbe conoscere `GestorePrenotazioni`; così invece i due gestori restano indipendenti. 

`Archivio` non conosce i gestori: `salva()` riceve le tre liste come parametri e `carica()` restituisce un `DatiArchivio`, che `Applicazione` distribuisce ai gestori tramite i rispettivi metodi `carica()`. In questo modo né i gestori dipendono dal file né il file dipende dai gestori.

## Information hiding

Tutti gli attributi sono privati. La mappa delle aule in `GestoreAule` è privata e `getTutte()` **restituisce una copia dell'elenco**: chi la riceve può modificarla senza cambiare lo stato del gestore, che si cambia solo con `inserisci()`, `modifica()` ed `elimina()`, che applicano i controlli. Il codice di un'aula non si può cambiare dopo l'inserimento, perché identifica l'aula anche nelle prenotazioni e nel file. Il riferimento al file è privato in `Archivio`.

## Altre scelte

- **Struttura dati delle aule**: `GestoreAule` usa una `LinkedHashMap` con il codice come chiave. Il codice è confrontato senza distinguere maiuscole e minuscole e senza considerare gli spazi iniziali e finali, quindi "f1" e "F1" indicano la stessa aula. La ricerca per codice e il controllo di un codice già esistente non scorrono tutto l'elenco, e l'ordine di inserimento resta quello in cui le aule sono mostrate e salvate nel file. Le ricerche per nome e per capienza minima, invece, scorrono comunque i valori. I metodi pubblici restituiscono liste, che sono più facili da ordinare e da mostrare nelle tabelle.

- **Edificio come enum**: l'edificio di un'aula non è un testo libero ma un valore dell'enum `Edificio`, che elenca gli edifici del campus. Si evitano così errori di battitura e nomi diversi per lo stesso edificio (es. "Edificio F", "edificio F", "F") e nell'interfaccia l'edificio si sceglie da un elenco. 

- **Salvataggio automatico e centralizzato (RF-PER-01)**: dopo ogni operazione che modifica i dati, `Applicazione` richiede il salvataggio all'`Archivio`, senza che l'utente debba salvare.  

- **Ricerca e modifica di un'aula inesistente**: `cercaPerCodice` restituisce _null_ se l'aula non esiste, perché in una ricerca l'assenza non è un errore. `modifica()` ed `elimina()` invece lanciano `ElementoNonTrovatoException`, perché l'utente ha chiesto di agire su un'aula precisa.

- **Eliminazione di un'aula con prenotazioni (RF-AUL-03)**: se l'aula ha ancora prenotazioni, `Applicazione` non la elimina e lancia `AulaInUsoException`. Senza questo controllo le prenotazioni resterebbero collegate a un'aula che non esiste più e nel file ci sarebbero prenotazioni con un codice di aula inesistente.

- **Errori segnalati con eccezioni**: quando un'operazione non è possibile per una regola del dominio (codice duplicato, aula inesistente, aula con prenotazioni), le classi lanciano un'eccezione controllata figlia di `EccezioneGenerica`; per parametri non validi (es. valori nulli o vuoti) viene lanciata invece `IllegalArgumentException`. In entrambi i casi l'operazione si ferma e i dati non vengono salvati.

- **Formato del file (RNF-03)**: l'archivio è un file di testo diviso in tre sezioni (aule, docenti, prenotazioni), con una riga per elemento. Le prenotazioni si riferiscono ad aule e docenti tramite il codice dell'aula e l'e-mail del docente; per questo in lettura vengono caricate prima le aule e i docenti, poi le prenotazioni. 
 
- **Avvio dell'applicazione (RNF-04)**: se il file non esiste (es. al primo avvio), `carica()` restituisce un **`DatiArchivio` vuoto** e l'applicazione parte senza dati. Se il file non è leggibile o contiene dati non validi (es. date scritte male o edifici inesistenti), viene lanciata `ErroreArchivioException`: l'utente vede un messaggio di errore e l'applicazione parte con l'archivio vuoto, senza interrompersi.

- **Archivio e test**: `Archivio` può essere creato indicando il file da usare. In questo modo i test JUnit lavorano su un file di prova, senza toccare l'archivio reale.