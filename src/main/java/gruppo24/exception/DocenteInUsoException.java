package gruppo24.exception;

import gruppo24.model.Docente;

/**
 * @brief Eccezione sollevata quando si tenta di eliminare un docente associato a prenotazioni.
 */
public class DocenteInUsoException extends EccezioneGenerica {

    /**
     * @brief Costruisce l'eccezione specificando il docente attualmente impegnato.
     *
     * @param docente Oggetto Docente che risulta associato ad almeno una
     *                prenotazione.
     */
    public DocenteInUsoException(Docente docente) {
        super(docente != null
                ? "Docente (" + docente.getNome() + " " + docente.getCognome() + ") con email (" + docente.getEmail()
                        + ") ha delle prenotazioni associate"
                : "Docente con prenotazioni associate");
    }
}
