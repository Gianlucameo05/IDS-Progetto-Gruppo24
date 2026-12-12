package gruppo24.controller;

import gruppo24.exception.EccezioneGenerica;
import gruppo24.exception.ElementoDuplicatoException;
import gruppo24.model.Docente;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

/**
 * @brief Controller della finestra di dialogo per l'inserimento e la modifica
 *        di un docente.
 *
 *        Opera in modalità inserimento se non viene impostato alcun docente da
 *        modificare,
 *        oppure in modalità modifica tramite
 *        {@link #setDocenteDaModificare(Docente)},
 *        conservando l'e-mail originale per aggiornare correttamente
 *        l'anagrafica.
 */
public class ControllerDialogoDocente extends ControllerFinestraDialogo {

    // =========================================================================
    // 1. ATTRIBUTI DI STATO E COMPONENTI FXML
    // =========================================================================

    // --- Stato interno del dialogo ---

    /**
     * Docente da modificare; se {@code null}, il dialogo opera in modalità
     * inserimento.
     */
    private Docente docenteDaModificare;

    /** Espressione regolare per la validazione del formato dell'e-mail istituzionale. */
    private static final String REGEX_EMAIL = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$";

    // --- Componenti dell'interfaccia (FXML) ---

    /** Intestazione dinamica del dialogo ("Nuovo Docente" / "Modifica Docente"). */
    @FXML
    private Label lblTitolo;

    /** Campo di testo per il nome del docente. */
    @FXML
    private TextField txtNome;

    /** Campo di testo per il cognome del docente. */
    @FXML
    private TextField txtCognome;

    /** Campo di testo per l'indirizzo e-mail istituzionale del docente. */
    @FXML
    private TextField txtEmail;

    // =========================================================================
    // 2. CONFIGURAZIONE ESTERNA (interfaccia pubblica)
    // =========================================================================

    // --- Impostazione modalità modifica ---

    /**
     * @brief Configura il dialogo in modalità modifica per il docente indicato.
     * @param docente Istanza di {@link Docente} da modificare e precompilare nel
     *                modulo.
     */
    public void setDocenteDaModificare(Docente docente) {

        // Da specifica 
        this.docenteDaModificare = docente;

        // Verifica Preliminare 
        if (docente != null) {

            // Possiamo cambiare titolo del pop-up
            this.lblTitolo.setText("Modifica Docente");

            // Precompiliamo i campi della finestra 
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

        // Dobbiamo pulire eventuali errori casomai siano presenti nei campi 
        pulisciErrori(txtNome, txtCognome, txtEmail);

        // A questo punto impostiamo il titolo iniziale per la modalità d'inserimento
        this.lblTitolo.setText("Nuovo Docente");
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

        // Se i campi non sono validi interrompiamo la risposta
        if (!validaCampi()) {
            return;
        }

        // Blocco Try-catch in cui sulla base dell'evento invocheremo modificaDocente() o inserisciDocente()
        try {

            // Se i campi sono validi allora creiamo il Docente con i relativi nuovi dati
            Docente nuovoDocente = new Docente(this.txtNome.getText().trim(), this.txtCognome.getText().trim(), this.txtEmail.getText().trim());

            if (this.docenteDaModificare == null) {
                this.applicazione.inserisciDocente(nuovoDocente);
            } else {
                this.applicazione.modificaDocente(this.docenteDaModificare.getEmail(), nuovoDocente);
                mostraInfo("Docente modificato con successo.");
            }

            // Se le operazioni hanno successo arriviamo a questo punto del try, confermiamo e chiudiamo
            confermaEChiudi(lblTitolo);

        } catch (ElementoDuplicatoException e) {
            segnaErrore(txtEmail);
            mostraErrore(e.getMessage());

        } catch (IllegalArgumentException e) {
            // E-mail non conforme al formato [iniziale nome][cognome]@unisa.it
            segnaErrore(txtEmail);
            mostraErrore(e.getMessage());

        } catch (EccezioneGenerica e) {
            mostraErrore(e.getMessage());
        }

    }

    /**
     * @brief Annulla l'operazione e chiude la finestra di dialogo senza salvare
     *        modifiche.
     */
    @FXML
    private void annulla() {
        chiudiFinestra(lblTitolo);
    }

    // =========================================================================
    // 5. METODI DI SUPPORTO INTERNI
    // =========================================================================

    // --- Validazione e precompilazione ---

    /**
     * @brief Verifica che nome, cognome ed e-mail istituzionale siano compilati e
     *        validi.
     * @return {@code true} se tutti i campi superano la validazione, {@code false}
     *         altrimenti.
     */
    private boolean validaCampi() {

        // Pulizia preliminare 
        pulisciErrori(txtNome, txtCognome, txtEmail);

        String nome = txtNome.getText().trim();
        String cognome = txtCognome.getText().trim();
        String email = txtEmail.getText().trim();

        boolean valido = true;

        if (nome.isEmpty()) {
            segnaErrore(txtNome);
            valido = false;
        }

        if (cognome.isEmpty()) {
            segnaErrore(txtCognome);
            valido = false;
        }

        if (email.isEmpty() || !email.matches(REGEX_EMAIL)) {
            segnaErrore(txtEmail);
            valido = false;
        }

        if (!valido) {
            mostraErrore("Compilare tutti i campi obbligatori e inserire un'e-mail istituzionale valida.");
            return false;
        }

        return true;

    }

    /**
     * @brief Popola i campi del modulo con i dati attuali di
     *        {@link #docenteDaModificare}.
     */
    private void precompilaCampi() {

        // Verifica preliminare per confermare che ci troviamo in una modifica
        if (this.docenteDaModificare != null) {
            this.txtNome.setText(this.docenteDaModificare.getNome());
            this.txtCognome.setText(this.docenteDaModificare.getCognome());
            this.txtEmail.setText(this.docenteDaModificare.getEmail());
        }

    }
}