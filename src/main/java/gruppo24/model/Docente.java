package gruppo24.model;

public class Docente {

    // Attributi privati, non final in quanto tutti modificabili
    private String nome;
    private String cognome;
    private String email;

    // Costruttore d'istanza che inizializza tutti i parametri dell'oggetto
    public Docente(String nome, String cognome, String email) {

        this.nome = nome;
        this.cognome = cognome;
        this.email = email;

    }

    // Metodi standard Getter
    public String getNome() {
        return nome;
    }

    public String getCognome() {
        return cognome;
    }

    public String getEmail() {
        return email;
    }

    // Metodi standard Setter
    public void setNome(String nome) {
        this.nome = nome;
    }

    public void setCognome(String cognome) {
        this.cognome = cognome;
    }

    public void setEmail(String email) {
        this.email = email;
    }

}
