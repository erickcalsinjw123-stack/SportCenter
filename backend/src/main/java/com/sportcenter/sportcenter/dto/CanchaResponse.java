
package com.sportcenter.sportcenter.dto;

import java.math.BigDecimal;

public class CanchaResponse {

    private Integer idCancha;
    private String nombre;
    private BigDecimal precioHora;
    private String estado;
    private long totalReservas;

    public CanchaResponse() {
    }

    public CanchaResponse(
            Integer idCancha,
            String nombre,
            BigDecimal precioHora,
            String estado,
            long totalReservas) {

        this.idCancha = idCancha;
        this.nombre = nombre;
        this.precioHora = precioHora;
        this.estado = estado;
        this.totalReservas = totalReservas;
    }

    public Integer getIdCancha() {
        return idCancha;
    }

    public void setIdCancha(Integer idCancha) {
        this.idCancha = idCancha;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public BigDecimal getPrecioHora() {
        return precioHora;
    }

    public void setPrecioHora(BigDecimal precioHora) {
        this.precioHora = precioHora;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public long getTotalReservas() {
        return totalReservas;
    }

    public void setTotalReservas(long totalReservas) {
        this.totalReservas = totalReservas;
    }
}
