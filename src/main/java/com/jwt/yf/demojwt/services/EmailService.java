package com.jwt.yf.demojwt.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * Servicio para enviar correos electrónicos
 * Utiliza JavaMailSender de Spring Boot para el envío de emails
 */
@Service
@RequiredArgsConstructor
@Slf4j  // Para logging (registrar eventos en consola)
public class EmailService {

    // Inyección de dependencia: Spring nos proporciona el objeto para enviar emails
    private final JavaMailSender mailSender;

    // Leemos el email del remitente desde application.properties
    @Value("${spring.mail.username}")
    private String fromEmail;

    /**
     * Envía un email de bienvenida cuando un usuario se registra exitosamente
     * 
     * @param toEmail Email del destinatario (usuario registrado)
     * @param username Nombre de usuario registrado
     * 
     * @Async: Este método se ejecuta en un hilo separado para no bloquear el registro
     *         El usuario recibe su token inmediatamente sin esperar que se envíe el email
     */
    @Async
    public void sendWelcomeEmail(String toEmail, String username) {
        try {
            // Registramos en consola que vamos a enviar un email
            log.info("📧 Preparando email de bienvenida para: {}", toEmail);

            // Creamos el mensaje de email
            SimpleMailMessage message = new SimpleMailMessage();
            
            // Configuramos el remitente (quien envía el email)
            message.setFrom(fromEmail);
            
            // Configuramos el destinatario (quien recibe el email)
            message.setTo(toEmail);
            
            // Asunto del email
            message.setSubject("¡Bienvenido a nuestra plataforma! 🎉");
            
            // Cuerpo del email (el mensaje completo)
            message.setText(
                "Hola " + username + ",\n\n" +
                "¡Tu registro ha sido exitoso! 🎊\n\n" +
                "Gracias por unirte a nuestra plataforma. Tu cuenta ha sido creada correctamente.\n\n" +
                "Detalles de tu cuenta:\n" +
                "- Usuario: " + username + "\n" +
                "- Email: " + toEmail + "\n\n" +
                "Ya puedes iniciar sesión y comenzar a usar todos nuestros servicios.\n\n" +
                "Si tienes alguna pregunta, no dudes en contactarnos.\n\n" +
                "¡Bienvenido a bordo!\n\n" +
                "Saludos,\n" +
                "El equipo de desarrollo"
            );

            // Enviamos el email
            mailSender.send(message);
            
            // Registramos en consola que el email fue enviado exitosamente
            log.info("✅ Email de bienvenida enviado exitosamente a: {}", toEmail);

        } catch (Exception e) {
            // Si hay un error al enviar el email, lo registramos pero NO detenemos el registro
            // El usuario ya está registrado, el email es solo una notificación adicional
            log.error("❌ Error al enviar email de bienvenida a {}: {}", toEmail, e.getMessage());
        }
    }

    /**
     * Envía un email de confirmación de login
     * 
     * @param toEmail Email del usuario que hizo login
     * @param username Nombre de usuario
     */
    @Async
    public void sendLoginNotificationEmail(String toEmail, String username) {
        try {
            log.info("📧 Preparando email de notificación de login para: {}", toEmail);

            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("Nuevo inicio de sesión detectado 🔐");
            message.setText(
                "Hola " + username + ",\n\n" +
                "Se ha detectado un nuevo inicio de sesión en tu cuenta.\n\n" +
                "Si fuiste tú, puedes ignorar este mensaje.\n" +
                "Si NO reconoces este inicio de sesión, te recomendamos cambiar tu contraseña inmediatamente.\n\n" +
                "Saludos,\n" +
                "El equipo de seguridad"
            );

            mailSender.send(message);
            log.info("✅ Email de notificación de login enviado a: {}", toEmail);

        } catch (Exception e) {
            log.error("❌ Error al enviar email de login a {}: {}", toEmail, e.getMessage());
        }
    }
}
