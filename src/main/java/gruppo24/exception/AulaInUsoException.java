package gruppo24.exception;

import gruppo24.model.Aula;

public class AulaInUsoException extends EccezioneGenerica {

    public AulaInUsoException(Aula aula) {
        super(aula != null
                ? "Aula (" + aula.getNome() + ") con Codice (" + aula.getCodice() + ") ha delle prenotazioni associate"
                : "Aula con prenotazioni associate");
    }
}
