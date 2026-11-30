package grafos.ui;

import Util.Utilidades;
import grafos.Aresta;
import grafos.Vertice;
import grafos.model.PontoRede;
import grafos.service.RedeFibraService;
import listaencadeada.ListaEncadeada;
import listaencadeada.No;

import java.io.IOException;

/**
 * Interface de console dedicada às operações da rede de fibra óptica.
 * Delega todas as regras de negócio e persistência para {@link RedeFibraService}.
 */
public class MenuGrafo {

    private RedeFibraService service;

    public MenuGrafo() {
        this.service = new RedeFibraService();
    }

    public void exibir() {
        int opcao = -1;

        while (opcao != 0) {
            System.out.println("\n=== MENU DE GRAFO (REDE DE FIBRA) ===");
            System.out.println("1  - Cadastrar ponto de rede");
            System.out.println("2  - Cadastrar trecho de fibra");
            System.out.println("3  - Listar pontos e adjacências");
            System.out.println("4  - Listar todos os trechos cadastrados");
            System.out.println("5  - Verificar conexão direta entre dois pontos");
            System.out.println("6  - Verificar conexão entre todos os pontos");
            System.out.println("7  - Executar busca em largura (BFS)");
            System.out.println("8  - Gerar mapa mínimo / calcular expansão");
            System.out.println("9  - Listar trechos oficializados");
            System.out.println("10 - Carregar mapa");
            System.out.println("11 - Salvar mapa oficializado");
            System.out.println("12 - Excluir mapa (limpar memória)");
            System.out.println("0  - Voltar ao menu principal");

            opcao = Utilidades.lerInt("Escolha uma opção: ");

            switch (opcao) {
                case 1:
                    cadastrarPonto();
                    break;
                case 2:
                    cadastrarTrecho();
                    break;
                case 3:
                    listarPontos();
                    break;
                case 4:
                    listarTrechos();
                    break;
                case 5:
                    verificarConexao();
                    break;
                case 6:
                    verificarConectividade();
                    break;
                case 7:
                    executarBuscaEmLargura();
                    break;
                case 8:
                    gerarMapaOuExpansao();
                    break;
                case 9:
                    listarTrechosOficiais();
                    break;
                case 10:
                    carregarMapa();
                    break;
                case 11:
                    salvarMapaOficializado();
                    break;
                case 12:
                    excluirMapa();
                    break;
                case 0:
                    System.out.println("Retornando ao menu principal...");
                    break;
                default:
                    System.out.println("Opção inválida. Tente novamente.");
            }
        }
    }

