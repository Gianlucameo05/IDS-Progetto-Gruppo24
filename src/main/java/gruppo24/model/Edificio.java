package gruppo24.model;

/**
 * @brief Enumerazione degli edifici del campus dell'Università degli Studi di Salerno.
 */
public enum Edificio {
    EDIFICIO_A("Edificio A"), EDIFICIO_A1("Edificio A1"), EDIFICIO_A2("Edificio A2"), EDIFICIO_B("Edificio B"), EDIFICIO_B1("Edificio B1"),
    EDIFICIO_B2("Edificio B2"), EDIFICIO_C("Edificio C"), EDIFICIO_C1("Edificio C1"), EDIFICIO_C2("Edificio C2"), EDIFICIO_D("Edificio D"),
    EDIFICIO_D1("Edificio D1"), EDIFICIO_D2("Edificio D2"), EDIFICIO_D3("Edificio D3"), EDIFICIO_E("Edificio E"), EDIFICIO_E1("Edificio E1"),
    EDIFICIO_E2("Edificio E2"), EDIFICIO_F("Edificio F"), EDIFICIO_F1("Edificio F1"), EDIFICIO_F2("Edificio F2"), EDIFICIO_F3("Edificio F3"),
    EDIFICIO_G("Edificio G"), EDIFICIO_H("Edificio H"), EDIFICIO_I("Edificio I"), EDIFICIO_L("Edificio L"), EDIFICIO_M("Edificio M"), EDIFICIO_N("Edificio N"),
    EDIFICIO_P("Edificio P"), EDIFICIO_Q("Edificio Q"), EDIFICIO_Q1("Edificio Q1"), EDIFICIO_Q2("Edificio Q2");

    private final String etichetta;

    Edificio(String etichetta) {
        this.etichetta = etichetta;
    }

    public String getEtichetta() {
        return etichetta;
    }

    public String getSigla() {
        String nome = this.name();
        return nome.substring(nome.lastIndexOf('_') + 1);
    }

    @Override
    public String toString() {
        return etichetta;
    }

}