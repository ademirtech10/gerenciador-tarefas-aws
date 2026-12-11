# Gerenciador de Tarefas na AWS

Projeto final de Cloud Computing – ADS, Centro Universitário Alves Faria (UNIALFA).

Equipe: Ademir Moreira Gomes, Amanda Oliveira, Ana Isabela e Kalleb Abrantes Duarte.

## O que é

Um gerenciador de tarefas de terminal feito em Java (trabalho de Estrutura de Dados I) e três
programas em C que mostram ponteiros, alocação dinâmica de memória e union. O projeto foi levado
para uma máquina EC2 t3.micro com Ubuntu na AWS (região us-east-1), sem reescrever o código (Rehost).

A única mudança feita para a nuvem: as tarefas agora ficam salvas no arquivo `tarefas.txt`,
no disco EBS da máquina, e não somem quando o programa fecha.

## Estrutura

```
Java/src/Main.java     gerenciador de tarefas (lista, pilha, fila, recursão, Bubble Sort)
c/src/ponteiros.c      altera uma tarefa usando o endereço dela
c/src/alocacao.c       malloc, realloc e free
c/src/unioes.c         union guardando prioridade ou categoria
.github/workflows/ci.yml   pipeline que compila e testa a cada push
```

## Como rodar

```bash
cd Java/src && javac Main.java && java Main

cd c/src
gcc ponteiros.c -o ponteiros && ./ponteiros
gcc alocacao.c -o alocacao && ./alocacao
gcc unioes.c -o unioes && ./unioes
```

## Pipeline

A cada push, o GitHub Actions compila o Java e os programas em C, roda os três programas em C
e testa se uma tarefa adicionada continua salva depois de fechar e abrir o gerenciador.

O pipeline não faz deploy automático na AWS: para isso seria preciso guardar a chave SSH no
GitHub e liberar a porta 22 para os IPs do GitHub. A atualização na EC2 é feita pela equipe, por SSH.
