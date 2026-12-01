package gruppo24.exception;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class SovrapposizioneDocenteException extends SovrapposizioneException {

    // Prenotazione singola
    public SovrapposizioneDocenteException(LocalDate data, LocalTime inizio, LocalTime fine) {
        super("il docente è già impegnato il " + data + " dalle " + inizio + " alle " + fine);
    }

    // Serie ricorrente: date in conflitto
    public SovrapposizioneDocenteException(List<LocalDate> date) {
        super("il docente è già impegnato nelle date " + date);
    }
}