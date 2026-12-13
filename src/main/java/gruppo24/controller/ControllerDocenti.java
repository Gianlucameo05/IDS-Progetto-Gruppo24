package gruppo24.controller;

import java.util.ArrayList;
import java.util.List;

import gruppo24.exception.EccezioneGenerica;
import gruppo24.model.Docente;
import javafx.beans.binding.BooleanBinding;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

/**
 * @brief Controller della sezione dedicata alla gestione dei docenti.
 *
 *        Gestisce la visualizzazione dell'elenco ordinato dei docenti, la
 *        ricerca
 *        per cognome o e-mail istituzionale e l'avvio delle operazioni di
 *        inserimento,
 *        modifica ed eliminazione tramite {@link gruppo24.model.Applicazione}.
 */
public class ControllerDocenti extends ControllerSezione {

    // =========================================================================
    // 1. COMPONENTI FXML
    // =========================================================================

    // --- Tabella e colonne ---

    /** Tabella principale che visualizza l'elenco ordinato dei docenti. */
    @FXML
    private TableView<Docente> tabellaDocenti;

    /** Colonna del cognome del docente. */
    @FXML
    private TableColumn<Docente, String> colCognome;

    /** Colonna del nome del docente. */
    @FXML
    private TableColumn<Docente, String> colNome;

    /** Colonna dell'indirizzo e-mail istituzionale univoco del docente. */
    @FXML
    private TableColumn<Docente, String> colEmail;

    // --- Barra di ricerca ---

    /** Campo di testo per la ricerca per cognome o e-mail istituzionale. */
    @FXML
    private TextField txtRicerca;

    // --- Pulsanti azione ---

    /** Pulsante per aprire il dialogo di modifica del docente selezionato. */
    @FXML
    private Button btnModifica;

    /** Pulsante per eliminare il docente selezionato. */
    @FXML
    private Button btnElimina;

    // =========================================================================
    // 2. METODI EREDITATI (da ControllerGenerico e ControllerSezione)
    // =========================================================================

    // --- Inizializzazione e aggiornamento dati ---

    /**
     * @brief Configura tabella, binding dei pulsanti e carica l'elenco ordinato dei
     *        docenti.
     */
    @Override
    protected void inizializzaDati() {

        // Configuriamo la tabella iniziale a centro pagina 
        configuraTabella();

        // Colleghiamo tutti i pulsanti con le loro relative condizioni
        configuraBindingPulsanti();

        // La ricerca avviene man mano che scriviamo nel campo di testo
        this.txtRicerca.textProperty().addListener((obs, vecchio, nuovo) -> cercaDocenti());

        // Aggiorniamo la tabella appena configura inserendo i dati
        aggiornaTabella();
    }

    /**
     * @brief Ricarica i docenti ordinati per cognome e nome dal Model e aggiorna la
     *        tabella.
     */
    @Override
    protected void aggiornaTabella() {

        // Interroghiamo l'applicazione per fornirci la lista dei docenti aggiornata 
        List<Docente> listaDocenti = this.applicazione.getTuttiDocentiOrdinati();

        // Aggiorniamo l'observableArrayList della tabella camuffando la lista docenti in un'observable
        this.tabellaDocenti.setItems(FXCollections.observableArrayList(listaDocenti));
        this.tabellaDocenti.refresh();
    }

    // =========================================================================
    // 3. GESTORI EVENTI INTERFACCIA (@FXML)
    // =========================================================================

    // --- Ricerca e filtri ---

    /**
     * @brief Cerca i docenti il cui cognome o la cui e-mail contengono il testo
     *        inserito nella barra di ricerca.
     *
     *        La ricerca non distingue maiuscole e minuscole e accetta anche solo
     *        una parte dell'e-mail (es. "mross" trova "mrossi@unisa.it").
     */
    @FXML
    private void cercaDocenti() {

        // Puliamo eventuali errori prima di leggere il campo di ricerca 
        pulisciErrori(this.txtRicerca);

        // Definiamo il criterio di ricerca eliminando gli spazi ad inizio e fine, in minuscolo per ignorare le maiuscole
        String criterioRicerca = this.txtRicerca.getText().trim().toLowerCase();

        // In caso il campo sia vuoto resettiamo la tabella in maniera sicura
        if (criterioRicerca.isEmpty()) {
            aggiornaTabella();
            return;
        }

        // Scorriamo l'elenco completo (già ordinato per cognome e nome) e teniamo i docenti
        // in cui il criterio compare nel cognome oppure nell'e-mail, anche solo in parte
        List<Docente> risultati = new ArrayList<>();

        for (Docente d : this.applicazione.getTuttiDocentiOrdinati()) {
            if (d.getCognome().toLowerCase().contains(criterioRicerca)
                    || d.getEmail().toLowerCase().contains(criterioRicerca)) {
                
                risultati.add(d);
            }
        }

        // Se non c'è nessuna corrispondenza la lista è vuota e la tabella mostra il placeholder
        this.tabellaDocenti.setItems(FXCollections.observableArrayList(risultati));

    }

