package com.example.notificationservice.service;

import com.example.notificationservice.entity.Notification;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DataJpaTest
@Import(NotificationService.class)
class NotificationServiceTest {

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private TestEntityManager testEntityManager;

    @Test
    void addNotification_deberiaPersistirEntidad() {
        Notification nueva = new Notification(1L, 2L, LocalDate.of(2024, 6, 1), "Recordatorio");

        notificationService.addNotification(nueva);
        testEntityManager.flush();

        Notification encontrada = testEntityManager.find(Notification.class, nueva.getId());
        assertThat(encontrada).isNotNull();
        assertThat(encontrada.getMessage()).isEqualTo("Recordatorio");
    }

    @Test
    void listarNotificacionesPorPsicologo_deberiaRetornarLista() {
        persistNotification(1L, 3L, "Psicologo 1");
        persistNotification(1L, 4L, "Psicologo 1 bis");
        persistNotification(99L, 3L, "Otro psicologo");

        List<Notification> resultado = notificationService.listarNotificacionesPorPsicologo(1L);

        assertThat(resultado).hasSize(2);
        assertThat(resultado).allMatch(n -> n.getIdPsicologo().equals(1L));
    }

    @Test
    void listarNotificacionesPorCliente_deberiaRetornarLista() {
        persistNotification(1L, 7L, "Cliente 7");
        persistNotification(2L, 7L, "Cliente 7 bis");
        persistNotification(2L, 8L, "Cliente 8");

        List<Notification> resultado = notificationService.listarNotificacionesPorCliente(7L);

        assertThat(resultado).hasSize(2);
        assertThat(resultado).allMatch(n -> n.getIdCliente().equals(7L));
    }

    @Test
    void eliminarNotificacion_existente_deberiaRemover() {
        Notification guardada = persistNotification(4L, 5L, "Eliminar");

        notificationService.eliminarNotificacion(guardada.getId());
        testEntityManager.flush();

        Notification encontrada = testEntityManager.find(Notification.class, guardada.getId());
        assertThat(encontrada).isNull();
    }

    @Test
    void eliminarNotificacion_inexistente_deberiaLanzarExcepcion() {
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> notificationService.eliminarNotificacion(999L));

        assertThat(exception.getMessage()).contains("Notificación no encontrada");
    }

    @Test
    void actualizarNotificacion_existente_deberiaRetornarEntidadActualizada() {
        Notification guardada = persistNotification(10L, 20L, "Original");
        Notification cambios = new Notification(30L, 40L, LocalDate.of(2024, 8, 1), "Actualizada");

        Notification resultado = notificationService.actualizarNotificacion(guardada.getId(), cambios);

        assertThat(resultado.getMessage()).isEqualTo("Actualizada");
        assertThat(resultado.getIdPsicologo()).isEqualTo(30L);
        assertThat(resultado.getIdCliente()).isEqualTo(40L);
        assertThat(resultado.getFecha()).isEqualTo(LocalDate.of(2024, 8, 1));
    }

    @Test
    void actualizarNotificacion_inexistente_deberiaLanzarExcepcion() {
        Notification cambios = new Notification(1L, 2L, LocalDate.now(), "Nada");

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> notificationService.actualizarNotificacion(1234L, cambios));

        assertThat(exception.getMessage()).contains("Notificación no encontrada");
    }

    private Notification persistNotification(Long idPsicologo, Long idCliente, String mensaje) {
        Notification notification = new Notification(idPsicologo, idCliente, LocalDate.of(2024, 6, 1), mensaje);
        testEntityManager.persist(notification);
        testEntityManager.flush();
        testEntityManager.clear();
        return notification;
    }
}

