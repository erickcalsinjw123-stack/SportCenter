package com.sportcenter.sportcenter.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class PagoRequest {

    @NotBlank(message = "Debes seleccionar un medio de pago")
    @Pattern(
        regexp = "BCP|YAPE|PLIN|INTERBANK|EFECTIVO|TARJETA|BBVA|SCOTIABANK|OTRO",
        message = "El medio de pago no es válido"
    )
    private String metodo;

    @Size(max = 50, message = "El medio personalizado no puede superar 50 caracteres")
    private String otroMetodo;

    public PagoRequest() {
    }

    public String getMetodo() {
        return metodo;
    }

    public void setMetodo(String metodo) {
        this.metodo = metodo;
    }

    public String getOtroMetodo() {
        return otroMetodo;
    }

    public void setOtroMetodo(String otroMetodo) {
        this.otroMetodo = otroMetodo;
    }
}