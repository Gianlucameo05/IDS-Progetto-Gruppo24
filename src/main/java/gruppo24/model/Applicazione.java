package gruppo24.model;

import gruppo24.exception.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * - @brief Coordina le operazioni dell'utente su aule, docenti e prenotazioni.
 * Contiene i tre gestori e l'archivio.
 * - Dopo ogni operazione che modifica i dati salva automaticamente su file
 * (RF-PER-01).
 */
public class Applicazione {

    // =========================================================================
    // 1. ATTRIBUTI
    // =========================================================================

    private final GestoreAule gestoreAule;
    private final GestoreDocenti gestoreDocenti;
    private final GestorePrenotazioni gestorePrenotazioni;
    private final Archivio archivio;
    private LocalDateTime ultimoSalvataggio = null;

    // =========================================================================
    // 2. COSTRUTTORE E AVVIO + metodo di servizio private
    // =========================================================================

    /**
     * - @brief Crea l'applicazione con i gestori vuoti e l'archivio.
     */
    public Applicazione() {
        this.gestoreAule = new GestoreAule();
        this.gestoreDocenti = new GestoreDocenti();
        this.gestorePrenotazioni = new GestorePrenotazioni();
        this.archivio = new Archivio();
    }

    /**
     * - @brief Carica i dati dall'archivio all'avvio (RF-PER-02).
     * - Se il file non esiste, l'applicazione parte senza dati.
     * -
     * - @throws ErroreArchivioException se il file non è leggibile; l'applicazione
     * parte senza dati
     */
    public void avvia() throws ErroreArchivioException {

        // Ci restitusce l'oggetto DatiArchivio contenente le 3 liste
        DatiArchivio listeIniziali = archivio.carica();

        // Forniamo le tre liste iniziali (anche vuote) ai relativi gestori
        this.gestoreAule.carica(listeIniziali.getAule());
        this.gestoreDocenti.carica(listeIniziali.getDocenti());
        this.gestorePrenotazioni.carica(listeIniziali.getPrenotazioni());

        // Impostiamo l'orario attuale per l'ultimo salvataggio
        this.ultimoSalvataggio = LocalDateTime.now();

    }

    /**
     * - @brief Metodo di servizio necessario ad evitare le duplicazioni
     * - dell'invocazione del metodo salva() sull'oggetto archivio
     * - ogniqualvolta di verifichi un cambiamento di stato
     */
    private void salvaArchivio() throws ErroreArchivioException {
        archivio.salva(this.gestoreAule.getTutte(), this.gestoreDocenti.getTuttiOrdinati(), this.gestorePrenotazioni.getTutte());

        // Dopo aver salvato aggiorniamo l'orario dell'ultimo salvataggio a quello attuale 
        this.ultimoSalvataggio = LocalDateTime.now();
    }
    // =========================================================================
    // 3. GESTIONE AULE
    // =========================================================================

    // --- Inserimento, modifica ed eliminazione ---

    /**
     * - @brief Inserisce una nuova aula e salva i dati.
     * -
     * - @param aula l'aula da inserire
     * - @throws ElementoDuplicatoException se esiste già un'aula con lo stesso
     * codice
     * - @throws ErroreArchivioException se il salvataggio su file non riesce
     */
    public void inserisciAula(Aula aula) throws ElementoDuplicatoException, ErroreArchivioException {
        this.gestoreAule.inserisci(aula);
        salvaArchivio();
    }

    /**
     * - @brief Modifica i dati di un'aula esistente e salva i dati.
     * -
     * - @param codice il codice dell'aula da modificare
     * - @param nuoviDati l'aula con i nuovi dati
     * - @throws ElementoNonTrovatoException se non esiste un'aula con quel codice
     * - @throws ErroreArchivioException se il salvataggio su file non riesce
     */
    public void modificaAula(String codice, Aula nuoviDati) throws ElementoNonTrovatoException, ErroreArchivioException {
        this.gestoreAule.modifica(codice, nuoviDati);
        salvaArchivio();
    }

