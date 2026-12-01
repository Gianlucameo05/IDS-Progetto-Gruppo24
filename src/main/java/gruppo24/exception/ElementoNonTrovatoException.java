package gruppo24.exception;

/**
 * @brief Eccezione sollevata quando un elemento ricercato o da
 *        modificare/eliminare non è presente nell'archivio.
 */
public class ElementoNonTrovatoException extends EccezioneGenerica {

    /**
     * @brief Costruttore predefinito.
     *
     *        Inizializza l'eccezione passando alla superclasse il messaggio di
     *        dettaglio
     *        relativo all'assenza dell'elemento cercato.
     */
    public ElementoNonTrovatoException() {
        super("Elemento non trovato\n");
    }
}
