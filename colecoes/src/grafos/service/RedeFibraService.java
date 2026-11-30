package grafos.service;

import grafos.Aresta;
import grafos.Grafo;
import grafos.UnionFind;
import grafos.Vertice;
import grafos.model.PontoRede;
import java.io.IOException;
import grafos.persistence.RedeFibraPersistence;
import listaencadeada.ListaEncadeada;
import listaencadeada.No;

import java.util.Comparator;

/**
 * Camada de serviço responsável pelas regras de negócio da rede de fibra óptica.
 * Encapsula o {@link Grafo} e coordena cadastro, validações, cálculo de expansão
 * mínima (Kruskal com contração da rede oficial em super-nó) e oficialização.
 */
public class RedeFibraService {

    private Grafo<PontoRede> grafo;
    private ListaEncadeada<Aresta<PontoRede>> trechosOficiais;
    private RedeFibraPersistence persistencia;

    public RedeFibraService() {
        this.grafo = new Grafo<>();
        this.trechosOficiais = new ListaEncadeada<>(null, false);
        this.persistencia = new RedeFibraPersistence();
    }

    // -------------------------------------------------------------------------
    // Cadastro e consultas básicas
    // -------------------------------------------------------------------------

    /**
     * Cadastra um novo ponto na rede.
     *
     * @param id   Identificador único do ponto.
     * @param nome Nome descritivo do ponto.
     * @return {@code true} se o ponto foi inserido; {@code false} se o ID já existia.
     */
    public boolean cadastrarPonto(String id, String nome) {
        PontoRede novo = new PontoRede(id, nome);
        int antes = grafo.getQuantidadeVertices();
        grafo.adicionarVertice(novo);
        return grafo.getQuantidadeVertices() > antes;
    }

    /**
     * Cadastra um trecho candidato (aresta bidirecional) entre dois pontos existentes.
     *
     * @param idOrigem  ID do ponto de origem.
     * @param idDestino ID do ponto de destino.
     * @param custo     Custo de instalação do trecho.
     * @return A {@link Aresta} criada.
     */
    public Aresta<PontoRede> cadastrarTrecho(String idOrigem, String idDestino, float custo) {
        PontoRede buscaA = new PontoRede(idOrigem, "busca");
        PontoRede buscaB = new PontoRede(idDestino, "busca");
        return grafo.adicionarAresta(buscaA, buscaB, custo);
    }

    public Vertice<PontoRede> buscarPonto(String id) {
        return grafo.buscarVertice(new PontoRede(id, "busca"));
    }

    public boolean existeConexaoDireta(String idA, String idB) {
        Vertice<PontoRede> vA = buscarPonto(idA);
        Vertice<PontoRede> vB = buscarPonto(idB);
        if (vA == null || vB == null) {
            throw new IllegalArgumentException("Um ou ambos os pontos não foram encontrados.");
        }
        return grafo.existeAresta(vA, vB);
    }

    public boolean redeEhConexa() {
        return grafo.ehConexo();
    }

    public ListaEncadeada<Vertice<PontoRede>> executarBFS(String idOrigem) {
        return grafo.buscaEmLargura(new PontoRede(idOrigem, "busca"));
    }

    // -------------------------------------------------------------------------
    // Regras de negócio: Mapa Mínimo, Expansão (Super-Nó) e Oficialização
    // -------------------------------------------------------------------------

    /**
     * Calcula os trechos de menor custo necessários para conectar todos os pontos
     * candidatos à rede.
     *
     * <p>Se ainda não houver pontos oficializados, executa o Kruskal padrão sobre
     * todo o grafo. Se já existir uma rede oficializada, contrai todos os pontos
     * oficiais em um único "super-nó" no {@link UnionFind} antes de rodar o Kruskal,
     * retornando apenas os novos trechos necessários para a expansão.</p>
     *
     * @return {@link ListaEncadeada} com os trechos sugeridos para o mapa/expansão.
     * @throws IllegalStateException se o grafo não for conexo.
     */
    public ListaEncadeada<Aresta<PontoRede>> calcularExpansaoMinima() {
        if (!grafo.ehConexo()) {
            throw new IllegalStateException("O grafo não é conexo.");
        }

        if (!possuiRedeOficializada()) {
            return grafo.kruskal();
        }

        int totalVertices = grafo.getQuantidadeVertices();
        UnionFind uf = new UnionFind(totalVertices);

        // 1. Contração da rede oficializada em um único super-nó no UnionFind
        int indiceSuperNo = -1;
        No<Vertice<PontoRede>> noVertice = grafo.getVertices().getPrim();
        while (noVertice != null) {
            Vertice<PontoRede> v = noVertice.getValor();
            if (v.getValor().isOficializado()) {
                if (indiceSuperNo == -1) {
                    indiceSuperNo = v.getIndice();
                } else {
                    uf.unir(indiceSuperNo, v.getIndice());
                }
            }
            noVertice = noVertice.getProx();
        }

        // 2. Ordena todas as arestas por peso crescente
        Comparator<Aresta<PontoRede>> comparadorPorPeso = (a1, a2) -> Float.compare(a1.getPeso(), a2.getPeso());
        ListaEncadeada<Aresta<PontoRede>> arestasOrdenadas = new ListaEncadeada<>(comparadorPorPeso, true);

        No<Aresta<PontoRede>> noAresta = grafo.getArestas().getPrim();
        while (noAresta != null) {
            arestasOrdenadas.adicionar(noAresta.getValor());
            noAresta = noAresta.getProx();
        }

        // 3. Seleciona apenas os novos trechos que conectam candidatos sem formar ciclos
        ListaEncadeada<Aresta<PontoRede>> novosTrechos = new ListaEncadeada<>(null, false);
        No<Aresta<PontoRede>> atual = arestasOrdenadas.getPrim();

        while (atual != null && uf.getQuantidadeConjuntos() > 1) {
            Aresta<PontoRede> aresta = atual.getValor();
            int indiceA = aresta.getVerticeA().getIndice();
            int indiceB = aresta.getVerticeB().getIndice();

            if (uf.unir(indiceA, indiceB)) {
                novosTrechos.adicionar(aresta);
            }
            atual = atual.getProx();
        }

        return novosTrechos;
    }

