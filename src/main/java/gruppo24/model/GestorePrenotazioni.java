package gruppo24.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import java.util.Map;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;

import gruppo24.exception.*;

/**
 * @brief Gestisce l'insieme delle prenotazioni e ne garantisce i vincoli di coerenza.
 *
 * Si occupa di inserimento (singolo e ricorrente), controllo delle sovrapposizioni
 * di aula e di docente (RNF-05, RNF-06), consultazione, filtri e cancellazione.
 * 
 * Non conosce {@code GestoreAule}, {@code GestoreDocenti} e {@code Archivio}:
 * riceve oggetti {@link Aula} e {@link Docente} già risolti ed è coordinata
 * dalla classe {@code Applicazione}.
 */
public class GestorePrenotazioni {

    /** Orario di apertura delle aule. */
    private static final LocalTime ORA_APERTURA = LocalTime.of(8, 30);

    /** Orario di chiusura delle aule. */
    private static final LocalTime ORA_CHIUSURA = LocalTime.of(19, 30);

    /** Ultimo orario consentito per l'inizio di una prenotazione. */
    private static final LocalTime ULTIMO_INIZIO = LocalTime.of(18, 30);

    /** Prenotazioni attualmente registrate. */
    private final Map<Integer, Prenotazione> prenotazioni;

    /** Prossimo codice progressivo da assegnare a una prenotazione. */
    private int prossimoCodice;

    /** Prossimo numero progressivo da usare per l'identificativo di una serie. */
    private int prossimaSerie;

    /**
     * @brief Crea un gestore senza prenotazioni.
     */
    public GestorePrenotazioni() {
        this.prenotazioni = new LinkedHashMap<>();
        this.prossimoCodice = 1;
        this.prossimaSerie = 1;
    }

    /**
     * @brief Inserisce una prenotazione singola (UC-PRC-02).
     * 
     * Lancia {@code SovrapposizioneAulaException} o {@code SovrapposizioneDocenteException}.
     *
     * @param aula            aula da prenotare
     * @param docente         docente responsabile
     * @param tipo            tipo di attività
     * @param denominazione   nome del corso o titolo dell'evento
     * @param data            data della prenotazione
     * @param oraInizio       ora di inizio
     * @param oraFine         ora di fine, successiva a {@code oraInizio}
     * @return                la prenotazione registrata, con codice generato e {@code idSerie} nullo
     * @throws SovrapposizioneException se l'aula è occupata o il docente è impegnato nella fascia indicata
     * @throws IllegalArgumentException se un parametro è nullo, {@code oraFine} non segue {@code oraInizio}
     *                                  oppure la data della prenotazione è una domenica o un giorno festivo
     */
    public Prenotazione inserisciSingola(Aula aula, Docente docente, TipoAttivita tipo,
            String denominazione, LocalDate data, LocalTime oraInizio, LocalTime oraFine)
            throws SovrapposizioneException {
        
        if(aula == null || docente == null || tipo == null || data == null || oraInizio == null || denominazione == null || denominazione.trim().isEmpty())
            throw new IllegalArgumentException();

        if(!LocalDateTime.of(data, oraInizio).isAfter(LocalDateTime.now()))
            throw new IllegalArgumentException(
                "Non è possibile effettuare prenotazioni in date o orari passati."
            );

        // Le aule sono chiuse di domenica e nei giorni festivi
        if(Prenotazione.isGiornoChiuso(data))
            throw new IllegalArgumentException(
                "Non è possibile prenotare di domenica o nei giorni festivi."
            );

        validaOrario(oraInizio, oraFine);

        String conflict = trovaConflitto(aula, docente, data, oraInizio, oraFine);

        if("Aula occupata".equalsIgnoreCase(conflict))
            throw new SovrapposizioneAulaException(data, oraInizio, oraFine);

        else if ("Docente impegnato".equalsIgnoreCase(conflict))
            throw new SovrapposizioneDocenteException(data, oraInizio, oraFine);

        Prenotazione p = new Prenotazione(prossimoCodice++, data, oraInizio, oraFine, docente, tipo, denominazione, aula, null);

        prenotazioni.put(p.getCodice(), p);

        return p;
    }

