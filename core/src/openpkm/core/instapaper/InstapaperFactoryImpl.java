/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package openpkm.core.instapaper;

import java.awt.Image;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.IOException;
import java.io.OutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Properties;
import java.util.logging.Logger;
import javax.swing.Action;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JToolBar;
import javax.swing.event.ChangeListener;
import openpkm.base.BulletIconProvider;
import openpkm.base.IconProvider;
import openpkm.base.IconsProvider;
import org.json.JSONObject;
import org.openide.util.lookup.ServiceProvider;
import openpkm.base.PropertiesProvider;
import openpkm.base.RecycleBinProvider;
import openpkm.base.Source;
import openpkm.base.VisibilityProvider;
import openpkm.instapaper.InstapaperBookmark;
import openpkm.instapaper.InstapaperFactory;
import openpkm.instapaper.InstapaperFolder;
import openpkm.instapaper.InstapaperTag;
import openpkm.jcef.CefAppProvider;
import openpkm.utils.DateTimeUtils;
import openpkm.utils.DisplayNameProviderImpl;
import openpkm.utils.ShortDescriptionProviderImpl;
import openpkm.utils.Utils;
import org.cef.CefClient;
import org.cef.browser.CefBrowser;
import org.json.JSONArray;
import org.netbeans.core.spi.multiview.CloseOperationState;
import org.netbeans.core.spi.multiview.MultiViewDescription;
import org.netbeans.core.spi.multiview.MultiViewElement;
import org.netbeans.core.spi.multiview.MultiViewElementCallback;
import org.openide.awt.UndoRedo;
import org.openide.util.ChangeSupport;
import org.openide.util.HelpCtx;
import org.openide.util.Lookup;
import org.openide.util.lookup.Lookups;
import org.openide.windows.TopComponent;

/**
 *
 * @author Rok Koren
 */
@ServiceProvider(service=InstapaperFactory.class)
public class InstapaperFactoryImpl implements InstapaperFactory
{
    private static final Logger LOG = Logger.getLogger(InstapaperFactory.class.getName()); 
    
    private static final String PROP_BOOKMARK_ID             = "instapaper.bookmark.id";    
    private static final String PROP_BOOKMARK_CATEGORY       = "instapaper.bookmark.category";  
    private static final String PROP_BOOKMARK_TITLE          = "instapaper.bookmark.title";
    private static final String PROP_BOOKMARK_DESCRIPTION    = "instapaper.bookmark.description";        
    private static final String PROP_BOOKMARK_URL            = "instapaper.bookmark.url";
    private static final String PROP_BOOKMARK_IMAGE          = "instapaper.bookmark.image";
    private static final String PROP_BOOKMARK_LIKED          = "instapaper.bookmark.liked";
    private static final String PROP_BOOKMARK_ARCHIVED       = "instapaper.bookmark.archived";
    private static final String PROP_BOOKMARK_TIME_SAVED     = "instapaper.bookmark.time.saved";
    private static final String PROP_BOOKMARK_TIME_PUBLISHED = "instapaper.bookmark.time.published";
    private static final String PROP_BOOKMARK_AUTHOR         = "instapaper.bookmark.author";
    private static final String PROP_BOOKMARK_FOLDER_ID      = "instapaper.bookmark.folder.id";
    private static final String PROP_BOOKMARK_TAGS           = "instapaper.bookmark.tags";
    private static final String PROP_BOOKMARK_PROGRESS       = "instapaper.bookmark.progress";    

    @Override
    public InstapaperFolder getFolder(JSONObject json) 
    {
        int folderID = json.getInt("id");
        InstapaperFolder folder = new InstapaperFolderImpl(folderID);        
        String title = json.getString("title");
        int position = json.getInt("position");
        boolean isPublic = json.getBoolean("public");
        folder.setTitle(title);
        folder.setPosition(position);
        folder.setPublic(isPublic);        
        return folder;
    }
    
