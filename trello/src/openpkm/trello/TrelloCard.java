/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.trello;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import openpkm.base.DescriptionProviderExt;
import openpkm.base.PropertiesProvider;
import openpkm.base.Source;
import openpkm.base.StateSupport;
import openpkm.base.TitleProviderExt;

/**
 *
 * @author Rok Koren
 */
public interface TrelloCard extends Source, PropertiesProvider, StateSupport, TitleProviderExt, DescriptionProviderExt
{    
    String getBoardID();
    String getListID();
    String getCardID();
    String getCardName();
    void setCardName(String name);
    String getCardDescription(); 
    void setCardDescription(String desc);
    Integer getCardPosition();
    Boolean isCardClosed();
    void setCardClosed(Boolean closed);      
    Boolean isCardSubsribed();
    Boolean isCardPinned();    
    Boolean isCardDueComplete(); 
    void setCardDueComplete(Boolean complete);     
    LocalDate getCardStartDate();
    void setCardStartDate(LocalDate date);        
    LocalDate getCardDueDate();
    void setCardDueDate(LocalDate date);
    Boolean isCardTemplate(); 
    LocalDateTime getDateLastActivity();
    String getCardRole();
    List<String> getCardLabelsID();
    void setCardLabelsID(List<String> ids);
    String getCardUrl();
    String getCardShortUrl();
    String getAttachments();
    void setAttachments(String attachments);
    
    /*
    String getCardDescription();    
    LocalDate getDueDate();
    List<TrelloLabel> getLabels();    
    boolean isClosed();
    boolean isSubscribed();
    boolean isDueComplete();
    void setDueComplete(boolean complete); 
    void delete();    
    */
}