    /**
     * - @brief Elimina un'aula senza prenotazioni e salva i dati (RF-AUL-03).
     * -
     * - @param codice il codice dell'aula da eliminare
     * - @throws ElementoNonTrovatoException se non esiste un'aula con quel codice
     * - @throws AulaInUsoException se l'aula ha prenotazioni
     * - @throws ErroreArchivioException se il salvataggio su file non riesce
     */
    public void eliminaAula(String codice) throws ElementoNonTrovatoException, AulaInUsoException, ErroreArchivioException {
        // Salviamo l'aula da eliminare temporaneamente in una variabile
        Aula aulaDaEliminare = this.gestoreAule.cercaPerCodice(codice);

        // Verifichiamo che l'aula esista a tutti gli effetti 
        if (aulaDaEliminare == null) {
            throw new ElementoNonTrovatoException();
        }

        // In caso esista ma ha anche solo una prenotazione associata non possiamo
        // eliminarla
        if (this.gestorePrenotazioni.haPrenotazioni(aulaDaEliminare)) {
            throw new AulaInUsoException(aulaDaEliminare);
        }

        // In caso esista e non ha nemmeno una prenotazione associata la eliminiamo e
        // salviamo
        this.gestoreAule.elimina(codice);
        salvaArchivio();
    }

    // --- Consultazione e ricerca ---

    /**
     * @brief Restituisce l'elenco completo delle aule registrate (RF-AUL-04).
     *
     * @return la lista di tutte le aule presenti in archivio
     */
    public List<Aula> getTutteAule() {
        return this.gestoreAule.getTutte();
    }

    /**
     * @brief Ricerca un'aula tramite il suo codice identificativo (RF-AUL-05).
     *
     * @param codice il codice identificativo dell'aula da cercare
     * @return l'aula corrispondente al codice specificato
     * @throws ElementoNonTrovatoException se non esiste un'aula con quel codice
     */
    public Aula cercaAulaPerCodice(String codice) throws ElementoNonTrovatoException {
        Aula aula = this.gestoreAule.cercaPerCodice(codice);

        // Se l'aula non esiste allora lanciamo l'eccezione ElementoNonTrovatoException
        if (aula == null) {
            throw new ElementoNonTrovatoException();
        }
        return aula;
    }

    /**
     * @brief Ricerca le aule per nome (RF-AUL-05).
     *
     * @param nome il nome o parte del nome dell'aula da cercare
     * @return la lista delle aule corrispondenti
     */
    public List<Aula> cercaAulePerNome(String nome) {
        return this.gestoreAule.cercaPerNome(nome);
    }

    /**
     * @brief Ricerca le aule con capienza almeno pari a quella indicata
     *        (RF-AUL-05).
     *
     * @param capienzaMinima il numero minimo di posti richiesti
     * @return la lista delle aule che soddisfano il requisito di capienza
     */
    public List<Aula> cercaAulePerCapienzaMinima(int capienzaMinima) {
        return this.gestoreAule.cercaPerCapienzaMinima(capienzaMinima);
    }

    // =========================================================================
    // 4. GESTIONE DOCENTI
    // =========================================================================

    // --- Inserimento, modifica ed eliminazione ---

    /**
     * - @brief Inserisce un nuovo docente e salva i dati.
     * -
     * - @param docente il docente da inserire
     * - @throws ElementoDuplicatoException se esiste già un docente con la stessa
     * e-mail
     * - @throws ErroreArchivioException se il salvataggio su file non riesce
     */
    public void inserisciDocente(Docente docente) throws ElementoDuplicatoException, ErroreArchivioException {
        this.gestoreDocenti.inserisci(docente);
        salvaArchivio();
    }

    /**
     * - @brief Modifica i dati di un docente esistente e salva i dati.
     * -
     * - @param email l'e-mail attuale del docente da modificare
     * - @param nuoviDati il docente con i nuovi dati
     * - @throws ElementoNonTrovatoException se non esiste un docente con
     * quell'e-mail
     * - @throws ElementoDuplicatoException se la nuova e-mail è già usata da un
     * altro docente
     * - @throws ErroreArchivioException se il salvataggio su file non riesce
     */
    public void modificaDocente(String email, Docente nuoviDati) throws ElementoNonTrovatoException, ElementoDuplicatoException, ErroreArchivioException {
        this.gestoreDocenti.modifica(email, nuoviDati);
        salvaArchivio();
    }

