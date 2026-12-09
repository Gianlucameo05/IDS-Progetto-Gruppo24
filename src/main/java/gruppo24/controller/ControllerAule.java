package gruppo24.controller;

import gruppo24.model.Aula;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.collections.FXCollections;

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
    private TableColumn<Aula, String> colEdificio;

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
        throw new UnsupportedOperationException("Da implementare");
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
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Apre la finestra di dialogo precompilata per modificare l'aula
     *        selezionata.
     */
    @FXML
    private void apriModificaAula() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Chiede conferma ed elimina l'aula selezionata se priva di
     *        prenotazioni.
     */
    @FXML
    private void eliminaAulaSelezionata() {
        throw new UnsupportedOperationException("Da implementare");
    }

    // =========================================================================
    // 4. METODI DI SUPPORTO INTERNI
    // =========================================================================

    // --- Configurazione componenti grafici ---

    /**
     * @brief Associa le proprietà di {@link Aula} alle colonne della tabella. 
     * Il messaggio per la tabella vuota è definito nel file FXML.
     */
    private void configuraTabella() {
        
        /* Ogni colonna mostra un dato dell'aula: PropertyValueFactory("codice") chiama getCodice() 
           su ogni aula della tabella, "nome" chiama getNome() e così via */
        colCodice.setCellValueFactory(new PropertyValueFactory<>("codice"));
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colEdificio.setCellValueFactory(new PropertyValueFactory<>("edificio"));
        colPiano.setCellValueFactory(new PropertyValueFactory<>("piano"));
        colCapienza.setCellValueFactory(new PropertyValueFactory<>("capienza"));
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