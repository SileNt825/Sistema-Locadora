package com.Locadora.Locacao;

import com.Locadora.model.Account.ClientAccount;
import com.Locadora.exception.TimeInvalidException;
import com.Locadora.model.Vehicles.Veiculo;
import org.jetbrains.annotations.NotNull;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Date;

public class Locacao {
    private ClientAccount cliente;
    private Veiculo veiculo;
    private LocalDate localDateinicio;
    private LocalDate localDatefim;
    private Double valorTotal;
    private boolean isAtiva;

    public Locacao(ClientAccount cliente, Veiculo veiculo, LocalDate localDateinicio, LocalDate localDatefim) {
        this.cliente = cliente;
        this.veiculo = veiculo;
        this.localDateinicio = localDateinicio;
        this.localDatefim = localDatefim;
        this.isAtiva = false;
    }
    public Locacao(){
    }

    public ClientAccount getCliente() {
        return cliente;
    }

    public void setCliente(ClientAccount cliente) {
        this.cliente = cliente;
    }

    public Veiculo getVeiculo() {
        return veiculo;
    }

    public void setVeiculo(Veiculo veiculo) {
        this.veiculo = veiculo;
    }

    public LocalDate getLocalDateinicio() {
        return localDateinicio;
    }

    public void setLocalDateinicio(LocalDate localDateinicio) {
        this.localDateinicio = localDateinicio;
    }

    public LocalDate getLocalDatefim() {
        return localDatefim;
    }

    public void setLocalDatefim(LocalDate localDatefim) {
        this.localDatefim = localDatefim;
    }

    public Double getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(Double valorTotal) {
        this.valorTotal = valorTotal;
    }

    public boolean isAtiva() {
        return isAtiva;
    }

    public void setAtiva(boolean ativa) {
        isAtiva = ativa;
    }

    public void conflitoPeriodo() {
        if (localDateinicio.isAfter(localDatefim)) {
            System.out.println("Tempo invalido");
        }
    }

    private long calcularDias() {
        long dias = ChronoUnit.DAYS.between(this.localDateinicio, this.localDatefim);
        if (dias < 0) {
            throw new TimeInvalidException("Período inválido");
        }
        return dias;
    }

    public void calcularValorTotal(Veiculo v) {
        double calculoTotal = calcularDias() * v.getValorDiaria();
        System.out.println("Valor total a pagar: " + calculoTotal);
    }

    public void encerrarLocacao() {
        this.isAtiva = false;
    }

    public void ativarLocacao() {
        this.isAtiva = true;
    }
}
