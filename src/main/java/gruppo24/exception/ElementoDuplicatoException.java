package gruppo24.exception;

/**
 * @brief Eccezione sollevata quando si tenta di inserire un elemento già presente nell'archivio.
 */
public class ElementoDuplicatoException extends EccezioneGenerica {

    /**
     * @brief Costruttore predefinito.
     *
     *        Inizializza l'eccezione passando alla superclasse il messaggio di
     *        dettaglio
     *        relativo al rilevamento di un elemento duplicato.
     */
    public ElementoDuplicatoException() {
        super("trovato un elemento duplicato\n");
    }
}
