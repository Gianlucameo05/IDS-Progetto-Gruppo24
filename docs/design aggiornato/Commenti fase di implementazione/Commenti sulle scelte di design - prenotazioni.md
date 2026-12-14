# COMMENTI SULLE SCELTE DI DESIGN - PRENOTAZIONI

## Coesione

`GestorePrenotazioni` ha **un'unica responsabilità**: gestire le prenotazioni rispettando i vincoli del sistema. Si occupa dell'inserimento (singolo e ricorrente), del controllo delle sovrapposizioni di aula e docente, della ricerca delle aule libere, della consultazione e della cancellazione delle prenotazioni.

Non si occupa di anagrafiche, persistenza o interfaccia grafica, che competono rispettivamente a `GestoreAule`/`GestoreDocenti`, `Archivio` e ai controller del package `gruppo24.controller`.

Offre anche alcuni metodi di supporto (`haPrenotazioni()`, `getTutte()` e `carica()`), utilizzati da `Applicazione` per controllare le eliminazioni e gestire il caricamento dei dati.

`Prenotazione` è una classe di dominio che contiene i dati di una prenotazione e i controlli che riguardano una sola prenotazione: `isFutura()`, `isConclusa()` (prenotazione già terminata rispetto a una data e un'ora di riferimento), `siSovrappone()` e il metodo statico `isGiornoChiuso()` (domeniche, festività nazionali a data fissa e lunedì di Pasqua). Stanno in `Prenotazione` per coesione: sono regole sulla singola prenotazione o sulla singola data, e così il resto del sistema le usa senza riscriverle. `isGiornoChiuso()` è statico perché riguarda una data e non una prenotazione già esistente: lo usano `GestorePrenotazioni` prima di creare una prenotazione, il calendario della GUI (giorni di chiusura in rosso e non selezionabili) e la ricerca delle aule disponibili, quindi la regola è scritta in un solo punto. Allo stesso modo `isConclusa()` è usato sia dalla tabella delle prenotazioni sia dallo storico sia dalla `Home`.

La coerenza dell'orario è controllata invece da `GestorePrenotazioni` con il metodo privato `validaOrario()`: l'ora di fine deve seguire l'ora di inizio, la prenotazione deve stare nella fascia 08:30–19:30 con inizio entro le 18:30, e gli orari devono cadere ai :30. Le tre costanti `ORA_APERTURA`, `ORA_CHIUSURA` e `ULTIMO_INIZIO` evitano valori scritti direttamente nel codice. Se un controllo non è rispettato viene lanciata `IllegalArgumentException`.

`TipoAttivita` è un **enum** (Lezione, Esame, Seminario, Altro): permette di utilizzare solo i tipi di attività previsti, evitando valori non validi.

Il controllo delle sovrapposizioni è centralizzato in due metodi:

- `siSovrappone()` di `Prenotazione` verifica se due intervalli temporali si sovrappongono.

- `trovaConflitto()` di `GestorePrenotazioni` utilizza questo controllo per verificare anche l'eventuale occupazione dell'aula o del docente.

Il metodo `trovaConflitto()` è utilizzato sia per gli inserimenti singoli sia per quelli ricorrenti. Anche `aulePerFascia()` utilizza `siSovrappone()`, garantendo che la ricerca delle aule libere segua le stesse regole dell'inserimento.

## Accoppiamento

`GestorePrenotazioni` dipende solo da `Prenotazione`, `Aula`, `Docente`, `TipoAttivita` e dalle eccezioni `SovrapposizioneException` (con le figlie `SovrapposizioneAulaException` e `SovrapposizioneDocenteException`) ed `ElementoNonTrovatoException`. 

Non conosce gli altri gestori né l'Archivio: riceve oggetti Aula e Docente già risolti, invece di codici ed e-mail, e non invoca mai il salvataggio.

Il coordinamento è affidato ad `Applicazione`, che prima di eliminare un'aula o un docente interroga `haPrenotazioni()` e, se esistono prenotazioni, lancia `AulaInUsoException` o `DocenteInUsoException`. Dopo ogni modifica richiede il salvataggio all'Archivio. 

In questo modo le classi del modello restano indipendenti dalla persistenza e dall'interfaccia, e `GestorePrenotazioni` si può testare con JUnit senza istanziare gli altri gestori.

Il confronto tra aule e docenti avviene con `equals()`, che `Aula` e `Docente` ridefiniscono confrontando il codice dell'aula (senza contare spazi e maiuscole) e l'e-mail del docente (senza contare le maiuscole). Il controllo dei conflitti funziona anche se gli oggetti vengono ricreati dall'`Archivio`.

Il metodo `carica()` della classe `Archivio` considera valido il contenuto del file: non ricontrolla orari o sovrapposizioni, che sono verificati solo in inserimento.

## Information hiding

La collezione delle prenotazioni è privata e i metodi di lettura restituiscono **liste non modificabili**: l'unico modo per modificare lo stato è passare dai metodi del gestore, che applicano i controlli.

Anche `Prenotazione` è **immutabile**: i suoi attributi sono tutti final e non sono presenti setter. Questa scelta è coerente con i requisiti, che prevedono l'inserimento e la cancellazione delle prenotazioni, ma non la loro modifica.

## Altre scelte

- **Struttura dati**: le prenotazioni sono in una ___LinkedHashMap<Integer, Prenotazione>___ con il codice come chiave. Questa struttura permette di recuperare o cancellare una prenotazione direttamente tramite il codice e mantiene l'ordine di inserimento. Le operazioni di ricerca e filtraggio vengono comunque effettuate scorrendo i valori della mappa.

- **Intervalli semiaperti**: ogni prenotazione occupa un intervallo temporale del tipo [inizio, fine), in cui l'istante iniziale è incluso e quello finale è escluso. 

    Due prenotazioni si considerano in conflitto se _inizio1 < fine2_ _&&_ _inizio2 < fine1_. Di conseguenza, due prenotazioni consecutive non sono in conflitto: se una termina alle 11:00, un'altra può iniziare alle 11:00.

- **Inserimento ricorrente atomico ("tutto o niente")**: prima di registrare le prenotazioni di una serie ricorrente, vengono verificate tutte le occorrenze della serie. Solo se tutte le verifiche hanno esito positivo si procede con l'inserimento. In caso contrario, nessuna prenotazione viene registrata e lo stato del sistema rimane invariato.

- **Gestione dei conflitti**: quando viene rilevata una sovrapposizione, viene sollevata `SovrapposizioneAulaException` o `SovrapposizioneDocenteException`, entrambe figlie di `SovrapposizioneException`. 

    Il messaggio riporta la data e la fascia oraria in conflitto, oppure l'elenco delle date in conflitto per una serie ricorrente. Se sono occupati sia l'aula sia il docente, si controlla prima l'aula e viene segnalato solo quel conflitto.

    Il chiamante può catturare `SovrapposizioneException` e distinguere così le sovrapposizioni dagli altri errori.

- **Cancellazione delle occorrenze future di una serie ricorrente**: il metodo `cancellaFutureDellaSerie` di `GestorePrenotazioni` riceve come parametro una data di riferimento, cancella le occorrenze della serie con data successiva a quella di riferimento (esclusa) e restituisce il numero di prenotazioni cancellate. 

    Il confronto è fatto sulla sola data: le occorrenze del giorno di riferimento non vengono cancellate, anche se l'ora non è ancora passata. Per questa operazione la data corrente (**LocalDate.now()**) la passa il controller, quindi `cancellaFutureDellaSerie` si testa con date prestabilite. Gli inserimenti, invece, leggono direttamente **LocalDateTime.now()** per rifiutare le prenotazioni nel passato: nei test JUnit le prenotazioni vanno quindi create in date future, non di domenica né festive, con orari ai :30.

    `Applicazione` coordina l'operazione e richiede il salvataggio dei dati aggiornati all'Archivio, solo se è stata cancellata almeno una prenotazione.

- **Identificazione di una serie di prenotazioni ricorrente**: l'attributo `idSerie` è una stringa (`String`) generata dal gestore in maniera univoca. Tutte le prenotazioni appartenenti alla stessa serie ricorrente condividono il medesimo identificativo, consentendo di riconoscerle e gestirle come un unico insieme.

- **Prenotazioni nel passato e giorni di chiusura (RNF-12, RNF-13)**: gli inserimenti rifiutano una prenotazione la cui data e ora di inizio sono già trascorse (per una serie si controlla la prima occorrenza) e una prenotazione in un giorno di chiusura. Per una serie ricorrente vale la stessa regola "tutto o niente" delle sovrapposizioni: se anche una sola occorrenza cade in un giorno di chiusura, la serie viene rifiutata per intero e il messaggio elenca le date interessate (al massimo tre, poi il numero delle restanti).

- **Prenotazioni concluse e storico**: le prenotazioni concluse non vengono cancellate né spostate in un'altra struttura: restano nella stessa mappa e nel file, e cambia solo dove vengono mostrate. La tabella principale e la `Home` mostrano quelle non concluse, lo `storico` quelle concluse, e la distinzione è fatta da `isConclusa()`. In questo modo non serve un secondo elenco da tenere allineato e le prenotazioni passate continuano a contare nel controllo `haPrenotazioni()`, che impedisce di eliminare un'aula o un docente con prenotazioni registrate.

- **Riferimenti ad Aula e Docente**: una `Prenotazione` conserva riferimenti agli oggetti `Aula` e `Docente`, non copie. Per questo  i metodi `modifica()` di `GestoreAule` e `GestoreDocenti` aggiornano l'istanza esistente tramite i setter (nel caso del docente, cambiando anche la chiave della mappa se cambia l'e-mail).

    In questo modo, le prenotazioni continuano a riferirsi agli stessi oggetti e vedono automaticamente i dati aggiornati. Anche durante il caricamento, `Archivio` ricostruisce le prenotazioni utilizzando le stesse istanze di aule e docenti già lette dal file.