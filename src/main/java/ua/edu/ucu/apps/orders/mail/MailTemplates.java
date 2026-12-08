package ua.edu.ucu.apps.orders.mail;

import java.util.EnumMap;
import java.util.Map;

/**
 * Picks the strategy by mail code. BIRTHDAY and GIFT are registered in the constructor;
 * a code without a template is an IllegalArgumentException.
 */
public class MailTemplates {
    private final Map<MailCode, MailTemplate> templates = new EnumMap<>(MailCode.class);

    public MailTemplates() {
        register(MailCode.BIRTHDAY, new BirthdayMail());
        register(MailCode.GIFT, new GiftMail());
    }

    public final void register(MailCode code, MailTemplate template) {
        if (code == null || template == null) {
            throw new IllegalArgumentException("code and template are required");
        }
        templates.put(code, template);
    }

    public Mail create(MailInfo info) {
        MailTemplate template = templates.get(info.mailCode());
        if (template == null) {
            throw new IllegalArgumentException("no template for " + info.mailCode());
        }
        return template.create(info.client());
    }
}
