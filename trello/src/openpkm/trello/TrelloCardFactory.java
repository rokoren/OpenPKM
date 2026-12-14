/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.trello;

import com.julienvey.trello.domain.Card;
import java.util.Properties;
import openpkm.base.SourceFactory;

/**
 *
 * @author Rok Koren
 */
public interface TrelloCardFactory extends SourceFactory<TrelloCard>
{
    String CARD_ROLE_LINK = "link";
    
    String ATTACHMENT_MIME_TYPE_PDF  = "application/pdf";
    String ATTACHMENT_MIME_TYPE_PNG  = "image/png";
    String ATTACHMENT_MIME_TYPE_JPEG = "image/jpeg";      
    
    String PROP_APP_ID                  = "app.id";        
    String PROP_TIME_CREATED            = "time.created";   
    String PROP_ACCOUNT_USERNAME        = "account.username";    
    String PROP_BOARD_ID                = "board.id";
    String PROP_LIST_ID                 = "list.id";
    String PROP_CARD_ID                 = "card.id";
    String PROP_CARD_NAME               = "card.name";
    String PROP_CARD_DESCRIPTION        = "card.description";
    String PROP_CARD_POSITION           = "card.position"; 
    String PROP_CARD_ROLE               = "card.role"; 
    String PROP_CARD_CLOSED             = "card.closed"; 
    String PROP_CARD_SUBSCRIBED         = "card.subscribed";
    String PROP_CARD_PINNED             = "card.pinned";
    String PROP_CARD_TEMPLATE           = "card.template";
    String PROP_CARD_LABELS_ID          = "card.labels.id";
    String PROP_CARD_DUE_COMPLETE       = "card.due.complete";
    String PROP_CARD_START_DATE         = "card.start.date";
    String PROP_CARD_DUE_DATE           = "card.due.date";
    String PROP_CARD_DATE_LAST_ACTIVITY = "card.date.last.activity";
    String PROP_CARD_URL                = "card.url";
    String PROP_CARD_SHORT_URL          = "card.url.short";
    String PROP_CARD_ATTACHMENTS        = "card.attachments";
    String PROP_CARD_CHECK_LISTS        = "card.check.lists";    

    TrelloCard getCard(Properties props);  
    TrelloCardLink getCardLink(Properties props);
    TrelloCard getCard(Card card); 
}
