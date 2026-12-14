package gruppo24.controller;

import gruppo24.exception.ElementoDuplicatoException;
import gruppo24.exception.ElementoNonTrovatoException;
import gruppo24.exception.ErroreArchivioException;
import gruppo24.model.Aula;
import gruppo24.model.Edificio;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

/**
 * @brief Controller della finestra di dialogo per l'inserimento e la modifica
 *        di un'aula.
 *
 *        Opera in modalità inserimento se non viene impostata alcuna aula da
 *        modificare,
 *        oppure in modalità modifica (con campi precompilati e codice bloccato)
 *        tramite
 *        {@link #setAulaDaModificare(Aula)}.
 */
public class ControllerDialogoAula extends ControllerFinestraDialogo {

    // =========================================================================
    // 1. ATTRIBUTI DI STATO E COMPONENTI FXML
    // =========================================================================

    // --- Stato interno del dialogo ---

    /**
     * Aula da modificare; se {@code null}, il dialogo opera in modalità
     * inserimento.
     */
    private Aula aulaDaModificare;

    // --- Componenti dell'interfaccia (FXML) ---

    /** Intestazione dinamica del dialogo ("Nuova Aula" / "Modifica Aula"). */
    @FXML
    private Label lblTitolo;

    /** Campo di testo per il codice identificativo univoco dell'aula. */
    @FXML
    private TextField txtCodice;

    /** Campo di testo per il nome dell'aula. */
    @FXML
    private TextField txtNome;

    /** Campo di selezione per l'edificio in cui si trova l'aula. */
    @FXML
    private ComboBox<Edificio> cmbEdificio;
    
    /** Campo di testo per il piano dell'aula. */
    @FXML
    private TextField txtPiano;

    /** Campo di testo per la capienza massima dell'aula. */
    @FXML
    private TextField txtCapienza;

    // =========================================================================
    // 2. CONFIGURAZIONE ESTERNA (interfaccia pubblica)
    // =========================================================================

    // --- Impostazione modalità modifica ---

    /**
     * @brief Configura il dialogo in modalità modifica per l'aula indicata.
     * @param aula Istanza di {@link Aula} da modificare e precompilare nel modulo.
     */
    public void setAulaDaModificare(Aula aula) {
        
        // Si memorizza l'aula: se non è null il dialogo lavora in modalità modifica
        this.aulaDaModificare = aula;

        // In modalità modifica cambia il titolo e i campi vengono riempiti con i dati dell'aula (UC-AUL-02)
        if(aula != null) {
            lblTitolo.setText("Modifica Aula");
            precompilaCampi();
        }
    }

    // =========================================================================
    // 3. METODI EREDITATI (da ControllerGenerico)
    // =========================================================================

    // --- Inizializzazione e gestione dati ---

    /**
     * @brief Inizializza il modulo predisponendo il titolo e lo stato iniziale dei
     *        campi.
     */
    @Override
    protected void inizializzaDati() {
        
        // Toglie gli eventuali bordi rossi rimasti sui campi
        pulisciErrori(txtCodice, txtNome, cmbEdificio, txtPiano, txtCapienza);

        this.cmbEdificio.getItems().setAll(Edificio.values());

        // Stato iniziale: modalità inserimento con il titolo "Nuova Aula" e il codice modificabile
        lblTitolo.setText("Nuova Aula");
        txtCodice.setDisable(false);
    }

    // =========================================================================
    // 4. GESTORI EVENTI INTERFACCIA (@FXML)
    // =========================================================================

    // --- Conferma e annullamento ---

