package com.api.AppCitas.dto;

import com.api.AppCitas.enums.Distrito;
import com.api.AppCitas.enums.TipoChica;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Set;

@Data
@Builder
public class ChicaResponseDTO {
    private Long id;
    private String nombreArtistico;
    private BigDecimal tarifaHora;
    private int horasMinimas;
    private int horasMaximas;
    private int edad;
    private String telefono;
    private Set<Distrito> distritosDisponibles;
    private Set<TipoChica> tipos;
    private String descripcion;

}