    @Override
    public InstapaperTag getTag(JSONObject json) 
    {
        int tagID = json.getInt("id");
        InstapaperTag tag = new InstapaperTagImpl(tagID);        
        String name = json.getString("name");
        String slug = json.getString("slug");
        int count = json.getInt("count");
        tag.setName(name);
        tag.setCount(count);
        tag.setSlug(slug);        
        return tag;
    }    
    
    @Override
    public InstapaperBookmark getBookmark(JSONObject json) 
    {
        int bookmarkID = json.getInt("id");
        int category = json.getInt("category");
        String url = json.getString("url");
        String title = json.getString("title");
        JSONObject progress = json.getJSONObject("progress");
        boolean liked = json.getBoolean("liked");
        boolean archived = json.getBoolean("archived");
        int time = json.getInt("time");
        JSONArray tags = json.getJSONArray("tags");
        
        LocalDateTime timeSaved = DateTimeUtils.asLocalDateTime(new Date(time));
        
        Properties props = new Properties();
        
        props.setProperty(InstapaperBookmark.PROP_TIME_CREATED, LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME));
        props.setProperty(InstapaperBookmark.PROP_APP_ID, Utils.getAppID());          
        props.setProperty(VisibilityProvider.PROP_VISIBILITY_ID, VisibilityProvider.Modifier.DEFAULT.getVisibilityID());         
        
        props.setProperty(PROP_BOOKMARK_ID, bookmarkID + "");
        props.setProperty(PROP_BOOKMARK_CATEGORY, category + "");
        props.setProperty(PROP_BOOKMARK_URL, url);
        props.setProperty(PROP_BOOKMARK_TITLE, title);
        props.setProperty(PROP_BOOKMARK_PROGRESS, progress.toString());
        props.setProperty(PROP_BOOKMARK_LIKED, Boolean.toString(liked));
        props.setProperty(PROP_BOOKMARK_ARCHIVED, Boolean.toString(archived));
        props.setProperty(PROP_BOOKMARK_TIME_SAVED, timeSaved.format(DateTimeFormatter.ISO_DATE_TIME));
        props.setProperty(PROP_BOOKMARK_TAGS, tags.toString());

        if(!json.isNull("description"))
        {
            String description = json.getString("description");
            props.setProperty(PROP_BOOKMARK_DESCRIPTION, description);          
        }
        
        if(!json.isNull("image"))
        {
            String image = json.getString("image");  
            props.setProperty(PROP_BOOKMARK_IMAGE, image);            
        }
        
        if(!json.isNull("pubtime"))
        {
            int pubtime = json.getInt("pubtime");
            LocalDateTime timePublished = DateTimeUtils.asLocalDateTime(new Date(pubtime));            
            props.setProperty(PROP_BOOKMARK_TIME_PUBLISHED, timePublished.format(DateTimeFormatter.ISO_DATE_TIME));            
        }

        if(!json.isNull("author"))
        {
            String author = json.getString("author");
            props.setProperty(PROP_BOOKMARK_AUTHOR, author);
        }
        
        if(!json.isNull("folder_id"))
        {
            int folderID = json.getInt("folder_id");
            props.setProperty(PROP_BOOKMARK_FOLDER_ID, folderID + "");
        }
        
