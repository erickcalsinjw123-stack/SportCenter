package com.sportcenter.sportcenter.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PagoResponse {

    private Integer idPago;
    private Integer idReserva;
    private String nombreCliente;
    private String nombreCancha;
    private BigDecimal monto;
    private LocalDateTime fechaPago;
    private String metodo;
    private String estado;

    public PagoResponse(
            Integer idPago,
            Integer idReserva,
            String nombreCliente,
            String nombreCancha,
            BigDecimal monto,
            LocalDateTime fechaPago,
            String metodo,
            String estado) {

        this.idPago = idPago;
        this.idReserva = idReserva;
        this.nombreCliente = nombreCliente;
        this.nombreCancha = nombreCancha;
        this.monto = monto;
        this.fechaPago = fechaPago;
        this.metodo = metodo;
        this.estado = estado;
    }

    public Integer getIdPago() {
        return idPago;
    }

    public Integer getIdReserva() {
        return idReserva;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public String getNombreCancha() {
        return nombreCancha;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public LocalDateTime getFechaPago() {
        return fechaPago;
    }

    public String getMetodo() {
        return metodo;
    }

    public String getEstado() {
        return estado;
    }
}