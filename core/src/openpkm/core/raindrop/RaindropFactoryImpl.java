/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package openpkm.core.raindrop;

import java.awt.Image;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.IOException;
import java.io.OutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Properties;
import java.util.Set;
import java.util.logging.Logger;
import javax.swing.Action;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JToolBar;
import javax.swing.event.ChangeListener;
import openpkm.base.BacklinksProvider;
import openpkm.base.BulletIconProvider;
import openpkm.base.DomainsProvider;
import openpkm.base.IconProvider;
import openpkm.base.IconsProvider;
import openpkm.base.LinkProvider;
import openpkm.base.PropertiesProvider;
import openpkm.base.TagsProvider;
import openpkm.base.TopicsProvider;
import openpkm.base.WorkflowProvider;
import openpkm.jcef.CefClientProvider;
import openpkm.raindrop.Raindrop;
import openpkm.raindrop.RaindropAccount;
import openpkm.raindrop.RaindropCollection;
import openpkm.raindrop.RaindropFactory;
import openpkm.raindrop.RaindropService;
import openpkm.raindrop.RaindropUser;
import openpkm.utils.DisplayNameProviderImpl;
import org.cef.browser.CefBrowser;
import org.json.JSONArray;
import org.json.JSONObject;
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
@ServiceProvider(service=RaindropFactory.class)
public class RaindropFactoryImpl implements RaindropFactory
{
    private static final Logger LOG = Logger.getLogger(RaindropFactory.class.getName());              
    
    private static final String PROP_RAINDROP_ID            = "raindrop.id";
    private static final String PROP_RAINDROP_TYPE          = "raindrop.type";
    private static final String PROP_RAINDROP_TITLE         = "raindrop.title";
    private static final String PROP_RAINDROP_USER_ID       = "raindrop.user.id";
    private static final String PROP_RAINDROP_CREATOR_ID    = "raindrop.creator.id";
    private static final String PROP_RAINDROP_COLLECTION_ID = "raindrop.collection.id";    
    private static final String PROP_RAINDROP_LINK          = "raindrop.link";
    private static final String PROP_RAINDROP_EXCERPT       = "raindrop.excerpt";
    private static final String PROP_RAINDROP_NOTE          = "raindrop.note";
    private static final String PROP_RAINDROP_COVER         = "raindrop.cover";
    private static final String PROP_RAINDROP_IMPORTANT     = "raindrop.important";
    private static final String PROP_RAINDROP_REMOVED       = "raindrop.removed";
    private static final String PROP_RAINDROP_REMINDER      = "raindrop.reminder";
    private static final String PROP_RAINDROP_CREATED       = "raindrop.created";
    private static final String PROP_RAINDROP_LAST_UPDATE   = "raindrop.last.update";
    private static final String PROP_RAINDROP_HIGHLIGHTS    = "raindrop.highlights";
    private static final String PROP_RAINDROP_DOMAIN        = "raindrop.domain";
    private static final String PROP_RAINDROP_FILE_NAME     = "raindrop.file.name";
    private static final String PROP_RAINDROP_FILE_SIZE     = "raindrop.file.size";
    private static final String PROP_RAINDROP_FILE_TYPE     = "raindrop.file.type"; 
    
    private static final String CATEGORY_LINK    = "Link-Category-Name";
    private static final String CATEGORY_ARTICLE = "Article-Category-Name";
    private static final String CATEGORY_VIDEO   = "Video-Category-Name";
        
    @Override
    public Raindrop getRaindrop(Properties props)
    {
        return new RaindropImpl(props);
    } 
    
    @Override
    public DataGroup getDataGroup(Raindrop raindrop) 
    {
        String type = raindrop.getType();
        if(type.equals(Raindrop.TYPE_ARTICLE))
        {
            return DataGroup.ARTICLES;
        }
        else if(type.equals(Raindrop.TYPE_BOOK))
        {
            return DataGroup.BOOKS;
        }
        else if(type.equals(Raindrop.TYPE_DOCUMENT))
        {
            return DataGroup.DOCUMENTS;
        }        
        else if(type.equals(Raindrop.TYPE_LINK))
        {
            return DataGroup.DOCUMENTS;
        }    
        else if(type.equals(Raindrop.TYPE_VIDEO))
        {
            return DataGroup.VIDEOS;          
        }
        return null;
    }  
    
