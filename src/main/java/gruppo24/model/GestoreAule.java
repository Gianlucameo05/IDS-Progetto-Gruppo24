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
     */
    public void modifica (String codice, Aula nuoviDati) throws ElementoNonTrovatoException {
        throw new UnsupportedOperationException();
    }

    /**
     * @brief Elimina un'aula.
     * 
     * @param codice  il codice dell'aula da eliminare
     * @throws ElementoNonTrovatoException  se non esiste un'aula con quel codice
     */
    public void elimina (String codice) throws ElementoNonTrovatoException {
        throw new UnsupportedOperationException();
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
        throw new UnsupportedOperationException();
    }

    /**
     * @brief Cerca le aule con una capienza minima.
     * @param capienza la capienza minima richiesta
     * @return la lista delle aule con capienza maggiore o uguale, vuota se non ce ne sono
     */
    public List<Aula> cercaPerCapienzaMinima(int capienza) {
        throw new UnsupportedOperationException();
    }

    /**
     * @brief Carica le aule lette dall'archivio all'avvio.
     * 
     * @param aule la lista di aule da caricare
     */
    public void carica(List<Aula> aule) {
        throw new UnsupportedOperationException();
    }
}
