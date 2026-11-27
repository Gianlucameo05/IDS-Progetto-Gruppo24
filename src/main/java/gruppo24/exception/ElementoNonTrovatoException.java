package gruppo24.exception;

public class ElementoNonTrovatoException extends EccezioneGenerica{
    
    // Passo al costruttore di EccezioneGenerica il dettaglio 
    public ElementoNonTrovatoException(){
        super("Elemento non trovato\n");
    }
}