        return new InstapaperBookmarkImpl(props);
    }  
    
    @Override
    public InstapaperBookmark getBookmark(Properties props)
    {
        return new InstapaperBookmarkImpl(props);
    }

    @Override
    public DataGroup getDataGroup(InstapaperBookmark bookmark) 
    {
        if(bookmark instanceof RecycleBinProvider provider)
        {
            if(provider.isRecycleBin())
            {
                return DataGroup.RECYCLE_BIN;
            }
        }  
        
        if(bookmark.getCategory() == InstapaperBookmark.CATEGORY_ARTICLE)
        {
            return DataGroup.ARTICLES;
        }
        else if(bookmark.getCategory() == InstapaperBookmark.CATEGORY_VIDEO)
        {
            return DataGroup.VIDEOS;
        }   

        return null;    
    }
    
    @Override
    public String getCategory(InstapaperBookmark bookmark)
    {
        if(getDataGroup(bookmark) == DataGroup.LINKS)
        {
            return CATEGORY_LINK;
        }
        else if(getDataGroup(bookmark) == DataGroup.ARTICLES)
        {
            return CATEGORY_ARTICLE;
        }         
        else if(getDataGroup(bookmark) == DataGroup.VIDEOS)
        {
            return CATEGORY_VIDEO;
        }        
        return null;
    }     

    @Override
    public void save(InstapaperBookmark instapaper, OutputStream os, String comments) throws IOException 
    {
        instapaper.getProperties().store(os, comments);
        LOG.info("Instapaper saved");    
    }
    
    private static final class InstapaperFolderImpl implements InstapaperFolder
    {
        private final int folderID;
        
        private String title;
        private Integer position;
        private boolean isPublic;

        public InstapaperFolderImpl(int folderID) 
        {
            this.folderID = folderID;
        }
        
        @Override
        public int getFolderID()
        {
            return folderID;
        }
        
        @Override
        public String getTitle()
        {
            return title;
        }
        
        @Override
        public void setTitle(String title)
        {
            this.title = title;
        }
        
        @Override
        public Integer getPosition()
        {
            return position;
        }
        
        @Override
        public void setPosition(Integer position)
        {
            this.position = position;
        }
        
        @Override
        public boolean isPublic()
        {
            return isPublic;
        }
        
        @Override
        public void setPublic(boolean isPublic)
        {
            this.isPublic = isPublic;
        }
        
        @Override
        public String toString()
        {
            return getTitle();
        }          
    }
    
    private static final class InstapaperTagImpl implements InstapaperTag
    {
        private final int tagID;
        
        private String name, slug;
        private Integer count;

        public InstapaperTagImpl(int tagID) 
        {
            this.tagID = tagID;
        }
        
        @Override
        public int getTagID()
        {
            return tagID;
        }
        
        @Override
        public String getName()
        {
            return name;
        }
        
        @Override
        public void setName(String name)
        {
            this.name = name;
        }

        @Override
        public String getSlug()
        {
            return slug;
        }
        
        @Override
        public void setSlug(String slug)
        {
            this.slug = slug;
        }
        
        @Override
        public Integer getCount()
        {
            return count;
        }
        
        @Override
        public void setCount(Integer count)
        {
            this.count = count;
        }
        
        @Override
        public String toString()
        {
            return getName();
        }          
    }    
    
    private static final class InstapaperBookmarkImpl extends PropertyChangeSupport implements InstapaperBookmark, IconProvider, MultiViewDescription, PropertyChangeListener
    {
        private final Properties props;    

        private Lookup lkp; 
        private State state; 

        public InstapaperBookmarkImpl(Properties props) 
        {
            super(props);
            this.props = props;
            addPropertyChangeListener(this);
        }
        
// TODO TitleProviderExt

        @Override
        public String getTitle()
        {
            return props.getProperty(PROP_BOOKMARK_TITLE);
        }
        
        @Override
        public void setTitle(String title)
        {
            if(title == null)
            {
                Object oldValue = props.remove(PROP_BOOKMARK_TITLE);
                if(oldValue != null)
                {
                    oldValue = oldValue.toString();
                }
                firePropertyChange(PROP_BOOKMARK_TITLE, oldValue, title);
            }
            else
            {
                Object oldValue = props.setProperty(PROP_BOOKMARK_TITLE, title);
                if(oldValue != null)
                {
                    oldValue = oldValue.toString();
                }
                firePropertyChange(PROP_BOOKMARK_TITLE, oldValue, title);                
            }
        }
        
        @Override
        public void addTitleListener(PropertyChangeListener listener)
        {
            addPropertyChangeListener(PROP_BOOKMARK_TITLE, listener);
        }
        
        @Override
        public void removeTitleListener(PropertyChangeListener listener)
        {
            removePropertyChangeListener(PROP_BOOKMARK_TITLE, listener);
        }        
        
// TODO DescriptionProvider

        @Override
        public String getDescription()
        {
            return props.getProperty(PROP_BOOKMARK_DESCRIPTION);
        }  
        
        @Override
        public void setDescription(String desc)
        {
            if(desc == null)
            {
                Object oldValue = props.remove(PROP_BOOKMARK_DESCRIPTION);
                if(oldValue != null)
                {
                    oldValue = oldValue.toString();
                }
                firePropertyChange(PROP_BOOKMARK_DESCRIPTION, oldValue, desc);
            }
            else
            {
                Object oldValue = props.setProperty(PROP_BOOKMARK_DESCRIPTION, desc);
                if(oldValue != null)
                {
                    oldValue = oldValue.toString();
                }
                firePropertyChange(PROP_BOOKMARK_DESCRIPTION, oldValue, desc);                
            }
        }   
        
        @Override
        public void addDescriptionListener(PropertyChangeListener listener)
        {
            addPropertyChangeListener(PROP_BOOKMARK_DESCRIPTION, listener);
        }
        
        @Override
        public void removeDescriptionListener(PropertyChangeListener listener)
        {
            removePropertyChangeListener(PROP_BOOKMARK_DESCRIPTION, listener);
        }          
        
// TODO InstapaperBookmark
        
        @Override
        public int getBookmarkID()
        {
            String string = props.getProperty(PROP_BOOKMARK_ID);
            if(string != null)
            {
                return Integer.parseInt(string);
            }                        
            return -1;
        }
        
        @Override
        public int getCategory()
        {
            String string = props.getProperty(PROP_BOOKMARK_CATEGORY);
            if(string != null)
            {
                return Integer.parseInt(string);
            }
            return InstapaperBookmark.CATEGORY_ARTICLE;
        }
        
        @Override
        public String getUrl()
        {
            return props.getProperty(PROP_BOOKMARK_URL);
        }

        @Override
        public void setUrl(String url)
        {
            if(url == null)
            {
                Object oldValue = props.remove(PROP_BOOKMARK_URL);
                if(oldValue != null)
                {
                    oldValue = oldValue.toString();
                }
                firePropertyChange(PROP_BOOKMARK_URL, oldValue, url);
            }
            else
            {
                Object oldValue = props.setProperty(PROP_BOOKMARK_URL, url);
                if(oldValue != null)
                {
                    oldValue = oldValue.toString();
                }
                firePropertyChange(PROP_BOOKMARK_URL, oldValue, url);                
            }
        }        
        
        @Override
        public String getImage()
        {
            return props.getProperty(PROP_BOOKMARK_IMAGE);
        }
        
        @Override
        public void setImage(String image)
        {
            if(image == null)
            {
                Object oldValue = props.remove(PROP_BOOKMARK_IMAGE);
                if(oldValue != null)
                {
                    oldValue = oldValue.toString();
                }
                firePropertyChange(PROP_BOOKMARK_IMAGE, oldValue, image);
            }
            else
            {
                Object oldValue = props.setProperty(PROP_BOOKMARK_IMAGE, image);
                if(oldValue != null)
                {
                    oldValue = oldValue.toString();
                }
                firePropertyChange(PROP_BOOKMARK_IMAGE, oldValue, image);                
            }
        } 

        @Override
        public boolean isLiked()
        {
            String string = props.getProperty(PROP_BOOKMARK_LIKED);
            if(string != null)
            {
                return Boolean.parseBoolean(string);
            }
            return false;
        }
        
        @Override
        public void setLiked(boolean liked)
        {
            boolean oldValue = isLiked();
            props.setProperty(PROP_BOOKMARK_LIKED, Boolean.toString(liked));
            firePropertyChange(PROP_BOOKMARK_LIKED, oldValue, liked);           
        }
        
        @Override
        public boolean isArchived()
        {
            String string = props.getProperty(PROP_BOOKMARK_ARCHIVED);
            if(string != null)
            {
                return Boolean.parseBoolean(string);
            }
            return false;
        }
        
        @Override
        public void setArchived(boolean archived)
        {
            boolean oldValue = isArchived();
            props.setProperty(PROP_BOOKMARK_ARCHIVED, Boolean.toString(archived));
            firePropertyChange(PROP_BOOKMARK_ARCHIVED, oldValue, archived);           
        }   
        
        @Override
        public LocalDateTime getTimeSaved()
        {
            String string = props.getProperty(PROP_BOOKMARK_TIME_SAVED);
            if(string != null)
            {
                return LocalDateTime.parse(string, DateTimeFormatter.ISO_DATE_TIME);
            }
            return null;
        }
        
        @Override
        public void setTimeSaved(LocalDateTime time)
        {
            LocalDateTime oldValue = getTimeSaved();
            if(time == null)
            {
                props.remove(PROP_BOOKMARK_TIME_SAVED);
            }
            else
            {
                props.setProperty(PROP_BOOKMARK_TIME_SAVED, time.format(DateTimeFormatter.ISO_DATE_TIME));
            }
            firePropertyChange(PROP_BOOKMARK_TIME_SAVED, oldValue, time);
        }
        
        @Override
        public LocalDateTime getTimePublished()
        {
            String string = props.getProperty(PROP_BOOKMARK_TIME_PUBLISHED);
            if(string != null)
            {
                return LocalDateTime.parse(string, DateTimeFormatter.ISO_DATE_TIME);
            }
            return null;
        }
        
        @Override
        public void setTimePublished(LocalDateTime time)
        {
            LocalDateTime oldValue = getTimePublished();
            if(time == null)
            {
                props.remove(PROP_BOOKMARK_TIME_PUBLISHED);
            }
            else
            {
                props.setProperty(PROP_BOOKMARK_TIME_PUBLISHED, time.format(DateTimeFormatter.ISO_DATE_TIME));
            }
            firePropertyChange(PROP_BOOKMARK_TIME_PUBLISHED, oldValue, time);
        }  
        
        @Override
        public String getAuthor()
        {
            return props.getProperty(PROP_BOOKMARK_AUTHOR);
        }
        
        @Override
        public void setAuthor(String author)
        {
            if(author == null)
            {
                Object oldValue = props.remove(PROP_BOOKMARK_AUTHOR);
                if(oldValue != null)
                {
                    oldValue = oldValue.toString();
                }
                firePropertyChange(PROP_BOOKMARK_AUTHOR, oldValue, author);
            }
            else
            {
                Object oldValue = props.setProperty(PROP_BOOKMARK_AUTHOR, author);
                if(oldValue != null)
                {
                    oldValue = oldValue.toString();
                }
                firePropertyChange(PROP_BOOKMARK_AUTHOR, oldValue, author);                
            }
        }  
        
        @Override
        public Integer getFolderID()
        {
            String string = props.getProperty(PROP_BOOKMARK_FOLDER_ID);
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
        public void setFolderID(Integer folderID)
        {
            Integer oldValue = getFolderID();
            if(folderID == null)
            {
                props.remove(PROP_BOOKMARK_FOLDER_ID);
            }
            else
            {
                props.setProperty(PROP_BOOKMARK_FOLDER_ID, folderID.toString());
            }
            firePropertyChange(PROP_BOOKMARK_FOLDER_ID, oldValue, folderID);
        } 
        
        @Override
        public String getBookmarkTags()
        {
            return props.getProperty(PROP_BOOKMARK_TAGS);
        }
        
        @Override
        public void setBookmarkTags(String tags)
        {
            if(tags == null)
            {
                Object oldValue = props.remove(PROP_BOOKMARK_TAGS);
                if(oldValue != null)
                {
                    oldValue = oldValue.toString();
                }
                firePropertyChange(PROP_BOOKMARK_TAGS, oldValue, tags);
            }
            else
            {
                Object oldValue = props.setProperty(PROP_BOOKMARK_TAGS, tags);
                if(oldValue != null)
                {
                    oldValue = oldValue.toString();
                }
                firePropertyChange(PROP_BOOKMARK_TAGS, oldValue, tags);                
            }
        } 

        @Override
        public String getProgress()
        {
            return props.getProperty(PROP_BOOKMARK_PROGRESS);
        }
        
        @Override
        public void setProgress(String progress)
        {
            if(progress == null)
            {
                Object oldValue = props.remove(PROP_BOOKMARK_PROGRESS);
                if(oldValue != null)
                {
                    oldValue = oldValue.toString();
                }
                firePropertyChange(PROP_BOOKMARK_PROGRESS, oldValue, progress);
            }
            else
            {
                Object oldValue = props.setProperty(PROP_BOOKMARK_PROGRESS, progress);
                if(oldValue != null)
                {
                    oldValue = oldValue.toString();
                }
                firePropertyChange(PROP_BOOKMARK_PROGRESS, oldValue, progress);                
            }
        }  
        
        @Override
        public Image getIcon(int type) 
        {    
            return getIcon(); 
        }

        @Override
        public String preferredID() 
        {
            return "instapaper";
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
            return "Instapaper";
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
            return provider.getImage(IconsProvider.ICON.INSTAPAPER);
        }        
        
        @Override
        public Lookup getLookup() 
        {
            if (lkp == null) 
            { 
                lkp = Lookups.fixed(this, new DisplayNameProviderImpl(this), new ShortDescriptionProviderImpl(this), new BulletIconProviderImpl());              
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
            state = State.DELETED;       
        } 
        
        @Override
        public boolean isRecycleBin()
        {
            return isArchived();
        } 
        
        @Override
        public String getSourceID()
        {
            return getBookmarkID() + "";
        }
    
        @Override
        public String getAppID()
        {
            return props.getProperty(PROP_APP_ID);
        }    

        @Override
        public LocalDateTime getTimeCreated() 
        {
            String created = props.getProperty(InstapaperBookmark.PROP_TIME_CREATED);
            if(created != null)
            {
                return LocalDateTime.parse(created, DateTimeFormatter.ISO_DATE_TIME);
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
        public Source clone(PropertiesProvider provider)
        {
            Properties properties = new Properties();
            properties.putAll(props);
            if(provider != null)
            {
                properties.putAll(provider.getProperties());      
            }
            return new InstapaperBookmarkImpl(properties);
        }          
        
        @Override
        public void propertyChange(PropertyChangeEvent evt) 
        {
            if(state != State.DELETED)
            {
                markModified();
            }
        } 
        
        private final class BulletIconProviderImpl implements BulletIconProvider, PropertyChangeListener
        {
            private final ChangeSupport changeSupport; 

            public BulletIconProviderImpl()
            {
                changeSupport = new ChangeSupport(this); 
                addPropertyChangeListener(PROP_BOOKMARK_LIKED, this);
            }          

            @Override
            public Image getBullet() 
            {
                if(isLiked())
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
        private JToolBar toolbar;
        
        private CefClient client;
        private CefBrowser browser;         
        
        private transient MultiViewElementCallback callback;  
        
        private final InstapaperBookmark bookmark;

        public MultiViewElementImpl(InstapaperBookmark bookmark) 
        {
            this.bookmark = bookmark;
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
            return bookmark.getLookup();
        }        

        @Override
        public void componentOpened() 
        {
            CefAppProvider provider = Lookup.getDefault().lookup(CefAppProvider.class);
            if(provider != null)
            {
                try
                {
                    client = provider.getApp().createClient();
                    browser = client.createBrowser(bookmark.getUrl(), false, false);                
                    add(browser.getUIComponent());                                
                }
                catch(Exception e)
                {
                    LOG.warning(e.getMessage());
                }
            }             
        }

        @Override
        public void componentClosed() 
        {
            removeAll();
            if(browser != null)
            {                
                browser.close(true);
            }
            if(client != null)
            {
                client.dispose();                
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
