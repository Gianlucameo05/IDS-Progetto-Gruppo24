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
     * @throws IllegalArgumentException  se codice, nome o edificio sono vuoti o la capienza non è maggiore di 0
     */
    public Aula(String codice, String nome, String edificio, int piano, int capienza) {
        
        // Il codice non ha un setter (non è modificabile), quindi viene controllato qui
        if(codice == null || codice.trim().isEmpty()) {
            throw new IllegalArgumentException("Il codice dell'aula non può essere vuoto");
        }
        this.codice = codice;
        
        // Gli altri campi passano dai setter che contengono già i controlli
        setNome(nome);
        setEdificio(edificio);
        setPiano(piano);
        setCapienza(capienza);
    }

    /**
     * @brief Restituisce il codice identificativo dell'aula.
     * 
     * @return  il codice dell'aula
     */
    public String getCodice() {
        return codice;
    }

    /**
     * @brief Restituisce il nome dell'aula.
     * 
     * @return  il nome dell'aula
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Restituisce l'edificio in cui si trova l'aula.
     * 
     * @return  l'edificio dell'aula
     */
    public String getEdificio() {
        return edificio;
    }

    /**
     * @brief Restituisce il piano dell'aula.
     * 
     * @return  il piano dell'aula
     */
    public int getPiano() {
        return piano;
    }

    /**
     * @brief Restituisce la capienza dell'aula.
     * 
     * @return  il numero di posti dell'aula
     */
    public int getCapienza() {
        return capienza;
    }

    /**
     * @brief Modifica il nome dell'aula.
     * 
     * @param nome  il nuovo nome dell'aula
     * @throws IllegalArgumentException  se il nome è vuoto
     */
    public void setNome(String nome) {
        if(nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Il nome dell'aula non può essere vuoto");
        }
        this.nome = nome;
    }

    /**
     * @brief Modifica l'edificio dell'aula.
     * 
     * @param edificio  il nuovo edificio dell'aula
     * @throws IllegalArgumentException  se l'edificio è vuoto
     */
    public void setEdificio(String edificio) {
        if(edificio == null || edificio.trim().isEmpty()) {
            throw new IllegalArgumentException("L'edificio non può essere vuoto");
        }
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
     * @throws IllegalArgumentException  se la capienza non è maggiore di 0
     */
    public void setCapienza(int capienza) {
        if(capienza <= 0) {
            throw new IllegalArgumentException("La capienza deve essere maggiore di 0");
        }
        this.capienza = capienza;
    }

    /**
     * @brief Verifica l'uguaglianza logica tra questa aula e un altro oggetto.
     * Due istanze di Aula sono considerate uguali se hanno lo stesso codice identificativo univoco.
     *
     * @param obj  Oggetto da confrontare con l'aula corrente
     * @return  true se l'oggetto è un'Aula con lo stesso codice identificativo, false altrimenti
     */
    @Override
    public boolean equals(Object obj) {
        
        // Stesso oggetto in memoria: sicuramente uguale
        if(this == obj) {
            return true;
        }

        // Se obj è null o non è un'Aula, non può essere uguale
        if(!(obj instanceof Aula)) {
            return false;
        }

        // Due aule sono uguali se hanno lo stesso codice, senza contare spazi e maiuscole/minuscole
        Aula altra = (Aula) obj;
        return this.codice.trim().toUpperCase().equals(altra.codice.trim().toUpperCase());
    }

    /**
     * @brief Calcola il codice hash dell'aula in modo coerente con equals.
     * Il valore hash è derivato dal codice identificativo dell'aula.
     *
     * @return Codice hash dell'aula
     */
    @Override
    public int hashCode() {
        
        // Calcolato sul codice normalizzato: due aule uguali per equals devono avere lo stesso hashCode
        return codice.trim().toUpperCase().hashCode();
    }

    /**
     * @brief Restituisce il testo con cui l'aula viene mostrata, per esempio nei menu a tendina.
     * 
     * @return  il codice e il nome dell'aula, nella forma "codice - nome"
     */
    @Override
    public String toString() {
        return codice + " - " + nome;
    }
}
