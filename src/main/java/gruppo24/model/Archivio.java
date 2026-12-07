package gruppo24.model;

import java.io.BufferedWriter;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import gruppo24.exception.*;
import java.io.IOException;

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
        this.archivio = archivio;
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
        
        /* Il file viene aperto in scrittura con codifica UTF-8, così le lettere accentate vengono salvate correttamente.
           Se il file non esiste viene creato, altrimenti viene sovrascritto. 
           Alla fine del try il file viene chiuso automaticamente, anche in caso di errore. */
        try (BufferedWriter writer = Files.newBufferedWriter(archivio.toPath(), StandardCharsets.UTF_8)) {

            // ==== SEZIONE AULE ====
            // Titolo della sezione e riga con i nomi dei campi
            writer.write("[AULE]");
            writer.newLine();
            writer.write("codice; nome; edificio; piano; capienza");
            writer.newLine();

            /* In lettura ogni riga viene divisa in campi a ogni ';' (con split).
               Se un testo contenesse un ';', la riga avrebbe un campo in più e il file risulterebbe corrotto.
               Per questo nei testi ogni ';' diventa ','. */
            for (Aula a : aule) {
                String codice = a.getCodice().replace(";", ",");
                String nome = a.getNome().replace(";", ",");
                String edificio = a.getEdificio().replace(";", ",");

                writer.write(codice + ";" + nome + ";" + edificio + ";" + a.getPiano() + ";" + a.getCapienza());
                writer.newLine();
            }

            // ==== SEZIONE DOCENTI ====
            writer.write("[DOCENTI]");
            writer.newLine();
            writer.write("nome; cognome; email");
            writer.newLine();

            // Una riga per ogni docente
            for (Docente d : docenti) {
                String nome = d.getNome().replace(";", ",");
                String cognome = d.getCognome().replace(";", ",");
                String email = d.getEmail().replace(";", ",");

                writer.write(nome + ";" + cognome + ";" + email);
                writer.newLine();
            }

            // ==== SEZIONE PRENOTAZIONI ====
            writer.write("[PRENOTAZIONI]");
            writer.newLine();
            writer.write("codice; codiceAula; emailDocente; tipoAttivita; denominazione; data; oraInizio; oraFine; idSerie");
            writer.newLine();

            // Una riga per ogni prenotazione
            for (Prenotazione p : prenotazioni) {
                // Di aula e docente si salvano solo codice ed email
                String codiceAula = p.getAula().getCodice().replace(";", ",");
                String emailDocente = p.getDocente().getEmail().replace(";", ",");
                String denominazione = p.getDenominazione().replace(";", ",");

                // idSerie è null per le prenotazioni singole: nel file si scrive vuoto. 
                String idSerie = "";
                if(p.getIdSerie() != null) {
                    idSerie = p.getIdSerie().replace(";", ",");
                }

                // name() trasforma l'enum in testo (es. LEZIONE -> "LEZIONE")
                writer.write(p.getCodice() + ";" + codiceAula + ";" + emailDocente + ";" 
                      + p.getTipoAttivita().name() + ";" + denominazione + ";" 
                      + p.getData() + ";" + p.getOraInizio() + ";" + p.getOraFine() + ";" + idSerie);
                writer.newLine();
            }

        } catch(IOException e) {
            /* Se la scrittura fallisce (es. permessi negati o percorso non valido) Java lancia IOException.
               Al suo posto viene lanciata ErroreArchivioException, l'eccezione del progetto,
               che viene catturata dal controller, il quale mostra il messaggio all'utente. */
            throw new ErroreArchivioException();
        }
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
