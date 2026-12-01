package gruppo24.exception;

public class SovrapposizioneException extends EccezioneGenerica {

    // Definiamo il costruttore protected in modo che possa essere chiamato solo
    // dalle figlie dirette
    protected SovrapposizioneException(String dettaglio) {
        super(dettaglio);
    }
}