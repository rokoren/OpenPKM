/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package openpkm.core.web;

import java.awt.BorderLayout;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.Properties;
import java.util.Set;
import java.util.logging.Logger;
import javax.swing.Action;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JToolBar;
import openpkm.base.DomainsProvider;
import openpkm.base.IconProvider;
import openpkm.base.PropertiesProvider;
import openpkm.base.TagsProvider;
import openpkm.base.TitleProvider;
import openpkm.base.TopicsProvider;
import openpkm.base.WebPage;
import openpkm.jcef.CefClientProvider;
import openpkm.utils.DisplayNameProviderImpl;
import org.cef.browser.CefBrowser;
import org.netbeans.core.spi.multiview.CloseOperationState;
import org.netbeans.core.spi.multiview.MultiViewDescription;
import org.netbeans.core.spi.multiview.MultiViewElement;
import org.netbeans.core.spi.multiview.MultiViewElementCallback;
import org.openide.awt.UndoRedo;
import org.openide.util.HelpCtx;
import org.openide.util.Lookup;
import org.openide.util.lookup.Lookups;
import org.openide.windows.TopComponent;

/**
 *
 * @author Rok Koren
 */
public abstract class AbstractWebPage implements WebPage, DisplayNameProvider, IconProvider, TagsProvider, DomainsProvider, TopicsProvider, MultiViewDescription
{
    protected static final Logger LOG = Logger.getLogger(AbstractWebPage.class.getName());     

    protected final Properties props; 

    private Lookup lkp;  
    protected State state;        

    public AbstractWebPage(Properties props) 
    {
        this.props = props;
        propertyChangeSupport = new PropertyChangeSupport(this);              
    }

    @Override
    public String getFileName()
    {
        return props.getProperty(PROP_FILE_NAME);
    }        

    @Override
    public String getSourceID()
    {            
        return getFileName();
    }         

    @Override
    public Lookup getLookup() 
    {
        if (lkp == null) 
        { 
            lkp = Lookups.fixed(this);              
        }
        return lkp;
    }  
    
    @Override
    public Document getDocument(String userAgent) throws IOException
    {
        return Jsoup.connect(getUrl()).ignoreContentType(true).userAgent(userAgent).get();   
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
    public String getAppID()
    {
        return props.getProperty(PROP_APP_ID);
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
    public LocalDateTime getTimeCreated() 
    {
        String created = props.getProperty(PROP_TIME_CREATED);
        if(created != null)
        {
            return LocalDateTime.parse(created, DateTimeFormatter.ISO_DATE_TIME);
        }
        return null;
    }                              

    @Override
    public Set<String> getTags()
    {
        if(props.containsKey(PROP_TAGS))
        {
            String string = props.getProperty(PROP_TAGS);
            return Set.of(string.split(","));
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
    public String preferredID() 
    {
        return "web_page";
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
        return "Web Page";
    }   

    @Override
    public int getPersistenceType() 
    {
        return TopComponent.PERSISTENCE_NEVER;
    } 

    private static final class MultiViewElementImpl extends JPanel implements MultiViewElement
    {
        private CefBrowser browser; 
        private JToolBar toolbar;
        
        private transient MultiViewElementCallback callback;  
        
        private final WebPage page;

        public MultiViewElementImpl(WebPage page) 
        {
            this.page = page;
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
            return page.getLookup();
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
                        browser = provider.getCefClient().createBrowser(page.getUrl(), true, false); 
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
