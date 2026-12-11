package gruppo24.controller;

import gruppo24.model.Aula;
import gruppo24.model.Docente;
import gruppo24.model.Prenotazione;
import gruppo24.model.TipoAttivita;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ArrayList;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.TableCell;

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

    /** Campo di testo per filtrare rapidamente le attività odierne per aula, docente o denominazione. */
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

        // Se i dati odierni non sono ancora stati caricati, esce.
        if(prenotazioniOggi == null)
            return;

        // Normalizza il testo cercato, ignorando spazi esterni e maiuscole.
        String testo = txtRicercaRapida.getText() == null ? "" : txtRicercaRapida.getText().trim().toLowerCase();

        // Con la ricerca vuota, ripristina l'elenco completo di oggi.
        if(testo.isEmpty()){
            tabellaAttivitaOggi.getItems().setAll(prenotazioniOggi);
            return;
        }

        // Nuova lista che conterrà tutte le prenotazioni che corrispondono alla ricerca.
        List<Prenotazione> filtrate = new ArrayList<>();

        for (Prenotazione p : prenotazioniOggi){
            Aula aula = p.getAula();
            Docente docente = p.getDocente();
        
            // Corrispondenza su nome o codice dell'aula.
            boolean inAula = aula != null
                    && (aula.getNome().toLowerCase().contains(testo)
                    || aula.getCodice().toLowerCase().contains(testo));

            // Corrispondenza su cognome, nome o email del docente.
            boolean inDocente = docente != null
                    && (docente.getCognome().toLowerCase().contains(testo)
                    || docente.getNome().toLowerCase().contains(testo)
                    || docente.getEmail().toLowerCase().contains(testo));

            // Corrispondenza sulla denominazione dell'attività.
            boolean inDenominazione = p.getDenominazione() != null
                    && p.getDenominazione().toLowerCase().contains(testo);

            // Basta una corrispondenza per includere la prenotazione nella lista delle prenotazioni filtrate.
            if (inAula || inDocente || inDenominazione)
                filtrate.add(p);
        }

        // Mostra i risultati e forza l'aggiornamento della tabella.
        tabellaAttivitaOggi.setItems(FXCollections.observableArrayList(filtrate)); 
        tabellaAttivitaOggi.refresh();
    }

    // =========================================================================
    // 4. METODI DI SUPPORTO INTERNI
    // =========================================================================

    // --- Configurazione grafica e calcolo metriche ---

    /**
     * @brief Configura le colonne della tabella odierna, i badge della colonna Tipo e il placeholder vuoto.
     */
    private void configuraTabella() {

        // COLONNA ORARIO
        // Compone la fascia oraria nel formato "HH:mm - HH:mm".
        colOrario.setCellValueFactory(cell -> {
            Prenotazione p = cell.getValue();

            String orario = p.getOraInizio().format(FORMATO_ORA)
                    + " - "
                    + p.getOraFine().format(FORMATO_ORA);

            return new SimpleStringProperty(orario);
        });

        // COLONNA AULA
        // Mostra nome ed edificio, oppure cella vuota se l'aula manca.
        colAula.setCellValueFactory(cell -> {
            Aula aula = cell.getValue().getAula();

            if (aula == null)
                return new SimpleStringProperty("");

            return new SimpleStringProperty(
                    aula.getNome() + " (Ed. " + aula.getEdificio() + ")"
            );
        });

        // COLONNA ATTIVITÀ
        // Legge il valore della proprietà "denominazione" della prenotazione.
        colAttivita.setCellValueFactory(
                new PropertyValueFactory<>("denominazione")
        );

        // COLONNA DOCENTE
        // Mostra il docente nel formato "N. Cognome".
        colDocente.setCellValueFactory(cell -> {
            Docente docente = cell.getValue().getDocente();

            if (docente == null)
                return new SimpleStringProperty("");

            String nome = docente.getNome();
            String cognome = docente.getCognome();

            String visualizzazione;

            // Gestisce i dati mancanti: senza cognome la cella resta vuota,
            // senza nome viene mostrato solo il cognome.
            if (cognome == null)
                visualizzazione = "";

            else if (nome == null || nome.isEmpty())
                visualizzazione = cognome;

            else
                visualizzazione = nome.charAt(0) + ". " + cognome;

            return new SimpleStringProperty(visualizzazione);
        });

        // COLONNA TIPO
        // Associa la colonna alla proprietà "tipo" della prenotazione.
        colTipo.setCellValueFactory(
                new PropertyValueFactory<>("tipo")
        );

        // PERSONALIZZAZIONE GRAFICA DELLA COLONNA TIPO
        // Sostituisce il testo della cella con un badge colorato.
        colTipo.setCellFactory(column -> new TableCell<Prenotazione, TipoAttivita>() {

            // Un solo badge per cella, riutilizzato ad ogni aggiornamento.
            private final Label badge = new Label();

            @Override
            protected void updateItem(TipoAttivita tipo, boolean empty) {
                super.updateItem(tipo, empty);

                // Svuota le celle senza dati, che JavaFX può riutilizzare.
                if (empty || tipo == null) {
                    setGraphic(null);
                    return;
                }

                // Rimuove le classi CSS dell'utilizzo precedente.
                badge.getStyleClass().setAll("badge-pill");

                // Imposta testo e stile in base al tipo di attività.
                switch (tipo) {
                    case Lezione:
                        badge.setText("Lezione");
                        badge.getStyleClass().add("badge-lezione");
                        break;

                    case Esame:
                        badge.setText("Esame");
                        badge.getStyleClass().add("badge-esame");
                        break;

                    case Seminario:
                        badge.setText("Seminario");
                        badge.getStyleClass().add("badge-seminario");
                        break;

                    default:
                        badge.setText("Altro");
                        badge.getStyleClass().add("badge-altro");
                        break;
                }

                // Centra il testo nel badge e il badge nella cella.
                badge.setAlignment(Pos.CENTER);
                setAlignment(Pos.CENTER);
                setGraphic(badge);
            }
        });

        // PLACEHOLDER DELLA TABELLA
        // Messaggio mostrato quando la tabella non ha righe.
        Label placeholder = new Label("Nessuna attività programmata per oggi.");
        placeholder.getStyleClass().add("table-placeholder");

        tabellaAttivitaOggi.setPlaceholder(placeholder);

        // RICERCA IN TEMPO REALE
        // Riesegue il filtro ad ogni modifica del testo.
        txtRicercaRapida.textProperty().addListener(
                (observable, oldValue, newValue) -> eseguiRicercaRapida()
        );
    }

    /**
     * @brief Aggiorna le quattro card KPI superiori con i dati correnti dell'archivio.
     * @param tuttePrenotazioni Elenco completo delle prenotazioni registrate.
     * @param oggi Elenco delle prenotazioni programmate nella data odierna.
     * @param aule Elenco completo delle aule registrate.
     * @param numDocenti Numero totale di docenti registrati.
     */
    private void aggiornaKpi(List<Prenotazione> tuttePrenotazioni, List<Prenotazione> oggi, List<Aula> aule, int numDocenti) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Aggiorna lo stato delle aule in tempo reale e il riepilogo dell'ultima prenotazione inserita.
     * @param tuttePrenotazioni Elenco completo delle prenotazioni registrate.
     * @param oggi Elenco delle prenotazioni programmate nella data odierna.
     * @param aule Elenco completo delle aule registrate.
     */
    private void aggiornaPannelloRapido(List<Prenotazione> tuttePrenotazioni, List<Prenotazione> oggi, List<Aula> aule) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Aggiorna il messaggio della barra di stato inferiore con l'ultimo salvataggio.
     */
    private void aggiornaBarraStato() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Determina la fascia oraria con maggiore concentrazione di prenotazioni nella giornata.
     * @param oggi Elenco delle prenotazioni della data odierna.
     * @return Stringa descrittiva della fascia di punta (es. "09:00 - 13:00") oppure "—" se assente.
     */
    private String calcolaFasciaDiPunta(List<Prenotazione> oggi) {
        throw new UnsupportedOperationException("Da implementare");
    }
}