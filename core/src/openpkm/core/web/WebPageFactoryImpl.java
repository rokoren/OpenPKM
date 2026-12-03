/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package openpkm.core.web;

import java.awt.BorderLayout;
import java.awt.Image;
import java.io.IOException;
import java.io.OutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.Optional;
import java.util.Properties;
import java.util.Set;
import java.util.logging.Logger;
import javax.swing.Action;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JToolBar;
import openpkm.base.DisplayNameProvider;
import openpkm.base.DomainsProvider;
import openpkm.base.IconsProvider;
import openpkm.base.PropertiesProvider;
import openpkm.base.ReadLaterProvider;
import openpkm.base.ReadLaterProviderExt;
import openpkm.base.RecycleBinProvider;
import openpkm.base.RecycleBinProviderExt;
import openpkm.base.Source;
import openpkm.base.TagsProvider;
import openpkm.base.TitleProvider;
import openpkm.base.TopicsProvider;
import openpkm.base.WebPage;
import openpkm.base.WebPageFactory;
import openpkm.jcef.CefClientProvider;
import openpkm.utils.IconProviderImpl;
import org.cef.browser.CefBrowser;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.netbeans.core.spi.multiview.CloseOperationState;
import org.netbeans.core.spi.multiview.MultiViewDescription;
import org.netbeans.core.spi.multiview.MultiViewElement;
import org.netbeans.core.spi.multiview.MultiViewElementCallback;
import org.openide.awt.UndoRedo;
import org.openide.util.HelpCtx;
import org.openide.util.Lookup;
import org.openide.util.lookup.Lookups;
import org.openide.util.lookup.ServiceProvider;
import org.openide.windows.TopComponent;

/**
 *
 * @author Rok Koren
 */
@ServiceProvider(service=WebPageFactory.class)
public class WebPageFactoryImpl implements WebPageFactory 
{
    private static final Logger LOG = Logger.getLogger(WebPageFactory.class.getName());     
    
    @Override
    public WebPage getWebPage(Properties props) 
    {
        return new WebPageImpl(props);
    } 

    @Override
    public DataGroup getDataGroup(WebPage page)
    {
        if(page instanceof RecycleBinProvider provider)
        {
            if(provider.isRecycleBin())
            {
                return DataGroup.RECYCLE_BIN;
            }
        }  

        if(page instanceof ReadLaterProvider provider)
        {
            if(provider.isReadLater())
            {
                return DataGroup.READ_LATER;
            }
        }        
                
        if(page.getType() == WebPage.Type.HOME_PAGE)
        {
            return DataGroup.CHANNELS;
        }
        else if(page.getType() == WebPage.Type.FACEBOOK)
        {
            return DataGroup.CHANNELS;
        }
        else if(page.getType() == WebPage.Type.GIT_HUB)
        {
            return DataGroup.CHANNELS;
        }  
        else if(page.getType() == WebPage.Type.TWITTER)
        {
            return DataGroup.CHANNELS;
        }  
        else if(page.getType() == WebPage.Type.BLOG)
        {
            return DataGroup.CHANNELS;
        }  
        else if(page.getType() == WebPage.Type.ARTICLE)
        {
            return DataGroup.ARTICLES;
        }        
        return null;
    } 
    
    @Override
    public void save(WebPage page, OutputStream os, String comments) throws IOException
    {
        page.getProperties().store(os, comments); 
        LOG.info("Web Page saved");
    }  
    
    private static class WebPageImpl implements WebPage, TitleProvider, DisplayNameProvider, TagsProvider, DomainsProvider, TopicsProvider, ReadLaterProviderExt, RecycleBinProviderExt, MultiViewDescription
    {
        private static final Logger LOG = Logger.getLogger(WebPageImpl.class.getName());     

        private final Properties props;   

        private Lookup lkp;  
        private State state;        

        public WebPageImpl(Properties props) 
        {
            this.props = props;            
        }

        @Override
        public String getSourceID()
        {            
            return getFileName();
        }  

        @Override
        public String getFileName()
        {
            return props.getProperty(PROP_FILE_NAME);
        } 
        
        @Override
        public Type getType()
        {
            String string = props.getProperty(PROP_TYPE);
            if(string != null)
            {
                Optional<Type> type = Type.get(string);
                if(type.isPresent())
                {
                    return type.get();
                }
            }
            return null;
        }

        @Override
        public String getUrl()
        {
            return props.getProperty(PROP_URL);
        }

        @Override
        public String getDisplayName(TextFormat format)
        {
            return getTitle();
        }                   

        @Override
        public Document getDocument(String userAgent) throws IOException
        {
            return Jsoup.connect(getUrl()).ignoreContentType(true).userAgent(userAgent).get();   
        } 

        @Override
        public Lookup getLookup() 
        {
            if (lkp == null) 
            {
                lkp = Lookups.fixed(this, new IconProviderImpl(this));              
            }
            return lkp;
        }                 

        @Override
        public String getTitle()
        {
            return props.getProperty(PROP_TITLE);
        } 
        
        @Override
        public boolean isReadLater()
        {
            String string = props.getProperty(PROP_READ_LATER);
            if(string != null)
            {
                return Boolean.parseBoolean(string);
            }
            return false;
        }
        
        @Override
        public void setReadLater(boolean readLater)
        {
            props.setProperty(PROP_READ_LATER, Boolean.toString(readLater));
        }
        
        @Override
        public boolean isRecycleBin()
        {
            String string = props.getProperty(PROP_RECYCLE_BIN);
            if(string != null)
            {
                return Boolean.parseBoolean(string);
            }
            return false;
        }
        
        @Override
        public void setRecycleBin(boolean recycleBin)
        {
            props.setProperty(PROP_RECYCLE_BIN, Boolean.toString(recycleBin));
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
        public Image getIcon() 
        {  
            IconsProvider provider = Lookup.getDefault().lookup(IconsProvider.class);
            return provider.getImage(getType().getIcon());             
        }          

        @Override
        public int getPersistenceType() 
        {
            return TopComponent.PERSISTENCE_NEVER;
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
            return new WebPageImpl(properties);
        }
    }
    
    public static final class MultiViewElementImpl extends JPanel implements MultiViewElement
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
