package gruppo24.model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;

import gruppo24.exception.*;

/**
 * @brief Gestisce l'insieme delle aule del dipartimento.
 */
public class GestoreAule {
    private final Map<String, Aula> mappaAule;

    /**
     * @brief Crea un gestore senza aule.
     */
    public GestoreAule(){
        this.mappaAule = new LinkedHashMap<>();
    }

    /**
     * @brief Inserisce una nuova aula.
     * 
     * @param aula  l'aula da inserire  
     * @throws ElementoDuplicatoException  se esiste già un'aula con lo stesso codice
     * @throws IllegalArgumentException  se l'aula è null
     */
    public void inserisci(Aula aula) throws ElementoDuplicatoException {
        
        // Un'aula null non si può inserire
        if(aula == null) {
            throw new IllegalArgumentException("L'aula non può essere null");
        }

        // Chiave della mappa: codice senza spazi all'inizio e alla fine e in maiuscolo
        String chiave = aula.getCodice().trim().toUpperCase();

        // Il codice deve essere univoco (RF-AUL-01): se esiste già, l'aula non viene inserita
        if(mappaAule.containsKey(chiave)) {
            throw new ElementoDuplicatoException();
        }

        mappaAule.put(chiave, aula);
    }

    /**
     * @brief Modifica i dati di un'aula esistente
     * 
     * @param codice  il codice dell'aula da modificare
     * @param nuoviDati  l'aula con i nuovi dati
     * @throws ElementoNonTrovatoException  se non esiste un'aula con quel codice
     * @throws IllegalArgumentException  se codice o nuoviDati sono null
     */
    public void modifica (String codice, Aula nuoviDati) throws ElementoNonTrovatoException {
        
        // Servono sia il codice sia i nuovi dati
        if(codice == null || nuoviDati == null) {
            throw new IllegalArgumentException("Codice e nuovi dati non possono essere null");
        }

        // Si cerca l'aula esistente con il codice normalizzato (trim e maiuscolo)
        Aula esistente = mappaAule.get(codice.trim().toUpperCase());
        if(esistente == null) {
            throw new ElementoNonTrovatoException();
        }

        /* Si aggiornano i campi dell'aula già presente, senza sostituirla con un nuovo oggetto (RF-AUL-02).
           Il codice non viene modificato */
        esistente.setNome(nuoviDati.getNome());
        esistente.setEdificio(nuoviDati.getEdificio());
        esistente.setPiano(nuoviDati.getPiano());
        esistente.setCapienza(nuoviDati.getCapienza());
    }

    /**
     * @brief Elimina un'aula.
     * 
     * @param codice  il codice dell'aula da eliminare
     * @throws ElementoNonTrovatoException  se non esiste un'aula con quel codice
     */
    public void elimina (String codice) throws ElementoNonTrovatoException {
        
        // Un codice null non corrisponde a nessuna aula
        if(codice == null) {
            throw new ElementoNonTrovatoException();
        }

        String chiave = codice.trim().toUpperCase();

        // Se non esiste un'aula con quel codice, non c'è niente da eliminare
        if(!mappaAule.containsKey(chiave)) {
            throw new ElementoNonTrovatoException();
        }

        /* L'aula viene rimossa dalla mappa. Il controllo che non abbia prenotazioni
           lo fa Applicazione prima di chiamare questo metodo (RF-AUL-03) */
        mappaAule.remove(chiave);
    }

    /**
     * @brief Restituisce tutte le aule.
     * 
     * @return  la lista di tutte le aule
     */
    public List<Aula> getTutte(){
        
        /* Restituisce una nuova lista con tutte le aule (RF-AUL-04). 
           È una copia: chi la riceve può modificarla senza cambiare la mappa del gestore */
        return new ArrayList<>(mappaAule.values());
    }

    /**
     * @brief Cerca un'aula per codice.
     * 
     * @param codice  il codice da cercare
     * @return  l'aula trovata, oppure null se non esiste
     */
    public Aula cercaPerCodice(String codice) {
        
        // Nessun codice da cercare
        if(codice == null) {
            return null;
        }

        /* Il codice viene normalizzato come nell'inserimento (trim e maiuscolo).
           get restituisce l'aula con quella chiave oppure null se non esiste (RF-AUL-05) */
        return mappaAule.get(codice.trim().toUpperCase());
    }

    /**
     * @brief Cerca le aule per nome.
     * 
     * @param nome il nome da cercare
     * @return la lista delle aule trovate, vuota se non ce ne sono
     */
    public List<Aula> cercaPerNome(String nome) {

        // Nessun nome da cercare: si restituiscono tutte le aule
        if(nome == null || nome.trim().isEmpty()) {
            return getTutte();
        }
        
        // Il testo cercato e i nomi delle aule vengono confrontati in minuscolo
        String filtro = nome.trim().toLowerCase();

        List<Aula> risultato = new ArrayList<>();
        for (Aula a : mappaAule.values()) {
            // contains: il nome dell'aula contiene il testo cercato (anche solo una parte)
            if (a.getNome().toLowerCase().contains(filtro)) {
                risultato.add(a);
            }
        }
        return risultato;
    }

    /**
     * @brief Cerca le aule con una capienza minima.
     * 
     * @param capienza la capienza minima richiesta
     * @return la lista delle aule con capienza maggiore o uguale, vuota se non ce ne sono
     * @throws IllegalArgumentException  se la capienza minima è negativa
     */
    public List<Aula> cercaPerCapienzaMinima(int capienza) {
        
        // Una capienza minima negativa non ha senso
        if(capienza < 0) {
            throw new IllegalArgumentException("La capienza minima non può essere negativa");
        }

        // Si tengono solo le aule con almeno quel numero di posti (RF-AUL-05)
        List<Aula> risultato = new ArrayList<>();
        for(Aula a : mappaAule.values()) {
            if(a.getCapienza() >= capienza) {
                risultato.add(a);
            }
        }
        return risultato;
    }

    /**
     * @brief Carica le aule lette dall'archivio all'avvio.
     * 
     * @param aule la lista di aule da caricare
     */
    public void carica(List<Aula> aule) {
        
        // Si riparte da una mappa vuota: le aule caricate sostituiscono quelle presenti
        mappaAule.clear();

        // Nessuna lista: il gestore resta vuoto
        if(aule == null) {
            return;
        }

        /* Ogni aula (non null) viene messa nella mappa.
           La chiave si calcola come in inserisci (trim e maiuscolo), così poi cercaPerCodice trova le aule caricate (RF-PER-02) */
        for (Aula a : aule) {
            if (a != null) {
                mappaAule.put(a.getCodice().trim().toUpperCase(), a);
            }
        }
    }
}
