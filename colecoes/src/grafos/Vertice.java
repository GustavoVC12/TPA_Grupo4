package grafos;

import listaencadeada.ListaEncadeada;

/**
 * Representa um vértice genérico de um grafo, armazenando o dado do domínio,
 * um índice sequencial para acesso direto em vetores auxiliares e sua lista
 * de adjacências baseada na estrutura de lista própria do projeto.
 *
 * @param <T> Tipo do objeto armazenado no vértice.
 */
public class Vertice<T> {

    private T valor;
    private int indice;
    private ListaEncadeada<Aresta<T>> adjacencias;

    /**
     * Cria um vértice com valor e índice interno definido pelo grafo,
     * inicializando a lista de adjacências como uma lista não ordenada.
     *
     * @param valor  Conteúdo armazenado no vértice.
     * @param indice Índice sequencial (0..V-1) utilizado em estruturas baseadas em vetor.
     */
    public Vertice(T valor, int indice) {
        this.valor = valor;
        this.indice = indice;
        this.adjacencias = new ListaEncadeada<>(null, false);
    }

    /**
     * Registra uma aresta na lista de adjacências deste vértice.
     *
     * @param aresta Aresta associada ao vértice.
     */
    public void adicionarAdjacencia(Aresta<T> aresta) {
        if (aresta != null) {
            this.adjacencias.adicionar(aresta);
        }
    }

    public T getValor() {
        return valor;
    }

    public void setValor(T valor) {
        this.valor = valor;
    }

    public int getIndice() {
        return indice;
    }

    public void setIndice(int indice) {
        this.indice = indice;
    }

    public ListaEncadeada<Aresta<T>> getAdjacencias() {
        return adjacencias;
    }

    @Override
    public String toString() {
        return String.valueOf(valor);
    }
}