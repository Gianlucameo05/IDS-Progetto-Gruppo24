# Commenti di Design: `Docente`, `GestoreDocenti` e package `gruppo24.exception`

---

## 1. Classe `Docente` 

### Scelte progettuali
La classe `Docente` modella l'entità di dominio relativa al personale universitario associabile alle prenotazioni. Incapsula i tre attributi anagrafici `nome`, `cognome` ed `email` con visibilità `private`, esponendo un costruttore parametrico e i relativi metodi getter e setter pubblici. A differenza di `Aula` (il cui codice identificativo non prevede setter), per `Docente` è stato previsto anche `setEmail(String)` così da consentire l'aggiornamento dell'indirizzo istituzionale durante la modifica dei dati anagrafici, delegando al gestore il controllo di univocità.

### Coesione
La classe presenta una **coesione elevata (coesione informazionale/di entità)**: racchiude esclusivamente lo stato di un singolo docente e le operazioni elementari di lettura e aggiornamento dei suoi attributi, senza incorporare logiche di collezione, persistenza o validazione incrociata verso l'archivio.

### Accoppiamento
L'**accoppiamento è minimo**: `Docente` non dipende da alcuna altra classe del progetto (né del Model, né del package delle eccezioni, né di JavaFX), appoggiandosi unicamente a tipi standard Java (`String`). Ciò la rende completamente indipendente, riutilizzabile e immediatamente testabile tramite JUnit.

### Copertura dei requisiti
* **RF-DOC-02:** memorizza nome, cognome ed e-mail istituzionale univoca per ciascun docente.
* **RF-DOC-03:** supporta l'aggiornamento di tutti i campi anagrafici tramite i setter dedicati.
* **RNF-08, RNF-09, RNF-10:** sviluppata in Java 8, isolata dalla GUI per la testabilità automatizzata JUnit e documentata con blocchi Doxygen sulle interfacce pubbliche.

---

## 2. Classe `GestoreDocenti` 

### Scelte progettuali
`GestoreDocenti` funge da contenitore e coordinatore locale per la collezione in memoria dei docenti. Mantiene un attributo `private final Map<String, Docente> mappaDocenti` (relazione di aggregazione `1` a `*` verso `Docente`), dichiarato `final` per impedire la sostituzione del riferimento alla struttura dati e inizializzato nel costruttore predefinito come `LinkedHashMap<>()`, utilizzando l'indirizzo e-mail istituzionale come chiave univoca.

La scelta di `LinkedHashMap` rispetto a una `List` o a un `LinkedHashSet` risponde a tre esigenze tecniche specifiche:
* **Efficienza e chiarezza delle operazioni per chiave:** ricerca puntuale (`cercaPerEmail`), controllo dei duplicati ed eliminazione operano in tempo medio $O(1)$ (`get`, `containsKey`, `remove`), eliminando scansioni lineari manuali sulla collezione.
* **Garanzia strutturale di univocità e ordine:** la mappa impedisce intrinsecamente la presenza di chiavi duplicate (RF-DOC-02) preservando al contempo l'ordine di inserimento.
* **Aggiornamento sicuro dell'e-mail in modifica:** poiché `Docente` consente la modifica dell'indirizzo istituzionale (`setEmail`), l'uso di un `HashSet`/`LinkedHashSet` indicizzato sull'oggetto rischierebbe di corrompere l'hashing al cambio dell'e-mail; con una `LinkedHashMap` esterna, `modifica(email, nuoviDati)` gestisce invece il cambio chiave in modo sicuro e trasparente rimuovendo la vecchia chiave e reinserendo la nuova.
* **Chiave normalizzata**: prima di ogni uso come chiave, l'e-mail passa dal metodo privato normalizzaEmail(), che la porta in minuscolo e toglie gli spazi esterni. Così "MRossi@unisa.it" e "mrossi@unisa.it" identificano lo stesso docente, in modo coerente con equals() e hashCode() di Docente, che confrontano l'e-mail senza distinguere maiuscole e minuscole.

2. Commenti sulle scelte di design - docenti ed eccezioni.md

