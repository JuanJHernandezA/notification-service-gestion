package com.example.notificationservice.controller;

import com.example.notificationservice.entity.Notification;
import com.example.notificationservice.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/notification")
@CrossOrigin(origins = "*") 
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    
    @PostMapping("/crear")
    public ResponseEntity<String> crearNotificacion(@RequestBody Notification nuevaNotificacion) {
        try {
            notificationService.addNotification(nuevaNotificacion);
            return ResponseEntity.ok("Notificación creada correctamente");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body("Error al crear notificación: " + e.getMessage());
        }
    }


   @GetMapping("/psicologo/{idPsicologo}")
    public ResponseEntity<List<Notification>> listarNotificacionesPorPsicologo(
            @PathVariable Long idPsicologo
           
    ) {
        List<Notification> notificaciones = notificationService.listarNotificacionesPorPsicologo(idPsicologo);
        return ResponseEntity.ok(notificaciones);
    }

    @GetMapping("/cliente/{idCliente}")
    public ResponseEntity<List<Notification>> listarNotificacionesPorCliente(
            @PathVariable Long idCliente
        
    ) {
        List<Notification> notificaciones = notificationService.listarNotificacionesPorCliente(idCliente);
        return ResponseEntity.ok(notificaciones);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarNotificacion(@PathVariable Long id) {
        notificationService.eliminarNotificacion(id);
        return ResponseEntity.noContent().build(); 
    }

    @PutMapping("/{id}")
    public ResponseEntity<Notification> actualizarNotificacion(
            @PathVariable Long id,
            @RequestBody Notification notificacionActualizada
    ) {
        Notification notificacion = notificationService.actualizarNotificacion(id, notificacionActualizada);
        return ResponseEntity.ok(notificacion);
    }



   
}
