package gruppo24.exception;

/**
 * @brief Eccezione base per i conflitti temporali nelle prenotazioni.
 *
 *        Raggruppa le eccezioni relative alla sovrapposizione di fascia oraria
 *        per una stessa aula o per uno stesso docente.
 */
public class SovrapposizioneException extends EccezioneGenerica {

    /**
     * @brief Costruttore protetto per le sottoclassi di sovrapposizione.
     *
     *        Accessibile esclusivamente alle sottoclassi dirette per specificare
     *        la natura del conflitto rilevato.
     *
     * @param dettaglio Descrizione dettagliata del conflitto temporale.
     */
    protected SovrapposizioneException(String dettaglio) {
        super(dettaglio);
    }
}