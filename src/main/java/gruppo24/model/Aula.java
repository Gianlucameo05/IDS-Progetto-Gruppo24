package gruppo24.model;

/**
 * @brief Rappresenta un'aula universitaria prenotabile.
 *        Il codice identifica l'aula in modo univoco e non può essere
 *        modificato dopo l'inserimento.
 */
public class Aula {
    private final String codice;
    private String nome;
    private String edificio;
    private int piano;
    private int capienza;

    /**
     * @brief Crea una nuova aula.
     * 
     * @param codice   codice identificativo univoco dell'aula
     * @param nome     nome dell'aula
     * @param edificio edificio in cui si trova l'aula
     * @param piano    piano dell'edificio
     * @param capienza numero di posti, maggiore di 0
     */
    public Aula(String codice, String nome, String edificio, int piano, int capienza) {
        this.codice = codice;
        this.nome = nome;
        this.edificio = edificio;
        this.piano = piano;
        this.capienza = capienza;
    }

    /**
     * @brief Restituisce il codice identificativo dell'aula.
     * 
     * @return il codice dell'aula
     */
    public String getCodice() {
        return codice;
    }

    /**
     * @brief Restituisce il nome dell'aula.
     * 
     * @return il nome dell'aula
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Restituisce l'edificio in cui si trova l'aula.
     * 
     * @return l'edificio dell'aula
     */
    public String getEdificio() {
        return edificio;
    }

    /**
     * @brief Restituisce il piano dell'aula.
     * 
     * @return il piano dell'aula
     */
    public int getPiano() {
        return piano;
    }

    /**
     * @brief Restituisce la capienza dell'aula.
     * 
     * @return il numero di posti dell'aula
     */
    public int getCapienza() {
        return capienza;
    }

    /**
     * @brief Modifica il nome dell'aula.
     * 
     * @param nome il nuovo nome dell'aula
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * @brief Modifica l'edificio dell'aula.
     * 
     * @param edificio il nuovo edificio dell'aula
     */
    public void setEdificio(String edificio) {
        this.edificio = edificio;
    }

    /**
     * @brief Modifica il piano dell'aula.
     * 
     * @param piano il nuovo piano dell'aula
     */
    public void setPiano(int piano) {
        this.piano = piano;
    }

    /**
     * @brief Modifica la capienza dell'aula.
     * 
     * @param capienza la nuova capienza, maggiore di 0
     */
    public void setCapienza(int capienza) {
        this.capienza = capienza;
    }

    /**
     * @brief Verifica l'uguaglianza logica tra questa aula e un altro oggetto.
     *
     *        Due istanze di Aula sono considerate uguali se hanno lo stesso
     *        codice identificativo univoco.
     *
     * @param obj Oggetto da confrontare con l'aula corrente.
     * @return true se l'oggetto è un'Aula con lo stesso codice identificativo,
     *         false altrimenti.
     */
    @Override
    public boolean equals(Object obj) {
        throw new UnsupportedOperationException();
    }

    /**
     * @brief Calcola il codice hash dell'aula in modo coerente con equals.
     *
     *        Il valore hash è derivato dal codice identificativo dell'aula.
     *
     * @return Codice hash dell'aula.
     */
    @Override
    public int hashCode() {
        throw new UnsupportedOperationException();
    }
}
