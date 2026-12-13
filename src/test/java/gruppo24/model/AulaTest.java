package gruppo24.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
 * @brief Test della classe Aula: controlli sui dati, equals e hashCode.
 */
public class AulaTest {

    /**
     * @brief Un'aula con dati validi viene creata con i valori indicati.
     */
    @Test
    public void testCreazioneValida() {
        Aula aula = new Aula("A01", "Aula Magna", Edificio.EDIFICIO_F, 0, 200);

        assertEquals("A01", aula.getCodice());
        assertEquals("Aula Magna", aula.getNome());
        assertEquals(Edificio.EDIFICIO_F, aula.getEdificio());
        assertEquals(0, aula.getPiano());
        assertEquals(200, aula.getCapienza());
    }

    /**
     * @brief Codice o nome vuoti (o null) ed edificio null non sono accettati dal costruttore.
     */
    @Test
    public void testCampiVuotiNonValidi() {
        assertThrows(IllegalArgumentException.class, () -> new Aula("", "Aula Magna",  Edificio.EDIFICIO_F, 0, 200));
        assertThrows(IllegalArgumentException.class, () -> new Aula(null, "Aula Magna", Edificio.EDIFICIO_F, 0, 200));
        assertThrows(IllegalArgumentException.class, () -> new Aula("A01", "   ", Edificio.EDIFICIO_F, 0, 200));
        assertThrows(IllegalArgumentException.class, () -> new Aula("A01", "Aula Magna", null, 0, 200));
    }

    /**
     * @brief Capienza: 0 e numeri negativi non sono accettati, 1 è il minimo valido (valore limite).
     */
    @Test
    public void testCapienza() {
        assertThrows(IllegalArgumentException.class, () -> new Aula("A01", "Aula Magna", Edificio.EDIFICIO_F, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new Aula("A01", "Aula Magna", Edificio.EDIFICIO_F, 0, -5));

        Aula aula = new Aula("A01", "Aula Magna", Edificio.EDIFICIO_F, 0, 1);
        assertEquals(1, aula.getCapienza());
    }

    /**
     * @brief I setter rifiutano dati non validi e in quel caso l'aula non cambia.
     */
    @Test
    public void testSetterDatiNonValidi() {
        Aula aula = new Aula("A01", "Aula Magna", Edificio.EDIFICIO_F, 0, 200);

        assertThrows(IllegalArgumentException.class, () -> aula.setNome(""));
        assertThrows(IllegalArgumentException.class, () -> aula.setEdificio(null));
        assertThrows(IllegalArgumentException.class, () -> aula.setCapienza(0));

        // I valori di prima sono rimasti uguali
        assertEquals("Aula Magna", aula.getNome());
        assertEquals(Edificio.EDIFICIO_F, aula.getEdificio());
        assertEquals(200, aula.getCapienza());
    }

    /**
     * @brief Due aule con lo stesso codice (anche con maiuscole diverse) sono uguali
     *        e hanno lo stesso hashCode; con codici diversi non sono uguali.
     */
    @Test
    public void testEqualsEHashCode() {
        Aula aula1 = new Aula("A01", "Aula Magna", Edificio.EDIFICIO_F, 0, 200);
        Aula aula2 = new Aula("a01", "Altro nome", Edificio.EDIFICIO_F, 2, 30);
        Aula aula3 = new Aula("B12", "Laboratorio Info", Edificio.EDIFICIO_F, 1, 45);

        // Stesso codice a parte le maiuscole: stessa aula
        assertEquals(aula1, aula2);
        assertEquals(aula1.hashCode(), aula2.hashCode());

        // Codice diverso: aule diverse
        assertNotEquals(aula1, aula3);

        // Un'aula non è uguale a null né a un oggetto di un altro tipo
        assertNotEquals(aula1, null);
        assertNotEquals(aula1, "A01");
    }
}