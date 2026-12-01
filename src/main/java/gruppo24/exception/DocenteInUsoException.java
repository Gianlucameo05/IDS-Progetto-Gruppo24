package gruppo24.exception;

import gruppo24.model.Docente;

public class DocenteInUsoException extends EccezioneGenerica {

    public DocenteInUsoException(Docente docente) {
        super(docente != null
                ? "Docente (" + docente.getNome() + " " + docente.getCognome() + ") con email (" + docente.getEmail()+ ") ha delle prenotazioni associate"
                : "Docente con prenotazioni associate");
    }
}
