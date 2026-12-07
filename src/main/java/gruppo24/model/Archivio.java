package gruppo24.model;

import java.io.File;
import java.util.List;
import gruppo24.exception.*;

/**
 * @brief Gestisce il salvataggio e la lettura dei dati nel file dell'archivio.
 */
public class Archivio {
    private final File archivio;

    /**
     * @brief Crea un archivio che usa il file "archivio.txt" (RNF-03).
     */
    public Archivio() {
        this.archivio = new File("archivio.txt");
    }
    
    /**
     * @brief Crea un archivio che usa il file indicato.
     * Serve ai test per lavorare su un file di prova senza toccare il vero archivio.txt.
     * 
     * @param archivio  il file da usare come archivio
     */
    public Archivio(File archivio) {
        this.archivio =archivio;
    }

    /**
     * @brief Salva su file tutti i dati dell'applicazione.
     * 
     * @param aule  la lista delle aule da salvare
     * @param docenti  la lista dei docenti da salvare
     * @param prenotazioni  la lista delle prenotazioni da salvare
     * @throws ErroreArchivioException  se il file non è scrivibile
     */
    public void salva(List<Aula> aule, List<Docente> docenti, List<Prenotazione> prenotazioni) throws ErroreArchivioException { 
        throw new UnsupportedOperationException(); 
    }

    /**
     * @brief Legge dal file tutti i dati dell'applicazione. 
     * 
     * @return  i dati letti, vuoti se il file non esiste
     * @throws ErroreArchivioException  se il file non è leggibile
     */
    public DatiArchivio carica() throws ErroreArchivioException {
        throw new UnsupportedOperationException();
    }
}
