package com.Locadora.DbRepositories;

import com.Locadora.CarTypeEnums.CarType;
import com.Locadora.ColorEnums.CarColors;
import com.Locadora.MySqlDB.DataBase;
import com.Locadora.MySqlDB.DbException;
import com.Locadora.model.Vehicles.Carro;
import com.Locadora.model.Vehicles.Veiculo;

import java.sql.*;
import java.util.HashSet;
import java.util.Set;

public class VehicleRepository {

    public void salvarVeiculo(Veiculo veiculo) {
        String sql = "INSERT INTO veiculos (modelo, placa, cor, tipo_veiculo, disponivel) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DataBase.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, veiculo.getModelo());
            stmt.setString(2, veiculo.getMarca());
            if (veiculo instanceof Carro) {
                stmt.setString(3, ((Carro) veiculo).getColors().name());
                stmt.setString(4,  ((Carro) veiculo).getCarType().name());
            } else{
                stmt.setNull(3, Types.VARCHAR);
                stmt.setNull(4, Types.VARCHAR);
            }
                stmt.setBoolean(10, true);

            stmt.executeUpdate();
            System.out.println("Veículo salvo no banco de dados com sucesso!");

        } catch (SQLException e) {
            throw new DbException("Erro ao salvar veículo: " + e.getMessage());
        }
    }

    public void removerVeiculo(String placa) {
        String sql = "DELETE FROM veiculos WHERE placa = ?";

        try (Connection conn = DataBase.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, placa);
            int linhasAfetadas = stmt.executeUpdate();

            if (linhasAfetadas > 0) {
                System.out.println("Veículo de placa " + placa + " removido do banco de dados.");
            } else {
                System.out.println("Nenhum veículo encontrado com a placa: " + placa);
            }

        } catch (SQLException e) {
            throw new DbException("Erro ao remover veículo: " + e.getMessage());
        }
    }

    public void atualizarDisponibilidade(String placa, boolean disponivel) {
        String sql = "UPDATE veiculos SET disponivel = ? WHERE placa = ?";

        try (Connection conn = DataBase.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setBoolean(1, disponivel);
            stmt.setString(2, placa);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new DbException("Erro ao atualizar disponibilidade: " + e.getMessage());
        }
    }

    public Set<Veiculo> buscarTodos() {
        Set<Veiculo> lista = new HashSet<>();
        String sql = "SELECT * FROM veiculos";

        try (Connection conn = DataBase.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                String placa       = rs.getString("placa");
                String marca       = rs.getString("marca");
                String modelo      = rs.getString("modelo");
                int ano            = rs.getInt("ano");
                CarColors cor      = CarColors.valueOf(rs.getString("cor"));
                double valor       = rs.getDouble("valor_diaria");
                boolean disponivel = rs.getBoolean("disponivel");
                String tipoStr     = rs.getString("tipo_veiculo");

                CarType tipo   = (tipoStr != null) ? CarType.valueOf(tipoStr) : CarType.ECONOMICO;
                String cambio  = rs.getString("tipo_cambio") != null ? rs.getString("tipo_cambio") : "Manual";
                int portas     = rs.getInt("numero_portas") != 0 ? rs.getInt("numero_portas") : 4;

                Carro carro = new Carro(placa, marca, modelo, ano, valor, cor, tipo, cambio, portas);
                if (!disponivel) carro.setNotDisponivel();
                lista.add(carro);
            }

        } catch (SQLException e) {
            throw new DbException("Erro ao buscar veículos: " + e.getMessage());
        }

        return lista;
    }
}