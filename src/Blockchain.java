import java.util.ArrayList;

/**
 * Gestisce la catena di blocchi (blockchain) e ne garantisce l'integrità.
 *
 * <p>Questa classe implementa il registro distribuito come una lista sequenziale
 * di oggetti {@link Block}. Il termine "distributed" nella definizione formale si
 * riferisce alla replicazione su più nodi della rete; in questa implementazione
 * didattica la catena è simulata localmente in memoria volatile ({@code ArrayList}).</p>
 *
 * <p>Il punto di forza di una blockchain risiede nel suo meccanismo di
 * <strong>auto-validazione</strong>: ogni blocco contiene l'hash del precedente,
 * formando una catena crittografica. Se un attaccante volesse modificare
 * retroattivamente il blocco N, dovrebbe ricalcolare l'hash di N e di tutti i
 * blocchi successivi (N+1, N+2, ...), battendo in corsa computazionale l'intera
 * rete onesta — impresa considerata praticamente impossibile a scala reale.</p>
 *
 * <h3>Ciclo di vita di un blocco nella catena:</h3>
 * <ol>
 *   <li>Creazione del blocco con payload e hash del precedente.</li>
 *   <li>Mining: ricerca del nonce valido tramite Proof of Work.</li>
 *   <li>Aggiunta alla lista in memoria.</li>
 *   <li>Verifica: la catena può essere validata in qualsiasi momento.</li>
 * </ol>
 *
 * @author  Progetto Didattico Blockchain
 * @version 1.0
 * @see     Block
 */
public class Blockchain {

    /**
     * La catena di blocchi mantenuta in memoria volatile.
     * L'indice 0 contiene sempre il blocco genesi, l'indice N contiene il blocco più recente.
     * In una blockchain reale questa struttura sarebbe replicata su tutti i nodi della rete.
     */
    public ArrayList<Block> chain;

    /**
     * Livello di difficoltà del Proof of Work applicato a ogni nuovo blocco.
     * Rappresenta il numero di zeri iniziali richiesti nell'hash.
     * Un valore di 4 significa che l'hash deve iniziare con "0000".
     */
    private int difficulty;

    /**
     * Inizializza la blockchain con il blocco genesi.
     *
     * <p>Il <strong>blocco genesi</strong> è il capostipite della catena: non ha
     * un predecessore, quindi il suo {@code previousHash} è convenzionalmente "0".
     * La sua esistenza è necessaria per avviare il meccanismo di concatenamento.</p>
     *
     * @param difficulty Il numero di zeri iniziali richiesti dall'algoritmo Proof of Work.
     */
    public Blockchain(int difficulty) {
        this.chain = new ArrayList<>();
        this.difficulty = difficulty;
        System.out.println(" Creazione blockchain con difficulty = " + difficulty);
        addGenesisBlock();
    }

    /**
     * Crea e aggiunge il blocco genesi alla catena.
     *
     * <p>Il blocco genesi è hardcoded con il payload "Genesis Block" e
     * {@code previousHash = "0"} (nessun predecessore). Viene minato come
     * tutti gli altri blocchi per garantire coerenza nel meccanismo PoW.</p>
     */
    private void addGenesisBlock() {
        System.out.println("BLOCCO GENESI(0)");
        Block genesis = new Block("Genesis Block", "0");
        genesis.mineBlock(difficulty);
        chain.add(genesis);
        System.out.println();
    }

    /**
     * Aggiunge un nuovo blocco alla catena dopo averlo minato.
     *
     * <p>Il processo garantisce che:</p>
     * <ul>
     *   <li>Il nuovo blocco abbia come {@code previousHash} l'hash dell'ultimo
     *       blocco valido nella catena.</li>
     *   <li>L'hash del nuovo blocco soddisfi il criterio di difficoltà Proof of Work.</li>
     * </ul>
     * <p>Solo dopo il mining completato il blocco viene aggiunto alla lista,
     * simulando il comportamento di un nodo minatore onesto.</p>
     *
     * @param data Il payload da registrare immutabilmente nel nuovo blocco.
     */
    public void addBlock(String data) {
        String previousHash = getLatestBlock().hash;
        System.out.println("NUOVO BLOCCO" + chain.size());
        Block newBlock = new Block(data, previousHash);
        newBlock.mineBlock(difficulty);
        chain.add(newBlock);
        System.out.println();
    }

