/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package openpkm.core.trello;

import com.julienvey.trello.domain.Card;
import java.awt.BorderLayout;
import java.awt.Image;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.IOException;
import java.io.OutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Properties;
import java.util.StringJoiner;
import java.util.logging.Logger;
import javax.swing.Action;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JToolBar;
import javax.swing.event.ChangeListener;
import openpkm.base.ChangeSupportProvider;
import openpkm.base.IconProvider;
import openpkm.base.IconsProvider;
import openpkm.base.PropertiesProvider;
import openpkm.base.RecycleBinProvider;
import openpkm.base.Source;
import openpkm.jcef.CefClientProvider;
import openpkm.trello.TrelloCard;
import openpkm.trello.TrelloCardFactory;
import openpkm.trello.TrelloCardLink;
import openpkm.utils.DisplayNameProviderImpl;
import openpkm.utils.ShortDescriptionProviderImpl;
import org.cef.browser.CefBrowser;
import org.netbeans.core.spi.multiview.CloseOperationState;
import org.netbeans.core.spi.multiview.MultiViewDescription;
import org.netbeans.core.spi.multiview.MultiViewElement;
import org.netbeans.core.spi.multiview.MultiViewElementCallback;
import org.openide.awt.UndoRedo;
import org.openide.util.ChangeSupport;
import org.openide.util.HelpCtx;
import org.openide.util.Lookup;
import org.openide.util.lookup.Lookups;
import org.openide.util.lookup.ServiceProvider;
import org.openide.windows.TopComponent;

/**
 *
 * @author Rok Koren
 */
@ServiceProvider(service=TrelloCardFactory.class)
public class TrelloCardFactoryImpl implements TrelloCardFactory
{ 
    private static final Logger LOG = Logger.getLogger(TrelloCardFactory.class.getName());     
    
    @Override
    public TrelloCard getCard(Properties props)
    {
        return new TrelloCardImpl(props);
    }
    
    @Override
    public TrelloCardLink getCardLink(Properties props)
    {
        return new TrelloCardLinkImpl(props);
    }    
    
    @Override
    public TrelloCard getCard(Card card) 
    {
        Properties props = new Properties();
        props.setProperty(PROP_CARD_ID, card.getId());
        props.setProperty(PROP_BOARD_ID, card.getIdBoard());
        props.setProperty(PROP_LIST_ID, card.getIdList());            
        props.setProperty(PROP_CARD_NAME, card.getName());
        props.setProperty(PROP_CARD_DESCRIPTION, card.getDesc());
        props.setProperty(PROP_CARD_POSITION, card.getPos() + "");
        props.setProperty(PROP_CARD_CLOSED, Boolean.toString(card.isClosed()));
        props.setProperty(PROP_CARD_SUBSCRIBED, Boolean.toString(card.isSubscribed()));
        return getCard(props);
    }            
    
    @Override
    public void save(TrelloCard card, OutputStream os, String comments) throws IOException
    {
        card.getProperties().store(os, comments); 
        LOG.info("Trello Card saved");        
    }     

    @Override
    public DataGroup getDataGroup(TrelloCard card) 
    {
        if(card instanceof RecycleBinProvider provider)
        {
            if(provider.isRecycleBin())
            {
                return DataGroup.RECYCLE_BIN;
            }
        }          
        
        return DataGroup.TASKS;
    }
    
    private static final class TrelloCardImpl extends PropertyChangeSupport implements TrelloCard, RecycleBinProvider, PropertyChangeListener, MultiViewDescription
    {
        private final Properties props;       
        
        private Lookup lkp;  
        private State state; 

        public TrelloCardImpl(Properties props) 
        {
            super(props);
            this.props = props;
            addPropertyChangeListener(this);
        }
        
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
        public String getSourceID()
        {
            return getCardID();
        }

        @Override
        public String getAppID()
        {
            return props.getProperty(PROP_APP_ID);
        }         
        
