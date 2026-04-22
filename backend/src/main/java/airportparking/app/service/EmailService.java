package airportparking.app.service;

import com.resend.Resend;
import com.resend.core.exception.ResendException;
import com.resend.services.emails.model.CreateEmailOptions;
import airportparking.app.database.entity.Order;
import airportparking.app.database.entity.PaymentHistory;
import airportparking.app.exception.BadRequestException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Service
public class EmailService {

    private final Resend resend;
    private final SpringTemplateEngine emailTemplateEngine;

    @Value("${resend.from}")
    private String fromEmail;

    public EmailService(@Value("${resend.api-key}") String apiKey,
                        @Qualifier("emailTemplateEngine") SpringTemplateEngine emailTemplateEngine) {
        this.resend = new Resend(apiKey);
        this.emailTemplateEngine = emailTemplateEngine;
    }

    public void sendOrderReceipt(Order order) {
        String toEmail = order.getReservation().getCustomer().getEmail();
        if (toEmail == null || toEmail.isBlank()) {
            throw new BadRequestException("Customer has no email address");
        }

        String lang = order.getReservation().getCustomer().getLanguage();
        if (lang == null) lang = "hu";
        Locale locale = Locale.forLanguageTag(lang);

        BigDecimal totalPaid = order.getPayments().stream()
                .map(PaymentHistory::getAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal remaining = (order.getTotalPrice() != null ? order.getTotalPrice() : BigDecimal.ZERO)
                .subtract(totalPaid);

        Context ctx = new Context(locale);
        ctx.setVariable("reservation", order.getReservation());
        ctx.setVariable("customer",    order.getReservation().getCustomer());
        ctx.setVariable("order",       order);
        ctx.setVariable("billingInfo", order.getBillingInformation());
        ctx.setVariable("remaining",   remaining);
        ctx.setVariable("dateFormat",  "en".equals(lang) ? "dd/MM/yyyy" : "yyyy. MM. dd.");

        String html = emailTemplateEngine.process("receipt", ctx);

        String subject = "en".equals(lang)
                ? "Parking receipt — reservation " + order.getReservation().getReservationNumber()
                : "Parkolási nyugta — " + order.getReservation().getReservationNumber() + ". foglalás";

        try {
            resend.emails().send(CreateEmailOptions.builder()
                    .from(fromEmail)
                    .to(List.of(toEmail))
                    .subject(subject)
                    .html(html)
                    .build());
        } catch (ResendException e) {
            throw new RuntimeException("Failed to send receipt email: " + e.getMessage(), e);
        }
    }

}