    /**
     * @brief Inserisce una serie ricorrente settimanale (UC-PRC-03).
     *
     * Le occorrenze hanno stesso giorno della settimana e stesse ore, dalla prima data
     * fino alla data di termine inclusa. Vale la regola "tutto o niente": se anche una
     * sola occorrenza è in conflitto, nessuna viene registrata. Tutte le occorrenze
     * condividono lo stesso {@code idSerie}.
     * 
     * Lancia {@code SovrapposizioneAulaException} o {@code SovrapposizioneDocenteException}.
     *
     * @param aula                  aula da prenotare
     * @param docente               docente responsabile
     * @param tipo                  tipo di attività
     * @param denominazione         nome del corso o titolo dell'evento
     * @param dataPrimaOccorrenza   data della prima occorrenza
     * @param oraInizio             ora di inizio di ogni occorrenza
     * @param oraFine               ora di fine di ogni occorrenza, successiva a {@code oraInizio}
     * @param dataTermine           data dell'ultima occorrenza possibile (inclusa), non precedente alla prima
     * @return                      le occorrenze registrate, in ordine di data
     * @throws SovrapposizioneException se almeno un'occorrenza è in conflitto; il messaggio indica
     *         quale vincolo è violato (aula occupata o docente impegnato) e le date in conflitto
     * @throws IllegalArgumentException se un parametro è nullo, {@code oraFine} non segue {@code oraInizio},
     *                                  {@code dataTermine} precede {@code dataPrimaOccorrenza} 
     *                                  oppure un'occorrenza cade di domenica o in un giorno festivo
     */
    public List<Prenotazione> inserisciRicorrente(Aula aula, Docente docente, TipoAttivita tipo,
            String denominazione, LocalDate dataPrimaOccorrenza, LocalTime oraInizio,
            LocalTime oraFine, LocalDate dataTermine) throws SovrapposizioneException {
        
        if(aula == null || docente == null || tipo == null || denominazione == null || denominazione.trim().isEmpty() 
            || dataPrimaOccorrenza == null || dataTermine == null 
            || dataTermine.isBefore(dataPrimaOccorrenza)
            || oraInizio == null) {

            throw new IllegalArgumentException();
        }

        if(!LocalDateTime.of(dataPrimaOccorrenza, oraInizio).isAfter(LocalDateTime.now()))
            throw new IllegalArgumentException(
                "Non è possibile effettuare prenotazioni in date o orari passati."
            );
            
        validaOrario(oraInizio, oraFine);

        final List<LocalDate> date = new ArrayList<>();
        final List<LocalDate> giorniChiusi = new ArrayList<>();

        for(LocalDate d = dataPrimaOccorrenza; !d.isAfter(dataTermine); d = d.plusWeeks(1)){
            date.add(d);

            // Le aule sono chiuse di domenica e nei giorni festivi
            if(Prenotazione.isGiornoChiuso(d))
                giorniChiusi.add(d);
        }

        // "Tutto o niente": se anche una sola occorrenza cade in un giorno di chiusura la serie viene rifiutata
        if(!giorniChiusi.isEmpty()){
            DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            StringBuilder messaggio = new StringBuilder(
                "La serie include giorni in cui le aule sono chiuse (domenica o festivi): ");

            // Elenchiamo al massimo tre date per non allungare troppo l'alert
            for(int i = 0; i < giorniChiusi.size() && i < 3; i++){
                if(i > 0)
                    messaggio.append(", ");
                
                messaggio.append(giorniChiusi.get(i).format(formato));
            }

            if(giorniChiusi.size() > 3)
                messaggio.append(" e altre ").append(giorniChiusi.size() - 3);

            throw new IllegalArgumentException(messaggio.append(".").toString());
        }

        final List<LocalDate> conflittiAula = new ArrayList<>();
        final List<LocalDate> conflittiDocente = new ArrayList<>();
        String conflict = "";

        for(LocalDate d : date){
            conflict = trovaConflitto(aula, docente, d, oraInizio, oraFine);

            if("Aula occupata".equalsIgnoreCase(conflict))
                conflittiAula.add(d);

            else if ("Docente impegnato".equalsIgnoreCase(conflict))
                conflittiDocente.add(d);
        }

        if(!conflittiAula.isEmpty())
            throw new SovrapposizioneAulaException(conflittiAula);
        
        else if(!conflittiDocente.isEmpty())
            throw new SovrapposizioneDocenteException(conflittiDocente);

        String idSerie = "SERIE-" + (prossimaSerie++);
        Prenotazione p;
        List<Prenotazione> list = new ArrayList<>();

        for(LocalDate d : date){
            p = new Prenotazione(prossimoCodice++, d, oraInizio, oraFine, docente, tipo, denominazione, aula, idSerie);
            prenotazioni.put(p.getCodice(), p);
            list.add(p);
        }

        return list;
    }

