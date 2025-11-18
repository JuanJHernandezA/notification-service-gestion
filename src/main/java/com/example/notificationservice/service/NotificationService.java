package com.example.notificationservice.service;

import com.example.notificationservice.entity.Notification;
import jakarta.persistence.EntityManager;


import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.util.List;

@Service
public class NotificationService {
    

    @PersistenceContext
    private EntityManager entityManager;

    
    @Transactional
    public void addNotification(Notification nuevaNotificacion) {
        entityManager.persist(nuevaNotificacion);
    }

    
    public List<Notification> listarNotificacionesPorPsicologo(Long idPsicologo) {
        return entityManager.createQuery(
                "SELECT n FROM Notification n WHERE n.idPsicologo = :idPsicologo",
                Notification.class
        )
        .setParameter("idPsicologo", idPsicologo)
        .getResultList();
    }

    public List<Notification> listarNotificacionesPorCliente(Long idCliente) {
        return entityManager.createQuery(
                "SELECT n FROM Notification n WHERE n.idCliente = :idCliente ",
                Notification.class
        )
        .setParameter("idCliente", idCliente)
        .getResultList();
    }

    
    @Transactional
    public void eliminarNotificacion(Long id) {
        Notification notificacion = entityManager.find(Notification.class, id);
        if (notificacion != null) {
            entityManager.remove(notificacion);
        } else {
            throw new RuntimeException("Notificación no encontrada con id: " + id);
        }
    }

    @Transactional
    public Notification actualizarNotificacion(Long id, Notification notificacionActualizada) {
        Notification existente = entityManager.find(Notification.class, id);
        if (existente == null) {
            throw new RuntimeException("Notificación no encontrada con id: " + id);
        }

        existente.setMessage(notificacionActualizada.getMessage());
        existente.setFecha(notificacionActualizada.getFecha());
        existente.setIdCliente(notificacionActualizada.getIdCliente());
        existente.setIdPsicologo(notificacionActualizada.getIdPsicologo());

        
        return entityManager.merge(existente);
    }

}