    /**
     * - @brief Elimina un docente senza prenotazioni e salva i dati (RF-DOC-04).
     * -
     * - @param email l'e-mail del docente da eliminare
     * - @throws ElementoNonTrovatoException se non esiste un docente con
     * quell'e-mail
     * - @throws DocenteInUsoException se il docente ha prenotazioni
     * - @throws ErroreArchivioException se il salvataggio su file non riesce
     */
    public void eliminaDocente(String email) throws ElementoNonTrovatoException, DocenteInUsoException, ErroreArchivioException {

        // Salviamo il Docente in una variabile temporanea per effettuare le opportune verifiche 
        Docente docente = this.gestoreDocenti.cercaPerEmail(email);

        // Controlliamo se efettivamente esiste
        if (docente == null) {
            throw new ElementoNonTrovatoException();
        }

        // Se esiste allora controlliamo se è associato a qualche prenotazione, in caso non possiamo eliminarlo 
        if (this.gestorePrenotazioni.haPrenotazioni(docente)) {
            throw new DocenteInUsoException(docente);
        }

        // Se esiste e non è associato ad alcuna prenotazione lo eliminiamo e salviamo
        this.gestoreDocenti.elimina(email);
        salvaArchivio();

    }

    // --- Consultazione e ricerca ---

    /**
     * @brief Restituisce l'elenco dei docenti ordinato per cognome e nome
     *        (RF-DOC-05).
     *
     * @return la lista ordinata di tutti i docenti registrati
     */
    public List<Docente> getTuttiDocentiOrdinati() {
        return this.gestoreDocenti.getTuttiOrdinati();
    }

    /**
     * @brief Ricerca un docente tramite la sua e-mail istituzionale (RF-DOC-06).
     *
     * @param email l'e-mail istituzionale del docente da cercare
     * @return il docente trovato, oppure {@code null} se non presente
     */
    public Docente cercaDocentePerEmail(String email) {
        return this.gestoreDocenti.cercaPerEmail(email);
    }

    /**
     * @brief Ricerca i docenti per cognome (RF-DOC-06).
     *
     * @param cognome il cognome o parte del cognome del docente da cercare
     * @return la lista dei docenti corrispondenti
     */
    public List<Docente> cercaDocentiPerCognome(String cognome) {
        return this.gestoreDocenti.cercaPerCognome(cognome);
    }

    // =========================================================================
    // 5. GESTIONE PRENOTAZIONI
    // =========================================================================

    // --- Inserimento e cancellazione ---

    /**
     * - @brief Inserisce una prenotazione singola e salva i dati.
     * -
     * - @param aula l'aula da prenotare
     * - @param docente il docente responsabile
     * - @param tipo il tipo di attività
     * - @param denominazione il nome del corso o dell'evento
     * - @param data la data della prenotazione
     * - @param oraInizio l'ora di inizio
     * - @param oraFine l'ora di fine, successiva all'ora di inizio
     * - @throws SovrapposizioneException se l'aula è occupata o il docente è
     * impegnato nella fascia
     * - @throws ErroreArchivioException se il salvataggio su file non riesce
     */
    public void inserisciPrenotazioneSingola(Aula aula, Docente docente, TipoAttivita tipo, String denominazione, LocalDate data, LocalTime oraInizio,
            LocalTime oraFine) throws SovrapposizioneException, ErroreArchivioException {
        this.gestorePrenotazioni.inserisciSingola(aula, docente, tipo, denominazione, data, oraInizio, oraFine);
        salvaArchivio();
    }

    /**
     * - @brief Inserisce una serie di prenotazioni settimanali e salva i dati.
     * -
     * - @param aula l'aula da prenotare
     * - @param docente il docente responsabile
     * - @param tipo il tipo di attività
     * - @param denominazione il nome del corso o dell'evento
     * - @param dataPrimaOccorrenza la data della prima occorrenza
     * - @param oraInizio l'ora di inizio di ogni occorrenza
     * - @param oraFine l'ora di fine di ogni occorrenza
     * - @param dataTermine la data dell'ultima occorrenza possibile, inclusa
     * - @throws SovrapposizioneException se almeno un'occorrenza è in conflitto;
     * non viene inserita nessuna occorrenza
     * - @throws ErroreArchivioException se il salvataggio su file non riesce
     */
    public void inserisciPrenotazioneRicorrente(Aula aula, Docente docente, TipoAttivita tipo, String denominazione, LocalDate dataPrimaOccorrenza,
            LocalTime oraInizio, LocalTime oraFine, LocalDate dataTermine) throws SovrapposizioneException, ErroreArchivioException {
        this.gestorePrenotazioni.inserisciRicorrente(aula, docente, tipo, denominazione, dataPrimaOccorrenza, oraInizio, oraFine, dataTermine);
        salvaArchivio();
    }

