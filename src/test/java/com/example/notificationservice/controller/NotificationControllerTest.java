package com.example.notificationservice.controller;

import com.example.notificationservice.entity.Notification;
import com.example.notificationservice.service.NotificationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class NotificationControllerTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private NotificationServiceStub notificationServiceStub;
    private Notification sampleNotification;

    @BeforeEach
    void setUp() {
        notificationServiceStub = new NotificationServiceStub();
        NotificationController controller = new NotificationController();
        ReflectionTestUtils.setField(controller, "notificationService", notificationServiceStub);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();

        objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
        sampleNotification = new Notification(1L, 2L, LocalDate.of(2024, 6, 1), "Mensaje");
        sampleNotification.setId(5L);
    }

    @Test
    void crearNotificacion_exito() throws Exception {
        mockMvc.perform(post("/api/notification/crear")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleNotification)))
                .andExpect(status().isOk())
                .andExpect(content().string("Notificación creada correctamente"));

        assertThat(notificationServiceStub.recordedNotification).isNotNull();
    }

    @Test
    void crearNotificacion_error() throws Exception {
        notificationServiceStub.addNotificationBehavior = n -> {
            throw new RuntimeException("fallo");
        };

        mockMvc.perform(post("/api/notification/crear")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleNotification)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Error al crear notificación: fallo"));
    }

    @Test
    void listarPorPsicologo_deberiaRetornarLista() throws Exception {
        notificationServiceStub.listarPsicologoBehavior = id -> List.of(sampleNotification);

        mockMvc.perform(get("/api/notification/psicologo/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(5L))
                .andExpect(jsonPath("$[0].message").value("Mensaje"));
    }

    @Test
    void listarPorCliente_deberiaRetornarLista() throws Exception {
        notificationServiceStub.listarClienteBehavior = id -> List.of(sampleNotification);

        mockMvc.perform(get("/api/notification/cliente/{id}", 2L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(5L))
                .andExpect(jsonPath("$[0].message").value("Mensaje"));
    }

    @Test
    void eliminarNotificacion_deberiaResponder204() throws Exception {
        mockMvc.perform(delete("/api/notification/{id}", 5L))
                .andExpect(status().isNoContent());

        assertThat(notificationServiceStub.recordedDeletionId).isEqualTo(5L);
    }

    @Test
    void actualizarNotificacion_deberiaRetornarActualizada() throws Exception {
        notificationServiceStub.actualizarBehavior = (id, notif) -> sampleNotification;

        mockMvc.perform(put("/api/notification/{id}", 5L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleNotification)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5L))
                .andExpect(jsonPath("$.message").value("Mensaje"));
    }

    static class NotificationServiceStub extends NotificationService {
        private Notification recordedNotification;
        private Long recordedDeletionId;

        private Consumer<Notification> addNotificationBehavior = n -> recordedNotification = n;
        private Function<Long, List<Notification>> listarPsicologoBehavior = id -> Collections.emptyList();
        private Function<Long, List<Notification>> listarClienteBehavior = id -> Collections.emptyList();
        private Consumer<Long> eliminarBehavior = id -> recordedDeletionId = id;
        private BiFunction<Long, Notification, Notification> actualizarBehavior = (id, n) -> n;

        @Override
        public void addNotification(Notification nuevaNotificacion) {
            addNotificationBehavior.accept(nuevaNotificacion);
        }

        @Override
        public List<Notification> listarNotificacionesPorPsicologo(Long idPsicologo) {
            return listarPsicologoBehavior.apply(idPsicologo);
        }

        @Override
        public List<Notification> listarNotificacionesPorCliente(Long idCliente) {
            return listarClienteBehavior.apply(idCliente);
        }

        @Override
        public void eliminarNotificacion(Long id) {
            eliminarBehavior.accept(id);
        }

        @Override
        public Notification actualizarNotificacion(Long id, Notification notificacionActualizada) {
            return actualizarBehavior.apply(id, notificacionActualizada);
        }
    }
}

