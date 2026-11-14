package com.sportcenter.sportcenter.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ReservaResponse {

    private Integer idReserva;
    private Integer idCliente;
    private String nombreCliente;
    private Integer idCancha;
    private String nombreCancha;
    private Integer idUsuario;
    private String deporte;
    private LocalDateTime fechaInicio;
    private LocalDateTime fechaFin;
    private BigDecimal precioTotal;
    private String estado;
    private LocalDateTime fechaRegistro;

    public ReservaResponse(
            Integer idReserva,
            Integer idCliente,
            String nombreCliente,
            Integer idCancha,
            String nombreCancha,
            Integer idUsuario,
            String deporte,
            LocalDateTime fechaInicio,
            LocalDateTime fechaFin,
            BigDecimal precioTotal,
            String estado,
            LocalDateTime fechaRegistro) {

        this.idReserva = idReserva;
        this.idCliente = idCliente;
        this.nombreCliente = nombreCliente;
        this.idCancha = idCancha;
        this.nombreCancha = nombreCancha;
        this.idUsuario = idUsuario;
        this.deporte = deporte;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.precioTotal = precioTotal;
        this.estado = estado;
        this.fechaRegistro = fechaRegistro;
    }

    public Integer getIdReserva() {
        return idReserva;
    }

    public Integer getIdCliente() {
        return idCliente;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public Integer getIdCancha() {
        return idCancha;
    }

    public String getNombreCancha() {
        return nombreCancha;
    }

    public Integer getIdUsuario() {
        return idUsuario;
    }

    public String getDeporte() {
        return deporte;
    }

    public LocalDateTime getFechaInicio() {
        return fechaInicio;
    }

    public LocalDateTime getFechaFin() {
        return fechaFin;
    }

    public BigDecimal getPrecioTotal() {
        return precioTotal;
    }

    public String getEstado() {
        return estado;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }
}
