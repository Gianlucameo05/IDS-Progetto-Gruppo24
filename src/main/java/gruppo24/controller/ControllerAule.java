package gruppo24.controller;

import gruppo24.model.Aula;
import gruppo24.model.Edificio;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.collections.FXCollections;
import java.util.List;
import gruppo24.exception.ElementoNonTrovatoException;
import gruppo24.exception.AulaInUsoException;
import gruppo24.exception.ErroreArchivioException;
import javafx.scene.control.Label;

/**
 * @brief Controller della sezione dedicata alla gestione delle aule.
 *
 *        Gestisce la visualizzazione tabellare delle aule, la ricerca per nome,
 *        codice o capienza minima e l'avvio delle operazioni di inserimento,
 *        modifica ed eliminazione tramite {@link gruppo24.model.Applicazione}.
 */
public class ControllerAule extends ControllerSezione {

    // =========================================================================
    // 1. COMPONENTI FXML
    // =========================================================================

    // --- Tabella e colonne ---

    /** Tabella principale che visualizza l'elenco delle aule. */
    @FXML
    private TableView<Aula> tabellaAule;

    /** Colonna del codice identificativo univoco dell'aula. */
    @FXML
    private TableColumn<Aula, String> colCodice;

    /** Colonna del nome dell'aula. */
    @FXML
    private TableColumn<Aula, String> colNome;

    /** Colonna dell'edificio in cui si trova l'aula. */
    @FXML
    private TableColumn<Aula, Edificio> colEdificio;

    /** Colonna del piano dell'aula. */
    @FXML
    private TableColumn<Aula, Integer> colPiano;

    /** Colonna della capienza massima dell'aula. */
    @FXML
    private TableColumn<Aula, Integer> colCapienza;

    // --- Barra di ricerca ---

    /** Campo di testo per inserire il valore di ricerca. */
    @FXML
    private TextField txtRicerca;

    /** Selettore del criterio di ricerca (Nome, Codice, Capienza minima). */
    @FXML
    private ComboBox<String> cmbCriterioRicerca;

    // --- Pulsanti azione ---

    /** Pulsante per aprire il dialogo di modifica dell'aula selezionata. */
    @FXML
    private Button btnModifica;

    /** Pulsante per eliminare l'aula selezionata. */
    @FXML
    private Button btnElimina;

    // =========================================================================
    // 2. METODI EREDITATI (da ControllerGenerico e ControllerSezione)
    // =========================================================================

    // --- Inizializzazione e aggiornamento dati ---

    /**
     * @brief Configura tabella, criteri di ricerca, binding dei pulsanti e carica
     *        le aule.
     */
    @Override
    protected void inizializzaDati() {
        
        // Collega ogni colonna della tabella al dato dell'aula da mostrare (codice, nome, ...)
        configuraTabella();

        // Riempie il menu a tendina "Cerca per" con i tre criteri di ricerca e seleziona "Nome" come criterio di ricerca di partenza
        cmbCriterioRicerca.setItems(FXCollections.observableArrayList("Nome", "Codice", "Capienza minima"));
        cmbCriterioRicerca.setValue("Nome");

        // Rende i pulsanti Modifica ed Elimina cliccabili solo quando è selezionata un'aula
        configuraBindingPulsanti();

        // Premendo Invio nel campo di ricerca parte la stessa ricerca del pulsante Cerca
        txtRicerca.setOnAction(e -> cercaAule());

        // Per il criterio "Nome" la ricerca parte ad ogni carattere; per gli altri criteri serve premere Invio o Cerca
        txtRicerca.textProperty().addListener((obs, vecchio, nuovo) -> {
            if ("Nome".equals(cmbCriterioRicerca.getValue()))
                cercaAule();
        });

        // Mostra nella tabella tutte le aule presenti
        aggiornaTabella();
    }

