# Order Service: Strategy and Observer, with real e-mail (Lab 13, Java part)

The flower shop now takes orders. A customer pays by card or PayPal, chooses Ukrposhta or DHL,
and gets an e-mail at every step. The shop also sends birthday and gift letters, written
differently for different customers. The e-mails really go out over SMTP: locally and in CI they
land in **Mailpit**, a fake mail server with a web inbox.

| Part | What you build | Pattern |
|---|---|---|
| 1 | `CreditCardPaymentStrategy`, `PayPalPaymentStrategy`, `PostDeliveryStrategy`, `DhlDeliveryStrategy`, `Order` | **Strategy** |
| 2 | `OrderObserver` subscribers in `Order`, `EmailOrderNotifier` | **Observer** |
| 3 | `Client`, `MailTemplate.greeting`, `BirthdayMail`, `GiftMail`, `MailTemplates`, `MailBox` | **Strategy** (picked by a code) |

Ready for you, do not change: the interfaces, `Item`, `Mail`, `MailInfo`, `InMemoryMailSender`,
`SmtpMailSender`. Every class you need to write has `TODO` in it, and the tests say exactly what is
expected. **The lab is done when `mvn verify` is green locally and in GitHub Actions.**

## Getting started

1. Click **Use this template → Create a new repository** (public, your own account).
2. Run the tests and the demo:

```bash
docker compose run --rm test   # all tests, including SmtpMailSenderIT that sends a letter to Mailpit
docker compose up --build app  # the demo: an order and two letters; then open http://localhost:8025
```

With Java 21 and Maven installed, `mvn verify` runs the unit tests; the SMTP test is skipped unless
`MAILPIT_URL` is set (start Mailpit with `docker compose up -d mailpit`, then
`SMTP_HOST=localhost MAILPIT_URL=http://localhost:8025 mvn verify`).

### Sending to a real mailbox

`SmtpMailSender.fromEnvironment()` reads `SMTP_HOST`, `SMTP_PORT`, `SMTP_USER`, `SMTP_PASSWORD`,
`SMTP_STARTTLS` and `MAIL_FROM`. For example, with a Gmail app password
(Google Account → Security → App passwords):

```bash
SMTP_HOST=smtp.gmail.com SMTP_PORT=587 SMTP_STARTTLS=true \
SMTP_USER=you@gmail.com SMTP_PASSWORD='app password' MAIL_FROM=you@gmail.com \
java -jar target/order-service-1.0.0.jar
```

Mailjet, Brevo or SendGrid work the same way through their SMTP relay. **Never commit passwords:**
keep them in environment variables or in GitHub Secrets.

## Part 1. Strategy: payment and delivery

![Decorator and Strategy](docs/diagram.png)

* `CreditCardPaymentStrategy(cardNumber)`: 16 digits (spaces allowed) that pass the
  [Luhn check](https://en.wikipedia.org/wiki/Luhn_algorithm); `pay(amount)` returns `false` for a
  bad card or a non-positive amount; `getCharged()` is the total paid.
* `PayPalPaymentStrategy(email)`: the account must look like an e-mail address.
* `PostDeliveryStrategy` / `DhlDeliveryStrategy`: `deliver(items)` returns a tracking note that
  starts with `Ukrposhta` / `DHL`.
* `Order` keeps items (`addItem`, `removeItem`, `calculateTotalPrice`), a payment and a delivery
  strategy that can be replaced at any time, and `processOrder()`: pay the total, then deliver.
  Without both strategies, or with no items, it throws `IllegalStateException`. A declined payment
  sets `PAYMENT_FAILED` and returns `false`; otherwise the status becomes `PAID`, then `SHIPPED`.

Questions: how does `Order` know which payment it uses? What would the code look like with
`if (paymentType.equals("card")) ... else if ...`, and what happens when Apple Pay is added?

## Part 2. Observer: tell everyone who cares

`Order.subscribe(observer)` / `unsubscribe(observer)`. On every status change, each subscribed
`OrderObserver` gets `update(order, status)`, in order: `PAID`, then `SHIPPED`.
`EmailOrderNotifier(client, sender)` is an observer that e-mails `"Order #<id>: <STATUS>"`.

Questions: the order does not know that e-mails exist. Why is that good? Add an observer of your
own (a log line, an SMS stub, a Telegram bot) without changing `Order`.

## Part 3. Letters: one strategy per kind of letter

* `Client(name, age, sex, email)`: the `id` is assigned automatically, in order, from 0.
* `MailTemplate.greeting(client)`: `"Hi Taras!"` under 18, otherwise `"Dear Mr. Taras,"` /
  `"Dear Ms. Olena,"`.
* `BirthdayMail`: subject contains `birthday`; `GiftMail`: subject `A gift for you`, the gift is
  chocolates under 18 and wine otherwise. Both bodies start with the greeting.
* `MailTemplates` maps a `MailCode` to its template; a new kind of letter is one new class plus one
  `register(...)` call, never a `switch`.
* `MailBox(templates, sender)`: `addMailInfo`, `size`, `sendAll()` sends every letter once,
  empties the box and returns how many were sent.

## What to submit

The link to your repository goes into Moodle together with the Python project (`ooad-workflow`).
The last commit before the deadline is graded:

* all the tests pass in **GitHub Actions** (green check), including `SmtpMailSenderIT`;
* you did not change the given tests (you may add your own);
* `ANSWERS.md` with short answers to the questions above, and a screenshot of your letters in
  Mailpit (`docs/mailpit.png`).
