package com.duoc.business;

import java.math.BigDecimal;

public class MovimientoDiario {

    private Integer id;
    private String fecha;          // la validaremos en el processor (yyyy-MM-dd)
    private BigDecimal monto;      // permite null si viene vacío
    private String tipo;

    public MovimientoDiario() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }
}
