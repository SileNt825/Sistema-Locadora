package com.Locadora.model.Vehicles;

import com.Locadora.ColorEnums.CarColors;
import com.Locadora.CarTypeEnums.CarType;

public class Carro extends Veiculo{
    private CarType carType;
    private String tipoCambio;
    private Integer numeroDePortas;
    private boolean arCondicionado;

    public Carro(String placa, String marca, String modelo, Integer ano, CarColors cor, Integer quilometragem, Double valorDiaria, String agenciaAtual, CarType carType, String tipoCambio, Integer numeroDePortas) {
        super(placa, marca, modelo, ano, cor, quilometragem, valorDiaria, agenciaAtual);
        this.carType = carType;
        this.tipoCambio = tipoCambio;
        this.numeroDePortas = numeroDePortas;
        this.arCondicionado = false;
    }

    public CarType getCarType() {
        return carType;
    }

    public void setCarType(CarType carType) {
        this.carType = carType;
    }

    public String getTipoCambio() {
        return tipoCambio;
    }

    public void setTipoCambio(String tipoCambio) {
        this.tipoCambio = tipoCambio;
    }

    public Integer getNumeroDePortas() {
        return numeroDePortas;
    }

    public void setNumeroDePortas(Integer numeroDePortas) {
        this.numeroDePortas = numeroDePortas;
    }

    public boolean isArCondicionado() {
        return arCondicionado;
    }

    public void setArCondicionado(boolean arCondicionado) {
        this.arCondicionado = arCondicionado;
    }

    @Override
    double calcularSeguro(CarType type) {
        return switch (type){
            case LUXO -> this.getValorDiaria() + this.getValorDiaria() * 0.3;
            case ECONOMICO -> this.getValorDiaria() - this.getValorDiaria() * 0.3;
            case INTERMEDIARIO -> this.getValorDiaria() * 0.3;
        };
    }
}