        @Override
        public LocalDateTime getTimeCreated() 
        {
            String string = props.getProperty(TrelloCardFactory.PROP_TIME_CREATED);
            if(string != null)
            {
                return LocalDateTime.parse(string, DateTimeFormatter.ISO_DATE_TIME);
            }
            return null;
        }         
        
        @Override
        public String getBoardID() 
        {
            return props.getProperty(PROP_BOARD_ID);
        }    

        @Override
        public String getListID() 
        {
            return props.getProperty(PROP_LIST_ID);
        } 

        @Override
        public String getCardID() 
        {
            return props.getProperty(PROP_CARD_ID);
        }   

        @Override
        public String getCardName() 
        {
            return props.getProperty(PROP_CARD_NAME);
        }  

        @Override
        public void setCardName(String name)
        {
            if(name == null)
            {
                Object oldValue = props.remove(PROP_CARD_NAME);
                firePropertyChange(PROP_CARD_NAME, oldValue, name);
            }
            else
            {
                Object oldValue = props.setProperty(PROP_CARD_NAME, name);
                firePropertyChange(PROP_CARD_NAME, oldValue, name);            
            }
        }
        
        @Override
        public String getTitle()
        {
            return getCardName();
        }

        @Override
        public void setTitle(String title)
        {
            setCardName(title);
        }
        
        @Override
        public void addTitleListener(PropertyChangeListener listener)
        {
            addPropertyChangeListener(PROP_CARD_NAME, listener);
        }

        @Override
        public void removeTitleListener(PropertyChangeListener listener)
        {
            removePropertyChangeListener(PROP_CARD_NAME, listener);
        }  
        
        @Override
        public String getCardDescription() 
        {
            return props.getProperty(PROP_CARD_DESCRIPTION);
        }  

        @Override
        public void setCardDescription(String desc)
        {
            if(desc == null)
            {
                Object oldValue = props.remove(PROP_CARD_DESCRIPTION);
                firePropertyChange(PROP_CARD_DESCRIPTION, oldValue, desc);
            }
            else
            {
                Object oldValue = props.setProperty(PROP_CARD_DESCRIPTION, desc);
                firePropertyChange(PROP_CARD_DESCRIPTION, oldValue, desc);            
            }
        } 
        
        @Override
        public String getDescription()
        {
            return getCardDescription();
        }

        @Override
        public void setDescription(String desc)
        {
            setCardDescription(desc);
        }
        
        @Override
        public void addDescriptionListener(PropertyChangeListener listener)
        {
            addPropertyChangeListener(PROP_CARD_DESCRIPTION, listener);
        }

        @Override
        public void removeDescriptionListener(PropertyChangeListener listener)
        {
            removePropertyChangeListener(PROP_CARD_DESCRIPTION, listener);
        }          

        @Override
        public Integer getCardPosition() 
        {
            String string = props.getProperty(PROP_CARD_POSITION);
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
            String string = props.getProperty(PROP_CARD_CLOSED);
            if(string != null)
            {
                return Boolean.parseBoolean(string);
            }
            return null;
        } 
        
        @Override
        public void setCardClosed(Boolean closed)
        {
            if(closed == null)
            {
                Object oldValue = props.remove(PROP_CARD_CLOSED);
                if(oldValue != null)
                {
                    oldValue = Boolean.parseBoolean(oldValue.toString());
                }
                firePropertyChange(PROP_CARD_CLOSED, oldValue, closed);
            }
            else
            {
                Object oldValue = props.setProperty(PROP_CARD_CLOSED, closed.toString());
                if(oldValue != null)
                {
                    oldValue = Boolean.parseBoolean(oldValue.toString());
                }
                firePropertyChange(PROP_CARD_CLOSED, oldValue, closed);                
            }
        }        

        @Override
        public Boolean isCardSubsribed() 
        {
            String string = props.getProperty(PROP_CARD_SUBSCRIBED);
            if(string != null)
            {
                return Boolean.parseBoolean(string);
            }
            return null;
        }

