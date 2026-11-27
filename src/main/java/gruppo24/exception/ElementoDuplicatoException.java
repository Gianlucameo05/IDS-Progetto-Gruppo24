package gruppo24.exception;

public class ElementoDuplicatoException extends EccezioneGenerica{
    
    // Passo al costruttore di EccezioneGenerica il dettaglio 
    public ElementoDuplicatoException (){
        super("trovato un elemento duplicato\n");
    }
}
