package gruppo24.exception;

/**
 * @brief Eccezione sollevata in caso di errori durante la lettura o la
 *        scrittura dell'archivio su file.
 */
public class ErroreArchivioException extends EccezioneGenerica {

    /**
     * @brief Costruttore predefinito.
     *
     *        Inizializza l'eccezione con il messaggio predefinito di errore
     *        dell'archivio.
     */
    public ErroreArchivioException() {
        super("Errore da archivio\n");
    }
}
