#include <stdio.h>
#include <string.h>

typedef struct {
    int id;
    char descricao[100];
    int status;
} Tarefa;

void alterarStatus(Tarefa *tarefa, int novoStatus) {
    tarefa->status = novoStatus;
}

void exibirTarefa(Tarefa *tarefa) {
    printf("\nID: %d\n", tarefa->id);
    printf("Descricao: %s\n", tarefa->descricao);
    printf("Status: %d\n", tarefa->status);
}

int main() {
    Tarefa tarefa;

    tarefa.id = 1;
    strcpy(tarefa.descricao, "Estudar Estrutura de Dados");
    tarefa.status = 0;

    // Ponteiro recebe o endereço da tarefa.
    Tarefa *ponteiro = &tarefa;

    printf("Antes da alteracao:");
    exibirTarefa(ponteiro);

    // Altera a estrutura através do ponteiro.
    alterarStatus(ponteiro, 1);

    printf("\nDepois da alteracao:");
    exibirTarefa(ponteiro);

    printf("\nEndereco da tarefa: %p\n", (void *)ponteiro);

    return 0;
}
