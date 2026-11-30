package grafos;

import listaencadeada.ListaEncadeada;
import listaencadeada.No;

import java.util.Comparator;

/**
 * Representa um grafo genérico, ponderado e não direcionado, implementado
 * com lista de adjacências sobre a estrutura {@link ListaEncadeada} do projeto.
 *
 * @param <T> Tipo do objeto armazenado nos vértices do grafo.
 */
public class Grafo<T> {

    private ListaEncadeada<Vertice<T>> vertices;
    private ListaEncadeada<Aresta<T>> arestas;

    /**
     * Inicializa um grafo vazio com listas não ordenadas de vértices e arestas.
     */
    public Grafo() {
        this.vertices = new ListaEncadeada<>(null, false);
        this.arestas = new ListaEncadeada<>(null, false);
    }

    /**
     * Adiciona um novo vértice ao grafo, caso o valor ainda não exista.
     * O índice interno é atribuído sequencialmente (0..V-1).
     *
     * @param valor Dado a ser armazenado no vértice.
     * @return O vértice recém-criado ou o vértice já existente com o mesmo valor.
     */
    public Vertice<T> adicionarVertice(T valor) {
        if (valor == null) {
            throw new IllegalArgumentException("O valor do vértice não pode ser nulo.");
        }

        Vertice<T> existente = buscarVertice(valor);
        if (existente != null) {
            return existente;
        }

        int novoIndice = this.vertices.quantidadeNos();
        Vertice<T> novoVertice = new Vertice<>(valor, novoIndice);
        this.vertices.adicionar(novoVertice);
        return novoVertice;
    }

    /**
     * Busca um vértice no grafo pelo seu valor armazenado.
     * Complexidade: O(V).
     *
     * @param valor Valor procurado.
     * @return O {@link Vertice} correspondente, ou {@code null} se não encontrado.
     */
    public Vertice<T> buscarVertice(T valor) {
        if (valor == null) {
            return null;
        }

        No<Vertice<T>> aux = this.vertices.getPrim();
        while (aux != null) {
            Vertice<T> atual = aux.getValor();
            if (atual.getValor().equals(valor)) {
                return atual;
            }
            aux = aux.getProx();
        }
        return null;
    }

    /**
     * Cria e adiciona uma aresta bidirecional entre dois vértices já existentes no grafo.
     * A mesma instância de {@link Aresta} é referenciada nas adjacências de ambos os extremos
     * e na lista global de arestas.
     *
     * @param valorA Valor do primeiro vértice.
     * @param valorB Valor do segundo vértice.
     * @param peso   Peso (custo) da aresta. Valores negativos não são permitidos.
     * @return A aresta criada.
     */
    public Aresta<T> adicionarAresta(T valorA, T valorB, float peso) {
        if (peso < 0) {
            throw new IllegalArgumentException("O peso da aresta não pode ser negativo.");
        }

        Vertice<T> vA = buscarVertice(valorA);
        Vertice<T> vB = buscarVertice(valorB);

        if (vA == null || vB == null) {
            throw new IllegalArgumentException("Ambos os vértices devem existir no grafo antes de criar a aresta.");
        }

        if (vA == vB) {
            throw new IllegalArgumentException("Auto-laços não são permitidos.");
        }

        if (existeAresta(vA, vB)) {
            throw new IllegalArgumentException("Já existe uma aresta conectando estes dois vértices.");
        }

        Aresta<T> novaAresta = new Aresta<>(vA, vB, peso);
        vA.adicionarAdjacencia(novaAresta);
        vB.adicionarAdjacencia(novaAresta);
        this.arestas.adicionar(novaAresta);

        return novaAresta;
    }

    /**
     * Verifica se já existe uma aresta conectando os dois vértices informados.
     *
     * @param vA Primeiro vértice.
     * @param vB Segundo vértice.
     * @return {@code true} se já houver conexão direta entre eles.
     */
    public boolean existeAresta(Vertice<T> vA, Vertice<T> vB) {
        if (vA == null || vB == null) {
            return false;
        }

        No<Aresta<T>> aux = vA.getAdjacencias().getPrim();
        while (aux != null) {
            if (aux.getValor().liga(vA, vB)) {
                return true;
            }
            aux = aux.getProx();
        }
        return false;
    }

