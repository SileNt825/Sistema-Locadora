package com.Locadora.model.Account;

import com.Locadora.model.Account.accountType.CargoAccount;
import io.github.cdimascio.dotenv.Dotenv;

import java.util.Scanner;

public class AdminAccount extends Account{
    private static final Dotenv dotenv = Dotenv.load();
    private static final String MASTER_KEY = dotenv.get("MASTER_KEY");
    static Scanner sc = new Scanner(System.in);

    public AdminAccount(String email, String cpf, String name, String password) {
        super(email, cpf, name, password, CargoAccount.ADMIN);
    }

    public static AdminAccount createAdmin() {
        System.out.println("========== CADASTRO DE ADMINISTRADOR ==========");
        System.out.print("Digite o email: ");
        String adminEmail = sc.nextLine();

        System.out.print("Digite o CPF: ");
        String cpf = sc.nextLine();

        System.out.print("Digite o nome: ");
        String name = sc.nextLine();

        System.out.print("Digite a senha: ");
        String password = sc.nextLine();

        if (!password.contains(MASTER_KEY)) {
            throw new SecurityException("ACESSO NEGADO: Chave mestre inválida para criação de Admin.");
        }

        if (password.length() < 12) {
            throw new IllegalArgumentException("Segurança insuficiente: Senha de Admin deve ter 12+ caracteres.");
        }

        return new AdminAccount(adminEmail, cpf, name, password);
    }
}
