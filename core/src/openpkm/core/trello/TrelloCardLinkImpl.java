/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package openpkm.core.trello;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.StringJoiner;
import java.util.logging.Logger;
import javax.swing.Action;
import javax.swing.event.ChangeListener;
import openpkm.base.ActionProvider;
import openpkm.base.ChangeSupportProvider;
import openpkm.base.DisplayNameProvider;
import openpkm.base.PropertiesProvider;
import openpkm.base.Source;
import openpkm.trello.TrelloCard;
import openpkm.trello.TrelloCardFactory;
import openpkm.trello.TrelloCardLink;
import openpkm.youtube.YouTubeVideo;
import openpkm.youtube.YouTubeVideoFactory;
import org.openide.util.ChangeSupport;
import org.openide.util.Lookup;
import org.openide.util.lookup.Lookups;
import org.openide.util.lookup.ProxyLookup;
import openpkm.trello.TrelloCardProvider;
import openpkm.trello.TrelloCheckListFactory;

/**
 *
 * @author Rok Koren
 */
public class TrelloCardLinkImpl extends PropertyChangeSupport implements TrelloCardLink
{
    private static final Logger LOG = Logger.getLogger(TrelloCard.class.getName());   
    
    private final Properties props;

    private Lookup lkp;  
    private State state;        

    public TrelloCardLinkImpl(Properties props)
    {
        super(props);
        this.props = props;  
    }     

    @Override
    public Lookup getLookup() 
    {
        if (lkp == null) 
        { 
            List list = new ArrayList();

            list.add(this);
            list.add(new DisplayNameProviderImpl());
            list.add(new CardComplete());
            Lookup lookup = Lookups.fixed(list.toArray(new Object[list.size()]));  

            YouTubeVideoFactory provider = Lookup.getDefault().lookup(YouTubeVideoFactory.class);
            if(provider != null)
            {
                YouTubeVideo video = provider.getVideoBase(props);
                if(video != null)
                {
                    lkp = new ProxyLookup(lookup, Lookups.proxy(video));
                }
            }
        }
        return lkp;
    }         

    // TODO TrelloCard                

    @Override
    public String getAppID() 
    {
        return props.getProperty(PROP_APP_ID);
    }   

    @Override
    public LocalDateTime getTimeCreated() 
    {
        String string = props.getProperty(PROP_TIME_CREATED);
        if(string != null)
        {
            return LocalDateTime.parse(string, DateTimeFormatter.ISO_DATE_TIME);
        }
        return null;
    }  

    @Override
    public String getSourceID()
    {
        return getCardID();
    }

    @Override
    public boolean isModified() 
    {
        return state == State.MODIFIED;
    }

    @Override
    public void markModified()
    {
        State oldValue = state;
        state = State.MODIFIED;      
    }   
    
    @Override
    public boolean isDeleted() 
    {
        return state == State.DELETED;
    }    

    @Override
    public void notifyDeleted()
    {
        State oldValue = state;
        state = State.DELETED;        
    }           

    @Override
    public String getBoardID() 
    {
        return props.getProperty(TrelloCardFactory.PROP_BOARD_ID);
    }    

    @Override
    public String getListID() 
    {
        return props.getProperty(TrelloCardFactory.PROP_LIST_ID);
    } 

    @Override
    public String getCardID() 
    {
        return props.getProperty(TrelloCardFactory.PROP_CARD_ID);
    }   

    @Override
    public String getCardName() 
    {
        return props.getProperty(TrelloCardFactory.PROP_CARD_NAME);
    } 

    @Override
    public void setCardName(String name)
    {
        if(name == null)
        {
            Object oldValue = props.remove(TrelloCardFactory.PROP_CARD_NAME);
            firePropertyChange(TrelloCardFactory.PROP_CARD_NAME, oldValue, name);
        }
        else
        {
            Object oldValue = props.setProperty(TrelloCardFactory.PROP_CARD_NAME, name);
            firePropertyChange(TrelloCardFactory.PROP_CARD_NAME, oldValue, name);            
        }
    } 

