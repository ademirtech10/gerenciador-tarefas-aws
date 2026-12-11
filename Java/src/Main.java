import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Scanner;

// ==========================================
// ENUM: STATUS DAS TAREFAS
// ==========================================

enum StatusTarefa {
    PENDENTE,
    EM_ANDAMENTO,
    CONCLUIDA
}

// ==========================================
// CLASSE: TAREFA
// ==========================================

class Tarefa {
    private String descricao;
    private StatusTarefa status;

    public Tarefa(String descricao) {
        this.descricao = descricao;
        this.status = StatusTarefa.PENDENTE;
    }

    public String getDescricao() {
        return descricao;
    }

    public StatusTarefa getStatus() {
        return status;
    }

    public void setStatus(StatusTarefa status) {
        this.status = status;
    }
}

// ==========================================
// LISTA PRÓPRIA COM ARRAY DINÂMICO
// ==========================================

class ListaTarefas {
    private Tarefa[] elementos;
    private int quantidade;

    public ListaTarefas() {
        elementos = new Tarefa[5];
        quantidade = 0;
    }

    // Aumenta a capacidade quando necessário.
    private void aumentarCapacidade() {
        Tarefa[] novoArray = new Tarefa[elementos.length * 2];

        for (int i = 0; i < quantidade; i++) {
            novoArray[i] = elementos[i];
        }

        elementos = novoArray;
    }

    // Insere uma tarefa no final da lista.
    public void inserir(Tarefa tarefa) {
        if (quantidade == elementos.length) {
            aumentarCapacidade();
        }

        elementos[quantidade] = tarefa;
        quantidade++;
    }

    // Remove uma tarefa pelo índice.
    public Tarefa remover(int indice) {
        if (indice < 0 || indice >= quantidade) {
            return null;
        }

        Tarefa removida = elementos[indice];

        for (int i = indice; i < quantidade - 1; i++) {
            elementos[i] = elementos[i + 1];
        }

        quantidade--;
        elementos[quantidade] = null;

        return removida;
    }

    // Busca uma tarefa pela descrição.
    public Tarefa buscar(String descricao) {
        for (int i = 0; i < quantidade; i++) {
            if (elementos[i].getDescricao()
                    .equalsIgnoreCase(descricao)) {
                return elementos[i];
            }
        }

        return null;
    }

    // Busca recursiva pela descrição.
    public Tarefa buscarRecursivo(String descricao, int indice) {
        // Caso-base: chegou ao final da lista.
        if (indice >= quantidade) {
            return null;
        }

        // Verifica a posição atual.
        if (elementos[indice].getDescricao()
                .equalsIgnoreCase(descricao)) {
            return elementos[indice];
        }

        // Chamada recursiva para a próxima posição.
        return buscarRecursivo(descricao, indice + 1);
    }

    public Tarefa obter(int indice) {
        if (indice < 0 || indice >= quantidade) {
            return null;
        }

        return elementos[indice];
    }

    public int getQuantidade() {
        return quantidade;
    }

    // Ordenação Bubble Sort.
    public void ordenar() {
        for (int i = 0; i < quantidade - 1; i++) {
            for (int j = 0; j < quantidade - 1 - i; j++) {
                String atual = elementos[j].getDescricao();
                String proxima = elementos[j + 1].getDescricao();

                if (atual.compareToIgnoreCase(proxima) > 0) {
                    Tarefa temporaria = elementos[j];
                    elementos[j] = elementos[j + 1];
                    elementos[j + 1] = temporaria;
                }
            }
        }
    }
}

// ==========================================
// PILHA PRÓPRIA - LIFO
// ==========================================

class Pilha {
    private String[] elementos;
    private int topo;

    public Pilha(int tamanho) {
        elementos = new String[tamanho];
        topo = -1;
    }

    public void empilhar(String elemento) {
        if (topo < elementos.length - 1) {
            elementos[++topo] = elemento;
        } else {
            System.out.println("A pilha está cheia.");
        }
    }

    public String desempilhar() {
        if (topo >= 0) {
            String elemento = elementos[topo];
            elementos[topo] = null;
            topo--;
            return elemento;
        }

        return null;
    }

    public String consultarTopo() {
        if (topo >= 0) {
            return elementos[topo];
        }

        return null;
    }
}

// ==========================================
// FILA PRÓPRIA CIRCULAR - FIFO
// ==========================================

