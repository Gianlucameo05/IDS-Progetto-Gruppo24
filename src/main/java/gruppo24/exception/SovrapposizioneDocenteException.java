package gruppo24.exception;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * @brief Eccezione sollevata quando un docente risulta già impegnato in
 *        un'altra aula nella fascia oraria richiesta.
 */
public class SovrapposizioneDocenteException extends SovrapposizioneException {

    /**
     * @brief Costruttore per conflitto su una prenotazione singola.
     *
     * @param data   Data in cui il docente risulta già impegnato.
     * @param inizio Ora di inizio della fascia oraria in conflitto.
     * @param fine   Ora di fine della fascia oraria in conflitto.
     */
    public SovrapposizioneDocenteException(LocalDate data, LocalTime inizio, LocalTime fine) {
        super("il docente è già impegnato il " + data + " dalle " + inizio + " alle " + fine);
    }

    /**
     * @brief Costruttore per conflitto su una serie di prenotazioni ricorrenti.
     *
     * @param date Lista delle date in cui il docente risulta già impegnato.
     */
    public SovrapposizioneDocenteException(List<LocalDate> date) {
        super("il docente è già impegnato nelle date " + date);
    }
}