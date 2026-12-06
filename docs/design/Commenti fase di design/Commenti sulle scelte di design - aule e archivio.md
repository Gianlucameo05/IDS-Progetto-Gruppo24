# COMMENTI SULLE SCELTE DI DESIGN - AULE, ARCHIVIO E COORDINAMENTO

## Coesione

Ogni classe ha un compito solo:
- `Aula` contiene esclusivamente i dati di un'aula (codice, nome, edificio, piano, capienza).
- `GestoreAule` gestisce l'elenco delle aule: inserimento, modifica, eliminazione e ricerca per codice, nome e per capienza minima. Non si occupa di docenti, prenotazioni, file o interfaccia grafica.
- `Archivio` si occupa solo di leggere e scrivere il file di testo; il formato del file (RNF-03) è noto soltanto a questa classe.
- `DatiArchivio` serve a restituire in un solo oggetto le tre liste lette dal file (aule, docenti, prenotazioni).
- `Applicazione` coordina le operazioni dell'utente.

Una modifica al formato del file tocca quindi solo `Archivio` e una modifica alle regole sulle aule tocca solo `GestoreAule`.

## Accoppiamento

I tre gestori non si conoscono tra loro: nessun gestore chiama un altro gestore. Il coordinamento è affidato ad `Applicazione`, che contiene i tre gestori e l'archivio e offre all'interfaccia un metodo per ogni operazione dell'utente. L'interfaccia grafica, che verrà realizzata nella fase di implementazione, dipenderà quindi da una sola classe e non dalla struttura interna del modello.

Prima di eliminare un'aula è `Applicazione` a chiedere a `GestorePrenotazioni` se esistono prenotazioni (`haPrenotazioni`) e, in quel caso, a lanciare `AulaInUsoException`. Se il controllo stesse in `GestoreAule`, questo dovrebbe conoscere `GestorePrenotazioni`; così invece i due gestori restano indipendenti. 

`Archivio` non conosce i gestori: `salva()` riceve le tre liste come parametri e `carica()` restituisce un `DatiArchivio`, che `Applicazione` distribuisce ai gestori tramite i rispettivi metodi `carica()`. In questo modo né i gestori dipendono dal file né il file dipende dai gestori.

## Information hiding

Tutti gli attributi sono privati. La mappa delle aule in `GestoreAule` è privata e `getTutte()` **restituisce una lista non modificabile**: lo stato si cambia solo con `inserisci()`, `modifica()` ed `elimina()`, che applicano i controlli. Il codice di un'aula non si può cambiare dopo l'inserimento, perché identifica l'aula anche nelle prenotazioni e nel file. Il riferimento al file è privato in `Archivio`.

## Altre scelte

- **Struttura dati delle aule**: `GestoreAule` usa una `LinkedHashMap` con il codice come chiave. La ricerca per codice e il controllo di un codice già esistente non scorrono tutto l'elenco, e l'ordine di inserimento resta quello in cui le aule sono mostrate e salvate nel file. Le ricerche per nome e per capienza minima, invece, scorrono comunque i valori. I metodi pubblici restituiscono, invece, `liste`, che sono più facili da ordinare e da mostrare.

- **Salvataggio automatico e centralizzato (RF-PER-01)**: dopo ogni operazione che modifica i dati, `Applicazione` chiama `Archivio.salva` senza che l'utente debba salvare. 

- **Ricerca e modifica di un'aula inesistente**: `cercaPerCodice` restituisce _null_ se l'aula non esiste, perché in una ricerca l'assenza non è un errore. `modifica()` ed `elimina()` invece lanciano `ElementoNonTrovatoException`, perché l'utente ha chiesto di agire su un'aula precisa.

- **Eliminazione di un'aula con prenotazioni (RF-AUL-03)**: se l'aula ha ancora prenotazioni, `Applicazione` non la elimina e lancia `AulaInUsoException`. Senza questo controllo le prenotazioni resterebbero collegate a un'aula che non esiste più e nel file ci sarebbero prenotazioni con un codice di aula inesistente.

- **Errori segnalati con eccezioni controllate**: quando un'operazione non è possibile le classi lanciano un'eccezione (tutte figlie di `EccezioneGenerica`), l'operazione si ferma e i dati non vengono salvati.
 
- **Avvio dell'applicazione (RNF-04)**: se il file non esiste, `carica()` restituisce un **`DatiArchivio` vuoto** e l'applicazione parte senza dati; se il file non è leggibile, viene lanciata `ErroreArchivioException`, il messaggio viene mostrato e l'applicazione non si interrompe.