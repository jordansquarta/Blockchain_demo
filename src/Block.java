import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Rappresenta un singolo blocco all'interno della catena (blockchain).
 *
 * <p>Ogni blocco è l'unità fondamentale del registro distribuito. La sua integrità
 * è garantita da un hash crittografico SHA-256 calcolato sull'insieme di tutti i
 * suoi campi significativi. Il legame con il blocco precedente avviene tramite
 * l'attributo {@code previousHash}: modificare retroattivamente qualsiasi dato
 * invaliderebbe a cascata tutti i blocchi successivi, rendendo la manomissione
 * immediatamente rilevabile.</p>
 *
 * <p>Il processo di <strong>mining</strong> (Proof of Work) si basa sull'incremento
 * iterativo del {@code nonce} finché l'hash risultante non soddisfa il criterio di
 * difficoltà stabilito dalla catena (un prefisso di N zeri). Questo meccanismo
 * simula il costo computazionale reale richiesto nelle blockchain pubbliche come
 * Bitcoin ed Ethereum.</p>
 *
 * <h3>Schema della struttura dati:</h3>
 * <pre>
 * +---------------------------+
 * |         BLOCCO N          |
 * +---------------------------+
 * | previousHash → hash(N-1) |  ← collegamento con il blocco precedente
 * | data         → payload   |  ← contenuto informativo del blocco
 * | timestamp    → ms epoch  |  ← istante di creazione
 * | nonce        → intero    |  ← valore iterato nel mining
 * | hash         → SHA-256   |  ← impronta digitale del blocco corrente
 * +---------------------------+
 * </pre>
 *
 * @author  Progetto Didattico Blockchain
 * @version 1.0
 * @see     Blockchain
 */
public class Block {

    /**
     * Hash crittografico SHA-256 di questo blocco.
     * Calcolato dalla concatenazione di {@code previousHash + timestamp + nonce + data}.
     * È l'identificativo univoco e immutabile del blocco.
     */
    public String hash;

    /**
     * Hash del blocco immediatamente precedente nella catena.
     * Per il blocco genesi (il primo) questo campo vale convenzionalmente {@code "0"}.
     * È il meccanismo che crea il "concatenamento" da cui deriva il nome blockchain.
     */
    public String previousHash;

    /**
     * Contenuto informativo del blocco (payload).
     * In un sistema reale conterrebbe transazioni firmate digitalmente;
     * in questa implementazione didattica è una semplice stringa di testo.
     */
    public String data;

    /**
     * Timestamp di creazione del blocco in millisecondi dall'Epoch Unix.
     * Viene registrato al momento dell'istanziazione e contribuisce al calcolo dell'hash,
     * garantendo che due blocchi con lo stesso contenuto abbiano hash differenti.
     */
    public long timestamp;

    /**
     * Numero intero incrementato durante il processo di mining (Proof of Work).
     * Partendo da zero, viene aumentato di uno ad ogni iterazione fino a quando
     * l'hash calcolato soddisfa il criterio di difficoltà (N zeri iniziali).
     * L'imprevedibilità di quante iterazioni siano necessarie è ciò che rende
     * costoso computazionalmente aggiungere un blocco, scoraggiando le frodi.
     */
    public int nonce;

    /**
     * Costruisce un nuovo blocco con i dati e il riferimento al precedente.
     *
     * <p>Al momento della costruzione viene calcolato automaticamente il primo
     * hash del blocco (con nonce = 0). L'hash definitivo sarà determinato solo
     * al termine del processo di mining tramite {@link #mineBlock(int)}.</p>
     *
     * @param data         Il payload da registrare in modo immutabile in questo blocco.
     * @param previousHash L'hash del blocco precedente; garantisce l'integrità della catena.
     */
    public Block(String data, String previousHash) {
        this.data = data;
        this.previousHash = previousHash;
        this.timestamp = System.currentTimeMillis();
        this.nonce = 0;
        this.hash = calculateHash();
    }

    /**
     * Calcola l'hash SHA-256 del blocco in base al suo stato attuale.
     *
     * <p>L'input dell'algoritmo è la concatenazione di tutti i campi che
     * definiscono univocamente il blocco:</p>
     * <pre>
     *   input = previousHash + timestamp + nonce + data
     * </pre>
     * <p>Qualsiasi modifica a uno solo di questi campi produce un hash completamente
     * diverso (effetto valanga), rendendo rilevabile ogni tentativo di falsificazione.</p>
     *
     * @return La stringa esadecimale a 64 caratteri rappresentante l'hash SHA-256.
     * @throws RuntimeException se l'algoritmo SHA-256 non è disponibile nell'ambiente JRE.
     */
    public String calculateHash() {
        String input = previousHash + Long.toString(timestamp) + Integer.toString(nonce) + data;
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(input.getBytes("UTF-8"));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            throw new RuntimeException("Errore nel calcolo SHA-256: " + e.getMessage());
        }
    }

    /**
     * Esegue il processo di mining del blocco secondo il meccanismo Proof of Work.
     *
     * <p>Il mining consiste nel trovare un valore di {@code nonce} tale per cui
     * l'hash risultante inizi con un numero di zeri pari al parametro
     * {@code difficulty}. Questo processo è:</p>
     * <ul>
     *   <li><strong>Costoso</strong> da eseguire: richiede molte iterazioni.</li>
     *   <li><strong>Facile</strong> da verificare: basta ricalcolare un hash.</li>
     * </ul>
     * <p>Aumentare {@code difficulty} rende esponenzialmente più difficile il mining,
     * simulando il comportamento delle reti blockchain reali che aggiustano dinamicamente
     * la difficoltà per mantenere costante il tempo medio di produzione di un blocco.</p>
     *
     * @param difficulty Il numero di zeri iniziali richiesti nell'hash. Valori tipici
     *                   per test didattici: 2-5. Oltre 6 può richiedere tempi molto lunghi.
     */
    public void mineBlock(int difficulty) {
        // Costruiamo la stringa target: una sequenza di N zeri (es. "0000" per difficulty=4)
        String target = new String(new char[difficulty]).replace('\0', '0');

        System.out.println("⛏  Mining blocco con difficulty " + difficulty + "...");

        // Incrementiamo il nonce finché l'hash non inizia con il prefisso richiesto
        while (!hash.substring(0, difficulty).equals(target)) {
            nonce++;
            hash = calculateHash();
        }

        System.out.println("✅ Blocco minato! Hash: " + hash + " (nonce: " + nonce + ")");
    }
}