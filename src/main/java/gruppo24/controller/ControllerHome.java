package gruppo24.controller;

import gruppo24.model.Aula;
import gruppo24.model.Prenotazione;
import gruppo24.model.TipoAttivita;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import java.time.LocalTime;
import java.time.LocalDate;

/**
 * @brief Controller della sezione Home (dashboard iniziale dell'applicazione).
 *
 * Mostra il riepilogo giornaliero tramite indicatori KPI, l'elenco delle attività
 * programmate nella data odierna, gli strumenti di accesso rapido e lo stato
 * dell'archivio locale.
 */
public class ControllerHome extends ControllerSezione {

    // =========================================================================
    // 1. COSTANTI, STATO INTERNO E COMPONENTI FXML
    // =========================================================================

    // --- Formattatori ---

    /** Formattatore standard per gli orari visualizzati in tabella e nella barra di stato. */
    private static final DateTimeFormatter FORMATO_ORA = DateTimeFormatter.ofPattern("HH:mm");

    // --- Stato interno e callback di navigazione ---

    /** Azione fornita da ControllerFinestraPrincipale per passare alla sezione Prenotazioni. */
    private Runnable onMostraTuttePrenotazioni;

    /** Elenco delle prenotazioni della data odierna mantenuto per la ricerca rapida. */
    private List<Prenotazione> prenotazioniOggi;

    // --- Card KPI in alto ---

    /** Valore numerico delle prenotazioni programmate nella data odierna. */
    @FXML
    private Label lblPrenotazioniOdierne;

    /** Badge con il numero di prenotazioni odierne appartenenti a serie ricorrenti. */
    @FXML
    private Label lblRicorrentiOggi;

    /** Sottotitolo descrittivo della card Prenotazioni Odierne. */
    @FXML
    private Label lblDettaglioPrenotazioni;

    /** Valore numerico del totale delle aule registrate. */
    @FXML
    private Label lblAuleTotali;

    /** Ripartizione sintetica delle aule per edificio. */
    @FXML
    private Label lblDettaglioAule;

    /** Valore numerico del totale dei docenti accreditati. */
    @FXML
    private Label lblDocentiRegistrati;

    /** Percentuale del tasso di occupazione odierno delle aule. */
    @FXML
    private Label lblTassoOccupazione;

    /** Barra di avanzamento associata al tasso di occupazione odierno. */
    @FXML
    private ProgressBar pbOccupazione;

    /** Indicazione della fascia oraria di punta della giornata. */
    @FXML
    private Label lblFasciaPunta;

    // --- Tabella attività odierne ---

    /** Tabella delle attività e prenotazioni in corso o programmate oggi. */
    @FXML
    private TableView<Prenotazione> tabellaAttivitaOggi;

    /** Colonna della fascia oraria (oraInizio - oraFine). */
    @FXML
    private TableColumn<Prenotazione, String> colOrario;

    /** Colonna dell'aula (nome ed edificio). */
    @FXML
    private TableColumn<Prenotazione, String> colAula;

    /** Colonna della denominazione dell'attività. */
    @FXML
    private TableColumn<Prenotazione, String> colAttivita;

    /** Colonna del docente titolare. */
    @FXML
    private TableColumn<Prenotazione, String> colDocente;

    /** Colonna della tipologia di attività (renderizzata come badge colorato). */
    @FXML
    private TableColumn<Prenotazione, TipoAttivita> colTipo;

    // --- Pannello Accesso Rapido e barra di stato ---

    /** Campo di testo per filtrare rapidamente le attività odierne per aula o docente. */
    @FXML
    private TextField txtRicercaRapida;

    /** Riepilogo in tempo reale di aule attualmente occupate e libere. */
    @FXML
    private Label lblStatoAule;

    /** Riepilogo sintetico dell'ultima prenotazione inserita in archivio. */
    @FXML
    private Label lblUltimaPrenotazione;

    /** Testo informativo della barra di stato inferiore sull'archivio locale. */
    @FXML
    private Label lblStatoArchivio;

    // =========================================================================
    // 2. CONFIGURAZIONE ESTERNA E METODI EREDITATI
    // =========================================================================

    // --- Collegamento navigazione ---

    /**
     * @brief Registra l'azione da eseguire al clic su "Mostra tutte le prenotazioni".
     * @param azione Callback invocata per spostarsi nella sezione Prenotazioni.
     */
    public void setOnMostraTuttePrenotazioni(Runnable azione) {
        throw new UnsupportedOperationException("Da implementare");
    }

    // --- Inizializzazione e aggiornamento dati (da ControllerGenerico / ControllerSezione) ---

    /**
     * @brief Configura la tabella delle attività odierne e popola l'intera dashboard.
     */
    @Override
    protected void inizializzaDati() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Ricarica i dati dal Model e aggiorna KPI, tabella odierna, pannello rapido e barra di stato.
     */
    @Override
    protected void aggiornaTabella() {
        throw new UnsupportedOperationException("Da implementare");
    }