    public void addCardNameListener(PropertyChangeListener listener)
    {
        addPropertyChangeListener(TrelloCardFactory.PROP_CARD_NAME, listener);
    }

    public void removeCardNameListener(PropertyChangeListener listener)
    {
        removePropertyChangeListener(TrelloCardFactory.PROP_CARD_NAME, listener);
    }        

    @Override
    public Integer getCardPosition() 
    {
        String string = props.getProperty(TrelloCardFactory.PROP_CARD_POSITION);
        if(string != null)
        {
            try
            {
                return Integer.parseInt(string);                    
            }
            catch(NumberFormatException e)
            {
                LOG.warning(e.getMessage());
            }
        }
        return null;
    }

    @Override
    public Boolean isCardClosed()
    {
        String string = props.getProperty(TrelloCardFactory.PROP_CARD_CLOSED);
        if(string != null)
        {
            return Boolean.parseBoolean(string);
        }
        return null;
    }

    @Override
    public Boolean isCardSubsribed() 
    {
        String string = props.getProperty(TrelloCardFactory.PROP_CARD_SUBSCRIBED);
        if(string != null)
        {
            return Boolean.parseBoolean(string);
        }
        return null;
    }

    @Override
    public Boolean isCardPinned() 
    {
        String string = props.getProperty(TrelloCardFactory.PROP_CARD_PINNED);
        if(string != null)
        {
            return Boolean.parseBoolean(string);
        }
        return null;
    }

    @Override
    public Boolean isCardDueComplete()
    {
        String string = props.getProperty(TrelloCardFactory.PROP_CARD_DUE_COMPLETE);
        if(string != null)
        {
            return Boolean.parseBoolean(string);
        }
        return null;
    }

    @Override
    public void setCardDueComplete(Boolean complete)
    {
        if(complete == null)
        {
            Object oldValue = props.remove(TrelloCardFactory.PROP_CARD_DUE_COMPLETE);
            if(oldValue != null)
            {
                oldValue = Boolean.parseBoolean(oldValue.toString());
            }
            firePropertyChange(TrelloCardFactory.PROP_CARD_DUE_COMPLETE, oldValue, complete);
        }
        else
        {
            Object oldValue = props.setProperty(TrelloCardFactory.PROP_CARD_DUE_COMPLETE, complete.toString());
            if(oldValue != null)
            {
                oldValue = Boolean.parseBoolean(oldValue.toString());
            }
            firePropertyChange(TrelloCardFactory.PROP_CARD_DUE_COMPLETE, oldValue, complete);                
        }
    }

    public void addCardDueCompleteListener(PropertyChangeListener listener)
    {
        addPropertyChangeListener(TrelloCardFactory.PROP_CARD_DUE_COMPLETE, listener);
    }

    public void removeCardDueCompleteListener(PropertyChangeListener listener)
    {
        removePropertyChangeListener(TrelloCardFactory.PROP_CARD_DUE_COMPLETE, listener);
    }

    @Override
    public Boolean isCardTemplate()
    {
        String string = props.getProperty(TrelloCardFactory.PROP_CARD_TEMPLATE);
        if(string != null)
        {
            return Boolean.parseBoolean(string);
        }
        return null;
    }

    @Override
    public LocalDateTime getDateLastActivity() 
    {
        String string = props.getProperty(TrelloCardFactory.PROP_CARD_DATE_LAST_ACTIVITY);
        if(string != null)
        {
            return LocalDateTime.parse(string, DateTimeFormatter.ISO_DATE);                   
        }                
        return null;
    }

    @Override
    public List<String> getCardLabelsID() 
    {
        String string = props.getProperty(TrelloCardFactory.PROP_CARD_LABELS_ID);
        if(string != null)
        {
            return List.of(string.split(","));                   
        }                
        return null;
    }

