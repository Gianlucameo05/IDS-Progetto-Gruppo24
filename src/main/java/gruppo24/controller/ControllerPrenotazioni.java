package gruppo24.controller;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.List;
import java.util.ArrayList;
import java.util.Comparator;

import gruppo24.exception.ElementoNonTrovatoException;
import gruppo24.exception.ErroreArchivioException;
import gruppo24.model.Aula;
import gruppo24.model.Docente;
import gruppo24.model.Prenotazione;
import gruppo24.model.TipoAttivita;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.shape.SVGPath;

/**
 * @brief Controller della sezione dedicata alla gestione delle prenotazioni.
 *
 *        Gestisce la visualizzazione cronologica delle prenotazioni, i filtri
 *        per
 *        aula e docente, l'inversione dell'ordinamento, l'apertura dei dialoghi
 *        di
 *        inserimento e ricerca disponibilità e la cancellazione singola o di
 *        serie.
 */
public class ControllerPrenotazioni extends ControllerSezione {

    // =========================================================================
    // 1. ATTRIBUTI DI STATO E COMPONENTI FXML
    // =========================================================================

    // --- Stato interno della vista ---

    // --- Tabella e colonne ---
    /** Formattatore per la data in tabella (es. "Gio 03/12"). */
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("EEE dd/MM/yyyy", Locale.ITALIAN);

    /** Formattatore per gli orari di inizio e fine (es. "09:00"). */
    private static final DateTimeFormatter FORMATO_ORA = DateTimeFormatter.ofPattern("HH:mm");

    /** Tabella principale che visualizza le prenotazioni registrate. */
    @FXML
    private TableView<Prenotazione> tabellaPrenotazioni;

    /** Colonna del codice identificativo della prenotazione. */
    @FXML
    private TableColumn<Prenotazione, Integer> colCodice;

    /** Colonna del nome/codice dell'aula prenotata. */
    @FXML
    private TableColumn<Prenotazione, String> colAula;

    /** Colonna del docente responsabile della prenotazione. */
    @FXML
    private TableColumn<Prenotazione, String> colDocente;

    /** Colonna del tipo di attività (lezione, esame, seminario, altro). */
    @FXML
    private TableColumn<Prenotazione, TipoAttivita> colTipo;

    /** Colonna della denominazione dell'attività. */
    @FXML
    private TableColumn<Prenotazione, String> colDenominazione;

    /** Colonna della data della prenotazione. */
    @FXML
    private TableColumn<Prenotazione, LocalDate> colData;

    /** Colonna della fascia oraria formattata (inizio - fine). */
    @FXML
    private TableColumn<Prenotazione, String> colOrario;

    /**
     * Colonna che indica se la prenotazione è singola o parte di una serie
     * ricorrente.
     */
    @FXML
    private TableColumn<Prenotazione, String> colSerie;

    // --- Barra filtri e ordinamento ---

    /** Campo di testo per filtrare le prenotazioni tramite codice aula. */
    @FXML
    private TextField txtFiltroAula;

    /**
     * Campo di testo per filtrare le prenotazioni tramite e-mail istituzionale del
     * docente.
     */
    @FXML
    private TextField txtFiltroDocente;

    /** Pulsante toggle per invertire l'ordinamento cronologico della tabella. */
    @FXML
    private ToggleButton tglOrdinaData;

    // --- Pulsanti azione ---

    /** Pulsante per cancellare la singola prenotazione selezionata. */
    @FXML
    private Button btnCancellaSingola;

    /**
     * Pulsante per cancellare tutte le occorrenze future della serie ricorrente
     * selezionata.
     */
    @FXML
    private Button btnCancellaSerie;

    // =========================================================================
    // 2. METODI EREDITATI (da ControllerGenerico e ControllerSezione)
    // =========================================================================

    // --- Inizializzazione e aggiornamento dati ---

    /**
     * @brief Inizializza l'ordinamento predefinito, configura la tabella e carica le prenotazioni.
     */
    @Override
    protected void inizializzaDati() {
        this.tglOrdinaData.setSelected(false);

        configuraTabella();

        tabellaPrenotazioni.getSelectionModel().selectedItemProperty()
            .addListener((obs, oldSelection, newSelection) -> aggiornaStatoPulsanti());

        aggiornaTabella();
    }