        @Override
        public Boolean isCardPinned() 
        {
            String string = props.getProperty(PROP_CARD_PINNED);
            if(string != null)
            {
                return Boolean.parseBoolean(string);
            }
            return null;
        }

        @Override
        public Boolean isCardDueComplete()
        {
            String string = props.getProperty(PROP_CARD_DUE_COMPLETE);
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
                Object oldValue = props.remove(PROP_CARD_DUE_COMPLETE);
                if(oldValue != null)
                {
                    oldValue = Boolean.parseBoolean(oldValue.toString());
                }
                firePropertyChange(PROP_CARD_DUE_COMPLETE, oldValue, complete);
            }
            else
            {
                Object oldValue = props.setProperty(PROP_CARD_DUE_COMPLETE, complete.toString());
                if(oldValue != null)
                {
                    oldValue = Boolean.parseBoolean(oldValue.toString());
                }
                firePropertyChange(PROP_CARD_DUE_COMPLETE, oldValue, complete);                
            }
        }

        /*
        public void addCardDueCompleteListener(PropertyChangeListener listener)
        {
            addPropertyChangeListener(TrelloCardFactory.PROP_CARD_DUE_COMPLETE, listener);
        }

        public void removeCardDueCompleteListener(PropertyChangeListener listener)
        {
            removePropertyChangeListener(TrelloCardFactory.PROP_CARD_DUE_COMPLETE, listener);
        } 
        */

        @Override
        public Boolean isCardTemplate()
        {
            String string = props.getProperty(PROP_CARD_TEMPLATE);
            if(string != null)
            {
                return Boolean.parseBoolean(string);
            }
            return null;
        }

        @Override
        public LocalDateTime getDateLastActivity() 
        {
            String string = props.getProperty(PROP_CARD_DATE_LAST_ACTIVITY);
            if(string != null)
            {
                return LocalDateTime.parse(string, DateTimeFormatter.ISO_DATE);                   
            }                
            return null;
        }

