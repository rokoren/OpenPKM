/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/NetBeansModuleDevelopment-files/contextAction.java to edit this template
 */
package openpkm.core.trello;

import static jakarta.mail.Message.RecipientType.TO;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.util.logging.Logger;
import openpkm.base.LinkProvider;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.openide.awt.ActionID;
import org.openide.awt.ActionReference;
import org.openide.awt.ActionRegistration;
import org.openide.util.NbBundle.Messages;
import org.simplejavamail.api.email.Email;
import org.simplejavamail.api.mailer.Mailer;
import org.simplejavamail.api.mailer.config.TransportStrategy;
import org.simplejavamail.email.EmailBuilder;
import org.simplejavamail.mailer.MailerBuilder;
import org.simplejavamail.recipient.RecipientBuilder;

@ActionID(
        category = "OpenPKM/Trello",
        id = "openpkm.core.trello.TrelloInboxAction"
)
@ActionRegistration(
        iconBase = "openpkm/core/resources/trello-logo-icon.png",
        displayName = "#CTL_TrelloInboxAction"
)
@ActionReference(path = "Toolbars/OpenPKM", position = -100)
@Messages("CTL_TrelloInboxAction=Inbox")
public final class TrelloInboxAction implements ActionListener 
{
    private static final Logger LOG = Logger.getLogger(TrelloInboxAction.class.getName());  
    
    private final LinkProvider provider;

    public TrelloInboxAction(LinkProvider provider) 
    {
        this.provider = provider;
    }

    @Override
    public void actionPerformed(ActionEvent ev) 
    {
        try
        {
            Document document = Jsoup.connect(provider.getLink()).ignoreContentType(true).get();
            Jsoup.connect(provider.getLink()).ignoreContentType(true).get().title();
            
            Email email = EmailBuilder.startingBlank()
                    .from("Rok Koren", "rokoren@yahoo.com")
                    .withRecipients(new RecipientBuilder()
                            .withName("Recipient")
                            .withAddress("inbox@app.trello.com")
                            .withType(TO)
                            .build())
                    .withSubject(document.title())
                    .withPlainText(provider.getLink())
                    .buildEmail();

            Mailer mailer = MailerBuilder
                    .withSMTPServer(
                            System.getenv("smtp.gmail.com"),
                            465,
                            System.getenv("SMTP_USER"),
                            System.getenv("SMTP_PASSWORD"))
                    .withTransportStrategy(TransportStrategy.SMTP_TLS)
                    .buildMailer();

            mailer.sendMail(email);               
        }
        catch(IOException e)
        {
            LOG.warning(e.getMessage());
        }
    }
}
