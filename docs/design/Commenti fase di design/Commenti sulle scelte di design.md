# COMMENTI SULLE SCELTE DI DESIGN - PRENOTAZIONI

## Coesione

`GestorePrenotazioni` ha **un'unica responsabilità**: mantenere l'insieme delle prenotazioni coerente con i vincoli del dominio (nessuna sovrapposizione di aula o di docente, gestione delle serie ricorrenti, cancellazioni). Non si occupa di anagrafiche, persistenza o interfaccia grafica, che competono rispettivamente a `GestoreAule`/`GestoreDocenti`, `Archivio` e all'interfaccia grafica, che verrà realizzata nella fase di implementazione.

`Prenotazione` è una classe di dominio che contiene i dati di una prenotazione e semplici controlli su di essi (`isFutura`, `siSovrappone`). La coerenza dell'orario è controllata da `GestorePrenotazioni` attraverso il metodo `validaOrario`, che verifica che l'ora di fine sia successiva all'ora di inizio e lancia `IllegalArgumentException` in caso contrario.

`TipoAttivita` è un enum: consente di utilizzare esclusivamente i valori definiti, evitando errori dovuti all'inserimento di stringhe non valide.

La regola di sovrapposizione è implementata in un unico punto, il metodo privato `trovaConflitto`, riusato dall'inserimento singolo e dall'inserimento ricorrente. Si evitano così duplicazioni e un'eventuale modifica alla regola si fa in un solo posto.

## Accoppiamento

`GestorePrenotazioni` dipende solo da `Prenotazione`, `Aula`, `Docente`, `TipoAttivita` e dalle eccezioni `SovrapposizioneException` (con le figlie `SovrapposizioneAulaException` e `SovrapposizioneDocenteException`) ed `ElementoNonTrovatoException`. 

Non conosce gli altri gestori né l'Archivio: riceve oggetti Aula e Docente già risolti, invece di codici ed e-mail, e non invoca mai il salvataggio.

Il coordinamento è affidato ad `Applicazione`, che prima di eliminare un'aula o un docente interroga `haPrenotazioni` e, se esistono prenotazioni, lancia `AulaInUsoException` o `DocenteInUsoException`. Dopo ogni modifica richiede il salvataggio all'Archivio. 

In questo modo le classi del modello restano indipendenti dalla persistenza e dall'interfaccia, e `GestorePrenotazioni` si può testare con JUnit senza istanziare gli altri gestori.

Il confronto tra aule e docenti avviene confrontando direttamente il codice dell'aula e l'e-mail del docente, quindi il controllo dei conflitti funziona anche se gli oggetti vengono ricreati dall'Archivio.

## Information hiding

La collezione delle prenotazioni è privata e i metodi di lettura restituiscono **liste non modificabili**: l'unico modo per modificare lo stato è passare dai metodi del gestore, che applicano i controlli.

## Altre scelte

- **Intervalli semiaperti**: ogni prenotazione occupa un intervallo temporale del tipo [inizio, fine), in cui l'istante iniziale è incluso e quello finale è escluso. 

    Due prenotazioni si considerano in conflitto se _inizio1 < fine2_ _&&_ _inizio2 < fine1_. Di conseguenza, due prenotazioni consecutive non sono in conflitto: se una termina alle 11:00, un'altra può iniziare alle 11:00.

- **Inserimento ricorrente atomico ("tutto o niente")**: prima di registrare le prenotazioni di una serie ricorrente, vengono verificate tutte le occorrenze della serie. Solo se tutte le verifiche hanno esito positivo si procede con l'inserimento. In caso contrario, nessuna prenotazione viene registrata e lo stato del sistema rimane invariato.

- **Gestione dei conflitti**: quando viene rilevata una sovrapposizione, viene sollevata `SovrapposizioneAulaException` o `SovrapposizioneDocenteException`, entrambe figlie di `SovrapposizioneException`. 

    Il messaggio riporta la data e la fascia oraria in conflitto, oppure l'elenco delle date in conflitto per una serie ricorrente. Se sono occupati sia l'aula sia il docente, si controlla prima l'aula e viene segnalato solo quel conflitto.

    Il chiamante può catturare `SovrapposizioneException` e distinguere così le sovrapposizioni dagli altri errori.

- **Cancellazione delle occorrenze future di una serie ricorrente**: il metodo `cancellaFutureDellaSerie` di `GestorePrenotazioni` riceve come parametro una data di riferimento e cancella le occorrenze della serie con data successiva a quella di riferimento (esclusa) e restituisce il numero di prenotazioni cancellate. 
    
    In questo modo, il comportamento del metodo non dipende dalla data di sistema e può essere verificato attraverso test con date prestabilite.

    `Applicazione` coordina l'operazione e richiede il salvataggio dei dati aggiornati all'Archivio.

- **Identificazione di una serie di prenotazioni ricorrente**: l'attributo `idSerie` è una stringa (`String`) generata dal gestore in maniera univoca. Tutte le prenotazioni appartenenti alla stessa serie ricorrente condividono il medesimo identificativo, consentendo di riconoscerle e gestirle come un unico insieme.