    /**
     * @brief Ricarica l'elenco completo delle aule dal Model e aggiorna la tabella.
     */
    @Override
    protected void aggiornaTabella() {
        
        /* Chiede ad Applicazione l'elenco di tutte le aule e lo mostra nella tabella (UC-AUL-04).
           FXCollections.observableArrayList trasforma la lista nel tipo richiesto dalla TableView */
        tabellaAule.setItems(FXCollections.observableArrayList(applicazione.getTutteAule()));
        this.tabellaAule.refresh();
    }

    // =========================================================================
    // 3. GESTORI EVENTI INTERFACCIA (@FXML)
    // =========================================================================

    // --- Ricerca e filtri ---

    /**
     * @brief Esegue la ricerca delle aule in base al criterio e al valore inseriti.
     */
    @FXML
    private void cercaAule() {
        
        // Toglie il bordo rosso lasciato da una ricerca precedente sbagliata
        pulisciErrori(txtRicerca);

        /* Testo scritto dall'utente senza spazi all'inizio e alla fine.
        Se è vuoto non c'è niente da cercare: si mostrano tutte le aule */
        String testo = txtRicerca.getText().trim();
        if(testo.isEmpty()) {
            aggiornaTabella();
            return;
        }

        // Criterio scelto nel menu "Cerca per"
        String criterio = cmbCriterioRicerca.getValue();

        if ("Nome".equals(criterio)) {

            // Aule il cui nome contiene il testo cercato; se non ce ne sono la tabella mostra il placeholder
            List<Aula> trovate = applicazione.cercaAulePerNome(testo);
            tabellaAule.setItems(FXCollections.observableArrayList(trovate));

        } else if ("Codice".equals(criterio)) {
            
            // Una sola aula con quel codice; se non esiste, Applicazione lancia ElementoNonTrovatoException
            try {
                Aula trovata = applicazione.cercaAulaPerCodice(testo);
                tabellaAule.setItems(FXCollections.observableArrayList(trovata));
            } catch (ElementoNonTrovatoException e) {
                tabellaAule.setItems(FXCollections.observableArrayList());
                mostraInfo(e.getMessage());
            }
        
        } else if ("Capienza minima".equals(criterio)) {
            
            /* Il testo deve essere un numero maggiore di 0. 
               Se non è un numero, parseInt lancia NumberFormatException e la capienza resta 0 (non valida) */
            int capienza = 0;
            try {
                capienza = Integer.parseInt(testo);
            } catch (NumberFormatException e) {
                capienza = 0;
            }

            if (capienza <= 0) {
                
                // Valore non valido: bordo rosso sul campo e messaggio di errore. La tabella non cambia
                segnaErrore(txtRicerca);
                mostraErrore("Inserire un numero intero positivo per la capienza minima.");
                return;
            }

            List<Aula> trovate = applicazione.cercaAulePerCapienzaMinima(capienza);
            tabellaAule.setItems(FXCollections.observableArrayList(trovate));
            if(trovate.isEmpty()) {
                mostraInfo("Nessuna aula ha una capienza di almeno " + capienza + " posti.");
            }
        }
    }

    /**
     * @brief Azzera i campi di ricerca e ripristina l'elenco completo delle aule.
     */
    @FXML
    private void ripristinaRicerca() {
        
        // Svuota il campo di ricerca
        txtRicerca.clear();

        // Toglie il bordo rosso dal campo, se era rimasto da una ricerca sbagliata
        pulisciErrori(txtRicerca);

        // Torna a mostrare l'elenco completo delle aule
        aggiornaTabella();
    }

    // --- Operazioni CRUD ---

    /**
     * @brief Apre la finestra di dialogo per l'inserimento di una nuova aula.
     */
    @FXML
    private void apriInserimentoAula() {
        
        /* Apre la finestra di dialogo vuota per inserire una nuova aula (UC-AUL-01).
           Inoltre, non ci sono dati da passare al dialogo, dunque l'ultimo parametro è null.
           Se l'utente conferma, apriDialogo aggiorna da solo la tabella */
        apriDialogo(PercorsoFXML.DIALOGO_AULA, "Nuova Aula", null);
    }

