package gruppo24.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

/**
 * @brief Rappresenta la prenotazione di un'aula da parte di un docente.
 * Se la prenotazione fa parte di una serie ricorrente ha un idSerie, altrimenti idSerie è null.
 */
public class Prenotazione {
    private final int codice;
    private final LocalDate data;
    private final LocalTime oraInizio;
    private final LocalTime oraFine;
    private final Docente docente;
    private final TipoAttivita tipoAttivita;
    private final String denominazione;
    private final Aula aula;
    private final String idSerie;

    /**
     * @brief Crea una nuova prenotazione.
     *
     * @param codice  codice della prenotazione
     * @param data  data della prenotazione
     * @param oraInizio  ora di inizio
     * @param oraFine  ora di fine, dopo l'ora di inizio
     * @param docente  docente che prenota
     * @param tipoAttivita  tipo di attività
     * @param denominazione  nome del corso o dell'evento
     * @param aula  aula prenotata
     * @param idSerie  codice della serie, null se la prenotazione è singola
     */
    public Prenotazione(int codice, LocalDate data, LocalTime oraInizio, LocalTime oraFine,
            Docente docente, TipoAttivita tipoAttivita, String denominazione, Aula aula, String idSerie) {
        this.codice = codice;
        this.data = data;                       
        this.oraInizio = oraInizio;
        this.oraFine = oraFine;
        this.docente = docente;
        this.tipoAttivita = tipoAttivita;
        this.denominazione = denominazione;
        this.aula = aula;
        this.idSerie = idSerie;
    }

    /**
     * @brief Restituisce la data della prenotazione.
     *
     * @return la data
     */
    public LocalDate getData() {
        return this.data;
    }

    /**
     * @brief Restituisce l'ora di inizio.
     *
     * @return l'ora di inizio
     */
    public LocalTime getOraInizio() {
        return this.oraInizio;
    }

    /**
     * @brief Restituisce l'ora di fine.
     *
     * @return l'ora di fine
     */
    public LocalTime getOraFine() {
        return this.oraFine;
    }

    /**
     * @brief Restituisce il codice della prenotazione.
     *
     * @return il codice
     */
    public int getCodice() {
        return this.codice;
    }

    /**
     * @brief Restituisce il docente della prenotazione.
     *
     * @return il docente
     */
    public Docente getDocente() {
        return this.docente;
    }

    /**
     * @brief Restituisce il tipo di attività.
     *
     * @return il tipo di attività
     */
    public TipoAttivita getTipoAttivita() {
        return this.tipoAttivita;
    }

    /**
     * @brief Restituisce la denominazione dell'attività.
     *
     * @return la denominazione
     */
    public String getDenominazione() {
        return this.denominazione;
    }

    /**
     * @brief Restituisce l'aula prenotata.
     *
     * @return l'aula
     */
    public Aula getAula() {
        return this.aula;
    }

    /**
     * @brief Restituisce il codice della serie.
     *
     * @return l'idSerie, oppure null se la prenotazione è singola
     */
    public String getIdSerie() {
        return this.idSerie;
    }

    /**
     * @brief Controlla se la prenotazione è successiva ad una determinata data.
     *
     * @param dataRiferimento  la data da confrontare
     * @return true se la prenotazione inizia dopo dataRiferimento.
     */
    public boolean isFutura(LocalDate dataRiferimento) {
        return this.data.isAfter(dataRiferimento);
    }

    /**
     * @brief Controlla se la prenotazione è già conclusa rispetto a un determinato momento.
     * 
     * La prenotazione è conclusa se il suo giorno è precedente a quello di riferimento, 
     * oppure se è lo stesso giorno e l'ora di fine non è successiva all'ora di riferimento.
     * 
     * @param momentoRiferimento  data e ora da confrontare
     * @return true se la prenotazione è conclusa
     */
    public boolean isConclusa(LocalDateTime momentoRiferimento) {

        LocalDate giorno = momentoRiferimento.toLocalDate();
        LocalTime ora = momentoRiferimento.toLocalTime();

        return this.data.isBefore(giorno) || (this.data.equals(giorno) && !this.oraFine.isAfter(ora));
    }

    /**
     * @brief Controlla se la prenotazione si sovrappone a una fascia oraria.
     *
     * Considera intervalli semiaperti [inizio, fine): l'ora di inizio è inclusa,
     * mentre l'ora di fine è esclusa.
     * 
     * @param data  il giorno da controllare
     * @param inizio  ora di inizio della fascia
     * @param fine  ora di fine della fascia
     * @return true se la prenotazione e la fascia si sovrappongono
     */
    public boolean siSovrappone(LocalDate data, LocalTime inizio, LocalTime fine) {
        return this.data.equals(data) && this.oraInizio.isBefore(fine) && inizio.isBefore(this.oraFine);
    }

    /**
     * @brief Verifica l'uguaglianza logica tra questa prenotazione e un altro oggetto.
     *
     * Due istanze di Prenotazione sono considerate uguali se hanno lo stesso
     * codice identificativo univoco generato dal sistema.
     *
     * @param obj Oggetto da confrontare con la prenotazione corrente.
     * @return true se l'oggetto è una Prenotazione con lo stesso codice, false altrimenti.
     */
    @Override
    public boolean equals(Object obj) {
        if(this == obj)
            return true;

        if (!(obj instanceof Prenotazione))
            return false;

        Prenotazione other = (Prenotazione)obj;
        return this.codice == other.codice;
    }

    /**
     * @brief Calcola il codice hash della prenotazione in modo coerente con equals.
     *
     * Il valore hash è derivato dal codice identificativo della prenotazione.
     *
     * @return Codice hash della prenotazione.
     */
    @Override
    public int hashCode() {
        return Integer.hashCode(codice);
    }
}