class Fila {
    private Tarefa[] elementos;
    private int inicio;
    private int fim;
    private int quantidade;

    public Fila(int capacidade) {
        elementos = new Tarefa[capacidade];
        inicio = 0;
        fim = 0;
        quantidade = 0;
    }

    // Insere uma tarefa no final da fila.
    public void enfileirar(Tarefa tarefa) {
        if (quantidade == elementos.length) {
            System.out.println("A fila está cheia.");
            return;
        }

        elementos[fim] = tarefa;
        fim = (fim + 1) % elementos.length;
        quantidade++;

        System.out.println("Tarefa adicionada à fila de execução.");
    }

    // Remove e retorna a primeira tarefa.
    public Tarefa desenfileirar() {
        if (quantidade == 0) {
            return null;
        }

        Tarefa tarefa = elementos[inicio];
        elementos[inicio] = null;

        inicio = (inicio + 1) % elementos.length;
        quantidade--;

        return tarefa;
    }

    public Tarefa consultarInicio() {
        if (quantidade == 0) {
            return null;
        }

        return elementos[inicio];
    }

    public boolean estaVazia() {
        return quantidade == 0;
    }

    public void listarFila() {
        if (quantidade == 0) {
            System.out.println("A fila está vazia.");
            return;
        }

        System.out.println("\n===== FILA DE EXECUÇÃO =====");

        for (int i = 0; i < quantidade; i++) {
            int indice = (inicio + i) % elementos.length;

            System.out.println(
                (i + 1) + " - " +
                elementos[indice].getDescricao()
            );
        }
    }
}

// ==========================================
// CLASSE PRINCIPAL
// ==========================================

public class Main {

    static Scanner scanner = new Scanner(System.in);

    static ListaTarefas tarefas = new ListaTarefas();

    static Pilha historico = new Pilha(100);

    static Fila filaExecucao = new Fila(30);

    // --------------------------------------
    // ARQUIVO (PERSISTÊNCIA) - NOVO NA ENTREGA DE CLOUD
    // As tarefas ficam salvas em tarefas.txt, no disco (EBS) da EC2.
    // Cada linha do arquivo é: STATUS;descrição
    // --------------------------------------

    static final Path ARQUIVO = Paths.get("tarefas.txt");

    // Lê o arquivo quando o programa abre.
    public static void carregarTarefas() {
        if (!Files.exists(ARQUIVO)) {
            return; // primeira vez: ainda não tem arquivo
        }

        try (BufferedReader leitor =
                Files.newBufferedReader(ARQUIVO, StandardCharsets.UTF_8)) {
            String linha;
            int carregadas = 0;

            while ((linha = leitor.readLine()) != null) {
                String[] partes = linha.split(";", 2);

                if (partes.length < 2 || partes[1].isBlank()) {
                    continue; // ignora linha vazia ou estragada
                }

                Tarefa tarefa = new Tarefa(partes[1]);

                try {
                    tarefa.setStatus(StatusTarefa.valueOf(partes[0]));
                } catch (IllegalArgumentException e) {
                    tarefa.setStatus(StatusTarefa.PENDENTE);
                }

                tarefas.inserir(tarefa);
                carregadas++;
            }

            System.out.println(carregadas + " tarefa(s) carregada(s) de " + ARQUIVO);
        } catch (IOException e) {
            System.out.println("Não foi possível ler " + ARQUIVO + ": " + e.getMessage());
        }
    }

    // Grava todas as tarefas no arquivo depois de cada mudança.
    public static void salvarTarefas() {
        try (BufferedWriter escritor =
                Files.newBufferedWriter(ARQUIVO, StandardCharsets.UTF_8)) {
            for (int i = 0; i < tarefas.getQuantidade(); i++) {
                Tarefa tarefa = tarefas.obter(i);
                escritor.write(tarefa.getStatus() + ";" + tarefa.getDescricao());
                escritor.newLine();
            }
        } catch (IOException e) {
            System.out.println("Não foi possível salvar " + ARQUIVO + ": " + e.getMessage());
        }
    }

    // --------------------------------------
    // MENU
    // --------------------------------------

