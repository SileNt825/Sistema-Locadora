package com.Locadora.main;

import com.Locadora.googleGenerativeAI.GoogleGenerativeAI;
import com.Locadora.service.SistemaLocadora;
import java.util.Scanner;

public class Main {

    // ===================== MENU PRINCIPAL =====================

    public static void mostrarMenuPrincipal(SistemaLocadora sistemaLocadora, GoogleGenerativeAI googleAI) {
        @SuppressWarnings("resource")
        Scanner sc = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println("\n========== MENU PRINCIPAL ==========");
            System.out.println("[1] Login Cliente");
            System.out.println("[2] Login Administrador");
            System.out.println("[3] Cadastrar-se como Cliente");
            System.out.println("[4] Cadastrar-se como Administrador");
            System.out.println("[0] Sair");
            System.out.print("Escolha uma opção: ");

            byte opcao = sc.nextByte();
            sc.nextLine();

            switch (opcao) {
                case 1:
                    if (sistemaLocadora.clientLogin()) {
                        menuCliente(sistemaLocadora, googleAI);
                    }
                    break;
                case 2:
                    if (sistemaLocadora.adminLogin()) {
                        menuAdmin(sistemaLocadora, googleAI);
                    }
                    break;
                case 3:
                        sistemaLocadora.cadastrarCliente();
                        break;
                case 4:
                    sistemaLocadora.cadastrarAdmin();
                    break;
                case 0:
                    System.out.println("Encerrando sistema...");
                    running = false;
                    break;
                default:
                    System.out.println("Opção inválida!");
            }
        }
    }

    // ===================== MENU CLIENTE =====================

    public static void menuCliente(SistemaLocadora sistemaLocadora, GoogleGenerativeAI googleAI) {
        @SuppressWarnings("resource")
        Scanner sc = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println("\n========== ÁREA DO CLIENTE ==========");
            System.out.println("Usuário: " + sistemaLocadora.getUsuarioLogado().getNome());
            System.out.println("[1] Alugar veículo");
            System.out.println("[2] Devolver veículo");
            System.out.println("[3] Listar veículos");
            System.out.println("[4] Buscar veículo por placa");
            System.out.println("[5] Perguntar para a AI");
            System.out.println("[0] Logout");
            System.out.print("Opção: ");

            byte op = sc.nextByte();
            sc.nextLine();

            switch (op) {
                case 1: sistemaLocadora.alugarVeiculo();         break;
                case 2: sistemaLocadora.devolverVeiculo();       break;
                case 3: sistemaLocadora.listarVeiculos();        break;
                case 4: sistemaLocadora.buscarVeiculoPorPlaca(); break;
                case 5: System.out.println(googleAI.geminiAI()); break;
                case 0:
                    sistemaLocadora.logout();
                    running = false;
                    break;
                default: System.out.println("Opção inválida!");
            }
        }
    }

    // ===================== MENU ADMINISTRADOR =====================

    public static void menuAdmin(SistemaLocadora sistemaLocadora, GoogleGenerativeAI googleAI) {
        @SuppressWarnings("resource")
        Scanner sc = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println("\n========== ÁREA ADMINISTRATIVA ==========");
            System.out.println("Admin: " + sistemaLocadora.getUsuarioLogado().getNome());
            System.out.println("[1]  Cadastrar cliente");
            System.out.println("[2]  Cadastrar administrador");
            System.out.println("[3]  Adicionar veículo");
            System.out.println("[4]  Remover veículo");
            System.out.println("[5]  Alugar veículo");
            System.out.println("[6]  Devolver veículo");
            System.out.println("[7]  Listar clientes");
            System.out.println("[8]  Listar veículos");
            System.out.println("[9]  Buscar veículo por placa");
            System.out.println("[10] Buscar cliente por CPF");
            System.out.println("[11] Remover cliente");
            System.out.println("[12] Perguntar para a AI");
            System.out.println("[0]  Logout");
            System.out.print("Opção: ");

            int op = sc.nextInt();
            sc.nextLine();

            switch (op) {
                case 1:  sistemaLocadora.cadastrarCliente();      break;
                case 2:  sistemaLocadora.cadastrarAdmin();        break;
                case 3:  sistemaLocadora.adicionarVeiculo();      break;
                case 4:  sistemaLocadora.removerVeiculo();        break;
                case 5:  sistemaLocadora.alugarVeiculo();         break;
                case 6:  sistemaLocadora.devolverVeiculo();       break;
                case 7:  sistemaLocadora.listarClientes();        break;
                case 8:  sistemaLocadora.listarVeiculos();        break;
                case 9:  sistemaLocadora.buscarVeiculoPorPlaca(); break;
                case 10: sistemaLocadora.buscarClientePorCpf();   break;
                case 11: sistemaLocadora.removerCliente();        break;
                case 12: System.out.println(googleAI.geminiAI()); break;
                case 0:
                    sistemaLocadora.logout();
                    running = false;
                    break;
                default: System.out.println("Opção inválida!");
            }
        }
    }

    // ===================== MAIN =====================

    public static void main(String[] args) {
        System.out.println("Bem-vindo ao sistema de aluguel de carros!");

        GoogleGenerativeAI googleAI = new GoogleGenerativeAI();
        SistemaLocadora sistemaLocadora = new SistemaLocadora();
        sistemaLocadora.carregarDados();
        sistemaLocadora.carregarVeiculos();
        mostrarMenuPrincipal(sistemaLocadora, googleAI);
    }
}