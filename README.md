# Lettore di spartiti con la Computer Vision

Progetto universitario in **Java**: data l'immagine di uno spartito, riconosce le note tramite algoritmi di computer vision e **suona la melodia**.

Gli algoritmi di analisi dell'immagine non usano librerie esterne.

## Come funziona

1. **Preprocessing**: l'immagine viene convertita in bianco e nero.
2. **Riconoscimento del rigo**: trasformata di Hough, memorizza e poi toglie il pentagramma
3. **Riconoscimento della chiave**: trasformata di Hough generalizzata, a partire da un'immagine modello.
4. **Rimozione della chiave**: evita che i suoi tratti vengano scambiati per note.
5. **Riconoscimento delle tonalità in chiave**: trasformata di Hough generalizzata, a partire da un'immagine modello.
6. **Rimozione delle tonalità**: evita che i suoi tratti vengano scambiati per note.
7. **Rilevamento degli elementi**: linee del rigo, gambi, stanghette ed ellissi (teste delle note).
8. **Interpretazione**: l'altezza di ogni nota si ricava dalla sua posizione rispetto al rigo.
9. **Riproduzione**: le note riconosciute vengono suonate in sequenza.

### Trasformata di Hough generalizzata

Per ogni punto di bordo del modello si memorizzano, in base alla direzione del gradiente, gli spostamenti verso il centro (R-table). Ogni punto di bordo dello spartito vota le possibili posizioni del centro, a diverse scale (da 0,5 a 1,5). I massimi sopra soglia sono i simboli trovati; quelli sovrapposti vengono ridotti al migliore (soppressione dei non massimi).

## Requisiti

- JDK 10 o successivo


## Limiti attuali

- Supporta **solo la chiave di violino**.
- Supporta **un solo rigo**.
- Il riconoscimento tramite modello richiede simboli con uno stile grafico simile a quello del modello.
- Gli spartiti ruotati o molto distorti possono non essere riconosciuti.

## Sviluppi futuri

- [ ] Chiave di basso
- [ ] Spartiti con più righi
- [ ] Raddrizzamento automatico dell'immagine

## Autori

Alberto Zichittella, Corso di Laurea Magistrale in Computer Engineering, 2026-2027, Università di Pavia