    @Override
    public String getCategory(Raindrop raindrop)
    {
        if(getDataGroup(raindrop) == DataGroup.LINKS)
        {
            return CATEGORY_LINK;
        }
        else if(getDataGroup(raindrop) == DataGroup.ARTICLES)
        {
            return CATEGORY_ARTICLE;
        }         
        else if(getDataGroup(raindrop) == DataGroup.VIDEOS)
        {
            return "Video-Category-Name";
        }        
        return null;
    }      
    
    @Override
    public void save(Raindrop raindrop, OutputStream os, String comments) throws IOException
    {
        raindrop.getProperties().store(os, comments);
        LOG.info("Raindrop saved");      
    }  
    
    @Override
    public Properties getRaindrop(RaindropAccount account, RaindropCollection collection, JSONObject json)
    {
        int raindropID = json.getInt("_id");
        //System.out.println("Type: " + json1.getString("type"));
        String type = json.getString("type");
        RaindropUser creator = null; 
        JSONObject json2 = json.getJSONObject("creatorRef");
        int creatorID = json2.getInt("_id");
        RaindropAccount creatorAccount = RaindropService.getDefault().getAccount(creatorID);
        if(creatorAccount != null)
        {
            creator = creatorAccount.getUser();
        }
        else
        {
            creator = new RaindropUser(creatorID);
            String name = json2.getString("name");
            String email = json2.getString("email");
            creator.setName(name);
            creator.setEmail(email);
        }

        String link = json.getString("link");
        String title = json.getString("title");
        String excerpt = json.getString("excerpt");
        String note = json.getString("note");
        String cover = json.getString("cover");  

        Boolean important = null;
        if(json.has("important"))
        {
            important = json.getBoolean("important");                    
        }

        boolean removed = json.getBoolean("removed");
        String domain = json.getString("domain");
        String created = json.getString("created");
        String lastUpdate = json.getString("lastUpdate");   

        JSONArray tagsArray = json.getJSONArray("tags");
        List<String> tags = new ArrayList<>();
        for (int k = 0; k < tagsArray.length(); k++) 
        {  
            tags.add(tagsArray.getString(k));
        } 

        String reminder = null;
        if(json.has("reminder"))
        {
            JSONObject reminderJson = json.getJSONObject("reminder");
            if(!reminderJson.isNull("date"))
            {
                reminder = reminderJson.getString("date");
            }                          
        } 

        List<String> highlights = new ArrayList<>();
        if(json.has("highlights"))
        {
            JSONArray highlightsArray = json.getJSONArray("highlights");
            for (int k = 0; k < highlightsArray.length(); k++) 
            {  
                //highlights.add(highlightsArray.getString(k));
            }                  
        }             

        Properties props = new Properties();
        props.setProperty(PROP_RAINDROP_ID, raindropID + "");
        props.setProperty(PROP_RAINDROP_TYPE, type);         
        props.setProperty(PROP_RAINDROP_USER_ID, account.getUser().getUserID() + "");
        props.setProperty(PROP_RAINDROP_CREATOR_ID, creator.getUserID() + "");
        props.setProperty(PROP_RAINDROP_COLLECTION_ID, collection.getCollectionID() + "");
        props.setProperty(PROP_RAINDROP_LINK, link);
        props.setProperty(PROP_RAINDROP_TITLE, title);
        props.setProperty(PROP_RAINDROP_REMOVED, Boolean.toString(removed));
        props.setProperty(PROP_RAINDROP_EXCERPT, excerpt);
        props.setProperty(PROP_RAINDROP_COVER, cover); 
        props.setProperty(PROP_RAINDROP_NOTE, note); 
        if(!tags.isEmpty())
        {
            props.setProperty(TagsProvider.PROP_TAGS, String.join(",", tags));                        
        }
        if(important != null)
        {
            props.setProperty(PROP_RAINDROP_IMPORTANT, important.toString());                    
        }
        if(reminder != null)
        {
            props.setProperty(PROP_RAINDROP_REMINDER, reminder);                        
        }
        props.setProperty(PROP_RAINDROP_CREATED, created);                  
        props.setProperty(PROP_RAINDROP_LAST_UPDATE, lastUpdate);
        if(!highlights.isEmpty())
        {
            props.setProperty(PROP_RAINDROP_HIGHLIGHTS, String.join(",", highlights));                    
        }
        props.setProperty(PROP_RAINDROP_DOMAIN, domain); 

        if(type.equals(Raindrop.TYPE_DOCUMENT))
        {
            JSONObject file = json.getJSONObject("file");
            String fileName = file.getString("name");
            long fileSize = file.getLong("size");
            String fileType = file.getString("type");                   

            props.setProperty(PROP_RAINDROP_FILE_NAME, fileName);
            props.setProperty(PROP_RAINDROP_FILE_SIZE, fileSize + "");
            props.setProperty(PROP_RAINDROP_FILE_TYPE, fileType); 
        }

        return props;
    }  

