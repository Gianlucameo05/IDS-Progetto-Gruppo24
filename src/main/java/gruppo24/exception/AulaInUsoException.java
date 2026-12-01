package gruppo24.exception;

import gruppo24.model.Aula;

/**
 * @brief Eccezione sollevata quando si tenta di eliminare un'aula associata a prenotazioni.
 */
public class AulaInUsoException extends EccezioneGenerica {

    /**
     * @brief Costruisce l'eccezione specificando l'aula attualmente impegnata.
     *
     * @param aula Oggetto Aula che risulta associato ad almeno una prenotazione.
     */
    public AulaInUsoException(Aula aula) {
        super(aula != null
                ? "Aula (" + aula.getNome() + ") con Codice (" + aula.getCodice() + ") ha delle prenotazioni associate"
                : "Aula con prenotazioni associate");
    }
}