    /**
     * Executa uma Busca em Largura (BFS) a partir do vértice informado.
     * Utiliza um vetor primitivo {@code boolean[]} para marcação de visitados
     * e a própria {@link ListaEncadeada} como fila de processamento.
     *
     * @param valorOrigem Valor do vértice inicial da busca.
     * @return {@link ListaEncadeada} contendo os vértices alcançáveis na ordem de visitação.
     * @throws IllegalArgumentException se o vértice de origem não existir no grafo.
     */
    public ListaEncadeada<Vertice<T>> buscaEmLargura(T valorOrigem) {
        Vertice<T> origem = buscarVertice(valorOrigem);
        if (origem == null) {
            throw new IllegalArgumentException("Vértice de origem não encontrado no grafo.");
        }

        ListaEncadeada<Vertice<T>> ordemVisita = new ListaEncadeada<>(null, false);
        boolean[] visitado = new boolean[this.vertices.quantidadeNos()];

        visitado[origem.getIndice()] = true;
        ordemVisita.adicionar(origem);

        No<Vertice<T>> cursorFila = ordemVisita.getPrim();
        while (cursorFila != null) {
            Vertice<T> atual = cursorFila.getValor();

            No<Aresta<T>> noAresta = atual.getAdjacencias().getPrim();
            while (noAresta != null) {
                Aresta<T> aresta = noAresta.getValor();
                Vertice<T> vizinho = (aresta.getVerticeA() == atual)
                        ? aresta.getVerticeB()
                        : aresta.getVerticeA();

                if (!visitado[vizinho.getIndice()]) {
                    visitado[vizinho.getIndice()] = true;
                    ordemVisita.adicionar(vizinho);
                }

                noAresta = noAresta.getProx();
            }

            cursorFila = cursorFila.getProx();
        }

        return ordemVisita;
    }

    /**
     * Verifica se o grafo é conexo (todos os vértices são alcançáveis entre si).
     * Grafos vazios ou com apenas um vértice são considerados conexos.
     *
     * @return {@code true} se o grafo for conexo; {@code false} se houver vértices
     *         isolados ou componentes desconexos.
     */
    public boolean ehConexo() {
        int totalVertices = this.vertices.quantidadeNos();
        if (totalVertices <= 1) {
            return true;
        }

        Vertice<T> primeiro = this.vertices.getPrim().getValor();
        ListaEncadeada<Vertice<T>> alcancaveis = buscaEmLargura(primeiro.getValor());

        return alcancaveis.quantidadeNos() == totalVertices;
    }

    /**
     * Calcula a Árvore Geradora Mínima (MST) do grafo utilizando o algoritmo de Kruskal.
     *
     * <p>Exige que o grafo seja conexo.</p>
     *
     * @return {@link ListaEncadeada} contendo as arestas selecionadas para a MST.
     * @throws IllegalStateException se o grafo não for conexo.
     */
    public ListaEncadeada<Aresta<T>> kruskal() {
        int totalVertices = this.vertices.quantidadeNos();

        if (!ehConexo()) {
            throw new IllegalStateException(
                    "Não foi possível gerar a Árvore Geradora Mínima: o grafo não é conexo."
            );
        }

        ListaEncadeada<Aresta<T>> mst = new ListaEncadeada<>(null, false);
        if (totalVertices <= 1) {
            return mst;
        }

        // 1. Ordena todas as arestas por peso crescente
        Comparator<Aresta<T>> comparadorPorPeso = (a1, a2) -> Float.compare(a1.getPeso(), a2.getPeso());
        ListaEncadeada<Aresta<T>> arestasOrdenadas = new ListaEncadeada<>(comparadorPorPeso, true);

        No<Aresta<T>> noAresta = this.arestas.getPrim();
        while (noAresta != null) {
            arestasOrdenadas.adicionar(noAresta.getValor());
            noAresta = noAresta.getProx();
        }

        // 2. Percorre as arestas ordenadas unindo componentes sem formar ciclos
        UnionFind uf = new UnionFind(totalVertices);
        No<Aresta<T>> atual = arestasOrdenadas.getPrim();

        while (atual != null && uf.getQuantidadeConjuntos() > 1) {
            Aresta<T> aresta = atual.getValor();
            int indiceA = aresta.getVerticeA().getIndice();
            int indiceB = aresta.getVerticeB().getIndice();

            if (uf.unir(indiceA, indiceB)) {
                mst.adicionar(aresta);
            }

            atual = atual.getProx();
        }

        return mst;
    }

    public ListaEncadeada<Vertice<T>> getVertices() {
        return vertices;
    }

    public ListaEncadeada<Aresta<T>> getArestas() {
        return arestas;
    }

    public int getQuantidadeVertices() {
        return vertices.quantidadeNos();
    }

    public int getQuantidadeArestas() {
        return arestas.quantidadeNos();
    }
}