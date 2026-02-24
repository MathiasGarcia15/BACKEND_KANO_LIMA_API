package com.api.AppCitas.service;

import com.api.AppCitas.dto.CitaDetalleDTO;
import com.api.AppCitas.dto.CitaResponseDTO;
import com.api.AppCitas.dto.CrearCitaRequestDTO;
import com.api.AppCitas.entity.Chica;
import com.api.AppCitas.entity.Cita;
import com.api.AppCitas.entity.Usuario;
import com.api.AppCitas.enums.EstadoCita;
import com.api.AppCitas.mapper.CitaMapper;
import com.api.AppCitas.repository.ChicaRepository;
import com.api.AppCitas.repository.CitaRepository;
import com.api.AppCitas.repository.DisponibilidadRepository;
import com.api.AppCitas.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class CitaServiceImpl implements CitaService{

    private final CitaRepository citaRepository;
    private final UsuarioRepository usuarioRepository;
    private final ChicaRepository chicaRepository;
    private final DisponibilidadRepository disponibilidadRepository;

    @Override
    public CitaResponseDTO crearCita(CrearCitaRequestDTO request) {

        log.info("🔵 ========== INICIANDO CREACIÓN DE CITA ==========");
        log.info("📥 Request recibido: {}", request);

        try {
            // 1️⃣ Usuario
            log.info("1️⃣ Buscando usuario con ID: {}", request.getUsuarioId());
            Usuario usuario = usuarioRepository.findById(request.getUsuarioId())
                    .orElseThrow(() -> {
                        log.error("❌ Usuario no encontrado: {}", request.getUsuarioId());
                        return new RuntimeException("Usuario no existe");
                    });
            log.info("✅ Usuario encontrado: {}", usuario.getNombres(), " ", usuario.getApellidos());

            // 2️⃣ Chica
            log.info("2️⃣ Buscando chica con ID: {}", request.getChicaId());
            Chica chica = chicaRepository.findById(request.getChicaId())
                    .orElseThrow(() -> {
                        log.error("❌ Chica no encontrada: {}", request.getChicaId());
                        return new RuntimeException("Chica no existe");
                    });
            log.info("✅ Chica encontrada: {} - Horas: {}-{}",
                    chica.getNombreArtistico(),
                    chica.getHorasMinimas(),
                    chica.getHorasMaximas());

            // 3️⃣ Validar horas mínimas y máximas
            log.info("3️⃣ Validando horas solicitadas: {} (Rango permitido: {}-{})",
                    request.getHoras(), chica.getHorasMinimas(), chica.getHorasMaximas());

            if (request.getHoras() < chica.getHorasMinimas() ||
                    request.getHoras() > chica.getHorasMaximas()) {
                log.error("❌ Horas fuera de rango: {} (permitido: {}-{})",
                        request.getHoras(), chica.getHorasMinimas(), chica.getHorasMaximas());
                throw new RuntimeException(
                        String.format("Horas fuera del rango permitido (%d-%d)",
                                chica.getHorasMinimas(), chica.getHorasMaximas())
                );
            }
            log.info("✅ Horas válidas");

            // Validar distrito
            log.info("4️⃣ Validando distrito: {} (Disponibles: {})",
                    request.getDistrito(), chica.getDistritosDisponibles());

            if (!chica.getDistritosDisponibles().contains(request.getDistrito())) {
                log.error("❌ Distrito no disponible: {} (Disponibles: {})",
                        request.getDistrito(), chica.getDistritosDisponibles());
                throw new RuntimeException(
                        "La chica no atiende en el distrito seleccionado: " + request.getDistrito()
                );
            }
            log.info("✅ Distrito válido");

            // 4️⃣ Calcular hora fin
            LocalTime horaFin = request.getHoraInicio().plusHours(request.getHoras());
            log.info("5️⃣ Horario calculado: {} - {} ({} horas)",
                    request.getHoraInicio(), horaFin, request.getHoras());

            // 5️⃣ Validar disponibilidad REAL
            DayOfWeek diaSemana = request.getFecha().getDayOfWeek();
            log.info("6️⃣ Validando disponibilidad para día: {} ({})",
                    diaSemana, request.getFecha());

            boolean disponible = disponibilidadRepository.existeDisponibilidadValida(
                    chica.getId(),
                    diaSemana,
                    request.getHoraInicio(),
                    horaFin
            );

            log.info("   Disponibilidad resultado: {}", disponible);

            if (!disponible) {
                log.error("❌ La chica NO está disponible en ese horario");
                log.error("   Día: {}, Hora inicio: {}, Hora fin: {}",
                        diaSemana, request.getHoraInicio(), horaFin);
                throw new RuntimeException(
                        String.format("La chica no está disponible el %s de %s a %s",
                                diaSemana, request.getHoraInicio(), horaFin)
                );
            }
            log.info("✅ Horario disponible");

            // 6️⃣ Validar cruce con otras citas
            log.info("7️⃣ Verificando cruces de horario...");
            boolean cruce = citaRepository.existeCruceHorario(
                    chica.getId(),
                    request.getFecha(),
                    request.getHoraInicio(),
                    horaFin
            );

            log.info("   Cruce de horarios resultado: {}", cruce);

            if (cruce) {
                log.error("❌ Ya existe una cita en ese horario");
                throw new RuntimeException(
                        String.format("El horario %s - %s ya está reservado para %s",
                                request.getHoraInicio(), horaFin, request.getFecha())
                );
            }
            log.info("✅ No hay cruces de horario");

            // 7️⃣ Calcular precios
            BigDecimal total = chica.getTarifaHora()
                    .multiply(BigDecimal.valueOf(request.getHoras()));

            log.info("8️⃣ Precio calculado: S/ {} x {} horas = S/ {}",
                    chica.getTarifaHora(), request.getHoras(), total);

            // 8️⃣ Crear cita
            log.info("9️⃣ Creando registro de cita...");
            Cita cita = Cita.builder()
                    .codigoCita(UUID.randomUUID())
                    .usuario(usuario)
                    .chica(chica)
                    .distritoElegido(request.getDistrito())
                    .fecha(request.getFecha())
                    .horaInicio(request.getHoraInicio())
                    .horaFin(horaFin)
                    .horasReservadas(request.getHoras())
                    .precioHora(chica.getTarifaHora())
                    .total(total)
                    .fechaCompra(LocalDateTime.now())
                    .estado(EstadoCita.PENDIENTE)
                    .telefonoDesbloqueado(false)
                    .build();

            log.info("   Código generado: {}", cita.getCodigoCita());
            log.info("   Estado: {}", cita.getEstado());

            citaRepository.save(cita);
            log.info("✅ Cita guardada exitosamente con ID: {}", cita.getId());

            CitaResponseDTO response = CitaMapper.toResponse(cita);
            log.info("🎉 ========== CITA CREADA EXITOSAMENTE ==========");
            log.info("📤 Response: {}", response);

            return response;

        } catch (Exception e) {
            log.error("❌ ========== ERROR AL CREAR CITA ==========");
            log.error("Error: {}", e.getMessage(), e);
            throw e;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public CitaResponseDTO obtenerPorCodigo(UUID codigoCita) {
        log.info("🔍 Buscando cita con código: {}", codigoCita);

        Cita cita = citaRepository.findByCodigoCita(codigoCita)
                .orElseThrow(() -> {
                    log.error("❌ Cita no encontrada: {}", codigoCita);
                    return new RuntimeException("Cita no encontrada");
                });

        log.info("✅ Cita encontrada: ID {}", cita.getId());
        return CitaMapper.toResponse(cita);
    }


    @Override
    public List<CitaDetalleDTO> obtenerCitasPorUsuario(Long usuarioId) {
        log.info("📋 Obteniendo citas del usuario: {}", usuarioId);

        List<Cita> citas = citaRepository.findByUsuarioIdOrderByFechaDesc(usuarioId);

        log.info("✅ Encontradas {} citas", citas.size());

        return citas.stream()
                .map(this::convertirACitaDetalleDTO)
                .collect(Collectors.toList());
    }

    private CitaDetalleDTO convertirACitaDetalleDTO(Cita cita) {
        CitaDetalleDTO dto = new CitaDetalleDTO();
        dto.setId(cita.getId());
        dto.setCodigoCita(cita.getCodigoCita() != null ? cita.getCodigoCita().toString() : null);
        dto.setFecha(cita.getFecha());
        dto.setHoraInicio(cita.getHoraInicio());
        dto.setHoraFin(cita.getHoraFin());
        dto.setHoras(cita.getHorasReservadas());
        dto.setDistrito(cita.getDistritoElegido() != null ? cita.getDistritoElegido().name() : "");
        dto.setEstado(cita.getEstado());
        dto.setTotal(cita.getTotal());
        dto.setFechaCreacion(cita.getFechaCompra());

        // Datos de la chica
        if (cita.getChica() != null) {
            dto.setChicaId(cita.getChica().getId());
            dto.setNombreChica(cita.getChica().getNombreArtistico());
            dto.setEdadChica(cita.getChica().getEdad());

            // ✅ SOLO si la cita está CONFIRMADA, mostrar teléfono
            if (cita.getEstado() == EstadoCita.PAGADA) {
                dto.setTelefonoChica(cita.getChica().getTelefono());
            }
        }

        return dto;
    }
}
