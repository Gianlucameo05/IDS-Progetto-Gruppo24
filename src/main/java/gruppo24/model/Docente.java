package gruppo24.model;

/**
 * @brief Rappresenta un docente universitario registrato nel sistema.
 *
 *        Ogni docente è caratterizzato da nome, cognome ed e-mail istituzionale
 *        univoca, ed è associabile alle prenotazioni delle aule.
 */
public class Docente {

    // Attributi privati, non final in quanto tutti modificabili
    private String nome;
    private String cognome;
    private String email;

    /**
     * @brief Costruisce una nuova istanza di Docente.
     *
     * @param nome    Nome del docente.
     * @param cognome Cognome del docente.
     * @param email   Indirizzo e-mail istituzionale univoco del docente.
     */
    public Docente(String nome, String cognome, String email) {

        this.nome = nome;
        this.cognome = cognome;
        this.email = email;

    }

    /**
     * @brief Restituisce il nome del docente.
     *
     * @return Nome del docente.
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Restituisce il cognome del docente.
     *
     * @return Cognome del docente.
     */
    public String getCognome() {
        return cognome;
    }

    /**
     * @brief Restituisce l'e-mail istituzionale del docente.
     *
     * @return Indirizzo e-mail del docente.
     */
    public String getEmail() {
        return email;
    }

    /**
     * @brief Imposta o aggiorna il nome del docente.
     *
     * @param nome Nuovo nome da assegnare al docente.
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * @brief Imposta o aggiorna il cognome del docente.
     *
     * @param cognome Nuovo cognome da assegnare al docente.
     */
    public void setCognome(String cognome) {
        this.cognome = cognome;
    }

    /**
     * @brief Imposta o aggiorna l'e-mail istituzionale del docente.
     *
     * @param email Nuovo indirizzo e-mail istituzionale da assegnare al docente.
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * @brief Verifica l'uguaglianza logica tra questo docente e un altro oggetto.
     *
     *        Due istanze di Docente sono considerate uguali se hanno lo stesso
     *        indirizzo e-mail istituzionale.
     *
     * @param obj Oggetto da confrontare con il docente corrente.
     * @return true se l'oggetto è un Docente con la stessa e-mail istituzionale,
     *         false altrimenti.
     */
    @Override
    public boolean equals(Object obj) {

        if (obj == null) {
            return false;
        }

        if (obj == this) {
            return true;
        }

        if (obj instanceof Docente) {
            Docente altro = (Docente) obj;
            return this.email.equalsIgnoreCase(altro.email);
        }

        return false;
    }

    /**
     * @brief Calcola il codice hash del docente in modo coerente con equals.
     *
     *        Il valore hash è derivato dall'indirizzo e-mail istituzionale.
     *
     * @return Codice hash del docente.
     */
    @Override
    public int hashCode() {
        return this.email.toLowerCase().hashCode();
    }

    /**   
     * @brief Override del toString()
     * @return ritorna il nome e cognome del docente
     */
    @Override
    public String toString() {
        return this.nome + " " + this.cognome;
    }
}