        @Override
        public List<String> getCardLabelsID() 
        {
            String string = props.getProperty(PROP_CARD_LABELS_ID);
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
                Object oldValue = props.remove(PROP_CARD_LABELS_ID);
                if(oldValue != null)
                {
                    oldValue = List.of(oldValue.toString().split(","));
                }
                firePropertyChange(PROP_CARD_LABELS_ID, oldValue, ids);
            }
            else
            {
                StringJoiner joiner = new StringJoiner(",");
                for(String id : ids)
                {
                    joiner.add(id);
                }
                Object oldValue = props.setProperty(PROP_CARD_LABELS_ID, joiner.toString());
                if(oldValue != null)
                {
                    oldValue = List.of(oldValue.toString().split(","));
                }
                firePropertyChange(PROP_CARD_LABELS_ID, oldValue, ids);            
            }
        }     

        @Override
        public String getCardRole() 
        {
            return props.getProperty(PROP_CARD_ROLE);
        }          
        
        @Override
        public Lookup getLookup() 
        {
            if (lkp == null) 
            { 
                lkp = Lookups.fixed(this, new DisplayNameProviderImpl(this), new ShortDescriptionProviderImpl(this), new IconProviderImpl());              
            }
            return lkp;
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
        public boolean isRecycleBin()
        {
            return isCardClosed();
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
            return new TrelloCardImpl(properties);
        }  

        @Override
        public void propertyChange(PropertyChangeEvent evt) 
        {
            if(state != State.DELETED)
            {
                markModified();
            }
        }

        @Override
        public LocalDate getCardStartDate() {
            throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
        }

        @Override
        public void setCardStartDate(LocalDate date) {
            throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
        }

        @Override
        public LocalDate getCardDueDate() {
            throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
        }

        @Override
        public void setCardDueDate(LocalDate date) {
            throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
        }
        
        @Override
        public String getCardUrl() 
        {
            return props.getProperty(PROP_CARD_URL);
        }

        @Override
        public String getCardShortUrl() 
        {
            return props.getProperty(PROP_CARD_SHORT_URL);
        }        
        
        @Override
        public String preferredID() 
        {
            return "trello_card";
        }         

        @Override
        public MultiViewElement createElement() 
        {
            return new MultiViewElementImpl(this);
        } 

        @Override
        public HelpCtx getHelpCtx() 
        {
            return HelpCtx.DEFAULT_HELP;
        }

        @Override
        public String getDisplayName() 
        {
            return "Trello";
        } 
        
        @Override
        public Image getIcon() 
        {  
            IconsProvider provider = Lookup.getDefault().lookup(IconsProvider.class);
            return provider.getImage(IconsProvider.ICON.TRELLO);
        }          

        @Override
        public int getPersistenceType() 
        {
            return TopComponent.PERSISTENCE_NEVER;
        }   
        
        private final class IconProviderImpl implements IconProvider, ChangeSupportProvider, PropertyChangeListener
        { 
            private final ChangeSupport changeSupport = new ChangeSupport(this);  

            public IconProviderImpl() 
            {
                addPropertyChangeListener(PROP_CARD_DUE_COMPLETE, this);
            }

            @Override
            public Image getIcon(int type) 
            {
                IconsProvider provider = Lookup.getDefault().lookup(IconsProvider.class);
                if(isCardDueComplete())
                {
                    return provider.getImage(IconsProvider.ICON.HEART);
                }
                return provider.getImage(IconsProvider.ICON.TRELLO);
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

            @Override
            public void propertyChange(PropertyChangeEvent evt) 
            {
                changeSupport.fireChange();
            }                        
        }
    }
    
    private static final class MultiViewElementImpl extends JPanel implements MultiViewElement
    {
        private CefBrowser browser; 
        private JToolBar toolbar;

        private transient MultiViewElementCallback callback;  

        private final TrelloCard card;

        public MultiViewElementImpl(TrelloCard card) 
        {
            this.card = card;
            setLayout(new BorderLayout());
        }                

        @Override
        public UndoRedo getUndoRedo() 
        {
            return UndoRedo.NONE;
        }

        @Override
        public void setMultiViewCallback(MultiViewElementCallback callback) 
        {
            this.callback = callback;
        }

        @Override
        public CloseOperationState canCloseElement() 
        {
            return CloseOperationState.STATE_OK;
        } 

        @Override
        public JComponent getVisualRepresentation() 
        {
            return this;
        }

        @Override
        public JComponent getToolbarRepresentation() 
        {
            if(toolbar == null)
            {
                toolbar = new JToolBar();
            }
            return toolbar;
        }

        @Override
        public Action[] getActions() 
        {
            return new Action[0];
        }

        @Override
        public Lookup getLookup() 
        {
            return card.getLookup();
        }        

        @Override
        public void componentOpened() 
        {
            if(browser == null)
            {
                CefClientProvider provider = Lookup.getDefault().lookup(CefClientProvider.class);
                if(provider != null)
                {
                    try
                    {
                        browser = provider.getCefClient().createBrowser(card.getCardShortUrl(), true, false); 
                        add(browser.getUIComponent(), BorderLayout.CENTER);
                    }
                    catch(Exception e)
                    {
                        LOG.warning(e.getMessage());
                    }
                }
            }            
        }

        @Override
        public void componentClosed() 
        {
            if(browser != null)
            {
                browser.close(true);
            }
        }

        @Override
        public void componentShowing() 
        {

        }

        @Override
        public void componentHidden() 
        {

        }

        @Override
        public void componentActivated() 
        {
            browser.setFocus(true); 
        }

        @Override
        public void componentDeactivated() 
        {
            browser.setFocus(false);  
        }
    }      
}