    private static class RaindropImpl implements Raindrop, LinkProvider, IconProvider, TagsProvider, BacklinksProvider, DomainsProvider, TopicsProvider, MultiViewDescription
    {   
        private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSX");     

        protected final Properties props;    
        protected final PropertyChangeSupport propertyChangeSupport;

        protected Lookup lkp; 
        protected State state;    

        public RaindropImpl(Properties props) 
        {
            this.props = props;
            propertyChangeSupport = new PropertyChangeSupport(this);
        }
    
        @Override
        public Lookup getLookup() 
        {
            if (lkp == null) 
            { 
                lkp = Lookups.fixed(this, new DisplayNameProviderImpl(this), new BulletIconProviderImpl());              
            }
            return lkp;
        }  

        @Override
        public void addListener(PropertyChangeListener listener)
        {
            propertyChangeSupport.addPropertyChangeListener(listener);
        }
        
        @Override
        public void removeListener(PropertyChangeListener listener)
        {
            propertyChangeSupport.removePropertyChangeListener(listener);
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
            propertyChangeSupport.firePropertyChange(PROP_STATE, oldValue, state);        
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
            propertyChangeSupport.firePropertyChange(PROP_STATE, oldValue, state);        
        } 
    
        @Override
        public Workflow getWorkflow()
        {
            String name = props.getProperty(WorkflowProvider.PROP_WORKFLOW);
            if(name != null)
            {
                Optional<WorkflowProvider.Workflow> optional = WorkflowProvider.Workflow.get(name);
                if(optional.isPresent())
                {
                    return optional.get();
                }
            }
            return WorkflowProvider.Workflow.DEFAULT;
        }

        @Override
        public void setWorkflow(Workflow workflow)
        {
            if(workflow == null)
            {
                Object oldValue = props.remove(PROP_WORKFLOW);
                if(oldValue != null)
                {
                    oldValue = oldValue.toString();
                }
                propertyChangeSupport.firePropertyChange(PROP_RAINDROP_TYPE, oldValue, workflow);                
            }
            else
            {
                Object oldValue = props.setProperty(PROP_RAINDROP_TYPE, workflow.toString());
                if(oldValue != null)
                {
                    oldValue = oldValue.toString();
                }                
                propertyChangeSupport.firePropertyChange(PROP_RAINDROP_TYPE, oldValue, workflow.toString());                
            }                      
        }    
    
        @Override
        public String getSourceID()
        {
            return props.getProperty(PROP_RAINDROP_ID);
        }
    
        @Override
        public String getAppID()
        {
            return props.getProperty(PROP_APP_ID);
        }    