    @Override
    public void setCardLabelsID(List<String> ids) 
    {
        if(ids == null)
        {
            Object oldValue = props.remove(TrelloCardFactory.PROP_CARD_LABELS_ID);
        }
        else
        {
            StringJoiner joiner = new StringJoiner(",");
            for(String id : ids)
            {
                joiner.add(id);
            }
            props.setProperty(TrelloCardFactory.PROP_CARD_LABELS_ID, joiner.toString());        
        }
    }         

    @Override
    public String getCardRole() 
    {
        return props.getProperty(TrelloCardFactory.PROP_CARD_ROLE);
    }                 

    // TODO PropertiesProvider        

    @Override
    public Properties getProperties()
    {
        return props;
    }  

    @Override
    public boolean merge(PropertiesProvider provider)
    {
        if(props.equals(provider.getProperties()))       
        {
            return false;
        }
        props.putAll(provider.getProperties());        
        return true;
    } 
    
    @Override
    public Source clone(PropertiesProvider provider)
    {
        Properties properties = new Properties();
        properties.putAll(props);
        if(provider != null)
        {
            properties.putAll(provider.getProperties());      
        }
        return new TrelloCardLinkImpl(properties);
    }      

    @Override
    public String getCardDescription() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void setCardDescription(String desc) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void setTitle(String title) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void addTitleListener(PropertyChangeListener listener) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void removeTitleListener(PropertyChangeListener listener) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public String getTitle() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void setDescription(String description) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void addDescriptionListener(PropertyChangeListener listener) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void removeDescriptionListener(PropertyChangeListener listener) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public String getDescription() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public LocalDateTime getCardStartDate() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void setCardStartDate(LocalDateTime date) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public LocalDateTime getCardDueDate() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void setCardDueDate(LocalDateTime date) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public String getCardUrl() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public String getCardShortUrl() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void setCardClosed(Boolean closed) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public String getAttachments() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void setAttachments(String attachments) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public String getCheckLists() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void setCheckLists(String checkLists) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public String getAccountUsername() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public TrelloCheckListFactory getCheckListFactory() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void setListID(String listID) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    private final class DisplayNameProviderImpl implements DisplayNameProvider, ChangeSupportProvider, PropertyChangeListener
    {
        private final ChangeSupport changeSupport;

        public DisplayNameProviderImpl() 
        {
            addCardNameListener(this);
            addCardDueCompleteListener(this);
            changeSupport = new ChangeSupport(this);
        }                
        
        @Override
        public String getDisplayName(TextFormat format) 
        {
            String displayName = null;
            YouTubeVideo video = getLookup().lookup(YouTubeVideo.class);
            if(video != null)
            {
                displayName = video.getVideoTitle();
            }
            else
            {
                displayName = getCardName();
            }
            
            if(format == TextFormat.PLAIN)
            {
                return displayName;
            }
            else if(format == TextFormat.HTML)
            {
                if(isCardDueComplete())
                {
                    return "<html><s>" + displayName + "</s></html>";
                }
                return "<html><b>" + displayName + "</b></html>";                
            }
            return null;
        }

        @Override
        public void propertyChange(PropertyChangeEvent evt) 
        {
            changeSupport.fireChange();
        }

        @Override
        public void addChangeListener(ChangeListener listener) 
        {
            changeSupport.addChangeListener(listener);
        }

        @Override
        public void removeChangeListener(ChangeListener listener)
        {
            changeSupport.removeChangeListener(listener);
        }        
    }
    
    private final class CardComplete implements ActionProvider<TrelloCardProvider>
    {
        @Override
        public Action getAction(TrelloCardProvider provider) 
        {
            //return new TrelloCardActionsProvider.CardComplete(TrelloCardLinkImpl.this, provider.getAccount());
            return null;
        }        
    }   
}
