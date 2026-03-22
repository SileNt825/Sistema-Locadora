package com.Locadora.Locacao;

import com.Locadora.model.Account.ClientAccount;
import com.Locadora.exception.TimeInvalidException;
import com.Locadora.model.Vehicles.Veiculo;

import java.time.LocalDate;

public class Locacao {
    private ClientAccount cliente;
    private Veiculo veiculo;
    private LocalDate localDateinicio;
    private LocalDate localDatefim;
    private Double valorTotal;
    private boolean isAtiva;

    public Locacao(ClientAccount cliente, Veiculo veiculo, LocalDate localDateinicio, LocalDate localDatefim, Double valorTotal) {
        this.cliente = cliente;
        this.veiculo = veiculo;
        this.localDateinicio = localDateinicio;
        this.localDatefim = localDatefim;
        this.valorTotal = valorTotal;
        this.isAtiva = false;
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
    public void conflitoPeriodo(){
        if(localDateinicio.isAfter(localDatefim)){
            System.out.println("Tempo invalido");
        }
    }

    public double calcularDias(){
        int calcularDias = localDatefim.getDayOfYear() - localDateinicio.getDayOfYear();
        if(calcularDias() < 0){
            throw new TimeInvalidException("Período inválido");
        }
        return calcularDias;
    }
    public double calcularValorTotal(Veiculo v){
        double valorTotal = calcularDias() * v.getValorDiaria();
        return valorTotal;
    }
    public void encerrarLocacao(){
        this.isAtiva = false;
    }
    public void ativarLocacao(){
        this.isAtiva = true;
    }
}
