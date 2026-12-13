package gruppo24.controller;

import gruppo24.model.Aula;
import gruppo24.model.Docente;
import gruppo24.model.Prenotazione;
import gruppo24.model.TipoAttivita;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/**
 * @brief Controller della finestra di dialogo dello storico delle prenotazioni.
 *
 * Mostra in sola lettura le prenotazioni già concluse, dalla più recente,
 * e permette di cercarle per aula, docente o attività.
 */
public class ControllerDialogoStorico extends ControllerFinestraDialogo {

    // =========================================================================
    // 1. COSTANTI, STATO INTERNO E COMPONENTI FXML
    // =========================================================================

    // --- Formattatori ---

    /** Formattatore delle date mostrate in tabella (es. 12/12/2026). */
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /** Formattatore degli orari mostrati in tabella (es. 09:30). */
    private static final DateTimeFormatter FORMATO_ORA = DateTimeFormatter.ofPattern("HH:mm");

    // --- Stato interno ---

    /** Elenco completo delle prenotazioni concluse, mantenuto per la ricerca. */
    private List<Prenotazione> prenotazioniConcluse;

    // --- Componenti dell'interfaccia (FXML) ---

    /** Numero di prenotazioni mostrate (es. "5 prenotazioni"). */
    @FXML
    private Label lblConteggio;

    /** Campo di testo per cercare per aula, docente o attività. */
    @FXML
    private TextField txtRicerca;

    /** Tabella delle prenotazioni concluse. */
    @FXML
    private TableView<Prenotazione> tabellaStorico;

    /** Colonna del codice della prenotazione. */
    @FXML
    private TableColumn<Prenotazione, String> colCodice;

    /** Colonna della data (dd/MM/yyyy). */
    @FXML
    private TableColumn<Prenotazione, String> colData;

    /** Colonna della fascia oraria (oraInizio - oraFine). */
    @FXML
    private TableColumn<Prenotazione, String> colOrario;

    /** Colonna della denominazione dell'attività. */
    @FXML
    private TableColumn<Prenotazione, String> colAttivita;

    /** Colonna della tipologia di attività (mostrata come badge colorato). */
    @FXML
    private TableColumn<Prenotazione, TipoAttivita> colTipo;

    /** Colonna del codice dell'aula. */
    @FXML
    private TableColumn<Prenotazione, String> colAula;

    /** Colonna del docente (nel formato "N. Cognome"). */
    @FXML
    private TableColumn<Prenotazione, String> colDocente;

    // =========================================================================
    // 2. METODI EREDITATI (da ControllerGenerico)
    // =========================================================================

    /**
     * @brief Configura la tabella, carica le prenotazioni concluse e attiva la ricerca.
     */
    @Override
    protected void inizializzaDati() {
        // Configurazione della tabella e caricamento delle prenotazioni concluse
        configuraTabella();
        caricaPrenotazioniConcluse();
        // Ricerca aggiornata a ogni modifica del testo
        txtRicerca.textProperty().addListener((osservabile, vecchioTesto, nuovoTesto) -> eseguiRicerca());        
    }

    // =========================================================================
    // 3. GESTORI EVENTI INTERFACCIA (@FXML)
    // =========================================================================

    /**
     * @brief Filtra la tabella in base al testo inserito nel campo di ricerca.
     *
     * Il testo viene cercato nel codice e nel nome dell'aula, nel nome, nel cognome
     * e nell'email del docente e nella denominazione dell'attività.
     */
    @FXML
    private void eseguiRicerca() {
        if (prenotazioniConcluse == null)
            return;

        // Testo cercato, senza spazi esterni e in minuscolo (null vale come testo vuoto)
        String testo = txtRicerca.getText();
        final String testoCercato = (testo == null) ? "" : testo.trim().toLowerCase();

        // Testo vuoto: si mostrano tutte le prenotazioni concluse
        if (testoCercato.isEmpty()) {
            tabellaStorico.setItems(FXCollections.observableArrayList(prenotazioniConcluse));
            aggiornaConteggio(prenotazioniConcluse.size());
            return;
        }

        final List<Prenotazione> filtrate = new ArrayList<>();

        for (Prenotazione p : prenotazioniConcluse) {
            final Aula aula = p.getAula();
            final Docente docente = p.getDocente();

            boolean corrisponde = false;

            // Campi dell'aula, saltati se l'aula è null
            if (aula != null) {
                corrisponde = aula.getCodice().toLowerCase().contains(testoCercato)
                        || aula.getNome().toLowerCase().contains(testoCercato);
            }

            // Campi del docente, saltati se il docente è null
            if (!corrisponde && docente != null) {
                corrisponde = docente.getNome().toLowerCase().contains(testoCercato)
                        || docente.getCognome().toLowerCase().contains(testoCercato)
                        || docente.getEmail().toLowerCase().contains(testoCercato);
            }

            // Denominazione dell'attività
            if (!corrisponde) {
                corrisponde = p.getDenominazione().toLowerCase().contains(testoCercato);
            }

            if (corrisponde)
                filtrate.add(p);
        }

        tabellaStorico.setItems(FXCollections.observableArrayList(filtrate));
        aggiornaConteggio(filtrate.size());
    }

