package gruppo24.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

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
    }

    /**
     * @brief Restituisce la data della prenotazione.
     *
     * @return la data
     */
    public LocalDate getData() {
        return null;
    }

    /**
     * @brief Restituisce l'ora di inizio.
     *
     * @return l'ora di inizio
     */
    public LocalTime getOraInizio() {
        return null;
    }

    /**
     * @brief Restituisce l'ora di fine.
     *
     * @return l'ora di fine
     */
    public LocalTime getOraFine() {
        return null;
    }

    /**
     * @brief Restituisce il codice della prenotazione.
     *
     * @return il codice
     */
    public int getCodice() {
        return 0;
    }

    /**
     * @brief Restituisce il docente della prenotazione.
     *
     * @return il docente
     */
    public Docente getDocente() {
        return null;
    }

    /**
     * @brief Restituisce il tipo di attività.
     *
     * @return il tipo di attività
     */
    public TipoAttivita getTipoAttivita() {
        return null;
    }

    /**
     * @brief Restituisce la denominazione dell'attività.
     *
     * @return la denominazione
     */
    public String getDenominazione() {
        return null;
    }

    /**
     * @brief Restituisce l'aula prenotata.
     *
     * @return l'aula
     */
    public Aula getAula() {
        return null;
    }

    /**
     * @brief Restituisce il codice della serie.
     *
     * @return l'idSerie, oppure null se la prenotazione è singola
     */
    public String getIdSerie() {
        return null;
    }

    /**
     * @brief Controlla se la prenotazione è dopo un certo momento.
     *
     * @param dataRiferimento  il momento da confrontare
     * @return true se la prenotazione inizia dopo dataRiferimento
     */
    public boolean isFutura(LocalDateTime dataRiferimento) {
        return false;
    }

    /**
     * @brief Controlla se la prenotazione si sovrappone a una fascia oraria.
     *
     * @param data  il giorno da controllare
     * @param inizio  ora di inizio della fascia
     * @param fine  ora di fine della fascia
     * @return true se la prenotazione e la fascia si sovrappongono
     */
    public boolean siSovrappone(LocalDate data, LocalTime inizio, LocalTime fine) {
        return false;
    }
}

