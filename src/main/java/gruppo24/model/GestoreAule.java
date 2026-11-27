package gruppo24.model;

import java.util.ArrayList;
import java.util.List;

import gruppo24.exception.*;

/**
 * @brief Gestisce l'insieme delle aule del dipartimento.
 */
public class GestoreAule {
    private List<Aula> aule;

    /**
     * @brief Crea un gestore senza aule.
     */
    public GestoreAule(){
        this.aule = new ArrayList<>();
    }

    /**
     * @brief Inserisce una nuova aula.
     * 
     * @param aula  l'aula da inserire  
     * @throws ElementoDuplicatoException  se esiste già un'aula con lo stesso codice
     */
    public void inserisci(Aula aula) throws ElementoDuplicatoException {
        throw new ElementoDuplicatoException();
    }

    /**
     * @brief Modifica i dati di un'aula esistente
     * 
     * @param codice  il codice dell'aula da modificare
     * @param nuoviDati  l'aula con i nuovi dati
     * @throws ElementoNonTrovatoException  se non esiste un'aula con quel codice
     */
    public void modifica (String codice, Aula nuoviDati) throws ElementoNonTrovatoException {
        throw new ElementoNonTrovatoException();
    }

    /**
     * @brief Elimina un'aula.
     * @param codice  il codice dell'aula da eliminare
     * @throws ElementoNonTrovatoException  se non esiste un'aula con quel codice
     */
    public void elimina (String codice) throws ElementoNonTrovatoException {
        throw new ElementoNonTrovatoException();
    }






    public Aula cercaPerCodice(String codice) {
         return null;
    }

}
