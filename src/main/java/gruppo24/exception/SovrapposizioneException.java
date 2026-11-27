package gruppo24.exception;

public class SovrapposizioneException extends EccezioneGenerica{
    
    public SovrapposizioneException(){
        super("Trovata una sovrapposizione di prenotazione\n");
    }
}
