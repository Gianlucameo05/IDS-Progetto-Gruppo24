package gruppo24.model;

public class Aula {
    private String codice;
    private String nome;
    private String edificio;
    private int piano;
    private int capienza;
    
    public Aula(String codice, String nome, String edificio, int piano, int capienza) {
        this.codice=codice;
        this.nome=nome;
        this.edificio=edificio;
        this.piano=piano;
        this.capienza=capienza;
    }
}