    public static void mostrarMenu() {
        System.out.println("\n================================");
        System.out.println(" GERENCIADOR DE TAREFAS");
        System.out.println("================================");
        System.out.println("1 - Adicionar tarefa");
        System.out.println("2 - Listar tarefas");
        System.out.println("3 - Buscar tarefa");
        System.out.println("4 - Ordenar tarefas");
        System.out.println("5 - Alterar status");
        System.out.println("6 - Consultar última ação");
        System.out.println("7 - Remover última ação do histórico");
        System.out.println("8 - Remover tarefa");
        System.out.println("9 - Adicionar tarefa à fila");
        System.out.println("10 - Processar próxima tarefa");
        System.out.println("11 - Listar fila");
        System.out.println("12 - Buscar tarefa recursivamente");
        System.out.println("0 - Sair");
        System.out.print("Escolha uma opção: ");
    }

    // --------------------------------------
    // ADICIONAR TAREFA
    // --------------------------------------

    public static void adicionarTarefa() {
        System.out.print("Digite a descrição da tarefa: ");
        String descricao = scanner.nextLine().trim();

        if (descricao.isEmpty()) {
            System.out.println("A descrição não pode ser vazia.");
            return;
        }

        Tarefa novaTarefa = new Tarefa(descricao);

        tarefas.inserir(novaTarefa);
        salvarTarefas();

        historico.empilhar("Adicionou: " + descricao);

        System.out.println("Tarefa adicionada com sucesso.");
    }

    // --------------------------------------
    // LISTAR TAREFAS
    // --------------------------------------

    public static void listarTarefas() {
        if (tarefas.getQuantidade() == 0) {
            System.out.println("Nenhuma tarefa cadastrada.");
            return;
        }

        System.out.println("\n===== TAREFAS =====");

        for (int i = 0; i < tarefas.getQuantidade(); i++) {
            Tarefa tarefa = tarefas.obter(i);

            System.out.println(
                (i + 1) + " - " +
                tarefa.getDescricao() +
                " | Status: " + tarefa.getStatus()
            );
        }
    }

    // --------------------------------------
    // BUSCAR TAREFA
    // --------------------------------------

    public static void buscarTarefa() {
        System.out.print("Digite a descrição da tarefa: ");
        String descricao = scanner.nextLine();

        Tarefa encontrada = tarefas.buscar(descricao);

        exibirResultadoBusca(encontrada);
    }

    // --------------------------------------
    // BUSCA RECURSIVA
    // --------------------------------------

    public static void buscarTarefaRecursivamente() {
        System.out.print("Digite a descrição da tarefa: ");
        String descricao = scanner.nextLine();

        Tarefa encontrada = tarefas.buscarRecursivo(descricao, 0);

        exibirResultadoBusca(encontrada);

        historico.empilhar("Realizou busca recursiva: " + descricao);
    }

    public static void exibirResultadoBusca(Tarefa tarefa) {
        if (tarefa == null) {
            System.out.println("Tarefa não encontrada.");
        } else {
            System.out.println("Tarefa encontrada!");
            System.out.println("Descrição: " + tarefa.getDescricao());
            System.out.println("Status: " + tarefa.getStatus());
        }
    }

    // --------------------------------------
    // ORDENAR TAREFAS
    // --------------------------------------

    public static void ordenarTarefas() {
        if (tarefas.getQuantidade() < 2) {
            System.out.println("Não existem tarefas suficientes.");
            return;
        }

        tarefas.ordenar();
        salvarTarefas();

        historico.empilhar("Ordenou as tarefas");

        System.out.println("Tarefas ordenadas com sucesso.");
    }

    // --------------------------------------
    // ALTERAR STATUS
    // --------------------------------------

    public static void alterarStatus() {
        listarTarefas();

        if (tarefas.getQuantidade() == 0) {
            return;
        }

        System.out.print("Digite o número da tarefa: ");
        int numero = lerInteiro();

        Tarefa tarefa = tarefas.obter(numero - 1);

        if (tarefa == null) {
            System.out.println("Tarefa inválida.");
            return;
        }

        System.out.println("1 - PENDENTE");
        System.out.println("2 - EM ANDAMENTO");
        System.out.println("3 - CONCLUIDA");
        System.out.print("Novo status: ");

        int opcao = lerInteiro();

        switch (opcao) {
            case 1:
                tarefa.setStatus(StatusTarefa.PENDENTE);
                break;

            case 2:
                tarefa.setStatus(StatusTarefa.EM_ANDAMENTO);
                break;

            case 3:
                tarefa.setStatus(StatusTarefa.CONCLUIDA);
                break;

            default:
                System.out.println("Status inválido.");
                return;
        }

        salvarTarefas();

        historico.empilhar(
            "Alterou status de: " + tarefa.getDescricao()
        );

        System.out.println("Status alterado com sucesso.");
    }