    /**
     * @brief Pulisce la barra di ricerca e ripristina l'elenco completo dei
     *        docenti.
     */
    @FXML
    private void ripristinaRicerca() {
        this.txtRicerca.clear();
        pulisciErrori(this.txtRicerca);
        aggiornaTabella();
    }

    // --- Operazioni CRUD ---

    /**
     * @brief Apre la finestra di dialogo per l'inserimento di un nuovo docente.
     */
    @FXML
    private void apriInserimentoDocente() {

        // Si apre il pop-up di dialogo dopo il quale se l'utente preme la conferma allora verrà aggiornata la tabella in automatico 
        apriDialogo(PercorsoFXML.DIALOGO_DOCENTE, "Nuovo Docente", null);

    }

    /**
     * @brief Apre la finestra di dialogo precompilata per modificare il docente
     *        selezionato.
     */
    @FXML
    private void apriModificaDocente() {

        // Preleviamo il Docente selezionato nella tabella 
        Docente docenteSelezionato = this.tabellaDocenti.getSelectionModel().getSelectedItem();

        // Verifichiamo che non sia == null
        if (docenteSelezionato != null) {
            apriDialogo(PercorsoFXML.DIALOGO_DOCENTE, "Modifica Docente", (ControllerDialogoDocente c) -> c.setDocenteDaModificare(docenteSelezionato));
        }

    }

    /**
     * @brief Chiede conferma ed elimina il docente selezionato se privo di
     *        prenotazioni.
     */
    @FXML
    private void eliminaDocenteSelezionato() {

        // Preleviamo il Docente selezionato nella tabella
        Docente docenteSelezionato = this.tabellaDocenti.getSelectionModel().getSelectedItem();

        // Verifica preliminare 
        if (docenteSelezionato != null) {
            boolean conferma = chiediConferma(
                    "Eliminare definitivamente il docente " + docenteSelezionato.getCognome() + " " + docenteSelezionato.getNome() + " ?");

            if (conferma) {
                try {

                    this.applicazione.eliminaDocente(docenteSelezionato.getEmail());

                    // In caso di successo riaggiorniamo la tabella senza il docente appena eliminato 
                    aggiornaTabella();
                    mostraInfo("Docente eliminato con successo.");

                } catch (EccezioneGenerica e) {
                    mostraErrore(e.getMessage());
                }

            }
        }
    }

    // =========================================================================
    // 4. METODI DI SUPPORTO INTERNI
    // =========================================================================

    // --- Configurazione componenti grafici ---

    /**
     * @brief Associa le proprietà di {@link Docente} alle colonne della tabella e
     *        imposta il placeholder vuoto.
     */
    private void configuraTabella() {

        // Dobbiamo collegare tutte le colonne della TableView ai rispettivi attributi dei Docenti da mostrare 
        this.colCognome.setCellValueFactory(new PropertyValueFactory<>("cognome"));
        this.colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        this.colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));

        // Nei casi in cui la tabella risulti vuota viene mostrato di base un placeholder predefinito, lo modifichiamo come segue:
        Label placeholder = new Label("Nessun docente presente.");
        placeholder.getStyleClass().add("table-placeholder");
        this.tabellaDocenti.setPlaceholder(placeholder);

    }

    /**
     * @brief Disabilita automaticamente i pulsanti Modifica ed Elimina quando
     *        nessuna riga è selezionata.
     */
    private void configuraBindingPulsanti() {

        // In "nessunaSelezione" abbiamo il booleano risultante alla domanda "Nessun elemento è selzionato?"
        BooleanBinding nessunaSelezione = this.tabellaDocenti.getSelectionModel().selectedItemProperty().isNull();

        // Sincronizziamo la disableProperty alla variabile nessunaSelezione, i pulsanti restano disabilitati fin quando non si seleziona un elemento
        this.btnElimina.disableProperty().bind(nessunaSelezione);
        this.btnModifica.disableProperty().bind(nessunaSelezione);

    }
}