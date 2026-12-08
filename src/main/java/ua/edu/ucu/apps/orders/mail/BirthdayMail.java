package ua.edu.ucu.apps.orders.mail;

/** A birthday letter. */
public class BirthdayMail implements MailTemplate {
    @Override
    public Mail create(Client client) {
        String body = MailTemplate.greeting(client)
                + "\n\nHappy birthday! The whole Flower Store team wishes you a wonderful year."
                + "\nA bouquet of your choice is 20% off all this week."
                + "\n\nThe Flower Store";
        return new Mail(client.getEmail(), "Happy birthday, " + client.getName() + "!", body);
    }
}
