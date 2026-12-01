package gruppo24.exception;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class SovrapposizioneAulaException extends SovrapposizioneException {

    // Prenotazione singola
    public SovrapposizioneAulaException(LocalDate data, LocalTime inizio, LocalTime fine) {
        super("l'aula è già occupata il " + data + " dalle " + inizio + " alle " + fine);
    }

    // Serie ricorrente: date in conflitto
    public SovrapposizioneAulaException(List<LocalDate> date) {
        super("l'aula è già occupata nelle date " + date);
    }
}
