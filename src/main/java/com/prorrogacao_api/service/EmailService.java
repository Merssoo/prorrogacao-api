package com.prorrogacao_api.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

@Service
@RequiredArgsConstructor
public class EmailService {

    private static final int CODE_VALIDITY_MINUTES = 15;

    private final JavaMailSender mailSender;
    private final SpringTemplateEngine templateEngine;

    public void sendVerificationCode(String name, String toEmail, String code) {
        Context context = new Context();
        context.setVariable("name", name);
        context.setVariable("code", code);
        context.setVariable("validityMinutes", CODE_VALIDITY_MINUTES);
        send(toEmail, "Confirme seu e-mail - Prorrogação", "verification-code-email", context);
    }

    public void sendAccountLockedWarning(String name, String toEmail) {
        Context context = new Context();
        context.setVariable("name", name);
        context.setVariable("lockMinutes", 15);
        send(toEmail, "Sua conta foi bloqueada temporariamente - Prorrogação", "account-locked-email", context);
    }

    public void sendPasswordResetCode(String name, String toEmail, String code) {
        Context context = new Context();
        context.setVariable("name", name);
        context.setVariable("code", code);
        context.setVariable("validityMinutes", CODE_VALIDITY_MINUTES);
        send(toEmail, "Redefinição de senha - Prorrogação", "forgot-password-email", context);
    }

    private void send(String toEmail, String subject, String template, Context context) {
        String html = templateEngine.process(template, context);

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, "UTF-8");
            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setText(html, true);
            mailSender.send(message);
        } catch (MessagingException e) {
            throw new IllegalStateException("Falha ao montar e-mail.", e);
        }
    }
}