L'interfaccia pubblica separa chiaramente tre responsabilità operative:
* **Controllo del formato dell'e-mail nel gestore:** inserisci() e modifica() verificano che l'e-mail sia nel formato [iniziale del nome][cognome]@unisa.it, con un numero facoltativo prima della chiocciola per gli omonimi (es. mrossi@unisa.it, mrossi2@unisa.it). Nome e cognome vengono prima ripuliti da accenti, spazi e apostrofi (es. "D'Amico" → "damico"). Se il formato non è rispettato viene lanciata IllegalArgumentException, con un messaggio che indica l'e-mail attesa. Il controllo sta nel modello e non solo nell'interfaccia, così vale qualunque sia il chiamante e si può verificare con JUnit; il dialogo della GUI fa solo un primo controllo generico per evidenziare subito il campo.
* **Operazioni CRUD:** `inserisci(Docente)`, `modifica(String, Docente)` ed `elimina(String)`, che presidiano l'esistenza e l'univocità dell'e-mail istituzionale sollevando `ElementoDuplicatoException` ed `ElementoNonTrovatoException`.
* **Ordinamento e ricerca:** `getTuttiOrdinati()` restituisce la lista dei docenti ordinata per cognome e nome; `cercaPerEmail(String)` esegue una ricerca puntuale (restituendo `null` se assente); `cercaPerCognome(String)` restituisce la lista delle corrispondenze (o una lista vuota in assenza di risultati). Inoltre sono stati Overridati i metodi equals() e hashCode() sull'attributo email, che funge da identifcativo univoco, per una maggior comodità nei metodi che dovranno verificare i confronti tra Docenti.
* **Popolamento iniziale:** `carica(List<Docente>)` consente alla facade `Applicazione` di popolare la mappa interna a partire dalla lista letta dall'archivio all'avvio.

### Coesione
La **coesione è elevata (coesione funzionale/di modulo)**: tutti i metodi operano sulla stessa mappa `mappaDocenti` per garantirne l'integrità interna (univocità della chiave `email`) e offrire le viste di consultazione, ricerca e ordinamento richieste dal dominio.

### Accoppiamento
L'**accoppiamento è deliberatamente basso**: `GestoreDocenti` dipende esclusivamente dall'entità `Docente` e dalle due eccezioni generiche di archivio (`ElementoDuplicatoException`, `ElementoNonTrovatoException`), senza alcun riferimento a `GestorePrenotazioni`, `Archivio`, `DatiArchivio` o ai controller JavaFX. In particolare:
* **Incapsulamento rispetto alla persistenza (*information hiding*):** `DatiArchivio` rimane un semplice DTO basato su `List` per il trasferimento sequenziale dei record da e verso file, mentre `GestoreDocenti` converte internamente i dati nei metodi `carica(List<Docente>)` e `getTuttiOrdinati()`. L'adozione interna della `LinkedHashMap` non introduce quindi alcun impatto su `Archivio`, `DatiArchivio`, `Applicazione` o sui Controller.
* **Separazione dei vincoli trasversali:** il blocco della cancellazione per docenti con prenotazioni associate (RF-DOC-04) e il salvataggio automatico su file dopo ogni modifica (RF-PER-01) restano centralizzati nella facade `Applicazione`, mantenendo il gestore completamente isolato.

### Copertura dei requisiti
* **RF-DOC-01, RF-DOC-02:** inserimento di nuovi docenti con garanzia strutturale di univocità dell'e-mail istituzionale.
* **RF-DOC-03:** modifica dei dati anagrafici, incluso il controllo di non duplicazione e l'aggiornamento sicuro della chiave in caso di cambio e-mail.
* **RF-DOC-04:** rimozione del docente dalla collezione (integrata dal controllo su prenotazioni attive coordinato da `Applicazione`).
* **RF-DOC-05:** restituzione della lista ordinata alfabeticamente per cognome e nome (`getTuttiOrdinati`).
* **RF-DOC-06:** ricerca per cognome (cercaPerCognome) o per e-mail istituzionale (cercaPerEmail). Nella GUI la ricerca accetta anche una parte del cognome o dell'e-mail, senza distinguere maiuscole e minuscole, e filtra l'elenco ordinato restituito da Applicazione.
* **RF-PER-02:** caricamento dei dati persistenti all'avvio tramite `carica`.
* **RNF-08, RNF-09, RNF-10:** piena conformità a Java 8, testabilità unitaria isolata in JUnit e documentazione Doxygen delle interfacce pubbliche.

---

## 3. Package `gruppo24.exception`

### Scelte progettuali
Il package raccoglie in una gerarchia dedicata le 9 eccezioni personalizzate del sistema, tutte *checked* (estendono `java.lang.Exception`) per obbligare il coordinatore `Applicazione` e i controller JavaFX a gestire esplicitamente le violazioni delle regole di dominio e gli errori di I/O.

```text
Exception
└── EccezioneGenerica
    ├── ElementoDuplicatoException
    ├── ElementoNonTrovatoException
    ├── ErroreArchivioException
    ├── AulaInUsoException
    ├── DocenteInUsoException
    └── SovrapposizioneException (costruttore protected)
        ├── SovrapposizioneAulaException
        └── SovrapposizioneDocenteException
```

