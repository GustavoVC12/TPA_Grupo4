package grafos;

/**
 * Aresta ponderada e não direcionada entre dois vértices genéricos.
 * Os extremos são tratados de forma simétrica, como {@code verticeA} e {@code verticeB},
 * dado que as arestas são bidirecionais.
 *
 * @param <T> Tipo do valor armazenado nos vértices conectados.
 */
public class Aresta<T> {

    private Vertice<T> verticeA;
    private Vertice<T> verticeB;
    private float peso;

    /**
     * Cria uma aresta bidirecional ligando dois vértices com determinado peso.
     *
     * @param verticeA Primeiro vértice extremo da aresta.
     * @param verticeB Segundo vértice extremo da aresta.
     * @param peso     Peso (custo) associado à aresta.
     */
    public Aresta(Vertice<T> verticeA, Vertice<T> verticeB, float peso) {
        if (verticeA == null || verticeB == null) {
            throw new IllegalArgumentException("Os vértices da aresta não podem ser nulos.");
        }
        this.verticeA = verticeA;
        this.verticeB = verticeB;
        this.peso = peso;
    }

    /**
     * Dado um dos vértices da aresta, retorna o vértice oposto (vizinho).
     * Permite que a mesma instância de aresta seja compartilhada nas listas
     * de adjacências de ambos os extremos.
     *
     * @param atual Um dos vértices extremos desta aresta.
     * @return O outro vértice da aresta, ou {null} se {atual} não pertencer a ela.
     */
    public Vertice<T> getVizinho(Vertice<T> atual) {
        if (atual == null) {
            return null;
        }
        if (this.verticeA == atual || this.verticeA.equals(atual)) {
            return this.verticeB;
        }
        if (this.verticeB == atual || this.verticeB.equals(atual)) {
            return this.verticeA;
        }
        return null;
    }

    /**
     * Verifica se esta aresta liga os dois vértices informados, independentemente da ordem.
     *
     * @param a Primeiro vértice.
     * @param b Segundo vértice.
     * @return {@code true} se os extremos correspondem a {@code a} e {@code b}.
     */
    public boolean liga(Vertice<T> a, Vertice<T> b) {
        if (a == null || b == null) {
            return false;
        }
        boolean mesmaOrdem = (this.verticeA == a || this.verticeA.equals(a))
                && (this.verticeB == b || this.verticeB.equals(b));
        boolean ordemInversa = (this.verticeA == b || this.verticeA.equals(b))
                && (this.verticeB == a || this.verticeB.equals(a));
        return mesmaOrdem || ordemInversa;
    }

    public Vertice<T> getVerticeA() {
        return verticeA;
    }

    public void setVerticeA(Vertice<T> verticeA) {
        if (verticeA == null) {
            throw new IllegalArgumentException("O vértice A da aresta não pode ser nulo.");
        }
        this.verticeA = verticeA;
    }

    public Vertice<T> getVerticeB() {
        return verticeB;
    }

    public void setVerticeB(Vertice<T> verticeB) {
        if (verticeB == null) {
            throw new IllegalArgumentException("O vértice B da aresta não pode ser nulo.");
        }
        this.verticeB = verticeB;
    }

    public float getPeso() {
        return peso;
    }

    public void setPeso(float peso) {
        this.peso = peso;
    }

    @Override
    public String toString() {
        return "(" + verticeA + " --[" + peso + "]-- " + verticeB + ")";
    }
}