    /**
     * @brief Valida i dati inseriti e invoca l'inserimento o la modifica tramite
     *        {@link #applicazione}.
     */
    @FXML
    private void conferma() {
        
        // Se almeno un campo non è valido la finestra resta aperta per la correzione
        if(!validaCampi()) {
            return;
        }

        // I campi sono già stati controllati da validaCampi: si leggono i valori
        String codice = txtCodice.getText().trim();
        String nome = txtNome.getText().trim();
        Edificio edificio = cmbEdificio.getValue();
        int piano = Integer.parseInt(txtPiano.getText().trim());
        int capienza = Integer.parseInt(txtCapienza.getText().trim());

        try {
            // Nuova aula con i dati del modulo
            Aula dati = new Aula(codice, nome, edificio, piano, capienza);

            if(aulaDaModificare == null) {
                
                // Modalità inserimento
                applicazione.inserisciAula(dati);
            
            } else {

                // Modalità modifica: si aggiorna l'aula con il codice originale
                applicazione.modificaAula(aulaDaModificare.getCodice(), dati);
                mostraInfo("Aula modificata con successo.");
            }

            // Operazione riuscita: la finestra si chiude come confermata
            confermaEChiudi(txtCodice);
        
        } catch (ElementoDuplicatoException e) {
            // Codice già usato da un'altra aula: bordo rosso sul codice
            segnaErrore(txtCodice);
            mostraErrore(e.getMessage());
        
        } catch (ElementoNonTrovatoException | ErroreArchivioException | IllegalArgumentException e) {
            // Altri problemi: messaggio di errore, la finestra resta aperta
            mostraErrore(e.getMessage());
        }
    }

    /**
     * @brief Annulla l'operazione e chiude la finestra di dialogo senza salvare
     *        modifiche.
     */
    @FXML
    private void annulla() {

        // Chiude la finestra senza salvare niente. txtCodice indica quale finestra chiudere
        chiudiFinestra(txtCodice);
    }

    // =========================================================================
    // 5. METODI DI SUPPORTO INTERNI
    // =========================================================================

    // --- Validazione e precompilazione ---

    /**
     * @brief Verifica che tutti i campi siano compilati e che piano e capienza
     *        siano validi.
     * @return {@code true} se tutti i campi superano la validazione, {@code false}
     *         altrimenti.
     */
    private boolean validaCampi() {
        
        // Toglie gli eventuali bordi rossi di un controllo precedente
        pulisciErrori(txtCodice, txtNome, cmbEdificio, txtPiano, txtCapienza);

        // Diventa false appena un campo risulta sbagliato
        boolean valido = true;

        // Codice, nome ed edificio non possono essere vuoti
        if(txtCodice.getText().trim().isEmpty()) {
            segnaErrore(txtCodice);
            valido = false;
        }

        if(txtNome.getText().trim().isEmpty()) {
            segnaErrore(txtNome);
            valido = false;
        }

        if(cmbEdificio.getValue() == null) {
            segnaErrore(cmbEdificio);
            valido = false;
        }

        /* Il piano deve essere un numero intero (anche 0 o negativo). 
           Se il testo non è un numero (o è vuoto), parseInt lancia NumberFormatException */
        try {
            Integer.parseInt(txtPiano.getText().trim());
        } catch (NumberFormatException e) {
            segnaErrore(txtPiano);
            valido = false;
        }

        /* La capienza deve essere un numero intero maggiore di 0. 
           Se non è un numero resta 0, quindi viene segnata come errore. */
        int capienza = 0;
        try {
            capienza = Integer.parseInt(txtCapienza.getText().trim());
        } catch (NumberFormatException e) {
            capienza = 0;
        }

        if(capienza <= 0) {
            segnaErrore(txtCapienza);
            valido = false;
        }

        if(!valido) {
            mostraErrore("Compilare tutti i campi obbligatori: il piano deve essere un numero intero " 
                + "e la capienza un numero intero maggiore di 0.");
        }

        return valido;
    }

    /**
     * @brief Popola i campi del modulo con i dati di {@link #aulaDaModificare} e
     *        blocca il codice.
     */
    private void precompilaCampi() {
        
        // Senza un'aula da modificare non c'è niente da precompilare
        if(aulaDaModificare == null) {
            return;
        }

        /* Ogni campo di testo viene riempito con il dato attuale dell'aula.
           Piano e capienza essendo numeri, bisogna trasformarli in testo per il campo (String.valueOf) */
        txtCodice.setText(aulaDaModificare.getCodice());
        txtNome.setText(aulaDaModificare.getNome());
        cmbEdificio.setValue(aulaDaModificare.getEdificio());
        txtPiano.setText(String.valueOf(aulaDaModificare.getPiano()));
        txtCapienza.setText(String.valueOf(aulaDaModificare.getCapienza()));

        // Il codice identifica l'aula e non si può modificare, dunque viene disabilitato
        txtCodice.setDisable(true);
    }
}