    /**
     * Restituisce l'ultimo blocco aggiunto alla catena.
     *
     * <p>Questo metodo è fondamentale per mantenere il concatenamento: ogni nuovo
     * blocco deve conoscere l'hash del suo diretto predecessore.</p>
     *
     * @return L'ultimo {@link Block} nella lista della catena.
     */
    public Block getLatestBlock() {
        return chain.get(chain.size() - 1);
    }

    /**
     * Verifica la validità crittografica dell'intera catena.
     *
     * <p>La validazione esegue due controlli distinti per ogni coppia di blocchi
     * adiacenti (N-1, N):</p>
     * <ol>
     *   <li><strong>Integrità del blocco</strong>: l'hash memorizzato nel blocco N
     *       deve corrispondere all'hash ricalcolato dai suoi dati attuali.
     *       Un mismatch indica che i dati del blocco sono stati alterati.</li>
     *   <li><strong>Integrità della catena</strong>: il campo {@code previousHash}
     *       del blocco N deve essere identico all'hash del blocco N-1.
     *       Un mismatch indica che il collegamento tra blocchi è stato spezzato.</li>
     * </ol>
     *
     * <p>Se entrambi i controlli passano per ogni blocco, la catena è integra.
     * Il blocco genesi (indice 0) è escluso dal secondo controllo poiché non ha
     * predecessore.</p>
     *
     * @return {@code true} se la catena è integra e non manomessa;
     *         {@code false} se è stata rilevata un'alterazione in qualsiasi blocco.
     */
    public boolean isChainValid() {
        System.out.println("\n Verifica integrità blockchain in corso...\n");
        for (int i = 1; i < chain.size(); i++) {
            Block currentBlock  = chain.get(i);
            Block previousBlock = chain.get(i - 1);

            // Controllo 1: l'hash memorizzato corrisponde al ricalcolo sui dati attuali?
            if (!currentBlock.hash.equals(currentBlock.calculateHash())) {
                System.out.println(" Blocco #" + i + " CORROTTO: l'hash non corrisponde ai dati!");
                return false;
            }

            // Controllo 2: il collegamento con il blocco precedente è intatto?
            if (!currentBlock.previousHash.equals(previousBlock.hash)) {
                System.out.println(" Blocco #" + i + " SCOLLEGATO: previousHash non corrisponde al blocco precedente!");
                return false;
            }
        }
        System.out.println(" Tutti i blocchi sono integri. La blockchain è valida.\n");
        return true;
    }

    /**
     * Stampa su console un riepilogo dettagliato dello stato di ogni blocco nella catena.
     *
     * <p>L'output testuale mostra per ogni blocco: il numero progressivo, il payload,
     * il nonce trovato durante il mining, il timestamp, l'hash precedente e l'hash corrente.
     * Questo permette di osservare visivamente la struttura a catena e il prefisso
     * di zeri garantito dal Proof of Work.</p>
     */
    public void printChain() {
        System.out.println("\n STATO ATTUALE DELLA BLOCKCHAIN");
        for (int i = 0; i < chain.size(); i++) {
            Block b = chain.get(i);
            System.out.println("Blocco " + i);
            System.out.println("Data: " + b.data);
            System.out.println("Nonce: " + b.nonce);
            System.out.println("Timestamp: " + b.timestamp);
            System.out.println("Prev Hash: " + b.previousHash);
            System.out.println("Hash : " + b.hash);
        }
    }
}