    // --------------------------------------
    // REMOVER TAREFA DA LISTA
    // --------------------------------------

    public static void removerTarefa() {
        listarTarefas();

        if (tarefas.getQuantidade() == 0) {
            return;
        }

        System.out.print("Digite o número da tarefa que deseja remover: ");
        int numero = lerInteiro();

        Tarefa removida = tarefas.remover(numero - 1);

        if (removida == null) {
            System.out.println("Número inválido.");
        } else {
            salvarTarefas();

            historico.empilhar(
                "Removeu: " + removida.getDescricao()
            );

            System.out.println("Tarefa removida com sucesso.");
        }
    }

    // --------------------------------------
    // HISTÓRICO DA PILHA
    // --------------------------------------

    public static void mostrarUltimaAcao() {
        String ultimaAcao = historico.consultarTopo();

        if (ultimaAcao == null) {
            System.out.println("O histórico está vazio.");
        } else {
            System.out.println("Última ação: " + ultimaAcao);
        }
    }

    public static void removerUltimaAcao() {
        String removida = historico.desempilhar();

        if (removida == null) {
            System.out.println("O histórico está vazio.");
        } else {
            System.out.println(
                "Registro removido do histórico: " + removida
            );
            System.out.println(
                "Atenção: isso não desfaz a operação na tarefa."
            );
        }
    }

    // --------------------------------------
    // FILA DE EXECUÇÃO
    // --------------------------------------

    public static void adicionarNaFila() {
        listarTarefas();

        if (tarefas.getQuantidade() == 0) {
            return;
        }

        System.out.print("Digite o número da tarefa: ");
        int numero = lerInteiro();

        Tarefa tarefa = tarefas.obter(numero - 1);

        if (tarefa == null) {
            System.out.println("Tarefa inválida.");
            return;
        }

        if (tarefa.getStatus() == StatusTarefa.CONCLUIDA) {
            System.out.println("Essa tarefa já está concluída.");
            return;
        }

        filaExecucao.enfileirar(tarefa);

        historico.empilhar(
            "Adicionou à fila: " + tarefa.getDescricao()
        );
    }

    public static void processarProximaTarefa() {
        Tarefa tarefa = filaExecucao.desenfileirar();

        if (tarefa == null) {
            System.out.println("Não existem tarefas na fila.");
            return;
        }

        tarefa.setStatus(StatusTarefa.CONCLUIDA);
        salvarTarefas();

        historico.empilhar(
            "Processou: " + tarefa.getDescricao()
        );

        System.out.println(
            "Tarefa processada: " + tarefa.getDescricao()
        );
        System.out.println("Status atualizado para CONCLUIDA.");
    }

    // --------------------------------------
    // LEITURA DE NÚMEROS
    // --------------------------------------

    public static int lerInteiro() {
        while (!scanner.hasNextInt()) {
            System.out.print("Digite um número válido: ");
            scanner.nextLine();
        }

        int valor = scanner.nextInt();
        scanner.nextLine();

        return valor;
    }

    // --------------------------------------
    // MÉTODO PRINCIPAL
    // --------------------------------------

    public static void main(String[] args) {
        int opcao;

        carregarTarefas();

        do {
            mostrarMenu();

            opcao = lerInteiro();

            switch (opcao) {
                case 1:
                    adicionarTarefa();
                    break;

                case 2:
                    listarTarefas();
                    break;

                case 3:
                    buscarTarefa();
                    break;

                case 4:
                    ordenarTarefas();
                    break;

                case 5:
                    alterarStatus();
                    break;

                case 6:
                    mostrarUltimaAcao();
                    break;

                case 7:
                    removerUltimaAcao();
                    break;

                case 8:
                    removerTarefa();
                    break;

                case 9:
                    adicionarNaFila();
                    break;

                case 10:
                    processarProximaTarefa();
                    break;

                case 11:
                    filaExecucao.listarFila();
                    break;

                case 12:
                    buscarTarefaRecursivamente();
                    break;

                case 0:
                    salvarTarefas();
                    System.out.println("Programa encerrado.");
                    break;

                default:
                    System.out.println("Opção inválida.");
            }

        } while (opcao != 0);

        scanner.close();
    }
}
