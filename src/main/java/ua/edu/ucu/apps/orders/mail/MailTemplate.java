package ua.edu.ucu.apps.orders.mail;

/** Strategy: how a letter of one kind is written for a given client. */
public interface MailTemplate {
    int ADULT_AGE = 18;

    Mail create(Client client);

    /** "Hi Taras!" for clients under 18, otherwise "Dear Mr. Taras," / "Dear Ms. Olena,". */
    static String greeting(Client client) {
        if (client.getAge() < ADULT_AGE) {
            return "Hi " + client.getName() + "!";
        }
        String title = client.getSex() == Sex.FEMALE ? "Ms." : "Mr.";
        return "Dear " + title + " " + client.getName() + ",";
    }
}
