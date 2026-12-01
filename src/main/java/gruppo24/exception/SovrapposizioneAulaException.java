package gruppo24.exception;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * @brief Eccezione sollevata quando un'aula risulta già occupata nella fascia
 *        oraria richiesta.
 */
public class SovrapposizioneAulaException extends SovrapposizioneException {

    /**
     * @brief Costruttore per conflitto su una prenotazione singola.
     *
     * @param data   Data in cui l'aula risulta già occupata.
     * @param inizio Ora di inizio della fascia oraria in conflitto.
     * @param fine   Ora di fine della fascia oraria in conflitto.
     */
    public SovrapposizioneAulaException(LocalDate data, LocalTime inizio, LocalTime fine) {
        super("l'aula è già occupata il " + data + " dalle " + inizio + " alle " + fine);
    }

    /**
     * @brief Costruttore per conflitto su una serie di prenotazioni ricorrenti.
     *
     * @param date Lista delle date in cui l'aula risulta già occupata.
     */
    public SovrapposizioneAulaException(List<LocalDate> date) {
        super("l'aula è già occupata nelle date " + date);
    }
}