    private void cadastrarPonto() {
        String id = Utilidades.lerString("ID do ponto (ex.: P1, CENTRAL): ");
        String nome = Utilidades.lerString("Nome do ponto: ");

        try {
            boolean inserido = service.cadastrarPonto(id, nome);
            Vertice<PontoRede> v = service.buscarPonto(id);

            if (inserido) {
                System.out.println("Ponto cadastrado com sucesso: " + v.getValor() + " (índice " + v.getIndice() + ")");
            } else {
                System.out.println("Já existe um ponto com este ID: " + v.getValor());
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Erro ao cadastrar ponto: " + e.getMessage());
        }
    }

    private void cadastrarTrecho() {
        if (service.getQuantidadePontos() < 2) {
            System.out.println("Cadastre pelo menos 2 pontos antes de criar um trecho.");
            return;
        }

        String idA = Utilidades.lerString("ID do ponto de origem: ");
        String idB = Utilidades.lerString("ID do ponto de destino: ");
        float custo = Utilidades.lerFloat("Custo do trecho: ");

        try {
            Aresta<PontoRede> aresta = service.cadastrarTrecho(idA, idB, custo);
            System.out.println("Trecho cadastrado com sucesso: "
                    + aresta.getVerticeA().getValor().getId() + " <-> "
                    + aresta.getVerticeB().getValor().getId()
                    + " (Custo: " + aresta.getPeso() + ")");
        } catch (IllegalArgumentException e) {
            System.out.println("Erro ao cadastrar trecho: " + e.getMessage());
        }
    }

    private void listarPontos() {
        if (service.getQuantidadePontos() == 0) {
            System.out.println("Nenhum ponto cadastrado.");
            return;
        }

        System.out.println("\n--- Pontos Cadastrados (" + service.getQuantidadePontos() + ") ---");
        No<Vertice<PontoRede>> noVertice = service.getPontos().getPrim();

        while (noVertice != null) {
            Vertice<PontoRede> v = noVertice.getValor();
            System.out.print("[" + v.getIndice() + "] " + v.getValor() + " -> Adjacências: ");

            No<Aresta<PontoRede>> noAresta = v.getAdjacencias().getPrim();
            if (noAresta == null) {
                System.out.println("(nenhuma)");
            } else {
                StringBuilder sb = new StringBuilder();
                while (noAresta != null) {
                    Aresta<PontoRede> a = noAresta.getValor();
                    Vertice<PontoRede> vizinho = (a.getVerticeA() == v) ? a.getVerticeB() : a.getVerticeA();
                    sb.append(vizinho.getValor().getId())
                            .append("(").append(a.getPeso()).append(")");
                    if (noAresta.getProx() != null) {
                        sb.append(", ");
                    }
                    noAresta = noAresta.getProx();
                }
                System.out.println(sb.toString());
            }

            noVertice = noVertice.getProx();
        }
    }

    private void listarTrechos() {
        if (service.getQuantidadeTrechos() == 0) {
            System.out.println("Nenhum trecho cadastrado.");
            return;
        }

        System.out.println("\n--- Trechos Cadastrados (" + service.getQuantidadeTrechos() + ") ---");
        imprimirListaTrechos(service.getTodosTrechos());
    }

    private void verificarConexao() {
        String idA = Utilidades.lerString("ID do primeiro ponto: ");
        String idB = Utilidades.lerString("ID do segundo ponto: ");

        try {
            boolean existe = service.existeConexaoDireta(idA, idB);
            System.out.println(existe
                    ? "Existe conexão direta entre " + idA + " e " + idB + "."
                    : "Não há conexão direta entre " + idA + " e " + idB + ".");
        } catch (IllegalArgumentException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private void verificarConectividade() {
        if (service.getQuantidadePontos() == 0) {
            System.out.println("Nenhum ponto cadastrado.");
            return;
        }

        if (service.redeEhConexa()) {
            System.out.println("A rede é conexa: todos os pontos estão interligados.");
        } else {
            System.out.println("A rede NÃO é conexa: existem pontos isolados ou grupos desconectados.");
        }
    }

    private void executarBuscaEmLargura() {
        if (service.getQuantidadePontos() == 0) {
            System.out.println("Nenhum ponto cadastrado.");
            return;
        }

        String idOrigem = Utilidades.lerString("ID do ponto de origem para a BFS: ");

        try {
            ListaEncadeada<Vertice<PontoRede>> ordem = service.executarBFS(idOrigem);

            System.out.println("\n--- Ordem de Visitação (BFS) ---");
            No<Vertice<PontoRede>> aux = ordem.getPrim();
            StringBuilder sb = new StringBuilder();

            while (aux != null) {
                sb.append(aux.getValor().getValor().getId());
                if (aux.getProx() != null) {
                    sb.append(" -> ");
                }
                aux = aux.getProx();
            }

            System.out.println(sb.toString());
            System.out.println("Total de pontos alcançados: " + ordem.quantidadeNos()
                    + " de " + service.getQuantidadePontos());
        } catch (IllegalArgumentException e) {
            System.out.println("Erro ao executar BFS: " + e.getMessage());
        }
    }

    private void gerarMapaOuExpansao() {
        if (service.getQuantidadePontos() < 2) {
            System.out.println("Cadastre pelo menos 2 pontos para gerar o mapa da rede.");
            return;
        }

        try {
            boolean jaOficializada = service.possuiRedeOficializada();
            ListaEncadeada<Aresta<PontoRede>> resultado = service.calcularExpansaoMinima();

            if (resultado.quantidadeNos() == 0) {
                System.out.println("Todos os pontos já estão oficializados na rede. Não há novos trechos para expandir.");
                return;
            }

            String titulo = jaOficializada
                    ? "--- Expansão Mínima Sugerida (" + resultado.quantidadeNos() + " novos trechos) ---"
                    : "--- Mapa Mínimo Inicial (" + resultado.quantidadeNos() + " trechos) ---";

            System.out.println("\n" + titulo);
            imprimirListaTrechos(resultado);
            System.out.println("Custo total: " + service.calcularCustoTotal(resultado));

            char confirmar = Utilidades.lerChar("Deseja oficializar estes trechos na rede agora? (S/N): ");
            if (confirmar == 'S' || confirmar == 's') {
                service.oficializarExpansao(resultado);
                System.out.println("Expansão oficializada com sucesso!");
            } else {
                System.out.println("Expansão mantida apenas como simulação (não oficializada).");
            }
        } catch (IllegalStateException e) {
            System.out.println("Mapa não pode ser gerado: nem todos os pontos estão conectados à rede.");
        }
    }

    private void listarTrechosOficiais() {
        ListaEncadeada<Aresta<PontoRede>> oficiais = service.getTrechosOficiais();

        if (oficiais.quantidadeNos() == 0) {
            System.out.println("Nenhum trecho oficializado até o momento.");
            return;
        }

        System.out.println("\n--- Trechos Oficializados (" + oficiais.quantidadeNos() + ") ---");
        imprimirListaTrechos(oficiais);
        System.out.println("Custo total oficializado: " + service.calcularCustoTotal(oficiais));
    }

    private void carregarMapa() {
        String nomeArquivo = Utilidades.lerString("Nome do arquivo na pasta dados/ (ex.: 8nos15arestas.txt): ");

        try {
            service.carregarMapa(nomeArquivo);
            System.out.println("Mapa carregado com sucesso! ("
                    + service.getQuantidadePontos() + " pontos, "
                    + service.getQuantidadeTrechos() + " trechos, "
                    + service.getTrechosOficiais().quantidadeNos() + " oficiais)");
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Erro ao carregar mapa: " + e.getMessage());
        }
    }

    private void salvarMapaOficializado() {
        if (!service.possuiRedeOficializada() || service.getTrechosOficiais().quantidadeNos() == 0) {
            System.out.println("Não é possível salvar: o mapa atual não possui vértices e trechos oficializados.");
            return;
        }

        String nomeArquivo = Utilidades.lerString("Nome do arquivo para salvar (ex.: mapa_oficial.txt): ");

        try {
            String caminhoSalvo = service.salvarMapaOficializado(nomeArquivo);
            System.out.println("Mapa oficializado salvo com sucesso em: " + caminhoSalvo);
        } catch (IOException | IllegalArgumentException | IllegalStateException e) {
            System.out.println("Erro ao salvar mapa: " + e.getMessage());
        }
    }

    private void excluirMapa() {
        if (service.getQuantidadePontos() == 0) {
            System.out.println("Não há mapa carregado na memória.");
            return;
        }

        char confirmar = Utilidades.lerChar("Deseja limpar o mapa atual da memória? (Arquivos salvos não serão apagados) (S/N): ");
        if (confirmar == 'S' || confirmar == 's') {
            service.limparMapa();
            System.out.println("Mapa excluído da memória. Pronto para um novo teste.");
        } else {
            System.out.println("Operação cancelada.");
        }
    }

    private void imprimirListaTrechos(ListaEncadeada<Aresta<PontoRede>> lista) {
        No<Aresta<PontoRede>> noAresta = lista.getPrim();
        while (noAresta != null) {
            Aresta<PontoRede> a = noAresta.getValor();
            System.out.println(a.getVerticeA().getValor().getId()
                    + " <-> " + a.getVerticeB().getValor().getId()
                    + " | Custo: " + a.getPeso());
            noAresta = noAresta.getProx();
        }
    }
}