    // =========================================================================
    // 3. GESTORI EVENTI INTERFACCIA (@FXML)
    // =========================================================================

    // --- Azioni rapide e navigazione ---

    /**
     * @brief Apre la finestra di dialogo per inserire una nuova prenotazione singola o ricorrente.
     */
    @FXML
    private void apriNuovaPrenotazione() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Apre la finestra di dialogo per verificare le aule disponibili in una fascia oraria.
     */
    @FXML
    private void apriVerificaDisponibilita() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Passa alla sezione completa delle prenotazioni tramite il callback registrato.
     */
    @FXML
    private void mostraTuttePrenotazioni() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Filtra la tabella delle attività odierne in base al testo inserito nella ricerca rapida.
     */
    @FXML
    private void eseguiRicercaRapida() {
        throw new UnsupportedOperationException("Da implementare");
    }

    // =========================================================================
    // 4. METODI DI SUPPORTO INTERNI
    // =========================================================================

    // --- Configurazione grafica e calcolo metriche ---

    /**
     * @brief Configura le colonne della tabella odierna, i badge della colonna Tipo e il placeholder vuoto.
     */
    private void configuraTabella() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Aggiorna le quattro card KPI superiori con i dati correnti dell'archivio.
     * 
     * @param tuttePrenotazioni Elenco completo delle prenotazioni registrate.
     * @param oggi Elenco delle prenotazioni programmate nella data odierna.
     * @param aule Elenco completo delle aule registrate.
     * @param numDocenti Numero totale di docenti registrati.
     */
    private void aggiornaKpi(List<Prenotazione> tuttePrenotazioni, List<Prenotazione> oggi, List<Aula> aule, int numDocenti) {
        
        // ===== Prenotazioni Odierne =====
        lblPrenotazioniOdierne.setText(String.valueOf(oggi.size()));

        // Vengono contate le prenotazioni di oggi che fanno parte di una serie ricorrente
        int numRicorrenti = 0;
        for (Prenotazione p : oggi) {
            if (p.getIdSerie() != null && !p.getIdSerie().trim().isEmpty()) {
                numRicorrenti++;
            }
        }

        if (numRicorrenti == 0) {
            lblRicorrentiOggi.setText("nessuna ricorrente");
        } else if (numRicorrenti == 1) {
            lblRicorrentiOggi.setText("1 ricorrente");
        } else {
            lblRicorrentiOggi.setText(numRicorrenti + " ricorrenti");
        }

        if (oggi.isEmpty()) {
            lblDettaglioPrenotazioni.setText("Nessuna attività programmata oggi");
        } else {
            lblDettaglioPrenotazioni.setText("Attività in corso e programmate oggi");
        }

        // ===== Aule Totali =====
        lblAuleTotali.setText(String.valueOf(aule.size()));

        if (aule.isEmpty()) {
            lblDettaglioAule.setText("Nessuna aula registrata");

        } else {

            // Per ogni edificio viene contato il numero di aule, nell'ordine di inserimento
            Map<String, Integer> aulePerEdificio = new LinkedHashMap<>();
            for (Aula a : aule) {
                String edificio = a.getEdificio();
                if (aulePerEdificio.containsKey(edificio)) {
                    aulePerEdificio.put(edificio, aulePerEdificio.get(edificio) + 1);
                } else {
                    aulePerEdificio.put(edificio, 1);
                }
            }

            // Vengono mostrati al massimo i primi due edifici, così il testo resta su una riga
            String dettaglio = "";
            int mostrati = 0;

            // Vengono restituiti tutti i nomi degli edifici nell'ordine di inserimento
            for (String edificio : aulePerEdificio.keySet()) {
                if (mostrati == 2) {
                    break;
                }

                // Se il nome contiene già la parola "Edificio" non viene ripetuta
                String nome = edificio;
                if (!edificio.startsWith("Edificio")) {
                    nome = "Edificio " + edificio;
                }

                // Se c'è già almeno un edificio, prima del nuovo pezzo viene aggiunta una virgola e uno spazio
                if (mostrati > 0) {
                    dettaglio = dettaglio + ", ";
                }
                dettaglio = dettaglio + aulePerEdificio.get(edificio) + " in " + nome;
                mostrati++;
            }

            lblDettaglioAule.setText(dettaglio);
        }

        // ===== Docenti Registrati =====
        lblDocentiRegistrati.setText(String.valueOf(numDocenti));

        // ===== Tasso di Occupazione =====
        // Codici delle aule prenotate almeno una volta oggi: un Set non contiene doppioni
        Set<String> aulePrenotateOggi = new HashSet<>();
        for (Prenotazione p : oggi) {
            aulePrenotateOggi.add(p.getAula().getCodice());
        }

        // Rapporto tra aule prenotate oggi e aule totali. 0 se non ci sono aule
        double rapporto = 0.0;
        if (!aule.isEmpty()) {
            rapporto = (double) aulePrenotateOggi.size() / aule.size();
        }

        // Il rapporto viene mantenuto tra 0 e 1
        rapporto = Math.min(1.0, Math.max(0.0, rapporto));

        lblTassoOccupazione.setText(Math.round(rapporto * 100) + "%");
        pbOccupazione.setProgress(rapporto);

        lblFasciaPunta.setText("Fascia oraria di punta " + calcolaFasciaDiPunta(oggi));
    }

