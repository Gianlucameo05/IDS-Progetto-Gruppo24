# COMMENTI SULLE SCELTE DI DESIGN - PRENOTAZIONI RICORRENTI

## **Coesione**

`GestorePrenotazioni` ha **un'unica responsabilità**: mantenere l'insieme delle prenotazioni coerente con i vincoli del dominio (nessuna sovrapposizione di aula o di docente, gestione delle serie ricorrenti, cancellazioni). Non si occupa di anagrafiche, persistenza o interfaccia grafica, che competono rispettivamente a `GestoreAule`/`GestoreDocenti`, `Archivio` e `Controller`.

`Prenotazione` è una classe di dominio che contiene i dati di una prenotazione e ne garantisce la validità (per esempio ora di inizio precedente all'ora di fine). 

`TipoAttivita` è un enum: i valori ammessi sono verificati in compilazione e non a runtime, come accadrebbe con una String.

La regola di sovrapposizione è implementata in un unico punto, il metodo privato `trovaConflitto`, riusato dall'inserimento singolo, dall'inserimento ricorrente e dalla ricerca delle aule libere. Si evitano così duplicazioni e un'eventuale modifica alla regola si fa in un solo posto.

## **Accoppiamento**

`GestorePrenotazioni` dipende solo da `Prenotazione`, `Aula`, `Docente`, `TipoAttivita` e `SovrapposizioneException`. Non conosce gli altri gestori né l'Archivio: riceve oggetti Aula e Docente già risolti, invece di codici ed e-mail, e non invoca mai il salvataggio.

Il coordinamento è affidato ad `Applicazione`, che prima di eliminare un'aula o un docente interroga `haPrenotazioni` e dopo ogni modifica richiede il salvataggio all'Archivio. In questo modo le classi del modello restano indipendenti dalla persistenza e dall'interfaccia, e `GestorePrenotazioni` si può testare con JUnit senza istanziare gli altri gestori.

Il confronto tra aule e docenti avviene [tramite `equals`, basato su codice ed e-mail / confrontando direttamente codice ed e-mail  **DA CONFRONTARE**], quindi il controllo dei conflitti funziona anche se gli oggetti vengono ricreati dall'Archivio.

## **Information hiding**

La collezione delle prenotazioni è privata e i metodi di lettura restituiscono [liste non modificabili / copie **DA CONFRONTARE**]: l'unico modo per modificare lo stato è passare dai metodi del gestore, che applicano i controlli.

## **Altre scelte**

- **Intervalli semiaperti**: ogni prenotazione occupa un intervallo temporale del tipo [inizio, fine), in cui l'istante iniziale è incluso e quello finale è escluso. 

    Due prenotazioni si considerano in conflitto se _inizio1 < fine2_ _&&_ _inizio2 < fine1_. Di conseguenza, due prenotazioni consecutive non sono in conflitto: se una termina alle 11:00, un'altra può iniziare alle 11:00.

- **Inserimento ricorrente atomico ("tutto o niente")**: prima di registrare le prenotazioni di una serie ricorrente, vengono verificate tutte le occorrenze della serie. Solo se tutte le verifiche hanno esito positivo si procede con l'inserimento. In caso contrario, nessuna prenotazione viene registrata e lo stato del sistema rimane invariato.

- **Gestione dei conflitti**: quando viene rilevata una sovrapposizione, viene sollevata un'eccezione di tipo `SovrapposizioneException`, contenente il riferimento alla prenotazione in conflitto. In questo modo, il chiamante può distinguere gli errori di sovrapposizione dagli errori di validazione.

- **Cancellazione delle occorrenze future di una serie ricorrente**: il metodo `cancellaFutureDellaSerie` riceve come parametro una data di riferimento e cancella le occorrenze della serie a partire da quella data (inclusa). In questo modo, il comportamento del metodo non dipende dalla data di sistema e può essere verificato attraverso test con date prestabilite.

- **Identificazione di una serie di prenotazioni ricorrente**: l'attributo `idSerie` è una stringa (`String` **DA CONFRONTARE**) generata dal gestore in maniera univoca. Tutte le prenotazioni appartenenti alla stessa serie ricorrente condividono il medesimo identificativo, consentendo di riconoscerle e gestirle come un unico insieme.