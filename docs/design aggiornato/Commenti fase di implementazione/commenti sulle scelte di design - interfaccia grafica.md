# COMMENTI SULLE SCELTE DI DESIGN - INTERFACCIA GRAFICA

## Coesione

L'interfaccia segue il pattern **MVC**: le viste sono i file FXML (creati con Scene Builder) e il foglio di stile `style.css`, i controller stanno nel package `gruppo24.controller` e il modello nel package `gruppo24.model`.

Ogni controller ha **un'unica responsabilità**: gestisce una sola vista e solo gli eventi di quella vista. Non contiene regole di dominio, persistenza o accesso ai dati, che competono rispettivamente al modello, ad `Archivio` e ad `Applicazione`.

Il codice comune non viene ripetuto in ogni controller, ma è raccolto in tre classi astratte:

- `ControllerGenerico` contiene ciò che serve a tutti i controller: il riferimento ad `Applicazione`, le finestre di errore, informazione e conferma (`mostraErrore()`, `mostraInfo()`, `chiediConferma()`), l'evidenziazione dei campi non validi (`segnaErrore()`, `pulisciErrori()`), il calendario con i giorni di chiusura non selezionabili e l'aggiornamento automatico a ogni cambio di minuto.

- `ControllerSezione` è la base delle sezioni con una tabella (Home, Prenotazioni, Aule, Docenti). Definisce il metodo astratto `aggiornaTabella()` e il metodo `apriDialogo()`, che apre un dialogo modale e, se l'operazione è stata confermata, aggiorna la tabella.

- `ControllerFinestraDialogo` è la base dei dialoghi (aula, docente, prenotazione, disponibilità, storico) e gestisce l'esito: `confermaEChiudi()`, `chiudiFinestra()` e `isConfermato()`.

In questo modo tutti i dialoghi segnalano gli errori nello stesso modo e tutte le sezioni si aggiornano dopo un inserimento con lo stesso metodo.

`ControllerFinestraPrincipale` carica le sezioni nell'area centrale della finestra e parte dalla Home. `PercorsoFXML` è un **enum** con i percorsi dei file FXML, così i controller non contengono percorsi scritti come stringhe.

Le regole del dominio restano nel modello: il calendario usa `Prenotazione.isGiornoChiuso()` per i giorni di chiusura, e la tabella delle prenotazioni, lo storico e la Home usano `isConclusa()`. La GUI non riscrive queste regole.

## Accoppiamento

I controller conoscono solo `Applicazione` e le classi di dati da mostrare (`Aula`, `Docente`, `Prenotazione`, gli enum).

Non usano mai i gestori né l'`Archivio`: una modifica interna al modello non tocca l'interfaccia.

`MainApp` crea un unico oggetto `Applicazione` e lo passa al controller della finestra principale, che a sua volta lo passa ai controller delle sezioni e dei dialoghi con `setApplicazione()`.

Le sezioni aprono i dialoghi tramite `apriDialogo()` e `PercorsoFXML`, senza conoscere i dettagli del caricamento FXML, e leggono solo `isConfermato()` per sapere com'è terminato il dialogo.

In questo modo il modello resta indipendente dall'interfaccia e si può testare con JUnit, mentre controller e file FXML sono esclusi dai test (RNF-09).

## Information hiding

I componenti grafici collegati all'FXML sono privati (`@FXML private`) e i gestori degli eventi sono **metodi privati**: ogni controller espone all'esterno solo ciò che serve per configurarlo, cioè `setApplicazione()` e, nei dialoghi di modifica, i metodi come `setAulaDaModificare()`.

Anche l'esito del dialogo è **privato**: l'attributo `confermato` parte da `false` e si legge solo con `isConfermato()`, quindi un dialogo chiuso senza conferma non aggiorna nulla.

## Altre scelte

- **Caricamento dei dati**: `setApplicazione()` salva il riferimento e chiama il metodo astratto `inizializzaDati()`, che ogni sottoclasse implementa. I dati vengono caricati solo quando il modello è disponibile.

- **Percorsi FXML**: `PercorsoFXML` raccoglie i percorsi in un solo punto. Se un file FXML viene rinominato o spostato basta aggiornare la costante, e un nome di vista sbagliato diventa un errore di compilazione.

- **Dialoghi modali**: inserimenti e modifiche avvengono in dialoghi modali. La tabella viene aggiornata solo se l'operazione è stata confermata; se l'operatore annulla, nessun dato viene modificato.

- **Data corrente**: per `cancellaFutureDellaSerie` è il controller a passare `LocalDate.now()`, così il metodo del modello si testa con date prestabilite.