    /**
     * - @brief Cancella una singola prenotazione e salva i dati.
     * -
     * - @param codice il codice della prenotazione da cancellare
     * - @throws ElementoNonTrovatoException se non esiste una prenotazione con quel
     * codice
     * - @throws ErroreArchivioException se il salvataggio su file non riesce
     */
    public void cancellaPrenotazione(int codice) throws ElementoNonTrovatoException, ErroreArchivioException {
        // Dell'eleminazione e ne occupa direttamente la classe GestorePrenotazione.java
        this.gestorePrenotazioni.cancella(codice);
        salvaArchivio();
    }

    /**
     * - @brief Cancella le occorrenze future di una serie e salva i dati.
     * -
     * - @param idSerie l'identificativo della serie
     * - @param dataRiferimento la data oltre la quale le occorrenze vengono
     * cancellate
     * - @throws ErroreArchivioException se il salvataggio su file non riesce
     */
    public void cancellaFutureDellaSerie(String idSerie, LocalDate dataRiferimento) throws ErroreArchivioException {
        if (this.gestorePrenotazioni.cancellaFutureDellaSerie(idSerie, dataRiferimento) > 0) {
            salvaArchivio();
        }
    }

    // --- Disponibilità, consultazione e filtri ---

    /**
     * @brief Ricerca le aule disponibili in una specifica data e fascia oraria
     *        (RF-PRC-04).
     *
     * @param data      la data in cui verificare la disponibilità
     * @param oraInizio l'ora di inizio della fascia oraria
     * @param oraFine   l'ora di fine della fascia oraria, successiva all'ora di
     *                  inizio
     * @return la lista delle aule libere nella fascia oraria indicata
     */
    public List<Aula> auleDisponibili(LocalDate data, LocalTime oraInizio, LocalTime oraFine) {
        return this.gestorePrenotazioni.aulePerFascia(this.gestoreAule.getTutte(), data, oraInizio, oraFine);
    }

    /**
     * @brief Restituisce tutte le prenotazioni ordinate cronologicamente per data e
     *        ora (RF-PRG-01).
     *
     * @param crescente {@code true} per ordine crescente, {@code false} per ordine
     *                  decrescente
     * @return la lista ordinata delle prenotazioni
     */
    public List<Prenotazione> getPrenotazioniOrdinate(boolean crescente) {
        return this.gestorePrenotazioni.getTutteOrdinate(crescente);
    }

    /**
     * @brief Filtra le prenotazioni di una specifica aula mantenendo l'ordine
     *        cronologico (RF-PRG-02).
     *
     * @param codiceAula il codice dell'aula su cui filtrare
     * @param crescente  {@code true} per ordine crescente, {@code false} per ordine
     *                   decrescente
     * @return la lista ordinata delle prenotazioni associate all'aula
     * @throws ElementoNonTrovatoException se non esiste un'aula con quel codice
     */
    public List<Prenotazione> filtraPrenotazioniPerAula(String codiceAula, boolean crescente) throws ElementoNonTrovatoException {

        // Verifichiamo prima l'esistenza effettiva dell'aula
        Aula aula = this.gestoreAule.cercaPerCodice(codiceAula);

        if (aula == null) {
            throw new ElementoNonTrovatoException();
        }

        // Sulla base del valore booleano crescente dovremmo invertire o meno la lista filtrata
        List<Prenotazione> listaFiltrataPerAula = new ArrayList<>(this.gestorePrenotazioni.filtraPerAula(aula));
        if (!crescente) {
            Collections.reverse(listaFiltrataPerAula);
        }
        return listaFiltrataPerAula;

    }

