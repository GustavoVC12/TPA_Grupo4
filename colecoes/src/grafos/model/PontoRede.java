package grafos.model;

/**
 * Representa um ponto físico na rede de fibra óptica (ex.: central, bairro,
 * caixa de distribuição) armazenado como conteúdo de um {@code Vertice<PontoRede>}.
 */
public class PontoRede {

    private String id;
    private String nome;
    private boolean oficializado;

    /**
     * Cria um novo ponto de rede inicialmente não oficializado.
     *
     * @param id   Identificador único do ponto (ex.: "P1", "CENTRAL").
     * @param nome Nome descritivo do ponto.
     */
    public PontoRede(String id, String nome) {
        this(id, nome, false);
    }

    /**
     * Cria um ponto de rede especificando se já pertence à infraestrutura oficializada.
     *
     * @param id           Identificador único do ponto.
     * @param nome         Nome descritivo do ponto.
     * @param oficializado {@code true} se o ponto já faz parte da rede oficial.
     */
    public PontoRede(String id, String nome, boolean oficializado) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("O ID do ponto de rede não pode ser nulo ou vazio.");
        }
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome do ponto de rede não pode ser nulo ou vazio.");
        }
        this.id = id.trim();
        this.nome = nome.trim();
        this.oficializado = oficializado;
    }

    public String getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome do ponto de rede não pode ser nulo ou vazio.");
        }
        this.nome = nome.trim();
    }

    public boolean isOficializado() {
        return oficializado;
    }

    public void setOficializado(boolean oficializado) {
        this.oficializado = oficializado;
    }

    /**
     * Dois pontos de rede são considerados iguais se possuírem o mesmo {@code id}.
     * Essencial para o funcionamento de {@code Grafo.buscarVertice(valor)}.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        PontoRede outro = (PontoRede) obj;
        return this.id.equalsIgnoreCase(outro.id);
    }

    @Override
    public int hashCode() {
        return this.id.toUpperCase().hashCode();
    }

    @Override
    public String toString() {
        return id + " - " + nome + (oficializado ? " [Oficial]" : " [Candidato]");
    }
}