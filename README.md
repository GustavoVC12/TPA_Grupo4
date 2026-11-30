# TPA_Grupo4

## Instruções específicas para o sistema de grafos:
1 - Execute o arquivo main e selecione a opção 5 - Grafo bidirecional (Rede de fibra óptica) para abrir o MenuGrafo.

2 - Para iniciar os testes, você pode cadastrar pontos e trechos manualmente pelo menu ou usar a opção 10 (Carregar mapa) informando o nome de um arquivo .txt (ex.: 8nos15arestas.txt, com ou sem a extensão .txt).

3 - Utilize a opção 8 (Gerar mapa mínimo / calcular expansão) para calcular a árvore geradora mínima inicial ou a expansão incremental (com contração de nós oficializados em super-nó) e optar por oficializar os trechos na rede.

4 - Use a opção 11 (Salvar mapa oficializado) para gravar o mapa em disco caso existam vértices e trechos oficializados.

Os arquivos de mapas são lidos e salvos na pasta dados/ (criada automaticamente ao salvar). Diferente das outras estruturas com arquivo fixo, você pode manter vários arquivos .txt na pasta e escolher qual carregar a cada teste.

Para rodar novos cenários na mesma execução sem apagar arquivos salvos, utilize a opção 12 (Excluir mapa) para limpar o mapa atual da memória e carregar ou cadastrar outro em seguida. Apenas mapas com vértices e trechos oficializados podem ser salvos.

Organização do módulo de grafos:
- o diretório *grafos* contém a base do grafo não-direcionado ponderado (Vertice, Aresta, Grafo) e a estrutura UnionFind (com compressão de caminho e união por rank), sem uso de coleções de java.util.*, apoiando-se em ListaEncadeada.

- grafos.model contém a entidade PontoRede (id, nome e status oficializado).

- grafos.service contém RedeFibraService, que centraliza as regras de negócio de conectividade, BFS, Kruskal, expansão incremental via super-nó, oficialização e gerenciamento de memória.

- grafos.persistence contém RedeFibraPersistence, responsável pela leitura e gravação de arquivos .txt com validação de linha e carga atômica.

- grafos.ui contém MenuGrafo, que gerencia a interação via console utilizando Utilidades (incluindo Utilidades.lerFloat).

### Como usar o sistema:
1 - Execute o arquivo main e selecione o tipo de estrutura a ser criado.

2 - Gere um arquivo com os dados (opção 9). Deve ser especificado
o volume de dados desejado.

3 - Após a geração dos daos, carregue os contatos na estrutura
(opção 1).

O menu principal foi feito da forma mais intuitiva possível, com instruções claras e feedback constante.

O arquivo entrada.txt já possui 100.000 contatos, enquanto que o arquivo de entrada para a árvore binária deve ser gerado durante a execução.

Não é necessário exluir o arquivo de entrada caso deseje trocar os dados atuais por um novo conjunto.
Basta gerar e carregar os dados novamente através do menu.


### Organização:
- As classes ListaEncadeada e ArvoreBinaria estão localizadas em pastas dedicadas. Ambas implementam a interface IColecao.
- Domain contém os tipos de dados utilizados no projeto (Contato e Matrícula).
- As operações exclusivas de cada tipo de dado são implementadas na classe Sistema.java, localizada na pasta Service. Espera-se que, em uma entrega futura, a classe seja divida em duas, uma para as operações de lista e outra para as de árvore, afim de melhorar a organização geral do código e facilitar sua revisão.