    /**
     * @brief Ricarica le prenotazioni dal Model secondo l'ordinamento corrente e aggiorna i pulsanti.
     */
    @Override
    protected void aggiornaTabella() {
        List<Prenotazione> lista = new ArrayList<>(applicazione.getPrenotazioniOrdinate(true));

        if (!tglOrdinaData.isSelected()) {
            lista.sort(Comparator.comparing((Prenotazione p) -> p.getCodice()));
        }

        tabellaPrenotazioni.setItems(FXCollections.observableArrayList(lista));
        this.tabellaPrenotazioni.refresh();
        aggiornaStatoPulsanti();
    }

    // =========================================================================
    // 3. GESTORI EVENTI INTERFACCIA (@FXML)
    // =========================================================================

    // --- Filtri e ordinamento ---

    /**
     * @brief Applica i filtri per codice aula e/o e-mail docente validando gli identificativi.
     */
    @FXML
    private void applicaFiltri() {
        pulisciErrori(txtFiltroAula, txtFiltroDocente);

        String codiceAula = txtFiltroAula.getText().trim();
        String emailDocente = txtFiltroDocente.getText().trim();

        if(codiceAula.isEmpty() && emailDocente.isEmpty()){
            aggiornaTabella();
            return;
        }

        try {
            List<Prenotazione> prenotazioniFiltrate;

            if(!codiceAula.isEmpty() && emailDocente.isEmpty())
                prenotazioniFiltrate = applicazione.filtraPrenotazioniPerAula(codiceAula, true);
            
            else if(codiceAula.isEmpty() && !emailDocente.isEmpty())
                prenotazioniFiltrate = applicazione.filtraPrenotazioniPerDocente(emailDocente, true);

            else
                prenotazioniFiltrate = applicazione.filtraPrenotazioni(codiceAula, emailDocente, true);

            if (!tglOrdinaData.isSelected())
                prenotazioniFiltrate.sort(Comparator.comparing((Prenotazione p) -> p.getCodice()));

            tabellaPrenotazioni.setItems(FXCollections.observableArrayList(prenotazioniFiltrate));

            aggiornaStatoPulsanti();
                
        } catch (ElementoNonTrovatoException e) {
            if(!codiceAula.isEmpty() && emailDocente.isEmpty())
                segnaErrore(txtFiltroAula);
            
            else if(codiceAula.isEmpty() && !emailDocente.isEmpty())
                segnaErrore(txtFiltroDocente);

            else{
                try {
                    applicazione.cercaAulaPerCodice(codiceAula);
                } catch (ElementoNonTrovatoException ex) {
                    segnaErrore(txtFiltroAula);
                }

                if(applicazione.cercaDocentePerEmail(emailDocente) == null)
                    segnaErrore(txtFiltroDocente);
            }

            mostraErrore(e.getMessage());
        }
    }

    /**
     * @brief Pulisce i campi di filtro e ripristina la vista completa delle prenotazioni.
     */
    @FXML
    private void ripristinaFiltri() {
        txtFiltroAula.clear();
        txtFiltroDocente.clear();

        pulisciErrori(txtFiltroAula, txtFiltroDocente);

        aggiornaTabella();
    }

    /**
     * @brief Inverte l'ordine cronologico (crescente/decrescente) delle prenotazioni mostrate.
     */
    @FXML
    private void invertiOrdine() {
        
        if(!txtFiltroAula.getText().trim().isEmpty() || !txtFiltroDocente.getText().trim().isEmpty())
            applicaFiltri();

        else
            aggiornaTabella();
    }

    // --- Apertura dialoghi ---

    /**
     * @brief Apre il dialogo per inserire una nuova prenotazione singola o ricorrente.
     */
    @FXML
    private void apriNuovaPrenotazione() {
        apriDialogo(PercorsoFXML.DIALOGO_PRENOTAZIONE, "Nuova Prenotazione", null);
    }

    /**
     * @brief Apre il dialogo per cercare le aule disponibili in una data e fascia oraria.
     */
    @FXML
    private void apriAuleDisponibili() {
        apriDialogo(PercorsoFXML.DIALOGO_DISPONIBILITA, "Aule Disponibili", null);
    }

    // --- Cancellazione prenotazioni ---

