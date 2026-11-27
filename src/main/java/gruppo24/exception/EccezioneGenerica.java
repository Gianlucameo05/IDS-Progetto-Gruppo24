package gruppo24.exception;

public class EccezioneGenerica extends Exception {

    // Definisco una stringa di preset statica per una generica eccezione del sistema
    private final static String preset = "Eccezione sollevata: ";

    public EccezioneGenerica() {
        super(preset);
    }

    /*
     * Definisco il costruttore con parametro da stringa in modo che
     * le eccezioni figlie possano invocarlo aggiungendo dettagli
     */
    public EccezioneGenerica(String dettaglioString) {
        super(preset + dettaglioString);
    }

}
