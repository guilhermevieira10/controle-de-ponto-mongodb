package com.projetoponto.utils;

public class Menu {


    public static void mostrarMenuPrincipal() {
        System.out.println("\n--- MENU PRINCIPAL (MongoDB) ---");
        System.out.println("1 - Cadastrar Novo Funcionário");
        System.out.println("2 - Atualizar Funcionário");
        System.out.println("3 - Remover Funcionário");
        System.out.println("4 - Listar Todos os Funcionários");
        System.out.println("5 - Registrar Ponto");
        System.out.println("6 - Ver Relatórios");
        System.out.println("0 - Sair do Sistema");
        System.out.print("Escolha uma opção: ");
    }

    
    public static void mostrarSubmenuRelatorios() {
        System.out.println("\n--- SUBMENU DE RELATÓRIOS (MongoDB) ---");
        System.out.println("1 - Relatório Detalhado de Pontos");
        System.out.println("2 - Relatório de Contagem por Funcionário");
        System.out.println("3 - Folha de Ponto Mensal por Funcionário");
        System.out.println("0 - Voltar ao Menu Principal");
        System.out.print("Escolha um relatório: ");
    }
}