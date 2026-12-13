package gruppo24.model;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.time.format.DateTimeParseException;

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
                String edificio = a.getEdificio().name();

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

                // name() trasforma l'enum nel testo della costante (es. Lezione -> "Lezione")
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
     * @throws ErroreArchivioException  se il file non è leggibile o contiene dati non validi
     */
    public DatiArchivio carica() throws ErroreArchivioException {
        List<Aula> aule = new ArrayList<>();
        List<Docente> docenti = new ArrayList<>();
        List<Prenotazione> prenotazioni = new ArrayList<>();

        // Se il file non esiste (es. primo avvio) non è un errore: si restituiscono liste vuote (RNF-04)
        if(!archivio.exists()) {
            return new DatiArchivio(aule, docenti, prenotazioni);
        }

        /* Mappe temporanee usate per ritrovare l'aula e il docente di ogni prenotazione 
           a partire dal codice e dall'email scritti nel file */
        Map<String, Aula> mappaAule = new HashMap<>();
        Map<String, Docente> mappaDocenti = new HashMap<>();

        // Il file viene aperto in lettura con codifica UTF-8 e chiuso automaticamente alla fine del try
        try (BufferedReader reader = Files.newBufferedReader(archivio.toPath(), StandardCharsets.UTF_8)) {

            String sezione = "";  // sezione in cui ci si trova: "AULE", "DOCENTI" o "PRENOTAZIONI"
            String riga;

            // readLine() restituisce la riga successiva del file, oppure null quando il file è finito
            while ((riga = reader.readLine()) != null) {
                
                /* Le righe vuote vengono ignorate. trim() toglie gli spazi all'inizio e alla fine, 
                   così anche una riga che contiene solo spazi viene considerata vuota */
                if(riga.trim().isEmpty()) {
                    continue;
                }

                /* Se la riga è il titolo di una sezione, si annota in "sezione" quale parte del file inizia.
                   La riga successiva contiene solo i nomi dei campi, dunque viene letta e scartata. */
                if(riga.equals("[AULE]")) {
                    sezione = "AULE";
                    reader.readLine();
                    continue;
                }

                if(riga.equals("[DOCENTI]")) {
                    sezione = "DOCENTI";
                    reader.readLine();
                    continue;
                }

                if(riga.equals("[PRENOTAZIONI]")) {
                    sezione = "PRENOTAZIONI";
                    reader.readLine();
                    continue;
                }

                /* La riga viene divisa nei suoi campi a ogni ';'. Il -1 fa tenere anche i campi vuoti 
                   alla fine della riga (idSerie delle prenotazioni singole) */
                String[] campi = riga.split(";", -1);

                if(sezione.equals("AULE")) {
                    // Formato: codice; nome; edificio; piano; capienza
                    if(campi.length != 5) {
                        throw new ErroreArchivioException();
                    }
                
                    /* piano e capienza nel file sono testo, dunque parseInt li trasforma in numeri interi, 
                       come richiesto dal costruttore di Aula */
                    Edificio edificio = Edificio.valueOf(campi[2]);
                    int piano = Integer.parseInt(campi[3]);
                    int capienza = Integer.parseInt(campi[4]);
                    Aula aula = new Aula(campi[0], campi[1], edificio, piano, capienza);

                    aule.add(aula);

                    /* L'aula viene salvata anche nella mappa: chiave = codice dell'aula, valore = oggetto Aula.
                       Serve alle prenotazioni che tramite il codice ritrovano l'aula corrispondente. 
                       Dal codice vengono tolti gli spazi e viene messo in maiuscolo, 
                       in modo che "a01" e "A01" vengano considerati la stessa aula. */
                    mappaAule.put(campi[0].trim().toUpperCase(), aula);      
                
                } else if (sezione.equals("DOCENTI")) {
                    // Formato: nome; cognome; email
                    if(campi.length != 3) {
                        throw new ErroreArchivioException();
                    }

                    Docente docente = new Docente(campi[0], campi[1], campi[2]);

                    docenti.add(docente);

                    /* Il docente viene salvato anche nella mappa: chiave = email, valore = oggetto Docente.
                       Serve alle prenotazioni, che tramite l'email ritrovano il docente corrispondente. 
                       Dall'email vengono tolti gli spazi e viene messa in minuscolo. */
                    mappaDocenti.put(campi[2].trim().toLowerCase(), docente);
               
                } else if (sezione.equals("PRENOTAZIONI")) {
                    // Formato: codice; codiceAula; emailDocente; tipoAttivita; denominazione; data; oraInizio; oraFine; idSerie
                    if(campi.length != 9) {
                        throw new ErroreArchivioException();
                    }

                    /* Si cercano nelle mappe gli oggetti Aula e Docente letti prima. 
                       Codice ed email essendo univoci vengono usati per la ricerca 
                       e vengono ripuliti allo stesso modo usato per inserirli (trim e maiuscolo/minuscolo), altrimenti la ricerca potrebbe fallire. */
                    Aula aula = mappaAule.get(campi[1].trim().toUpperCase());
                    Docente docente = mappaDocenti.get(campi[2].trim().toLowerCase());

                    // Se l'aula o il docente non sono presenti nel file, la prenotazione non è valida
                    if(aula == null || docente == null) {
                        throw new ErroreArchivioException();
                    }

                    // I campi di testo vengono convertiti nei tipi richiesti dal costruttore di Prenotazione
                    int codice = Integer.parseInt(campi[0]);
                    TipoAttivita tipo = TipoAttivita.valueOf(campi[3]);
                    LocalDate data = LocalDate.parse(campi[5]);
                    LocalTime oraInizio = LocalTime.parse(campi[6]);
                    LocalTime oraFine = LocalTime.parse(campi[7]);

                    // Un idSerie vuoto indica una prenotazione singola
                    String idSerie = null;
                    if(!campi[8].isEmpty()) {
                        idSerie = campi[8];
                    }

                    Prenotazione prenotazione = new Prenotazione(codice, data, oraInizio, oraFine, docente, tipo, campi[4], aula, idSerie);
                    prenotazioni.add(prenotazione);
                } else {
                    // Riga che non appartiene a nessuna sezione: file non valido
                    throw new ErroreArchivioException();
                }
            }

        } catch (IOException | IllegalArgumentException | DateTimeParseException e) {
            /* IOException: il file non si riesce a leggere.
               IllegalArgumentException: numero scritto male (parseInt), edificio o tipo di attività inesistenti (valueOf), 
               dati rifiutati da Aula o Docente.
               DateTimeParseException: data o ora scritte male. 
               In tutti i casi il file è considerato corrotto (RNF-04). */
            throw new ErroreArchivioException();
        }

        return new DatiArchivio(aule, docenti, prenotazioni);
    }
}