    /**
     * @brief Restituisce le aule libere in una data e fascia oraria (UC-PRC-01).
     *
     * @param tutteLeAule  elenco delle aule tra cui cercare
     * @param data         data richiesta
     * @param oraInizio    ora di inizio della fascia
     * @param oraFine      ora di fine della fascia, successiva a {@code oraInizio}
     * @return             lista non modificabile contenente le sole aule senza prenotazioni sovrapposte alla fascia; lista vuota se nessuna è libera
     * @throws IllegalArgumentException se un parametro è nullo o {@code oraFine} non segue {@code oraInizio}
     */
    public List<Aula> aulePerFascia(List<Aula> tutteLeAule, LocalDate data, LocalTime oraInizio, LocalTime oraFine) {
        if(data == null)
            throw new IllegalArgumentException();

        validaOrario(oraInizio, oraFine);

        List<Aula> list = new ArrayList<>();

        if(tutteLeAule == null)
            return Collections.unmodifiableList(list);

        for (Aula a : tutteLeAule){
            boolean occupata = false;

            for(Prenotazione p : prenotazioni.values()){
                if(p.getAula().equals(a) && p.siSovrappone(data, oraInizio, oraFine)){
                    occupata = true;
                    break;
                }
            }

            if(!occupata)
                list.add(a);
        }

        return Collections.unmodifiableList(list);
    }

    /**
     * @brief Restituisce tutte le prenotazioni ordinate per data e ora di inizio (UC-PRG-01).
     *
     * @param crescente {@code true} per ordine crescente, {@code false} per decrescente
     * @return          lista ordinata non modificabile
     */
    public List<Prenotazione> getTutteOrdinate(boolean crescente) {
        List<Prenotazione> list = new ArrayList<>(prenotazioni.values());

        list.sort(
            Comparator.comparing((Prenotazione p) -> p.getData())
                .thenComparing(p -> p.getOraInizio())
                .thenComparing(p -> p.getOraFine())
                .thenComparing(p -> p.getCodice())
        );
    
        if(!crescente)
            Collections.reverse(list);

        return Collections.unmodifiableList(list);
    }

    /**
     * @brief Restituisce le prenotazioni associate a una determinata aula (UC-PRG-02).
     *
     * @param aula  aula per cui filtrare
     * @return      lista non modificabile contenente le prenotazioni dell'aula, ordinate per data e ora (lista vuota se non ce ne sono)
     */
    public List<Prenotazione> filtraPerAula(Aula aula) {
        if(aula == null)
            throw new IllegalArgumentException();

        final List<Prenotazione> filteredList = new ArrayList<>();

        List<Prenotazione> list = getTutteOrdinate(true);

        for (Prenotazione p : list){
            if(p.getAula().equals(aula))
                filteredList.add(p);
        }

        return Collections.unmodifiableList(filteredList);
    }

    /**
     * @brief Restituisce le prenotazioni associate a un determinato docente (UC-PRG-02).
     *
     * @param docente  docente per cui filtrare
     * @return         lista non modificabile contenente le prenotazioni del docente, ordinate per data e ora (lista vuota se non ce ne sono)
     */
    public List<Prenotazione> filtraPerDocente(Docente docente) {
        if(docente == null)
            throw new IllegalArgumentException();

        final List<Prenotazione> filteredList = new ArrayList<>();

        List<Prenotazione> list = getTutteOrdinate(true);

        for (Prenotazione p : list){
            if(p.getDocente().equals(docente))
                filteredList.add(p);
        }

        return Collections.unmodifiableList(filteredList);
    }

    /**
     * @brief Cancella una singola prenotazione (UC-PRG-03).
     *
     * @param codice codice della prenotazione da cancellare
     * @throws ElementoNonTrovatoException se non esiste una prenotazione con quel codice
     */
    public void cancella(int codice) throws ElementoNonTrovatoException {

        if(prenotazioni.remove(codice) == null)
            throw new ElementoNonTrovatoException();
    }

    /**
     * @brief Cancella le occorrenze future di una serie ricorrente (UC-PRG-04).
     *
     * Sono eliminate solo le occorrenze con data successiva a {@code dataRiferimento}.
     * Nell'uso normale si passa {@code LocalDate.now()}; nei test una data fissa.
     *
     * @param idSerie            identificativo della serie
     * @param dataRiferimento    data oltre la quale le occorrenze vengono cancellate
     * @return il numero di prenotazioni cancellate (0 se la serie non esiste o non ha occorrenze future)
     */
    public int cancellaFutureDellaSerie(String idSerie, LocalDate dataRiferimento) {

        if (idSerie == null || dataRiferimento == null)
            return 0;

        int rimosse = 0;

        Iterator<Map.Entry<Integer, Prenotazione>> it = prenotazioni.entrySet().iterator();

        while (it.hasNext()) {
            Prenotazione p = it.next().getValue();

            if (idSerie.equals(p.getIdSerie()) && p.isFutura(dataRiferimento)) {
                it.remove();
                rimosse++;
            }
        }

        return rimosse;
    }

