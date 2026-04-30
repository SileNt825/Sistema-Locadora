package com.Locadora.model.Vehicles;

import com.Locadora.CarTypeEnums.CarType;
import com.Locadora.Utils.InputValidator;
import com.Locadora.model.Reservas.Reserva;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public abstract class Veiculo {
    private String placa;
    private String marca;
    private String modelo;
    private Integer ano;
    private Double valorDiaria;
    private boolean isDisponivel;
    private String agenciaAtual;
    private List<Reserva> historicoDeReservas;

    public Veiculo(String placa, String marca, String modelo, Integer ano, Double valorDiaria) {
        if (!InputValidator.validarPlaca(placa)) {
            throw new IllegalArgumentException("Placa inválida. Formato: AAA0A00 ou AAA0A0A");
        }
        if (!InputValidator.validarAno(ano)) {
            throw new IllegalArgumentException("Ano inválido. Deve estar entre 1900 e " + (java.time.LocalDate.now().getYear() + 1));
        }
        if (!InputValidator.validarValorDiaria(valorDiaria)) {
            throw new IllegalArgumentException("Valor da diária deve ser maior que zero.");
        }
        this.placa = placa;
        this.marca = marca;
        this.modelo = modelo;
        this.ano = ano;
        this.valorDiaria = valorDiaria;
        this.isDisponivel = true;
        this.agenciaAtual = "Augusto's agency";
        this.historicoDeReservas = new ArrayList<>();
    }

    public List<Reserva> getHistoricoDeReservas() {
        return historicoDeReservas;
    }

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String placa) {
        if (!InputValidator.validarPlaca(placa)) {
            throw new IllegalArgumentException("Placa inválida");
        }
        this.placa = placa;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public void setDisponivel() {
        isDisponivel = true;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public Integer getAno() {
        return ano;
    }

    public void setAno(Integer ano) {
        if (!InputValidator.validarAno(ano)) {
            throw new IllegalArgumentException("Ano inválido");
        }
        this.ano = ano;
    }

    public Double getValorDiaria() {
        return valorDiaria;
    }

    public void setValorDiaria(Double valorDiaria) {
        if (!InputValidator.validarValorDiaria(valorDiaria)) {
            throw new IllegalArgumentException("Valor da diária deve ser maior que zero");
        }
        this.valorDiaria = valorDiaria;
    }

    public boolean isDisponivel() {
        return isDisponivel;
    }

    public void setNotDisponivel() {
        isDisponivel = false;
    }

    public String getAgenciaAtual() {
        return agenciaAtual;
    }

    public void setAgenciaAtual(String agenciaAtual) {
        this.agenciaAtual = agenciaAtual;
    }

    public void registrarViagem(int kmRodados){
        if(kmRodados <= 0){
        }
//        this.quilometragem += kmRodados;
        System.out.println("Viagem Registrada com Sucesso!");
    }

    abstract double calcularSeguro(CarType carType);

    @Override
    public String toString() {
        return "Veiculo{" +
                "placa='" + placa + '\'' +
                ", marca='" + marca + '\'' +
                ", modelo='" + modelo + '\'' +
                ", ano=" + ano +
                ", valorDiaria=" + valorDiaria +
                ", isDisponivel=" + isDisponivel +
                ", agenciaAtual='" + agenciaAtual + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Veiculo veiculo = (Veiculo) o;
        return Objects.equals(getPlaca(), veiculo.getPlaca());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getPlaca());
    }
}


