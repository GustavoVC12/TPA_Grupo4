package grafos;

/**
 * Estrutura de conjuntos disjuntos (Union-Find / Disjoint Set Union) baseada em
 * vetores primitivos, utilizada para detecção de ciclos no algoritmo de Kruskal
 * e controle de componentes conexos.
 *
 * <p>Os elementos são representados por índices inteiros de {@code 0} a {@code tamanho - 1},
 * correspondentes ao atributo {@code indice} de {@link Vertice}.</p>
 */
public class UnionFind {

    private int[] pai;
    private int[] rank;
    private int quantidadeConjuntos;

    /**
     * Inicializa a estrutura com {@code tamanho} conjuntos disjuntos,
     * onde cada elemento é inicialmente o representante de si mesmo.
     *
     * @param tamanho Quantidade total de elementos (vértices).
     */
    public UnionFind(int tamanho) {
        if (tamanho < 0) {
            throw new IllegalArgumentException("O tamanho do UnionFind não pode ser negativo.");
        }
        this.pai = new int[tamanho];
        this.rank = new int[tamanho];
        this.quantidadeConjuntos = tamanho;

        for (int i = 0; i < tamanho; i++) {
            this.pai[i] = i;
            this.rank[i] = 0;
        }
    }

    /**
     * Encontra o representante (raiz) do conjunto ao qual {@code elemento} pertence,
     * aplicando compressão de caminho para acelerar consultas futuras.
     *
     * @param elemento Índice do vértice (0..tamanho-1).
     * @return Índice do representante do conjunto.
     */
    public int encontrar(int elemento) {
        validarIndice(elemento);
        if (pai[elemento] != elemento) {
            pai[elemento] = encontrar(pai[elemento]);
        }
        return pai[elemento];
    }

    /**
     * Une os conjuntos que contêm {@code elementoA} e {@code elementoB},
     * utilizando união por posto (rank) para manter as árvores rasas.
     *
     * @param elementoA Índice do primeiro vértice.
     * @param elementoB Índice do segundo vértice.
     * @return {@code true} se os conjuntos eram distintos e foram unidos;
     *         {@code false} se já pertenciam ao mesmo conjunto (indicando ciclo).
     */
    public boolean unir(int elementoA, int elementoB) {
        int raizA = encontrar(elementoA);
        int raizB = encontrar(elementoB);

        if (raizA == raizB) {
            return false;
        }

        if (rank[raizA] < rank[raizB]) {
            pai[raizA] = raizB;
        } else if (rank[raizA] > rank[raizB]) {
            pai[raizB] = raizA;
        } else {
            pai[raizB] = raizA;
            rank[raizA]++;
        }

        quantidadeConjuntos--;
        return true;
    }

    /**
     * Verifica se dois elementos pertencem ao mesmo conjunto conexo.
     *
     * @param elementoA Índice do primeiro vértice.
     * @param elementoB Índice do segundo vértice.
     * @return {@code true} se tiverem o mesmo representante.
     */
    public boolean mesmoConjunto(int elementoA, int elementoB) {
        return encontrar(elementoA) == encontrar(elementoB);
    }

    /**
     * Retorna a quantidade atual de conjuntos disjuntos (componentes conexos).
     *
     * @return Número de conjuntos restantes.
     */
    public int getQuantidadeConjuntos() {
        return quantidadeConjuntos;
    }

    private void validarIndice(int indice) {
        if (indice < 0 || indice >= pai.length) {
            throw new IndexOutOfBoundsException("Índice fora dos limites do UnionFind: " + indice);
        }
    }
}