    /**
     * @brief Indica se esistono prenotazioni per un'aula (serve a RF-AUL-03).
     *
     * @param aula aula da verificare
     * @return {@code true} se almeno una prenotazione usa quell'aula
     */
    public boolean haPrenotazioni(Aula aula) {
        if(aula == null)
            return false;

        boolean used = false;

        for(Prenotazione p : prenotazioni.values()){
            if(p.getAula().equals(aula)){
                used = true;
                break;
            }
        }

        return used;
    }

    /**
     * @brief Indica se esistono prenotazioni per un docente (serve a RF-DOC-04).
     *
     * @param docente docente da verificare
     * @return {@code true} se almeno una prenotazione è intestata a quel docente
     */
    public boolean haPrenotazioni(Docente docente) {
        if(docente == null)
            return false;

        boolean conflict = false;

        for(Prenotazione p : prenotazioni.values()){
            if(p.getDocente().equals(docente)){
                conflict = true;
                break;
            }
        }

        return conflict;
    }

    /**
     * @brief Restituisce tutte le prenotazioni, per il salvataggio su file.
     *
     * @return lista non modificabile di tutte le prenotazioni
     */
    public List<Prenotazione> getTutte() {
        return Collections.unmodifiableList(new ArrayList<>(prenotazioni.values()));
    }

    /**
     * @brief Sostituisce le prenotazioni con quelle lette dall'archivio all'avvio.
     *
     * Aggiorna anche i contatori usati per generare nuovi codici e nuovi identificativi
     * di serie, così che non si ripetano.
     *
     * @param prenotazioni prenotazioni caricate dall'archivio
     */
    public void carica(List<Prenotazione> prenotazioni) {
        this.prenotazioni.clear();
        prossimoCodice = 1;
        prossimaSerie = 1;

        int numeroSerie = 0;

        for (Prenotazione p : prenotazioni){
            if(p != null){
                this.prenotazioni.put(p.getCodice(), p);
                
                prossimoCodice = Math.max(prossimoCodice, p.getCodice() + 1);

                if (p.getIdSerie() != null && p.getIdSerie().startsWith("SERIE-")) {
                    numeroSerie = Integer.parseInt(p.getIdSerie().substring(6));
                    prossimaSerie = Math.max(prossimaSerie, numeroSerie + 1);
                }
            }
        }
    }

    /**
     * @brief Controlla se una fascia oraria è in conflitto con le prenotazioni esistenti.
     *
     * Due prenotazioni si sovrappongono se hanno la stessa data, intervalli che si
     * intersecano (l'ora di fine è esclusa) e stessa aula oppure stesso docente.
     * 
     * Controlla prima l'aula, poi il docente: se entrambe sono occupate, restituisce il primo conflitto.
     *
     * @param aula       aula da controllare
     * @param docente    docente da controllare
     * @param data       data della fascia
     * @param oraInizio  ora di inizio della fascia
     * @param oraFine    ora di fine della fascia
     * @return una descrizione del conflitto ("aula occupata" o "docente impegnato"),
     *         oppure {@code null} se non ci sono conflitti
     */
    private String trovaConflitto(Aula aula, Docente docente, LocalDate data, LocalTime oraInizio, LocalTime oraFine) {
        boolean docenteImpegnato = false;

        for (Prenotazione p : prenotazioni.values()) {
            if (p.siSovrappone(data, oraInizio, oraFine)) {
                if (p.getAula().equals(aula))
                    return "Aula occupata";

                if (p.getDocente().equals(docente))
                    docenteImpegnato = true;
            }
        }

        return docenteImpegnato ? "Docente impegnato" : null;
    }

    /**
     * @brief Verifica che l'orario sia coerente.
     *
     * @param oraInizio ora di inizio
     * @param oraFine   ora di fine
     * @throws IllegalArgumentException se uno dei due è nullo o {@code oraFine} non segue {@code oraInizio} 
     *                                  oppure l'orario non ricade nella fascia oraria permessa.
     */
    private void validaOrario(LocalTime oraInizio, LocalTime oraFine) {
        // Controllo su parametri null o non validi
        if(oraInizio == null || oraFine == null || !oraFine.isAfter(oraInizio))
            throw new IllegalArgumentException(
                "Orario non valido, riprova."
            );

        // Controllo della fascia oraria consentita
        if(oraInizio.isBefore(ORA_APERTURA) || oraInizio.isAfter(ULTIMO_INIZIO) || oraFine.isAfter(ORA_CHIUSURA))
            throw new IllegalArgumentException(
                "Le prenotazioni sono consentite solo dalle 08:30 alle 19:30\n" +
                "(Ultimo inizio consentito: 18:30)."
            );
            
        // Controllo dei minuti
        if(oraInizio.getMinute() != 30 || oraFine.getMinute() != 30)
            throw new IllegalArgumentException(
                "Gli orari delle prenotazioni devono iniziare e terminare ai :30\n" +
                "(es. 08:30 - 10:30, 10:30 - 11:30)."
            );
    }
}
