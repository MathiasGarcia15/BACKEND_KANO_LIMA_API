package com.api.AppCitas.dto;

import com.api.AppCitas.enums.Distrito;
import com.api.AppCitas.enums.TipoChica;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChicaRequestDTO {
    private String nombreArtistico;
    private String telefono;
    private BigDecimal tarifaHora;
    private int horasMinimas;
    private int horasMaximas;
    private String descripcion;
    @NotNull
    private int edad;
    private Set<TipoChica> tipos;
    private Set<Distrito> distritosDisponibles;
}