Le decisioni strutturali principali sono quattro:
* **Radice comune (`EccezioneGenerica`):** centralizza il prefisso standard dei messaggi tramite un attributo statico `preset` e fornisce due costruttori (`EccezioneGenerica()` ed `EccezioneGenerica(String)`), uniformando il formato delle notifiche mostrate dalla GUI.
* **Incapsulamento della formattazione nei costruttori:** le eccezioni specifiche non ricevono stringhe arbitrarie dal chiamante, ma i dati di dominio pertinenti (`Aula`, `Docente`, `LocalDate`, `LocalTime`, `List<LocalDate>`) e costruiscono internamente il messaggio leggibile. Questo evita concatenazioni di stringhe in `Applicazione` e nei gestori, permettendo ai controller di visualizzare direttamente `e.getMessage()` negli `Alert`. In `AulaInUsoException` e `DocenteInUsoException` è inoltre previsto un controllo difensivo sul parametro `null` per evitare `NullPointerException` nei test unitari sui casi limite.
* **Gerarchia a due livelli per le sovrapposizioni:** `SovrapposizioneException` (con costruttore `protected` per impedirne l'istanziazione generica) funge da supertipo polimorfico per `SovrapposizioneAulaException` e `SovrapposizioneDocenteException`. Ciò consente ai metodi di inserimento prenotazione (`inserisciSingola`, `inserisciRicorrente`) di dichiarare un solo tipo nella clausola `throws`, pur distinguendo nel dettaglio se il conflitto riguarda l'aula o il docente. Entrambe le sottoclassi espongono costruttori in overload: `(LocalDate, LocalTime, LocalTime)` per conflitti su prenotazione singola e `(List<LocalDate>)` per segnalare in blocco tutte le date in conflitto di una serie ricorrente.
* **Ereditarietà diretta per `AulaInUsoException` e `DocenteInUsoException`:** a differenza delle sovrapposizioni, le operazioni `eliminaAula` ed `eliminaDocente` in `Applicazione` sono distinte e non devono mai lanciare entrambe le eccezioni nello stesso metodo; farle ereditare direttamente da `EccezioneGenerica` evita una superclasse intermedia ridondante e risolve il limite dei metodi `void` nel segnalare il blocco della cancellazione sia alla GUI sia ai test JUnit.

### Coesione
Il package mostra un'**elevata coesione semantica**: ogni classe rappresenta un'unica condizione anomala del dominio o della persistenza ed è responsabile esclusivamente della propria rappresentazione e del proprio messaggio descrittivo.

### Accoppiamento
L'**accoppiamento in uscita è minimo e controllato**: 7 delle 9 classi dipendono unicamente da classi della libreria standard Java (`Exception`, `LocalDate`, `LocalTime`, `List`), mentre solo `AulaInUsoException` e `DocenteInUsoException` dipendono dalle rispettive entità (`Aula`, `Docente`) in sola lettura per comporre il messaggio di errore. Nessuna classe del package dipende dai gestori, da `Applicazione`, da `Archivio` o da JavaFX.

### Copertura dei requisiti
* **RF-AUL-01, RF-AUL-02, RF-DOC-01, RF-DOC-03:** gestione di duplicati e riferimenti inesistenti tramite `ElementoDuplicatoException` ed `ElementoNonTrovatoException`.
* **RF-AUL-03, RF-DOC-04:** blocco dell'eliminazione di aule o docenti con prenotazioni associate tramite `AulaInUsoException` e `DocenteInUsoException`.
* **RF-PRC-05, RNF-05, RNF-06:** segnalazione dei conflitti temporali su aula o docente (sia su occorrenza singola sia atomica sull'intera serie ricorrente, come da UC-PRC-03 e UC-PRC-04) tramite `SovrapposizioneException`, `SovrapposizioneAulaException` e `SovrapposizioneDocenteException`.
* **RF-PER-01, RF-PER-02, RNF-04:** segnalazione degli errori di lettura/scrittura del file di archivio tramite `ErroreArchivioException`, consentendo all'avvio una gestione non bloccante.
* **RNF-09, RNF-10:** supporto diretto ad asserzioni JUnit chiare ed espressive sui flussi di errore e documentazione completa delle interfacce pubbliche in formato Doxygen.

---

## 4. Sintesi della tracciabilità dei requisiti

| Componente | Requisiti funzionali coperti | Requisiti non funzionali coperti |
| :--- | :--- | :--- |
| **`Docente`** | RF-DOC-02, RF-DOC-03 | RNF-08, RNF-09, RNF-10 |
| **`GestoreDocenti`** | RF-DOC-01, RF-DOC-02, RF-DOC-03, RF-DOC-04, RF-DOC-05, RF-DOC-06, RF-PER-02 | RNF-08, RNF-09, RNF-10 |
| **`gruppo24.exception`** | RF-AUL-01, RF-AUL-02, RF-AUL-03, RF-DOC-01, RF-DOC-03, RF-DOC-04, RF-PRC-05, RF-PER-01, RF-PER-02 | RNF-04, RNF-05, RNF-06, RNF-08, RNF-09, RNF-10 |
