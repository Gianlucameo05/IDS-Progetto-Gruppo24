package gruppo24.model;

/**
 * @brief Enumerazione degli edifici del campus dell'Università degli Studi di Salerno.
 *
 * Elenca gli edifici ammessi per un'Aula, così l'operatore li sceglie da una
 * lista chiusa (menu a tendina del dialogo Nuova aula) e non si possono
 * inserire edifici inesistenti o scritti in modi diversi.
 * Nel file di archivio l'edificio è salvato con il nome della costante
 * (es. EDIFICIO_F3), mentre l'interfaccia mostra l'etichetta leggibile.
 *
 * @see Aula
 */

public enum Edificio {
    EDIFICIO_A("Edificio A"), EDIFICIO_A1("Edificio A1"), EDIFICIO_A2("Edificio A2"), EDIFICIO_B("Edificio B"), EDIFICIO_B1("Edificio B1"),
    EDIFICIO_B2("Edificio B2"), EDIFICIO_C("Edificio C"), EDIFICIO_C1("Edificio C1"), EDIFICIO_C2("Edificio C2"), EDIFICIO_D("Edificio D"),
    EDIFICIO_D1("Edificio D1"), EDIFICIO_D2("Edificio D2"), EDIFICIO_D3("Edificio D3"), EDIFICIO_E("Edificio E"), EDIFICIO_E1("Edificio E1"),
    EDIFICIO_E2("Edificio E2"), EDIFICIO_F("Edificio F"), EDIFICIO_F1("Edificio F1"), EDIFICIO_F2("Edificio F2"), EDIFICIO_F3("Edificio F3"),
    EDIFICIO_G("Edificio G"), EDIFICIO_H("Edificio H"), EDIFICIO_I("Edificio I"), EDIFICIO_L("Edificio L"), EDIFICIO_M("Edificio M"), EDIFICIO_N("Edificio N"),
    EDIFICIO_P("Edificio P"), EDIFICIO_Q("Edificio Q"), EDIFICIO_Q1("Edificio Q1"), EDIFICIO_Q2("Edificio Q2");

    private final String etichetta;

    /**
     * @brief Crea un edificio con la sua etichetta.
     *
     * @param etichetta  nome leggibile dell'edificio
     */

    Edificio(String etichetta) {
        this.etichetta = etichetta;
    }

    /**
     * @brief Restituisce il nome leggibile dell'edificio.
     *
     * @return l'etichetta, ad esempio "Edificio F3"
     */

    public String getEtichetta() {
        return etichetta;
    }

    /**
     * @brief Restituisce la sigla dell'edificio, cioè la parte del nome dopo l'ultimo '_'.
     *
     * @return la sigla, ad esempio "F3" per EDIFICIO_F3
     */

    public String getSigla() {
        String nome = this.name();
        return nome.substring(nome.lastIndexOf('_') + 1);
    }

    /**
     * @brief Restituisce l'etichetta, così le liste dell'interfaccia mostrano il nome leggibile.
     *
     * @return l'etichetta dell'edificio
     */
    
    @Override
    public String toString() {
        return etichetta;
    }

}