    /**
     * Oficializa os trechos resultantes de uma expansão aprovada, marcando os
     * respectivos pontos como oficializados e registrando os trechos na rede oficial.
     *
     * @param trechosAprovados Lista de trechos retornada por {@link #calcularExpansaoMinima()}.
     */
    public void oficializarExpansao(ListaEncadeada<Aresta<PontoRede>> trechosAprovados) {
        if (trechosAprovados == null) {
            return;
        }
        No<Aresta<PontoRede>> atual = trechosAprovados.getPrim();
        while (atual != null) {
            registrarTrechoOficial(atual.getValor());
            atual = atual.getProx();
        }
    }

    /**
     * Calcula o custo total (soma dos pesos) de uma lista de trechos.
     */
    public float calcularCustoTotal(ListaEncadeada<Aresta<PontoRede>> trechos) {
        float total = 0f;
        if (trechos == null) {
            return total;
        }

        No<Aresta<PontoRede>> atual = trechos.getPrim();
        while (atual != null) {
            total += atual.getValor().getPeso();
            atual = atual.getProx();
        }
        return total;
    }

    public boolean possuiRedeOficializada() {
        No<Vertice<PontoRede>> aux = grafo.getVertices().getPrim();
        while (aux != null) {
            if (aux.getValor().getValor().isOficializado()) {
                return true;
            }
            aux = aux.getProx();
        }
        return false;
    }

    /**
     * Marca um trecho específico e seus dois pontos extremos como oficializados.
     */
    public void registrarTrechoOficial(Aresta<PontoRede> aresta) {
        if (aresta == null) {
            return;
        }
        aresta.getVerticeA().getValor().setOficializado(true);
        aresta.getVerticeB().getValor().setOficializado(true);
        trechosOficiais.adicionar(aresta);
    }

    /**
     * Remove todo o mapa atual da memória sem alterar arquivos em disco.
     */
    public void limparMapa() {
        this.grafo = new Grafo<>();
        this.trechosOficiais = new ListaEncadeada<>(null, false);
    }

    /**
     * Carrega um mapa a partir de arquivo .txt, substituindo o mapa atual em memória
     * apenas se a leitura for concluída sem erros.
     */
    public void carregarMapa(String nomeArquivo) throws IOException {
        RedeFibraService carregado = RedeFibraPersistence.carregar(nomeArquivo);
        this.grafo = carregado.grafo;
        this.trechosOficiais = carregado.trechosOficiais;
    }

    /**
     * Salva o mapa atual em arquivo .txt, exigindo que possua vértices e trechos oficializados.
     */
    public String salvarMapaOficializado(String nomeArquivo) throws IOException {
        if (!possuiRedeOficializada() || trechosOficiais.quantidadeNos() == 0) {
            throw new IllegalStateException(
                    "Apenas mapas com vértices e trechos oficializados podem ser salvos."
            );
        }
        return RedeFibraPersistence.salvar(nomeArquivo, this);
    }

    // -------------------------------------------------------------------------
    // Getters de leitura para a UI e Persistência
    // -------------------------------------------------------------------------

    public ListaEncadeada<Vertice<PontoRede>> getPontos() {
        return grafo.getVertices();
    }

    public ListaEncadeada<Aresta<PontoRede>> getTodosTrechos() {
        return grafo.getArestas();
    }

    public ListaEncadeada<Aresta<PontoRede>> getTrechosOficiais() {
        return trechosOficiais;
    }

    public int getQuantidadePontos() {
        return grafo.getQuantidadeVertices();
    }

    public int getQuantidadeTrechos() {
        return grafo.getQuantidadeArestas();
    }
}