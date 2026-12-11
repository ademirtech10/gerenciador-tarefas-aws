#include <stdio.h>
#include <stdlib.h>
#include <string.h>

typedef struct {
    int id;
    char descricao[100];
} Tarefa;

int main() {
    int capacidade = 2;
    int quantidade = 0;

    // Reserva memória para duas tarefas.
    Tarefa *tarefas = malloc(capacidade * sizeof(Tarefa));

    if (tarefas == NULL) {
        printf("Erro ao alocar memoria.\n");
        return 1;
    }

    // Primeira tarefa.
    tarefas[quantidade].id = 1;
    strcpy(tarefas[quantidade].descricao, "Estudar Java");
    quantidade++;

    // Segunda tarefa.
    tarefas[quantidade].id = 2;
    strcpy(tarefas[quantidade].descricao, "Praticar listas");
    quantidade++;

    // Aumenta a capacidade quando o espaço acaba.
    if (quantidade == capacidade) {
        capacidade *= 2;

        Tarefa *temporario = realloc(
            tarefas,
            capacidade * sizeof(Tarefa)
        );

        if (temporario == NULL) {
            printf("Erro ao realocar memoria.\n");
            free(tarefas);
            return 1;
        }

        tarefas = temporario;
    }

    // Terceira tarefa, usando o espaço novo.
    tarefas[quantidade].id = 3;
    strcpy(tarefas[quantidade].descricao, "Estudar ponteiros");
    quantidade++;

    // Exibe todas as tarefas.
    printf("===== LISTA DE TAREFAS =====\n");

    for (int i = 0; i < quantidade; i++) {
        printf("%d - %s\n",
            tarefas[i].id,
            tarefas[i].descricao
        );
    }

    // Libera a memória reservada.
    free(tarefas);
    tarefas = NULL;

    printf("\nMemoria liberada com sucesso.\n");

    return 0;
}
