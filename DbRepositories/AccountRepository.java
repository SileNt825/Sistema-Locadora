package com.Locadora.DbRepositories;

import com.Locadora.MySqlDB.DataBase;
import com.Locadora.MySqlDB.DbException;
import com.Locadora.model.Account.Account;
import com.Locadora.model.Account.AdminAccount;
import com.Locadora.model.Account.ClientAccount;

import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class AccountRepository {

    public void salvarConta(Account account) {
        String sql = "INSERT INTO contas (nome, cpf, email, senha, tipo_conta) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DataBase.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, account.getNome());
            stmt.setString(2, account.getCpf());
            stmt.setString(3, account.getEmail());
            stmt.setString(4, account.getPassword());
            stmt.setString(5, account.getCargos().name());
            stmt.executeUpdate();

            System.out.println("Conta de " + account.getNome() + " salva no banco de dados.");

        } catch (SQLException e) {
            throw new DbException("Erro ao salvar conta: " + e.getMessage());
        }
    }

    public void removerConta(String cpf) {
        String sql = "DELETE FROM contas WHERE cpf = ?";

        try (Connection conn = DataBase.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, cpf);
            int linhasAfetadas = stmt.executeUpdate();

            if (linhasAfetadas > 0) {
                System.out.println("Conta de CPF " + cpf + " removida do banco de dados.");
            } else {
                System.out.println("Nenhuma conta encontrada com o CPF: " + cpf);
            }

        } catch (SQLException e) {
            throw new DbException("Erro ao remover conta: " + e.getMessage());
        }
    }

    public Map<String, Account> buscarTodas() {
        Map<String, Account> contas = new LinkedHashMap<>();
        String sql = "SELECT * FROM contas";

        try (Connection conn = DataBase.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                String nome  = rs.getString("nome");
                String cpf   = rs.getString("cpf");
                String email = rs.getString("email");
                String senha = rs.getString("senha");
                String tipo  = rs.getString("tipo_conta");

                Account conta;
                if ("ADMIN".equalsIgnoreCase(tipo)) {
                    conta = new AdminAccount(email, cpf, nome, senha);
                } else {
                    conta = new ClientAccount(email, cpf, nome, senha);
                }

                contas.put(cpf, conta);
            }

        } catch (SQLException e) {
            throw new DbException("Erro ao buscar contas: " + e.getMessage());
        }

        return contas;
    }

    public boolean existeEmail(String email) {
        String sql = "SELECT COUNT(*) FROM contas WHERE email = ?";

        try (Connection conn = DataBase.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            throw new DbException("Erro ao verificar email: " + e.getMessage());
        }

        return false;
    }

    public boolean existeCpf(String cpf) {
        String sql = "SELECT COUNT(*) FROM contas WHERE cpf = ?";

        try (Connection conn = DataBase.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, cpf);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            throw new DbException("Erro ao verificar CPF: " + e.getMessage());
        }

        return false;
    }
}