    /**
     * @brief Apre la finestra di dialogo precompilata per modificare l'aula
     *        selezionata.
     */
    @FXML
    private void apriModificaAula() {
        
        // Aula selezionata nella tabella; se nessuna è selezionata non c'è niente da modificare
        Aula selezionata = tabellaAule.getSelectionModel().getSelectedItem();
        if(selezionata == null) {
            return;
        }

        /* Apre lo stesso dialogo, ma prima di mostrarlo gli passa l'aula da modificare, 
           così i campi vengono precompilati con i suoi dati (UC-AUL-02) */
        apriDialogo(PercorsoFXML.DIALOGO_AULA, "Modifica Aula", (ControllerDialogoAula c) -> c.setAulaDaModificare(selezionata));
    }

    /**
     * @brief Chiede conferma ed elimina l'aula selezionata se priva di
     *        prenotazioni.
     */
    @FXML
    private void eliminaAulaSelezionata() {
        
        // Aula selezionata nella tabella; se nessuna è selezionata non c'è niente da eliminare
        Aula selezionata = tabellaAule.getSelectionModel().getSelectedItem();
        if(selezionata == null) {
            return;
        }

        // Prima di un'operazione irreversibile si chiede conferma all'utente 
        boolean confermato = chiediConferma("Eliminare definitivamente l'aula " 
                + selezionata.getCodice() + " (" + selezionata.getNome() + ")?");
        if(!confermato) {
            return;
        }

        /* Applicazione elimina l'aula solo se non ha prenotazioni e poi salva su file (UC-AUL-03).
           In caso di problema l'aula resta e viene mostrato il messaggio dell'eccezione */
        try {
            applicazione.eliminaAula(selezionata.getCodice());
            aggiornaTabella();                
            mostraInfo("Aula eliminata con successo.");
        
        } catch (AulaInUsoException | ElementoNonTrovatoException | ErroreArchivioException e) {
            mostraErrore(e.getMessage());
        }
    }

    // =========================================================================
    // 4. METODI DI SUPPORTO INTERNI
    // =========================================================================

    // --- Configurazione componenti grafici ---

    /**
     * @brief Associa le proprietà di {@link Aula} alle colonne della tabella e imposta il placeholder vuoto.
     */
    private void configuraTabella() {
        
        /* Ogni colonna mostra un dato dell'aula: PropertyValueFactory("codice") chiama getCodice() 
           su ogni aula della tabella, "nome" chiama getNome() e così via */
        colCodice.setCellValueFactory(new PropertyValueFactory<>("codice"));
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colEdificio.setCellValueFactory(new PropertyValueFactory<>("edificio"));
        colPiano.setCellValueFactory(new PropertyValueFactory<>("piano"));
        colCapienza.setCellValueFactory(new PropertyValueFactory<>("capienza"));

        // Messaggio mostrato al centro della tabella quando non ci sono aule (UC-AUL-04)
        tabellaAule.setPlaceholder(new Label("Nessuna aula trovata."));
    }

    /**
     * @brief Disabilita automaticamente i pulsanti Modifica ed Elimina quando
     *        nessuna riga è selezionata.
     */
    private void configuraBindingPulsanti() {
        
        /* Modifica ed elimina sono disabilitati quando nessuna riga è selezionata (UC-AUL-02, UC-AUL-03).
           Il binding collega lo stato dei pulsanti alla selezione: si aggiornano da soli a ogni cambio */
        btnModifica.disableProperty().bind(tabellaAule.getSelectionModel().selectedItemProperty().isNull());
        btnElimina.disableProperty().bind(tabellaAule.getSelectionModel().selectedItemProperty().isNull());
    }
}