    /**
     * @brief Chiude la finestra dello storico.
     */
    @FXML
    private void chiudi() {
        // Chiude la finestra quando utente preme X
        chiudiFinestra(tabellaStorico);
    }

    // =========================================================================
    // 4. METODI DI SUPPORTO INTERNI
    // =========================================================================

    /**
     * @brief Configura le colonne della tabella e i badge della colonna Tipo.
     */
    private void configuraTabella() {

        // Codice della prenotazione convertito in testo
        colCodice.setCellValueFactory(cell -> new SimpleStringProperty(String.valueOf(cell.getValue().getCodice())));

        // Data nel formato 12/12/2026
        colData.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getData().format(FORMATO_DATA)));

        // Fascia oraria nel formato 09:30 - 11:30
        colOrario.setCellValueFactory(cell -> {
            Prenotazione p = cell.getValue();
            String fascia = p.getOraInizio().format(FORMATO_ORA) + " - " + p.getOraFine().format(FORMATO_ORA);
            return new SimpleStringProperty(fascia);
        });

        colAttivita.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getDenominazione()));

        // Codice dell'aula oppure stringa vuota se l'aula non è presente
        colAula.setCellValueFactory(cell -> {
            Aula a = cell.getValue().getAula();
            String testo = (a == null) ? "" : a.getCodice();
            return new SimpleStringProperty(testo);
        });

        // Docente nel formato "M. Rossi"; senza nome viene mostrato solo il cognome
        colDocente.setCellValueFactory(cell -> {
            Docente d = cell.getValue().getDocente();
            String testo = "";

            if (d != null) {
                String nome = d.getNome();

                if (nome == null || nome.trim().isEmpty()) {
                    testo = d.getCognome();
                } else {
                    testo = nome.trim().charAt(0) + ". " + d.getCognome();
                }
            }

            return new SimpleStringProperty(testo);
        });

        colTipo.setCellValueFactory(cell -> new SimpleObjectProperty<TipoAttivita>(cell.getValue().getTipoAttivita()));

        // Il tipo di attività viene mostrato come badge colorato al posto del testo semplice
        colTipo.setCellFactory(colonna -> new TableCell<Prenotazione, TipoAttivita>() {
            @Override
            protected void updateItem(TipoAttivita tipo, boolean vuota) {
                super.updateItem(tipo, vuota);

                // Le righe vuote della tabella non mostrano nessun badge
                if (vuota || tipo == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }

                Label badge = new Label();
                badge.getStyleClass().add("badge-pill");
                badge.setMinWidth(Label.USE_PREF_SIZE);

                // Testo e colore del badge cambiano in base al tipo di attività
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

                setText(null);
                setGraphic(badge);
                setAlignment(Pos.CENTER_LEFT);
            }
        });
    }

    /**
     * @brief Carica le prenotazioni concluse, dalla più recente, e le mostra in tabella.
     */
    private void caricaPrenotazioniConcluse() {

        // Lista delle prenotazioni, ordinate in ordine decrescente
        final List<Prenotazione> prenotazioni = new ArrayList<>(applicazione.getPrenotazioniOrdinate(false));

        // Variabile che indica data e ora attuale
        final LocalDateTime adesso = LocalDateTime.now();

        // Lista delle prenotazioni concluse
        prenotazioniConcluse = new ArrayList<>();

        // Salvo nella lista delle prenotazioni concluse solo quelle che soddisfano la condizione
        // data da isConclusa()
        for(Prenotazione p : prenotazioni){
            if(isConclusa(p, adesso))
                prenotazioniConcluse.add(p);
        }

        // Mostro la lista nella tabella dello storico
        tabellaStorico.setItems(
            FXCollections.observableArrayList(prenotazioniConcluse)
        );

        // Aggiorno il conteggio delle prenotazioni concluse
        aggiornaConteggio(prenotazioniConcluse.size());
    }

    /**
     * @brief Verifica se una prenotazione è già conclusa rispetto al momento indicato.
     *
     * Una prenotazione è conclusa se la sua data è precedente a quella di riferimento,
     * oppure se è la stessa data e l'ora di fine è precedente o uguale all'ora di riferimento.
     *
     * @param p Prenotazione da controllare.
     * @param adesso Data e ora di riferimento.
     * @return true se la prenotazione è conclusa, false altrimenti.
     */
    private boolean isConclusa(Prenotazione p, LocalDateTime adesso) {

        // La prenotazione è conclusa se appartiene a un giorno precedente
        // oppure se, nello stesso giorno, il suo orario di fine è già trascorso.
        return p.getData().isBefore(adesso.toLocalDate())
                || (p.getData().isEqual(adesso.toLocalDate())
                && !p.getOraFine().isAfter(adesso.toLocalTime()));
    }

    /**
     * @brief Aggiorna la scritta con il numero di prenotazioni mostrate.
     *
     * @param numero Numero di prenotazioni presenti in tabella.
     */
    private void aggiornaConteggio(int numero) {
        if (numero == 1) {
            lblConteggio.setText("1 prenotazione");
        } else {
            lblConteggio.setText(numero + " prenotazioni");
        }
    }
}