        @Override
        public LocalDateTime getTimeCreated() 
        {
            String created = props.getProperty(PROP_RAINDROP_CREATED);
            if(created != null)
            {
                return LocalDateTime.parse(created, FORMATTER);
            }
            return null;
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
        public RaindropUser getUser() 
        {
            String userID = props.getProperty(PROP_RAINDROP_USER_ID);
            if(userID != null)
            {
                RaindropAccount account = RaindropService.getDefault().getAccount(Integer.parseInt(userID));   
                return account.getUser();
            }                    
            return null;
        }

        @Override
        public RaindropUser getCreator() 
        {
            String creatorID = props.getProperty(PROP_RAINDROP_CREATOR_ID);
            if(creatorID != null)
            {
                RaindropAccount account = RaindropService.getDefault().getAccount(Integer.parseInt(creatorID));   
                return account.getUser();
            }                    
            return null;
        }

        @Override
        public RaindropCollection getCollection() 
        {
            String userID = props.getProperty(PROP_RAINDROP_USER_ID);        
            String collectionID = props.getProperty(PROP_RAINDROP_COLLECTION_ID);
            if(userID != null && collectionID != null)
            {
                RaindropAccount account = RaindropService.getDefault().getAccount(Integer.parseInt(userID)); 
                try
                {
                    return account.getCollection(Integer.parseInt(collectionID));                
                }
                catch(IOException e)
                {
                    LOG.warning(e.getMessage());
                }
            }                    
            return null;        
        }

        @Override
        public void setCollection(RaindropCollection collection) 
        {
            if(collection == null)
            {
                props.remove(PROP_RAINDROP_COLLECTION_ID);
            }
            else
            {
                props.setProperty(PROP_RAINDROP_COLLECTION_ID, collection.getCollectionID() + "");
            }
        }

        @Override
        public String getLink() 
        {
            return props.getProperty(PROP_RAINDROP_LINK);
        }

        @Override
        public void setLink(String link) 
        {
            if(link == null)
            {
                props.remove(PROP_RAINDROP_LINK);
            }
            else
            {
                props.setProperty(PROP_RAINDROP_LINK, link);
            }
        }
        
        @Override
        public String getType()
        {
            return props.getProperty(PROP_RAINDROP_TYPE);
        }
        
        @Override
        public void setType(String type)
        {
            if(type == null)
            {
                Object oldValue = props.remove(PROP_RAINDROP_TYPE);
                propertyChangeSupport.firePropertyChange(PROP_RAINDROP_TYPE, oldValue, type);                
            }
            else
            {
                Object oldValue = props.setProperty(PROP_RAINDROP_TYPE, type);
                propertyChangeSupport.firePropertyChange(PROP_RAINDROP_TYPE, oldValue, type);                
            }
        }

        @Override
        public String getTitle()
        {
            return props.getProperty(PROP_RAINDROP_TITLE);
        }

        @Override
        public void setTitle(String title)
        {
            if(title == null)
            {
                Object oldValue = props.remove(PROP_RAINDROP_TITLE);
                propertyChangeSupport.firePropertyChange(PROP_RAINDROP_TITLE, oldValue, title);
            }
            else
            {
                Object oldValue = props.setProperty(PROP_RAINDROP_TITLE, title);
                propertyChangeSupport.firePropertyChange(PROP_RAINDROP_TITLE, oldValue, title);
            }
        }  
    
        @Override
        public void addTitleListener(PropertyChangeListener listener)
        {
            propertyChangeSupport.addPropertyChangeListener(PROP_RAINDROP_TITLE, listener);
        }

        @Override
        public void removeTitleListener(PropertyChangeListener listener)
        {
            propertyChangeSupport.addPropertyChangeListener(PROP_RAINDROP_TITLE, listener);
        }  

        @Override
        public String getExcerpt() 
        {
            return props.getProperty(PROP_RAINDROP_EXCERPT);
        }

        @Override
        public void setExcerpt(String excerpt) 
        {
            if(excerpt == null)
            {
                props.remove(PROP_RAINDROP_EXCERPT);
            }
            else
            {
                props.setProperty(PROP_RAINDROP_EXCERPT, excerpt);
            }
        }

        @Override
        public String getNote() 
        {
            return props.getProperty(PROP_RAINDROP_NOTE);
        }

        @Override
        public void setNote(String note) 
        {
            if(note == null)
            {
                props.remove(PROP_RAINDROP_NOTE);
            }
            else
            {
                props.setProperty(PROP_RAINDROP_NOTE, note);
            }
        }

        @Override
        public String getCover() 
        {
            return props.getProperty(PROP_RAINDROP_COVER);
        }

        @Override
        public void setCover(String cover) 
        {
            if(cover == null)
            {
                props.remove(PROP_RAINDROP_COVER);
            }
            else
            {
                props.setProperty(PROP_RAINDROP_COVER, cover);
            }
        }

        @Override
        public Set<String> getTags() 
        {
            String tags = props.getProperty(PROP_TAGS);
            if(tags != null&& !tags.isBlank())
            {
                return Set.of(tags.split(","));                   
            }                
            return Collections.EMPTY_SET;
        }

        @Override
        public Set<String> getBacklinks() 
        {
            String backlinks = props.getProperty(PROP_BACKLINKS);
            if(backlinks != null && !backlinks.isBlank())
            {
                return Set.of(backlinks.split(","));                   
            }                
            return Collections.EMPTY_SET;
        }  

        @Override
        public Set<String> getDomains()
        {
            String domains = props.getProperty(PROP_DOMAINS);
            if(domains != null)
            {
                return Set.of(domains.split(","));                   
            }                
            return Collections.EMPTY_SET;
        }     
    
        @Override
        public Set<String> getTopics()
        {
            String topics = props.getProperty(PROP_TOPICS);
            if(topics != null)
            {
                return Set.of(topics.split(","));                   
            }                
            return Collections.EMPTY_SET;
        }    

        @Override
        public boolean isImportant() 
        {
            String important = props.getProperty(PROP_RAINDROP_IMPORTANT);
            if(important != null)
            {
                return Boolean.parseBoolean(important);
            }
            return false;
        }

        @Override
        public void setImportant(boolean important) 
        {
            Object oldValue = props.setProperty(PROP_RAINDROP_IMPORTANT, Boolean.toString(important));
            if(oldValue != null)
            {
                oldValue = Boolean.parseBoolean(oldValue.toString());
            }
            propertyChangeSupport.firePropertyChange(PROP_RAINDROP_IMPORTANT, oldValue, important);
        }

        @Override
        public LocalDateTime getReminder() 
        {
            String reminder = props.getProperty(PROP_RAINDROP_REMINDER);
            if(reminder != null)
            {
                return LocalDateTime.parse(reminder, FORMATTER);
            }
            return null;
        }

        @Override
        public void setReminder(LocalDateTime reminder) 
        {
            if(reminder == null)
            {
                props.remove(PROP_RAINDROP_REMINDER);
            }
            else
            {
                props.setProperty(PROP_RAINDROP_REMINDER, reminder.format(FORMATTER));
            }
        }

        @Override
        public LocalDateTime getLastUpdate() 
        {
            String lastUpdate = props.getProperty(PROP_RAINDROP_LAST_UPDATE);
            if(lastUpdate != null)
            {
                return LocalDateTime.parse(lastUpdate, FORMATTER);
            }
            return null;
        }

        @Override
        public void setLastUpdate(LocalDateTime lastUpdate) 
        {
            if(lastUpdate == null)
            {
                Object oldValue = props.remove(PROP_RAINDROP_LAST_UPDATE);
                if(oldValue != null)
                {
                    oldValue = LocalDateTime.parse(oldValue.toString(), FORMATTER);
                }
                propertyChangeSupport.firePropertyChange(PROP_RAINDROP_LAST_UPDATE, oldValue, lastUpdate);
            }
            else
            {
                Object oldValue = props.setProperty(PROP_RAINDROP_LAST_UPDATE, lastUpdate.format(FORMATTER));
                if(oldValue != null)
                {
                    oldValue = LocalDateTime.parse(oldValue.toString(), FORMATTER);
                } 
                propertyChangeSupport.firePropertyChange(PROP_RAINDROP_LAST_UPDATE, oldValue, lastUpdate);
            }
        }

        @Override
        public List<String> getHighlights() 
        {
            String highlights = props.getProperty(PROP_RAINDROP_HIGHLIGHTS);
            if(highlights != null)
            {
                return List.of(highlights.split(","));                   
            }                
            return Collections.EMPTY_LIST;
        }

        @Override
        public String getDomain() 
        {
            return props.getProperty(PROP_RAINDROP_DOMAIN);
        }

        @Override
        public void setDomain(String domain)
        {
            if(domain == null)
            {
                props.remove(PROP_RAINDROP_DOMAIN);
            }
            else
            {
                props.setProperty(PROP_RAINDROP_DOMAIN, domain);
            }
        }

        @Override
        public boolean isRemoved() 
        {
            String removed = props.getProperty(PROP_RAINDROP_REMOVED);
            if(removed != null)
            {
                return Boolean.parseBoolean(removed);
            }
            return false;
        }

        @Override
        public void setRemoved(boolean removed) 
        {
            props.setProperty(PROP_RAINDROP_REMOVED, Boolean.toString(removed));
        } 

        @Override
        public Image getIcon(int type) 
        {    
            return getIcon(); 
        }
    
        @Override
        public String preferredID() 
        {
            return "raindrop";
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
            return "Raindrop";
        }   

        @Override
        public int getPersistenceType() 
        {
            return TopComponent.PERSISTENCE_NEVER;
        }  

        @Override
        public Image getIcon() 
        {
            IconsProvider provider = Lookup.getDefault().lookup(IconsProvider.class);
            return provider.getImage(IconsProvider.ICON.RAINDROP);
        }
    
        @Override
        public boolean equals(Object obj)
        {
            if(obj instanceof Raindrop)
            {
                Raindrop raindrop = (Raindrop)obj;
                boolean isID = raindrop.getSourceID() == getSourceID();
                boolean isType = raindrop.getType() == getType();
                boolean isRemoved = raindrop.isRemoved() == isRemoved();
                boolean isImportant = raindrop.isImportant() == isImportant();
                if(isID && isType && isRemoved && isImportant)
                {
                    return true;
                }
            }
            return false;
        }  
        
        private final class BulletIconProviderImpl implements BulletIconProvider, PropertyChangeListener
        {
            private final ChangeSupport changeSupport; 

            public BulletIconProviderImpl()
            {
                changeSupport = new ChangeSupport(this); 
                propertyChangeSupport.addPropertyChangeListener(PROP_RAINDROP_IMPORTANT, this);
            }          

            @Override
            public Image getBullet() 
            {
                if(isImportant())
                {
                    IconsProvider provider = Lookup.getDefault().lookup(IconsProvider.class);            
                    return provider.getImage(IconsProvider.ICON.BULLET_STAR);                
                }
                return null;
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
        
        private final Raindrop raindrop;

        public MultiViewElementImpl(Raindrop raindrop) 
        {
            this.raindrop = raindrop;
            setLayout(new BoxLayout(this, BoxLayout.LINE_AXIS));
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
            if(browser == null)
            {
                CefClientProvider provider = Lookup.getDefault().lookup(CefClientProvider.class);
                if(provider != null)
                {
                    try
                    {
                        browser = provider.getCefClient().createBrowser(raindrop.getLink(), false, false);   
                        if(browser != null)
                        {
                            add(browser.getUIComponent());
                        }
                    }
                    catch(Exception e)
                    {
                        LOG.warning(e.getMessage());
                    }
                }
            }
            return this;
        }

        @Override
        public JComponent getToolbarRepresentation() 
        {
            if(toolbar == null)
            {
                toolbar = new JToolBar();
                /*
                JCheckBox watchLater = new JCheckBox("Watch Later");
                watchLater.setFocusable(false);
                watchLater.addItemListener(this);
                toolbar.add(watchLater);
                */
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
            
        }

        @Override
        public void componentDeactivated() 
        {
            
        }
    }   
}
