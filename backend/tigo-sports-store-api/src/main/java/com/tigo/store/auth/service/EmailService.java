package com.tigo.store.auth.service;

import com.tigo.store.common.constants.AppConstants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final String fromAddress;
    private final String frontendOrigin;

    public EmailService(JavaMailSender mailSender,
                        @Value("${app.mail.from}") String fromAddress,
                        @Value("${app.frontend-origin}") String frontendOrigin) {
        this.mailSender = mailSender;
        this.fromAddress = fromAddress;
        this.frontendOrigin = frontendOrigin;
    }

    public void sendPasswordResetEmail(String toEmail, String rawToken) {
        String resetUrl = frontendOrigin + AppConstants.RESET_PASSWORD_PATH + "?token=" + rawToken;
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(toEmail);
        message.setSubject("Tigo Sports Store - Restablecer contraseña");
        message.setText("""
                Hola,

                Recibimos una solicitud para restablecer tu contraseña.
                Usa el siguiente enlace (válido por %d minutos):

                %s

                Si no solicitaste este cambio, ignora este correo.

                Tigo Sports Store
                """.formatted(AppConstants.PASSWORD_RESET_EXPIRATION_MINUTES, resetUrl));
        mailSender.send(message);
        log.info("Password reset email sent to {}", toEmail);
    }
}