    /**
     * @brief Chiede conferma ed elimina definitivamente la prenotazione singola selezionata.
     */
    @FXML
    private void cancellaPrenotazioneSingola() {
        Prenotazione selected = tabellaPrenotazioni.getSelectionModel().getSelectedItem();

        if(selected == null)
            return;

        if(chiediConferma("Dopo questa operazione non sarà possibile ritornare indietro.")){
            try {
                applicazione.cancellaPrenotazione(selected.getCodice());

                aggiornaTabella();
                mostraInfo("Prenotazione eliminata con successo.");

            } catch (ElementoNonTrovatoException e) {
                mostraErrore(e.getMessage());

            } catch (ErroreArchivioException e){
                mostraErrore(e.getMessage());
            }
        }
    }

    /**
     * @brief Mostra l'anteprima delle occorrenze future della serie selezionata e, previa conferma, le elimina.
     */
    @FXML
    private void cancellaFutureDellaSerie() {
        Prenotazione selected = tabellaPrenotazioni.getSelectionModel().getSelectedItem();

        if(selected == null || selected.getIdSerie() == null)
            return;

        try {
            List<Prenotazione> future = applicazione.getFutureDellaSerie(selected.getIdSerie(), selected.getData());

            if(future.isEmpty()){
                mostraInfo("Nessuna prenotazione futura presente per questa serie.");
                return;
            }
            
            final int MAX_RIGHE = 5;
            
            StringBuilder riepilogo = new StringBuilder();
            
            riepilogo.append("Verranno eliminate ").append(future.size())
                    .append(future.size() == 1 ? " prenotazione futura:\n\n" : " prenotazioni future:\n\n");

            for (int i = 0; i < future.size() && i < MAX_RIGHE; i++) {
                Prenotazione p = future.get(i);
                String data = p.getData().format(FORMATO_DATA);

                riepilogo.append(Character.toUpperCase(data.charAt(0))).append(data.substring(1))
                        .append("  ")
                        .append(p.getOraInizio().format(FORMATO_ORA))
                        .append(" \u2013 ")
                        .append(p.getOraFine().format(FORMATO_ORA))
                        .append('\n');
            }

            if (future.size() > MAX_RIGHE) {
                riepilogo.append("\u2026 e altre ").append(future.size() - MAX_RIGHE).append('\n');
            }

            riepilogo.append("\nL'operazione è irreversibile.");

            if (chiediConferma(riepilogo.toString())){
                applicazione.cancellaFutureDellaSerie(selected.getIdSerie(), selected.getData());
                aggiornaTabella();
                mostraInfo("Prenotazioni future della serie eliminate con successo.");
            }
            
        } catch (ElementoNonTrovatoException e) {
                mostraErrore(e.getMessage());

        } catch (ErroreArchivioException e){
            mostraErrore(e.getMessage());
        }
    }

    // =========================================================================
    // 4. METODI DI SUPPORTO INTERNI
    // =========================================================================

    // --- Configurazione componenti grafici ---

