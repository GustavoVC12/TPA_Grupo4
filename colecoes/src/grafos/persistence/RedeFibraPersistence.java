package grafos.persistence;

import grafos.Aresta;
import grafos.Vertice;
import grafos.model.PontoRede;
import grafos.service.RedeFibraService;
import listaencadeada.ListaEncadeada;
import listaencadeada.No;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;

/**
 * Responsável pela leitura e gravação da rede de fibra óptica em arquivos .txt.
 * Utiliza exclusivamente estruturas próprias e tipos primitivos em memória.
 */
public class RedeFibraPersistence {

    public static final String DIRETORIO_BASE = "dados";

    /**
     * Salva em disco o estado completo de um mapa que possua vértices e trechos oficializados.
     *
     * @param nomeArquivo Nome ou caminho do arquivo (adiciona .txt e pasta dados/ se omitidos).
     * @param service     Serviço contendo o grafo em memória.
     * @return Caminho relativo do arquivo salvo.
     * @throws IOException           se ocorrer erro de escrita em disco.
     * @throws IllegalStateException se o mapa não possuir vértices e trechos oficializados.
     */
    public static String salvar(String nomeArquivo, RedeFibraService service) throws IOException {
        if (service == null || !service.possuiRedeOficializada()
                || service.getTrechosOficiais().quantidadeNos() == 0) {
            throw new IllegalStateException(
                    "Apenas mapas com vértices e trechos oficializados podem ser salvos."
            );
        }

        File arquivo = resolverArquivo(nomeArquivo, true);

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(arquivo), StandardCharsets.UTF_8))) {

            writer.write("# Rede de Fibra Optica - Formato: PONTO;id;nome;oficializado | TRECHO;origem;destino;custo;oficializado");
            writer.newLine();

            // 1. Grava todos os pontos
            No<Vertice<PontoRede>> noVertice = service.getPontos().getPrim();
            while (noVertice != null) {
                PontoRede p = noVertice.getValor().getValor();
                writer.write("PONTO;" + p.getId() + ";" + p.getNome() + ";" + p.isOficializado());
                writer.newLine();
                noVertice = noVertice.getProx();
            }

            // 2. Grava todos os trechos (candidatos e oficiais)
            ListaEncadeada<Aresta<PontoRede>> oficiais = service.getTrechosOficiais();
            No<Aresta<PontoRede>> noAresta = service.getTodosTrechos().getPrim();
            while (noAresta != null) {
                Aresta<PontoRede> a = noAresta.getValor();
                boolean ehOficial = contemTrecho(oficiais, a);
                writer.write("TRECHO;"
                        + a.getVerticeA().getValor().getId() + ";"
                        + a.getVerticeB().getValor().getId() + ";"
                        + a.getPeso() + ";"
                        + ehOficial);
                writer.newLine();
                noAresta = noAresta.getProx();
            }
        }

        return arquivo.getPath();
    }

    /**
     * Carrega um mapa de fibra óptica a partir de um arquivo .txt para uma nova instância de serviço.
     *
     * @param nomeArquivo Nome ou caminho do arquivo a ser lido.
     * @return Novo {@link RedeFibraService} populado com os dados do arquivo.
     * @throws IOException              se o arquivo não existir ou houver falha de leitura.
     * @throws IllegalArgumentException se alguma linha do arquivo estiver mal formatada.
     */
    public static RedeFibraService carregar(String nomeArquivo) throws IOException {
        File arquivo = resolverArquivo(nomeArquivo, false);
        if (!arquivo.exists() || !arquivo.isFile()) {
            throw new IOException("Arquivo não encontrado: " + arquivo.getPath());
        }

        RedeFibraService novoService = new RedeFibraService();
        int numeroLinha = 0;

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(arquivo), StandardCharsets.UTF_8))) {

            String linha;
            while ((linha = reader.readLine()) != null) {
                numeroLinha++;
                String limpa = linha.trim();

                if (limpa.isEmpty() || limpa.startsWith("#")) {
                    continue;
                }

                String[] partes = limpa.split(";");
                String tipo = partes[0].trim().toUpperCase();

                if ("PONTO".equals(tipo)) {
                    processarLinhaPonto(partes, numeroLinha, novoService);
                } else if ("TRECHO".equals(tipo)) {
                    processarLinhaTrecho(partes, numeroLinha, novoService);
                } else {
                    throw new IllegalArgumentException(
                            "Linha " + numeroLinha + ": tipo desconhecido '" + partes[0] + "'. Use PONTO ou TRECHO."
                    );
                }
            }
        }

        if (novoService.getQuantidadePontos() == 0) {
            throw new IllegalArgumentException("O arquivo '" + arquivo.getPath() + "' não possui pontos cadastrados.");
        }

        return novoService;
    }

    private static void processarLinhaPonto(String[] partes, int linha, RedeFibraService service) {
        if (partes.length < 3 || partes.length > 4) {
            throw new IllegalArgumentException(
                    "Linha " + linha + ": formato inválido para PONTO. Esperado: PONTO;id;nome[;oficializado]"
            );
        }

        String id = partes[1].trim();
        String nome = partes[2].trim();
        boolean oficializado = (partes.length == 4) && parseBooleanEstrito(partes[3].trim(), linha);

        if (!service.cadastrarPonto(id, nome)) {
            throw new IllegalArgumentException("Linha " + linha + ": ponto duplicado com ID '" + id + "'.");
        }

        if (oficializado) {
            Vertice<PontoRede> v = service.buscarPonto(id);
            if (v != null) {
                v.getValor().setOficializado(true);
            }
        }
    }

    private static void processarLinhaTrecho(String[] partes, int linha, RedeFibraService service) {
        if (partes.length < 4 || partes.length > 5) {
            throw new IllegalArgumentException(
                    "Linha " + linha + ": formato inválido para TRECHO. Esperado: TRECHO;origem;destino;custo[;oficializado]"
            );
        }

        String idOrigem = partes[1].trim();
        String idDestino = partes[2].trim();
        String custoTexto = partes[3].trim().replace(',', '.');

        float custo;
        try {
            custo = Float.parseFloat(custoTexto);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Linha " + linha + ": custo inválido '" + partes[3].trim() + "'."
            );
        }

        boolean oficializado = (partes.length == 5) && parseBooleanEstrito(partes[4].trim(), linha);

        try {
            Aresta<PontoRede> aresta = service.cadastrarTrecho(idOrigem, idDestino, custo);
            if (oficializado) {
                service.registrarTrechoOficial(aresta);
            }
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Linha " + linha + ": " + e.getMessage());
        }
    }

    private static boolean parseBooleanEstrito(String valor, int linha) {
        if ("true".equalsIgnoreCase(valor)) {
            return true;
        }
        if ("false".equalsIgnoreCase(valor)) {
            return false;
        }
        throw new IllegalArgumentException(
                "Linha " + linha + ": status de oficialização inválido '" + valor + "'. Use true ou false."
        );
    }

    private static File resolverArquivo(String nomeArquivo, boolean criarDiretorio) {
        if (nomeArquivo == null || nomeArquivo.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome do arquivo não pode ser vazio.");
        }

        String nome = nomeArquivo.trim();
        if (!nome.toLowerCase().endsWith(".txt")) {
            nome += ".txt";
        }

        File arquivo;
        if (nome.contains("/") || nome.contains("\\")) {
            arquivo = new File(nome);
        } else {
            arquivo = new File(DIRETORIO_BASE, nome);
        }

        if (criarDiretorio) {
            File diretorioPai = arquivo.getParentFile();
            if (diretorioPai != null && !diretorioPai.exists()) {
                diretorioPai.mkdirs();
            }
        }

        return arquivo;
    }

    private static boolean contemTrecho(ListaEncadeada<Aresta<PontoRede>> lista, Aresta<PontoRede> alvo) {
        String idA1 = alvo.getVerticeA().getValor().getId();
        String idB1 = alvo.getVerticeB().getValor().getId();

        No<Aresta<PontoRede>> aux = lista.getPrim();
        while (aux != null) {
            Aresta<PontoRede> atual = aux.getValor();
            String idA2 = atual.getVerticeA().getValor().getId();
            String idB2 = atual.getVerticeB().getValor().getId();

            boolean mesmoSentido = idA1.equals(idA2) && idB1.equals(idB2);
            boolean sentidoInverso = idA1.equals(idB2) && idB1.equals(idA2);

            if (mesmoSentido || sentidoInverso) {
                return true;
            }
            aux = aux.getProx();
        }
        return false;
    }
}