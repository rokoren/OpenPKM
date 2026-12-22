/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package openpkm.core.trello;

import com.dlsc.pdfviewfx.PDFView;
import com.julienvey.trello.domain.Card;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.SortedSet;
import java.util.StringJoiner;
import java.util.TreeSet;
import java.util.logging.Logger;
import javafx.application.Platform;
import javafx.embed.swing.JFXPanel;
import javafx.scene.Scene;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.DefaultComboBoxModel;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JToolBar;
import javax.swing.ListCellRenderer;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.event.ChangeListener;
import kong.unirest.json.JSONArray;
import kong.unirest.json.JSONObject;
import openpkm.base.ActionProvider;
import openpkm.base.ChangeSupportProvider;
import openpkm.base.CollectionsProvider;
import openpkm.base.IconProvider;
import openpkm.base.IconsProvider;
import openpkm.base.PropertiesProvider;
import openpkm.base.RecycleBinProvider;
import openpkm.base.RunnableFX;
import openpkm.base.Source;
import openpkm.base.SourceProvider;
import openpkm.jcef.CefAppProvider;
import openpkm.jcef.CefClientProvider;
import openpkm.trello.TrelloAccount;
import openpkm.trello.TrelloAccountsProvider;
import openpkm.trello.TrelloAttachment;
import openpkm.trello.TrelloCard;
import openpkm.trello.TrelloCardFactory;
import openpkm.trello.TrelloCardLink;
import openpkm.trello.TrelloCheckListFactory;
import openpkm.utils.DisplayNameProviderImpl;
import openpkm.utils.ShortDescriptionProviderImpl;
import openpkm.youtube.YouTubeUtils;
import org.cef.CefClient;
import org.cef.browser.CefBrowser;
import org.cef.browser.CefFrame;
import org.cef.handler.CefLoadHandler;
import org.cef.network.CefRequest;
import org.netbeans.core.spi.multiview.CloseOperationState;
import org.netbeans.core.spi.multiview.MultiViewDescription;
import org.netbeans.core.spi.multiview.MultiViewElement;
import org.netbeans.core.spi.multiview.MultiViewElementCallback;
import org.openide.awt.UndoRedo;
import org.openide.util.ChangeSupport;
import org.openide.util.HelpCtx;
import org.openide.util.Lookup;
import org.openide.util.RequestProcessor;
import org.openide.util.lookup.Lookups;
import org.openide.util.lookup.ServiceProvider;
import org.openide.windows.TopComponent;
import openpkm.javafx.CalendarEntryFactory;
import openpkm.javafx.CalendarEntryProvider2;
import openpkm.trello.TrelloService;
import org.openide.DialogDisplayer;
import org.openide.NotifyDescriptor;
import org.openide.WizardDescriptor;
import org.openide.awt.StatusDisplayer;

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
    
    private static final class TrelloCardImpl extends PropertyChangeSupport implements TrelloCard, CollectionsProvider, CalendarEntryProvider2, RecycleBinProvider, ActionProvider, PropertyChangeListener, MultiViewDescription
    {
        private final Properties props;       
        
        private Lookup lkp;  
        private State state; 
        private TrelloCheckListFactory factory;

        public TrelloCardImpl(Properties props) 
        {
            super(props);
            this.props = props;
            addPropertyChangeListener(this);
        }
        
        @Override
        public TrelloCheckListFactory getCheckListFactory()
        {
            if(factory == null)
            {
                factory = new TrelloCheckListFactoryImpl(this, this);
            }
            return factory;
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
        public Set<String> getCollections() 
        {
            Set<String> collections = new HashSet<>(1);
            collections.add(getListID());
            return collections;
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
        public String getAccountUsername() 
        {
            return props.getProperty(PROP_ACCOUNT_USERNAME);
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
        public void setListID(String listID)
        {
            if(listID == null)
            {
                Object oldValue = props.remove(PROP_LIST_ID);
                firePropertyChange(PROP_LIST_ID, oldValue, listID);
            }
            else
            {
                Object oldValue = props.setProperty(PROP_LIST_ID, listID);
                firePropertyChange(PROP_LIST_ID, oldValue, listID);            
            }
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
        public String getAttachments()
        {
            return props.getProperty(PROP_CARD_ATTACHMENTS);
        }   
        
        @Override
        public void setAttachments(String attachments)
        {
            if(attachments == null)
            {
                Object oldValue = props.remove(PROP_CARD_ATTACHMENTS);
                firePropertyChange(PROP_CARD_ATTACHMENTS, oldValue, attachments);
            }
            else
            {
                Object oldValue = props.setProperty(PROP_CARD_ATTACHMENTS, attachments);
                firePropertyChange(PROP_CARD_ATTACHMENTS, oldValue, attachments);            
            }            
        }
        
        @Override
        public String getCheckLists()
        {
            return props.getProperty(PROP_CARD_CHECK_LISTS);
        }   
        
        @Override
        public void setCheckLists(String checkLists)
        {
            if(checkLists == null)
            {
                Object oldValue = props.remove(PROP_CARD_CHECK_LISTS);
                firePropertyChange(PROP_CARD_CHECK_LISTS, oldValue, checkLists);
            }
            else
            {
                Object oldValue = props.setProperty(PROP_CARD_CHECK_LISTS, checkLists);
                firePropertyChange(PROP_CARD_CHECK_LISTS, oldValue, checkLists);            
            }            
        }  
        
        @Override
        public String getCalendarEntries()
        {
            return props.getProperty(PROP_CALENDAR_ENTRIES);
        }   
        
        @Override
        public void setCalendarEntries(String calendarEntries)
        {
            if(calendarEntries == null)
            {
                Object oldValue = props.remove(PROP_CALENDAR_ENTRIES);
                firePropertyChange(PROP_CALENDAR_ENTRIES, oldValue, calendarEntries);
            }
            else
            {
                Object oldValue = props.setProperty(PROP_CALENDAR_ENTRIES, calendarEntries);
                firePropertyChange(PROP_CALENDAR_ENTRIES, oldValue, calendarEntries);            
            }            
        }         
        
        @Override
        public Lookup getLookup() 
        {
            if (lkp == null) 
            { 
                lkp = Lookups.fixed(this, new DisplayNameProviderImpl(this), new ShortDescriptionProviderImpl(this), new IconProviderImpl(), new AttachmentsMultiViewDescription(this)); 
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
        public LocalDateTime getCardStartDate() 
        {
            String string = props.getProperty(PROP_CARD_START_DATE);
            if(string != null)
            {                           
                return LocalDateTime.parse(string, DateTimeFormatter.ISO_DATE_TIME);
            }
            return null;
        }

        @Override
        public void setCardStartDate(LocalDateTime time) 
        {
            LocalDateTime oldValue = getCardStartDate();
            if(time == null)
            {
                props.remove(PROP_CARD_START_DATE);
            }
            else
            {
                props.setProperty(PROP_CARD_START_DATE, time.format(DateTimeFormatter.ISO_DATE_TIME));
            }
            firePropertyChange(PROP_CARD_START_DATE, oldValue, time);
        }       

        @Override
        public LocalDateTime getCardDueDate() 
        {
            String string = props.getProperty(PROP_CARD_DUE_DATE);
            if(string != null)
            {
                return LocalDateTime.parse(string, DateTimeFormatter.ISO_DATE_TIME);
            }
            return null;
        }

        @Override
        public void setCardDueDate(LocalDateTime date) 
        {
            LocalDateTime oldValue = getCardDueDate();
            if(date == null)
            {
                props.remove(PROP_CARD_DUE_DATE);
            }
            else
            {
                props.setProperty(PROP_CARD_DUE_DATE, date.format(DateTimeFormatter.ISO_DATE_TIME));
            }
            firePropertyChange(PROP_CARD_DUE_DATE, oldValue, date);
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

        @Override
        public LocalDate getStartDate() 
        {
            LocalDateTime start = getCardStartDate();
            if(start != null)
            {
                return start.toLocalDate();    
            }
            return LocalDate.now();
        }
        
        @Override
        public void setStartDate(LocalDate date)
        {
            setCardStartDate(date.atStartOfDay());
        }
        
        @Override
        public LocalTime getStartTime() 
        {
            LocalDateTime start = getCardStartDate();
            if(start != null)
            {
                return start.toLocalTime();    
            }
            return null;
        }

        @Override
        public void setStartTime(LocalTime time) 
        {
        }        

        @Override
        public LocalDate getEndDate() 
        {
            LocalDateTime end = getCardDueDate();
            if(end != null)
            {
                return end.toLocalDate();    
            }                        
            return null;
        }
        
        @Override
        public void setEndDate(LocalDate date)
        {
        } 
        
        @Override
        public LocalTime getEndTime() 
        {
            LocalDateTime end = getCardDueDate();
            if(end != null)
            {
                return end.toLocalTime();    
            }
            return null;
        }

        @Override
        public void setEndTime(LocalTime time) 
        {
        }          

        @Override
        public boolean isHidden() 
        {
            return isCardClosed();
        }
        
        @Override
        public String getEntryID() 
        {
            return getCardID();
        }

        @Override
        public boolean isFullDay() 
        {
            return true;
        }        
        
        @Override
        public CalendarEntryFactory getCalendarEntryFactory()
        {
            return (CalendarEntryFactory)getCheckListFactory();
        }

        @Override
        public Action getAction(SourceProvider provider) 
        {
            TrelloAccountsProvider accountProvider = Lookup.getDefault().lookup(TrelloAccountsProvider.class);
            if(accountProvider != null)
            {
                TrelloAccount account = accountProvider.getAccount(this);  
                if(account != null)
                {
                    return new CardAction(this, account);                        
                }            
            }
            return null;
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
                    return provider.getImage(IconsProvider.ICON.DONE);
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

    private static final class TrelloAttachmentImpl implements TrelloAttachment
    {         
        private final JSONObject json;         
        
        public TrelloAttachmentImpl(JSONObject json)
        {
            this.json = json;              
        }  

        public JSONObject getJson()
        {
            return json;
        }
        
        @Override
        public String getAttachmentID() 
        {
            return json.getString("id");
        } 
        
        @Override
        public String getUrl() 
        {
            return json.getString("url");
        }         
                
        @Override
        public String getName() 
        {
            return json.getString("name");
        }
        
        @Override
        public String getMimeType() 
        {
            return json.getString("mimeType");
        }    
        
        @Override
        public String getLink() 
        {
            return json.getString("link");
        }      
        
        @Override
        public String getAuthorization() 
        {
            return json.getString("authorization");
        }          
        
        @Override
        public int getPosition() 
        {
            return json.getInt("pos");
        }  
        
        @Override
        public String toString()
        {
            return getName();
        }                            
    } 
    
    private static final class AttachmentsMultiViewDescription implements MultiViewDescription
    {
        private final TrelloCard card;

        public AttachmentsMultiViewDescription(TrelloCard card) 
        {
            this.card = card;
        }                
        
        @Override
        public String preferredID() 
        {
            return "attachments";
        }         

        @Override
        public MultiViewElement createElement() 
        {
            return new AttachmentsMultiViewElement(card);
        } 

        @Override
        public HelpCtx getHelpCtx() 
        {
            return HelpCtx.DEFAULT_HELP;
        }

        @Override
        public String getDisplayName() 
        {
            return "Attachments";
        } 
        
        @Override
        public Image getIcon() 
        {  
            IconsProvider provider = Lookup.getDefault().lookup(IconsProvider.class);
            return provider.getImage(IconsProvider.ICON.ATTACHMENT);
        }          

        @Override
        public int getPersistenceType() 
        {
            return TopComponent.PERSISTENCE_NEVER;
        }         
    }
    
    private static final class AttachmentsMultiViewElement extends JPanel implements MultiViewElement, ActionListener, CefLoadHandler
    {
        private static final RequestProcessor RP = new RequestProcessor(AttachmentsMultiViewElement.class); 
        
        private JToolBar toolbar;

        private final DefaultComboBoxModel<TrelloAttachment> model = new DefaultComboBoxModel<>(); 
        private final Map<String, RunnableFX> inits = new HashMap<>(); 
        
        private transient MultiViewElementCallback callback;  
        
        private final TrelloCard card;
        private final JComboBox comboBox;
        private final JButton button;
        
        private CefClient client;

        public AttachmentsMultiViewElement(TrelloCard card) 
        {
            this.card = card;
            setLayout(new CardLayout());
            comboBox = new JComboBox(model);
            comboBox.setRenderer(new ListCellRendererImpl());   
            IconsProvider provider = Lookup.getDefault().lookup(IconsProvider.class);
            button = new JButton(provider.getIcon(IconsProvider.ICON.ATTACHMENT));
            button.setToolTipText("Add Attachment");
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
                toolbar.add(comboBox);
                toolbar.add(button);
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
            return Lookup.EMPTY;
        }        

        @Override
        public void componentOpened() 
        {                     
            CefAppProvider browserProvider = Lookup.getDefault().lookup(CefAppProvider.class);
            if(browserProvider != null)
            {
                try
                {
                    client = browserProvider.getApp().createClient();   
                    client.addLoadHandler(this);
                }
                catch(Exception e)
                {
                    LOG.warning(e.getMessage());
                }
            }  

            if(card.getAttachments() != null)
            {
                JSONArray jsons = new JSONArray(card.getAttachments());
                List<TrelloAttachment> attachments = getAttachments(jsons);
                SortedSet<TrelloAttachment> sorted = new TreeSet<TrelloAttachment>(TrelloAttachment.positionComparator());
                sorted.addAll(attachments);
                model.addAll(sorted.reversed());  

                for(TrelloAttachment attachment : attachments)
                {
                    Component comp = getVisualRepresentation(attachment);
                    if(comp != null)
                    {
                        add(comp, attachment.getAttachmentID());                    
                    }
                }                 
            }                                      
            
            comboBox.addActionListener(this); 
            if(comboBox.getItemCount() > 0)
            {
                comboBox.setSelectedIndex(0);
            }
            
            button.addActionListener(this);
        }

        @Override
        public void componentClosed() 
        {
            button.removeActionListener(this);
            
            comboBox.removeActionListener(this);
            if(client != null)
            {
                client.dispose();
            }
            
            model.removeAllElements();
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
            
        }

        @Override
        public void componentDeactivated() 
        {
            
        }
        
        @Override
        public void actionPerformed(ActionEvent evt) 
        {
            if(evt.getSource() == comboBox)
            {
                CardLayout layout = (CardLayout)getLayout();
                TrelloAttachment attachment = (TrelloAttachment)model.getSelectedItem();
                if(attachment != null)
                {
                    RunnableFX init = inits.remove(attachment.getAttachmentID());
                    if(init != null)
                    {
                        if(init.isFX())
                        {
                            Platform.runLater(init);                       
                        }
                        else
                        {
                            RP.post(init);
                        }
                    }
                    layout.show(this, attachment.getAttachmentID());  
                }                 
            }
            else if(evt.getSource() == button)
            {
                List<WizardDescriptor.Panel<WizardDescriptor>> panels = new ArrayList<WizardDescriptor.Panel<WizardDescriptor>>();
                panels.add(new AttachmentWizardPanel1());
                String[] steps = new String[panels.size()];
                for (int i = 0; i < panels.size(); i++) 
                {
                    Component c = panels.get(i).getComponent();
                    // Default step name to component name of panel.
                    steps[i] = c.getName();
                    if (c instanceof JComponent) { // assume Swing components
                        JComponent jc = (JComponent) c;
                        jc.putClientProperty(WizardDescriptor.PROP_CONTENT_SELECTED_INDEX, i);
                        jc.putClientProperty(WizardDescriptor.PROP_CONTENT_DATA, steps);
                        jc.putClientProperty(WizardDescriptor.PROP_AUTO_WIZARD_STYLE, true);
                        jc.putClientProperty(WizardDescriptor.PROP_CONTENT_DISPLAYED, true);
                        jc.putClientProperty(WizardDescriptor.PROP_CONTENT_NUMBERED, true);
                    }
                }
                WizardDescriptor wiz = new WizardDescriptor(new WizardDescriptor.ArrayIterator<WizardDescriptor>(panels));
                // {0} will be replaced by WizardDesriptor.Panel.getComponent().getName()  
                wiz.setTitleFormat(new MessageFormat("{0}"));
                wiz.setTitle("Add Attachment");  
                //wiz.putProperty("WizardPanel_image", ImageUtilities.loadImage(BANNER, true));                    
                //wiz.putProperty("provider", context.getProvider());
                if (DialogDisplayer.getDefault().notify(wiz) == WizardDescriptor.FINISH_OPTION) 
                { 
                    String url = (String) wiz.getProperty(AttachmentWizardPanel1.PROP_URL); 
                    String name = (String) wiz.getProperty(AttachmentWizardPanel1.PROP_NAME);  
                    TrelloService service = Lookup.getDefault().lookup(TrelloService.class);
                    TrelloAccountsProvider provider = Lookup.getDefault().lookup(TrelloAccountsProvider.class);
                    TrelloAccount account = provider.getAccount(card);
                    if(account != null)
                    {
                        JSONObject json = service.createAttachment(card.getCardID(), name, url, account);
                        StatusDisplayer.getDefault().setStatusText("Attachment saved with name: " + name);                
                        JSONArray jsons = null;
                        if(card.getAttachments() == null)
                        {
                            jsons = new JSONArray();
                        }
                        else
                        {
                            jsons = new JSONArray(card.getAttachments());
                        }
                        jsons.put(json);                        
                        card.setAttachments(jsons.toString());
                                         
                        TrelloAttachment attachment = new TrelloAttachmentImpl(json);
                        model.insertElementAt(attachment, 0);

                        Component comp = getVisualRepresentation(attachment);
                        if(comp != null)
                        {
                            add(comp, attachment.getAttachmentID());                    
                        }   
                        
                        model.setSelectedItem(attachment);
                    }
                }                    
            }
        }  
        
        private Component getVisualRepresentation(TrelloAttachment attachment) 
        {
            String mimeType = attachment.getMimeType();
            if(mimeType == null || mimeType.isEmpty())
            {
                String url = attachment.getUrl();
                if(url != null)
                {
                    try
                    {
                        CefBrowser browser = client.createBrowser(url, false, false); 
                        return browser.getUIComponent();                             
                    }
                    catch(Exception e)
                    {
                        LOG.warning(e.getMessage());
                    }
                }                
            } 
            if(mimeType.equals(ATTACHMENT_MIME_TYPE_PDF))
            {                
                JFXPanel panel = new JFXPanel();
                panel.setLayout(new BorderLayout());
                LOG.info("Attachment URL: " + attachment.getUrl());
                
                try
                {
                    URL url = new URL(attachment.getLink());                     
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestProperty("Authorization", attachment.getAuthorization());                     
                    inits.put(attachment.getAttachmentID(), new PdfCard(panel, conn));                      
                }
                catch(MalformedURLException e)
                {
                    LOG.warning(e.getMessage());
                }                 
                catch(IOException e)
                {
                    LOG.warning(e.getMessage());
                }          
                
                return panel; 
            } 
            else if(mimeType.equals(ATTACHMENT_MIME_TYPE_JPEG) || mimeType.equals(ATTACHMENT_MIME_TYPE_PNG))
            {                
                JFXPanel panel = new JFXPanel();
                panel.setLayout(new BorderLayout());
                LOG.info("Attachment URL: " + attachment.getUrl());
                
                try
                {
                    URL url = new URL(attachment.getLink());                     
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestProperty("Authorization", attachment.getAuthorization());   
                    inits.put(attachment.getAttachmentID(), new ImageCard(panel, conn));                      
                }
                catch(MalformedURLException e)
                {
                    LOG.warning(e.getMessage());
                }                 
                catch(IOException e)
                {
                    LOG.warning(e.getMessage());
                }          
                
                return panel; 
            }             
            return null;
        }        

        @Override
        public void onLoadingStateChange(CefBrowser cb, boolean bln, boolean bln1, boolean bln2) 
        {
            SwingUtilities.invokeLater(() -> {
                repaint();
            });
        }

        @Override
        public void onLoadStart(CefBrowser cb, CefFrame cf, CefRequest.TransitionType tt) 
        {
            SwingUtilities.invokeLater(() -> {
                repaint();
            });
        }

        @Override
        public void onLoadEnd(CefBrowser cb, CefFrame cf, int i) 
        {
            SwingUtilities.invokeLater(() -> {
                revalidate();
                doLayout();
                repaint();
            });
        }

        @Override
        public void onLoadError(CefBrowser cb, CefFrame cf, ErrorCode ec, String string, String string1) 
        {
            SwingUtilities.invokeLater(() -> {
                repaint();
            });
        }
    } 
    
    private static final class PdfCard implements RunnableFX
    {
        private final JFXPanel panel;
        private final HttpURLConnection conn;

        public PdfCard(JFXPanel panel, HttpURLConnection conn) {
            this.panel = panel;
            this.conn = conn;
        }
        
        @Override
        public boolean isFX()
        {
            return true;
        }
        
        @Override
        public void run()
        {
            try
            {
                PDFView pdfView = new PDFView();
                pdfView.load(conn.getInputStream());                              

                pdfView.setShowToolBar(false);
                pdfView.setShowThumbnails(false);
                pdfView.setCacheThumbnails(true);
                //pdfView.setShowAll(true);
                //pdfView.getStylesheets().setAll(Objects.requireNonNull(Installer.class.getResource("nord-dark.css")).toExternalForm(), Objects.requireNonNull(Installer.class.getResource("pdf-view-atlanta.css")).toExternalForm());                   
                Scene scene = new Scene(pdfView);
                /*
                if (isDarkLaF)
                {
                    scene.getStylesheets().add(getClass().getResource("/openpkm/asciidoc/resources/javafx-nb-dark.css").toString());
                    // Loading default content to force apply a content with css for dark background
                    //browser.getEngine().loadContent(readLoadingPage());
                }              
                */
                panel.setScene(scene);                                                                             
            }
            catch(IOException e)
            {
                LOG.warning(e.getMessage());
            }
        }
    }
    
    private static final class ImageCard implements RunnableFX
    {
        private final JFXPanel panel;
        private final HttpURLConnection conn;

        public ImageCard(JFXPanel panel, HttpURLConnection conn) {
            this.panel = panel;
            this.conn = conn;
        }
        
        @Override
        public boolean isFX()
        {
            return true;
        }
        
        @Override
        public void run()
        {            
            ImageView imageView = new ImageView();            
            BorderPane borderPane = new BorderPane();
            borderPane.setCenter(imageView);                  
            imageView.fitWidthProperty().bind(borderPane.widthProperty());
            imageView.fitHeightProperty().bind(borderPane.heightProperty());  
            imageView.setPreserveRatio(false);
            imageView.setSmooth(true);
            imageView.setCache(true);                  
            Scene scene = new Scene(borderPane);
            /*
            if (isDarkLaF)
            {
                scene.getStylesheets().add(getClass().getResource("/openpkm/asciidoc/resources/javafx-nb-dark.css").toString());
                // Loading default content to force apply a content with css for dark background
                //browser.getEngine().loadContent(readLoadingPage());
            }              
            */
            panel.setScene(scene);            
            
            try
            {
                javafx.scene.image.Image image = new javafx.scene.image.Image(conn.getInputStream());                
                imageView.setImage(image); 
            }                  
            catch(IOException e)
            {
                LOG.warning(e.getMessage());
            }             
        }
    }  
    
    private static Icon getAttachmentIcon(String mimeType, String url) 
    {
        IconsProvider provider = Lookup.getDefault().lookup(IconsProvider.class);
        if(mimeType == null || mimeType.isEmpty())
        {
            if(url != null)
            {
                if(YouTubeUtils.isYouTube(url))
                {
                    return provider.getIcon(IconsProvider.ICON.YOUTUBE_VIDEO);
                }
                return provider.getIcon(IconsProvider.ICON.WEB_PAGE);
            }                
        }
        if(mimeType.equals(ATTACHMENT_MIME_TYPE_PDF))
        {
            return provider.getIcon(IconsProvider.ICON.FILE_PDF);
        }
        else if(mimeType.equals(ATTACHMENT_MIME_TYPE_PNG))
        {
            return provider.getIcon(IconsProvider.ICON.FILE_PNG);
        }   
        else if(mimeType.equals(ATTACHMENT_MIME_TYPE_JPEG))
        {
            return provider.getIcon(IconsProvider.ICON.FILE_JPG);
        }             
        return provider.getIcon(IconsProvider.ICON.ATTACHMENT);
    } 

    private static class ListCellRendererImpl extends JLabel implements ListCellRenderer<TrelloAttachment>
    {        
        public ListCellRendererImpl() 
        {
            setOpaque(true);
            setHorizontalAlignment(SwingConstants.LEADING);
            setVerticalAlignment(CENTER);
            setIconTextGap(10);
        }                

        @Override
        public Component getListCellRendererComponent(JList list, TrelloAttachment attachment, int index, boolean isSelected, boolean cellHasFocus) 
        {
            if (isSelected) {
                setBackground(list.getSelectionBackground());
                setForeground(list.getSelectionForeground());
            } else {
                setBackground(list.getBackground());
                setForeground(list.getForeground());
            }

            if(attachment == null)
            {
                setText("");
                setIcon(null);
            }
            else
            {  
                setText(attachment.toString());  
                setIcon(getAttachmentIcon(attachment.getMimeType(), attachment.getUrl())); 
            }
            
            return this;
        }
    }     
    
    private static List<TrelloAttachment> getAttachments(JSONArray jsons)
    {
        if(!jsons.isEmpty())
        {
            List<TrelloAttachment> attachments = new ArrayList<>();
            for(int i=0; i<jsons.length(); i++)
            {
                JSONObject json = jsons.getJSONObject(i);
                TrelloAttachment attachment = new TrelloAttachmentImpl(json);
                attachments.add(attachment);
            }  
            return attachments;
        }
        return Collections.EMPTY_LIST;        
    }   
    
    private static final class CardAction extends AbstractAction
    {             
        private final TrelloCard card;
        private final TrelloAccount account;

        public CardAction(TrelloCard card, TrelloAccount account) 
        {
            super(getActionName(card));       
            this.card = card;
            this.account = account;
        }
        
        private static String getActionName(TrelloCard card)
        {
            if(Boolean.TRUE.equals(card.isCardDueComplete()))
            {
                return "Mark Incomplete";
            }
            return "Mark Complete";
        }
        
        private static boolean getComplete(Boolean dueComplete)
        {
            if(dueComplete != null)
            {
                return !dueComplete;
            }
            return false;
        }

        @Override
        public void actionPerformed(ActionEvent evt) 
        {
            TrelloService service = Lookup.getDefault().lookup(TrelloService.class);
            if(service == null)
            {
                LOG.warning("No Trello service found");
                NotifyDescriptor descriptor = new NotifyDescriptor.Message("No Trello service found", NotifyDescriptor.WARNING_MESSAGE);
                DialogDisplayer.getDefault().notify(descriptor);                
            }
            else
            {
                boolean complete = getComplete(card.isCardDueComplete());
                int status = service.setCardDueComplete(card.getCardID(), complete, account);
                card.setCardDueComplete(complete);                         
            }
        }
    }     
}
