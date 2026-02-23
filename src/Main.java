/**
 * Punto di ingresso principale dell'applicazione didattica Blockchain Minimalista V1.0.
 *
 * <p>Questa classe orchestra una dimostrazione completa dei concetti fondamentali
 * di una blockchain:</p>
 *
 * <ol>
 *   <li><strong>Costruzione della catena</strong>: vengono aggiunti tre blocchi
 *       con payload testuali, ciascuno minato tramite Proof of Work.</li>
 *   <li><strong>Verifica dell'integrità</strong>: la catena viene validata
 *       crittograficamente per dimostrare che è integra.</li>
 *   <li><strong>Simulazione di attacco</strong>: i dati di un blocco vengono
 *       alterati manualmente per simulare una manomissione retroattiva.</li>
 *   <li><strong>Rilevamento della frode</strong>: una nuova validazione mostra
 *       come il sistema rilevi immediatamente l'alterazione.</li>
 * </ol>
 *
 * <p>L'output su console mostra il progresso del mining (iterazioni del nonce)
 * e lo stato di validità prima e dopo la manomissione, rendendo intuitivo
 * il concetto di immutabilità garantita dalla blockchain.</p>
 *
 * <h3>Esecuzione:</h3>
 * <pre>
 *   javac *.java
 *   java Main
 * </pre>
 *
 * @author  Progetto Didattico Blockchain
 * @version 1.0
 * @see     Blockchain
 * @see     Block
 */
public class Main {

    /**
     * Metodo principale: dimostra il ciclo di vita completo di una blockchain.
     *
     * @param args Argomenti da riga di comando (non utilizzati in questa versione).
     */
    public static void main(String[] args) {

        // FASE 1: Creazione della blockchain con difficulty = 4
        // Un difficulty di 4 significa che l'hash deve iniziare con "0000".
        // Ogni incremento di 1 rende il mining circa 16 volte più difficile.
        Blockchain myBlockchain = new Blockchain(4);

        // FASE 2: Aggiunta di blocchi con payload testuali
        // In un sistema reale ogni payload conterrebbe transazioni crittografate.
        myBlockchain.addBlock("Transazione: Alice invia 50 token a Bob");
        myBlockchain.addBlock("Transazione: Bob invia 20 token a Carol");
        myBlockchain.addBlock("Transazione: Carol invia 10 token a Dave");

        // FASE 3: Stampa dello stato della catena e prima validazione
        myBlockchain.printChain();
        System.out.println("Blockchain valida? → " + myBlockchain.isChainValid());

        // FASE 4: Simulazione di un attacco (manomissione retroattiva)
        // Un attaccante modifica il dato del blocco #1 senza ricalcolare l'hash.
        // Questo simula il tentativo di falsificare una transazione già registrata.
        System.out.println("\n SIMULAZIONE ATTACCO: modifica del dato nel blocco #1");
        System.out.println("   Prima : " + myBlockchain.chain.get(1).data);
        myBlockchain.chain.get(1).data = "Transazione: Alice invia 999 token a Hacker";
        System.out.println("   Dopo  : " + myBlockchain.chain.get(1).data + "\n");

        // FASE 5: Nuova validazione — il sistema rileva la manomissione
        // L'hash memorizzato nel blocco #1 non corrisponde più ai dati alterati:
        // la catena viene dichiarata non valida. Questo dimostra l'immutabilità.
        System.out.println("Blockchain valida dopo l'attacco? → " + myBlockchain.isChainValid());
    }
}