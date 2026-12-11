#include <stdio.h>
#include <string.h>

typedef union {
    int prioridade;
    float percentual;
    char categoria[30];
} DadosTarefa;

typedef struct {
    int id;
    char descricao[100];
    int tipo;

    DadosTarefa dados;
} Tarefa;

int main() {
    Tarefa tarefa;

    tarefa.id = 1;
    strcpy(tarefa.descricao, "Finalizar projeto de Java");

    // Tipo 1 representa prioridade.
    tarefa.tipo = 1;
    tarefa.dados.prioridade = 3;

    printf("Tarefa: %s\n", tarefa.descricao);
    printf("Prioridade: %d\n", tarefa.dados.prioridade);

    // Agora a mesma união armazena uma categoria.
    tarefa.tipo = 3;
    strcpy(tarefa.dados.categoria, "Faculdade");

    printf("\nTarefa: %s\n", tarefa.descricao);
    printf("Categoria: %s\n", tarefa.dados.categoria);

    return 0;
}
