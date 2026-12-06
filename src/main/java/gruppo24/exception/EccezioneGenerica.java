package gruppo24.exception;

/**
 * @brief Eccezione base personalizzata per la gestione degli errori.
 *
 *        Definisce un prefisso standard per i messaggi di errore e funge da
 *        superclasse per tutte le eccezioni specifiche del sistema.
 */
public class EccezioneGenerica extends Exception {

    private final static String preset = "Eccezione sollevata: ";

    /**
     * @brief Costruttore predefinito.
     *
     *        Inizializza l'eccezione con il messaggio di preset standard del
     *        sistema.
     */
    public EccezioneGenerica() {
        super(preset);
    }

    /**
     * @brief Costruttore con messaggio di dettaglio.
     *
     *        Permette alle sottoclassi o ai chiamanti di concatenare una
     *        descrizione
     *        specifica dell'errore al prefisso predefinito del sistema.
     *
     * @param dettaglioString Stringa contenente il dettaglio dell'eccezione.
     */
    public EccezioneGenerica(String dettaglioString) {
        super(preset + dettaglioString);
    }

}
