package gruppo24.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import gruppo24.exception.ElementoDuplicatoException;
import gruppo24.exception.ElementoNonTrovatoException;

/**
 * @brief Test della classe GestoreAule: inserimento, modifica, eliminazione, ricerche e caricamento.
 */
public class GestoreAuleTest {

    private GestoreAule gestore;

    /**
     * @brief Eseguito prima di ogni test: crea un gestore con due aule di prova (A01 e B12).
     */
    @BeforeEach
    public void setUp() throws ElementoDuplicatoException {
        gestore = new GestoreAule();
        gestore.inserisci(new Aula("A01", "Aula Magna", Edificio.EDIFICIO_F, 0, 200));
        gestore.inserisci(new Aula("B12", "Laboratorio Info", Edificio.EDIFICIO_F2, 1, 45));
    }

    /**
     * @brief Le due aule inserite sono presenti, nell'ordine di inserimento (RF-AUL-01, RF-AUL-04).
     */
    @Test
    public void testInserimento() {
        List<Aula> tutte = gestore.getTutte();

        assertEquals(2, tutte.size());
        assertEquals("A01", tutte.get(0).getCodice());
        assertEquals("B12", tutte.get(1).getCodice());
    }

    /**
     * @brief Un codice già presente (anche con maiuscole diverse) non viene inserito (RF-AUL-01).
     */
    @Test
    public void testInserimentoDuplicato() {
        Aula duplicata = new Aula("a01", "Duplicata", Edificio.EDIFICIO_F, 2, 30);

        assertThrows(ElementoDuplicatoException.class, () -> gestore.inserisci(duplicata));

        // Il gestore non è cambiato: ci sono ancora 2 aule e A01 è quella originale
        assertEquals(2, gestore.getTutte().size());
        assertEquals("Aula Magna", gestore.cercaPerCodice("A01").getNome());
    }

    /**
     * @brief Un'aula null non può essere inserita.
     */
    @Test
    public void testInserimentoNull() {
        assertThrows(IllegalArgumentException.class, () -> gestore.inserisci(null));
    }

    /**
     * @brief Ricerca per codice: trovata anche in minuscolo, null se non esiste (RF-AUL-05).
     */
    @Test
    public void testCercaPerCodice() {
        assertEquals("Laboratorio Info", gestore.cercaPerCodice("B12").getNome());
        assertEquals("Laboratorio Info", gestore.cercaPerCodice("b12").getNome());
        assertNull(gestore.cercaPerCodice("Z99"));
        assertNull(gestore.cercaPerCodice(null));
    }

    /**
     * @brief Ricerca per nome: parte del nome senza maiuscole, testo vuoto, nessun risultato (RF-AUL-05).
     */
    @Test
    public void testCercaPerNome() {
        List<Aula> trovate = gestore.cercaPerNome("magna");
        assertEquals(1, trovate.size());
        assertEquals("A01", trovate.get(0).getCodice());

        // Testo vuoto: tutte le aule
        assertEquals(2, gestore.cercaPerNome("").size());

        // Nessuna aula contiene "xyz"
        assertTrue(gestore.cercaPerNome("xyz").isEmpty());
    }

    /**
     * @brief Ricerca per capienza minima, compreso il valore limite (RF-AUL-05).
     */
    @Test
    public void testCercaPerCapienzaMinima() {
        // Solo l'Aula Magna ha almeno 100 posti
        List<Aula> trovate = gestore.cercaPerCapienzaMinima(100);
        assertEquals(1, trovate.size());
        assertEquals("A01", trovate.get(0).getCodice());

        // Valore limite: il Laboratorio ha esattamente 45 posti, quindi è incluso
        assertEquals(2, gestore.cercaPerCapienzaMinima(45).size());

        // Nessuna aula ha più di 200 posti
        assertTrue(gestore.cercaPerCapienzaMinima(201).isEmpty());

        // Capienza minima negativa: non valida
        assertThrows(IllegalArgumentException.class, () -> gestore.cercaPerCapienzaMinima(-1));
    }

    /**
     * @brief La modifica aggiorna nome, edificio e capienza sullo stesso oggetto, senza cambiare il codice (RF-AUL-02).
     */
    @Test
    public void testModifica() throws ElementoNonTrovatoException {
        Aula prima = gestore.cercaPerCodice("B12");

        gestore.modifica("B12", new Aula("B12", "Lab Reti", Edificio.EDIFICIO_F3, 1, 60));

        Aula dopo = gestore.cercaPerCodice("B12");
        // È ancora lo stesso oggetto: chi lo usava (es. le prenotazioni) vede i dati nuovi
        assertSame(prima, dopo);
        assertEquals("Lab Reti", dopo.getNome());
        assertEquals(Edificio.EDIFICIO_F3, dopo.getEdificio());
        assertEquals(60, dopo.getCapienza());
        assertEquals("B12", dopo.getCodice());
    }

    /**
     * @brief Modificare un'aula inesistente lancia ElementoNonTrovatoException.
     */
    @Test
    public void testModificaInesistente() {
        Aula nuoviDati = new Aula("Z99", "Nuova", Edificio.EDIFICIO_F, 0, 10);

        assertThrows(ElementoNonTrovatoException.class, () -> gestore.modifica("Z99", nuoviDati));
    }

    /**
     * @brief Un'aula eliminata non si trova più; eliminarla di nuovo lancia ElementoNonTrovatoException (RF-AUL-03).
     */
    @Test
    public void testElimina() throws ElementoNonTrovatoException {
        gestore.elimina("A01");

        assertNull(gestore.cercaPerCodice("A01"));
        assertEquals(1, gestore.getTutte().size());

        // Non esiste più: non si può eliminare di nuovo
        assertThrows(ElementoNonTrovatoException.class, () -> gestore.elimina("A01"));
        assertThrows(ElementoNonTrovatoException.class, () -> gestore.elimina(null));
    }

    /**
     * @brief carica() sostituisce le aule presenti con quelle ricevute, saltando i null (RF-PER-02).
     */
    @Test
    public void testCarica() {
        List<Aula> daCaricare = Arrays.asList(new Aula("C05", "Aula Studio", Edificio.EDIFICIO_F, 0, 80), null);

        gestore.carica(daCaricare);

        // Le aule di prima (A01, B12) non ci sono più, c'è solo C05
        assertEquals(1, gestore.getTutte().size());
        assertNull(gestore.cercaPerCodice("A01"));
        assertNotNull(gestore.cercaPerCodice("c05"));

        // Con una lista null il gestore resta vuoto
        gestore.carica(null);
        assertTrue(gestore.getTutte().isEmpty());
    }
}