    /**
     * @brief Filtra le prenotazioni di uno specifico docente mantenendo l'ordine
     *        cronologico (RF-PRG-03).
     *
     * @param emailDocente l'e-mail istituzionale del docente su cui filtrare
     * @param crescente    {@code true} per ordine crescente, {@code false} per
     *                     ordine decrescente
     * @return la lista ordinata delle prenotazioni associate al docente
     * @throws ElementoNonTrovatoException se non esiste un docente con quell'e-mail
     */
    public List<Prenotazione> filtraPrenotazioniPerDocente(String emailDocente, boolean crescente) throws ElementoNonTrovatoException {

        // Verifichiamo prima l'esistenza effettiva del Docente 
        Docente docente = this.gestoreDocenti.cercaPerEmail(emailDocente);

        if (docente == null) {
            throw new ElementoNonTrovatoException();
        }

        // Alla stregua del metodo precedente verifichiamo il valore booleano
        List<Prenotazione> listaFiltrataPerDocente = new ArrayList<>(this.gestorePrenotazioni.filtraPerDocente(docente));
        if (!crescente) {
            Collections.reverse(listaFiltrataPerDocente);
        }
        return listaFiltrataPerDocente;
    }

    /**
     * @brief Filtra le prenotazioni per aula e docente mantenendo l'ordine
     *        cronologico (RF-PRG-02, RF-PRG-03).
     *
     * @param codiceAula   il codice dell'aula su cui filtrare
     * @param emailDocente l'e-mail istituzionale del docente su cui filtrare
     * @param crescente    {@code true} per ordine crescente, {@code false} per
     *                     ordine decrescente
     * @return la lista ordinata delle prenotazioni che soddisfano entrambi i filtri
     * @throws ElementoNonTrovatoException se il codice aula o l'e-mail del docente
     *                                     non esistono
     */
    public List<Prenotazione> filtraPrenotazioni(String codiceAula, String emailDocente, boolean crescente) throws ElementoNonTrovatoException {

        // Verifichiamo l'esistenza sia dell'Aula che del Docente
        Aula aula = this.gestoreAule.cercaPerCodice(codiceAula);
        Docente docente = this.gestoreDocenti.cercaPerEmail(emailDocente);

        if (aula == null || docente == null) {
            throw new ElementoNonTrovatoException();
        }

        // Se entrambi esistono allora prendiamo prima la lista della Prenotazioni ordinate per Aula e poi la filtriamo per docente
        List<Prenotazione> listaFiltrataPerDocenteAula = new ArrayList<>();

        for (Prenotazione prenotazione : this.gestorePrenotazioni.filtraPerAula(aula)) {

            // Se il docente coincide la salviamo nella lista locale, (il metodo equals è stato Overridato nella classe Docente)
            if (prenotazione.getDocente().equals(docente)) {
                listaFiltrataPerDocenteAula.add(prenotazione);
            }
        }

        // Controlliamo l'ordine richiesto 
        if (!crescente) {
            Collections.reverse(listaFiltrataPerDocenteAula);
        }
        return listaFiltrataPerDocenteAula;
    }

    /**
     * @brief Restituisce le occorrenze future di una serie ricorrente (RF-PRG-05).
     *
     * @param idSerie         l'identificativo della serie
     * @param dataRiferimento la data oltre la quale selezionare le occorrenze
     *                        future
     * @return la lista delle prenotazioni future appartenenti alla serie
     * @throws ElementoNonTrovatoException se non esiste una serie con
     *                                     quell'identificativo
     */
    public List<Prenotazione> getFutureDellaSerie(String idSerie, LocalDate dataRiferimento) throws ElementoNonTrovatoException {

        // Controllo preventivo 
        if (idSerie == null) {
            throw new ElementoNonTrovatoException();
        }

        // Salviamo la lista delle Prenotazioni per filtrare solo quelle future alla data di riferimento
        List<Prenotazione> listaPrenotazioniFuture = new ArrayList<>();
        boolean flagEsistenza = false;

        for (Prenotazione prenotazione : this.gestorePrenotazioni.getTutteOrdinate(true)) {
            if ((prenotazione.getIdSerie() != null) && prenotazione.getIdSerie().compareTo(idSerie) == 0) {
                flagEsistenza = true;
                if (prenotazione.isFutura(dataRiferimento)) {
                    listaPrenotazioniFuture.add(prenotazione);
                }
            }
        }

        if (!flagEsistenza) {
            throw new ElementoNonTrovatoException();
        }
        return listaPrenotazioniFuture;
    }

    /**
     * 
     * @return l'orario dell'ultimo salvataggio effettuato sull'archivio
     */
    public LocalDateTime getUltimoSalvataggio() {
        return ultimoSalvataggio;
    }
}