    /**
     * @brief Configura le colonne della tabella e imposta il placeholder per elenco vuoto.
     */
    private void configuraTabella() {
        
        colCodice.setCellValueFactory(cell ->
                new SimpleObjectProperty<Integer>(cell.getValue().getCodice()));

        colData.setCellValueFactory(cell ->
                new SimpleObjectProperty<LocalDate>(cell.getValue().getData()));
        
        colData.setCellFactory(tc -> creaCellaData());

        if (!colOrario.getStyleClass().contains("col-orario")) {
            colOrario.getStyleClass().add("col-orario");
        }

        colOrario.setCellValueFactory(cell -> {
            Prenotazione p = cell.getValue();
            String fascia = p.getOraInizio().format(FORMATO_ORA)
                    + " \u2013 " + p.getOraFine().format(FORMATO_ORA);
            return new SimpleStringProperty(fascia);
        });

        colDenominazione.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getDenominazione()));

        colTipo.setCellValueFactory(cell ->
                new SimpleObjectProperty<TipoAttivita>(cell.getValue().getTipoAttivita()));
        
        colTipo.setCellFactory(tc -> creaCellaTipo());

        colAula.setCellValueFactory(cell -> {
            Aula a = cell.getValue().getAula();
            String testo = (a == null) ? "" : a.getNome() + " \u00B7 " + a.getEdificio();
            return new SimpleStringProperty(testo);
        });

        colDocente.setCellValueFactory(cell -> {
            Docente d = cell.getValue().getDocente();
            String testo = (d == null) ? "" : d.getCognome() + " " + d.getNome();
            return new SimpleStringProperty(testo);
        });

        colSerie.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getIdSerie()));

        colSerie.setCellFactory(tc -> creaCellaRicorrenza());

        Label placeholder = new Label("Nessuna prenotazione presente.");
        placeholder.getStyleClass().add("table-placeholder");
        tabellaPrenotazioni.setPlaceholder(placeholder);
    }

    private TableCell<Prenotazione, LocalDate> creaCellaData() {
        return new TableCell<Prenotazione, LocalDate>() {
            @Override
            protected void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    return;
                }
                String formattata = item.format(FORMATO_DATA);
                setText(Character.toUpperCase(formattata.charAt(0)) + formattata.substring(1));
            }
        };
    }

    private TableCell<Prenotazione, TipoAttivita> creaCellaTipo() {
        return new TableCell<Prenotazione, TipoAttivita>() {
            @Override
            protected void updateItem(TipoAttivita item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                Label pill = new Label();
                pill.getStyleClass().add("badge-pill");
                pill.setMinWidth(Region.USE_PREF_SIZE);

                switch (item) {
                    case Seminario:
                        pill.setText("Seminario");
                        pill.getStyleClass().add("badge-seminario");
                        break;
                    case Esame:
                        pill.setText("Esame");
                        pill.getStyleClass().add("badge-esame");
                        break;
                    case Lezione:
                        pill.setText("Lezione");
                        pill.getStyleClass().add("badge-lezione");
                        break;
                    default:
                        pill.setText("Altro");
                        pill.getStyleClass().add("badge-singola");
                        break;
                }
                setText(null);
                setGraphic(pill);
            }
        };
    }

    private TableCell<Prenotazione, String> creaCellaRicorrenza() {
        return new TableCell<Prenotazione, String>() {
            @Override
            protected void updateItem(String idSerie, boolean empty) {
                super.updateItem(idSerie, empty);
                if (empty) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                if (idSerie == null || idSerie.trim().isEmpty()) {
                    Label pill = new Label("Singola");
                    pill.getStyleClass().addAll("badge-pill", "badge-singola");
                    pill.setMinWidth(Region.USE_PREF_SIZE);
                    setText(null);
                    setGraphic(pill);
                } else {
                    SVGPath icona = new SVGPath();
                    icona.setContent("M1 3.5 H9 M7 1.2 L9.5 3.5 L7 5.8 M9 8.5 H1 M3 6.2 L0.5 8.5 L3 10.8");
                    icona.getStyleClass().add("badge-ricorrente-icon");

                    Label lblRic = new Label("Prenotazione ricorrente");
                    lblRic.getStyleClass().add("badge-ricorrente-text");
                    lblRic.setMinWidth(Region.USE_PREF_SIZE);

                    HBox pillBox = new HBox(5, icona, lblRic);
                    pillBox.setAlignment(Pos.CENTER_LEFT);
                    pillBox.setFillHeight(false);
                    pillBox.setMinHeight(Region.USE_PREF_SIZE);
                    pillBox.setPrefHeight(Region.USE_COMPUTED_SIZE);
                    pillBox.setMaxHeight(Region.USE_PREF_SIZE);
                    pillBox.getStyleClass().add("badge-ricorrente-box");

                    setText(null);
                    setGraphic(pillBox);
                }
            }
        };
    }

    /**
     * @brief Aggiorna lo stato di abilitazione dei pulsanti di ordinamento e cancellazione
     *        in base al numero di prenotazioni presenti e alla riga selezionata.
     */
    private void aggiornaStatoPulsanti() {
        tglOrdinaData.setDisable(tabellaPrenotazioni.getItems().size() < 2);

        Prenotazione selected = tabellaPrenotazioni.getSelectionModel().getSelectedItem();

        btnCancellaSingola.setDisable(selected == null);
        btnCancellaSerie.setDisable(selected == null || selected.getIdSerie() == null);
    }
}