    /**
     * @brief Aggiorna lo stato delle aule in tempo reale e il riepilogo dell'ultima prenotazione inserita.
     * 
     * @param tuttePrenotazioni Elenco completo delle prenotazioni registrate.
     * @param oggi Elenco delle prenotazioni programmate nella data odierna.
     * @param aule Elenco completo delle aule registrate.
     */
    private void aggiornaPannelloRapido(List<Prenotazione> tuttePrenotazioni, List<Prenotazione> oggi, List<Aula> aule) {
        
        // ===== Stato Aule in tempo reale =====
        LocalTime oraAttuale = LocalTime.now();

        // Un'aula è occupata adesso se l'ora attuale cade tra l'inizio (compreso) e la fine (esclusa) di una prenotazione di oggi
        Set<String> auleOccupateOra = new HashSet<>();
        for (Prenotazione p : oggi) {
            if (!oraAttuale.isBefore(p.getOraInizio()) && oraAttuale.isBefore(p.getOraFine())) {
                auleOccupateOra.add(p.getAula().getCodice());
            }
        }

        int occupate = auleOccupateOra.size();

        // Le aule libere sono quelle rimanenti e non possono essere meno di zero
        int libere = Math.max(0, aule.size() - occupate);

        lblStatoAule.setText(occupate + " Occupate • " + libere + " Libere");

        // ===== Ultima prenotazione inserita =====
        if (tuttePrenotazioni.isEmpty()) {
            lblUltimaPrenotazione.setText("Nessuna prenotazione registrata");

        } else {

            // Il codice delle prenotazioni cresce a ogni inserimento: l'ultima inserita è quella con il codice più alto
            Prenotazione ultima = tuttePrenotazioni.get(0);
            for (Prenotazione p : tuttePrenotazioni) {
                if (p.getCodice() > ultima.getCodice()) {
                    ultima = p;
                }
            }

            // La data viene scritta come "oggi" se è la data odierna, altrimenti come giorno/mese
            String testoData;
            if (ultima.getData().equals(LocalDate.now())) {
                testoData = "oggi";
            } else {
                testoData = ultima.getData().format(DateTimeFormatter.ofPattern("dd/MM"));
            }

            String testoOra = ultima.getOraInizio().format(FORMATO_ORA);

            lblUltimaPrenotazione.setText("Prof. " + ultima.getDocente().getCognome() + " ("
                    + ultima.getAula().getNome() + ", " + testoData + " " + testoOra + ")");
        }
    }

    /**
     * @brief Aggiorna il messaggio della barra di stato inferiore con l'ultimo salvataggio.
     */
    private void aggiornaBarraStato() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Determina la fascia oraria con maggiore concentrazione di prenotazioni nella giornata.
     * 
     * @param oggi Elenco delle prenotazioni della data odierna.
     * @return Stringa descrittiva della fascia di punta (es. "09:00 - 13:00") oppure "—" se assente.
     */
    private String calcolaFasciaDiPunta(List<Prenotazione> oggi) {
        
        // Senza prenotazioni nella giornata non esiste una fascia di punta
        if (oggi == null || oggi.isEmpty()) {
            return "—";
        }

        // Le prenotazioni di oggi vengono contate per fascia, in base all'ora di inizio
        LocalTime tredici = LocalTime.of(13, 0);
        LocalTime diciotto = LocalTime.of(18, 0);
        LocalTime venti = LocalTime.of(20, 0);
        int mattina = 0;
        int pomeriggio = 0;
        int sera = 0;

        for (Prenotazione p : oggi) {
            LocalTime inizio = p.getOraInizio();
            if (inizio.isBefore(tredici)) {
                mattina++;
            } else if (inizio.isBefore(diciotto)) {
                pomeriggio++;
            } else {
                sera++;
            }
        }

        // Numero di prenotazioni della fascia più piena
        int massimo = Math.max(mattina, Math.max(pomeriggio, sera));
        LocalTime oraAttuale = LocalTime.now();

        // A parità di prenotazioni viene scelta la prima fascia non ancora terminata
        if (mattina == massimo && oraAttuale.isBefore(tredici)) {
            return "08:00 - 13:00";
        }

        if (pomeriggio == massimo && oraAttuale.isBefore(diciotto)) {
            return "13:00 - 18:00";
        }

        if (sera == massimo && oraAttuale.isBefore(venti)) {
            return "18:00 - 20:00";
        }

        // Se le fasce più piene sono già terminate, viene scelta quella terminata più di recente
        if (sera == massimo) {
            return "18:00 - 20:00";
        }

        if (pomeriggio == massimo) {
            return "13:00 - 18:00";
        }

        return "08:00 - 13:00";
    }
}