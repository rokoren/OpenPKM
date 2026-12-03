/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package openpkm.core.drawboard.pdf;

import java.awt.BorderLayout;
import java.awt.Image;
import java.beans.BeanInfo;
import java.io.IOException;
import java.io.OutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.Properties;
import java.util.logging.Logger;
import javax.swing.Action;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JToolBar;
import openpkm.base.Article;
import openpkm.base.Book;
import openpkm.base.DescriptionProvider;
import openpkm.base.Document;
import openpkm.base.DrawboardPdf;
import openpkm.base.DrawboardPdfFactory;
import openpkm.base.FileNameProvider;
import openpkm.base.IconProvider;
import openpkm.base.LanguageProvider;
import openpkm.base.PropertiesProvider;
import openpkm.base.Source;
import openpkm.jcef.CefClientProvider;
import org.cef.browser.CefBrowser;
import org.netbeans.core.spi.multiview.CloseOperationState;
import org.netbeans.core.spi.multiview.MultiViewDescription;
import org.netbeans.core.spi.multiview.MultiViewElement;
import org.netbeans.core.spi.multiview.MultiViewElementCallback;
import org.openide.awt.UndoRedo;
import org.openide.util.HelpCtx;
import org.openide.util.Lookup;
import org.openide.util.lookup.ServiceProvider;
import org.openide.windows.TopComponent;

/**
 *
 * @author Rok Koren
 */
@ServiceProvider(service=DrawboardPdfFactory.class)
public class DrawboardPdfFactoryImpl implements DrawboardPdfFactory
{
    private static final Logger LOG = Logger.getLogger(DrawboardPdfFactory.class.getName());     

    @Override
    public DrawboardPdf getDrawboardPdf(Properties props) 
    {
        String name = props.getProperty(PROP_TYPE);
        if(name != null)
        {
            Optional<Type> type = Type.get(name);
            if(type.isPresent())
            {
                if(type.get() == Type.BOOK)
                {
                    return new BookImpl(props);
                }
                else if(type.get() == Type.ARTICLE)
                {
                    return new ArticleImpl(props);
                }                  
                else if(type.get() == Type.DOCUMENT)
                {
                    return new DocumentImpl(props);
                }                                
            }
        }
        return null;
    }
    
    @Override
    public DataGroup getDataGroup(DrawboardPdf pdf)
    {
        if(pdf instanceof Article)
        {
            return DataGroup.ARTICLES;
        }
        else if(pdf instanceof Book)
        {
            return DataGroup.BOOKS;
        }
        else if(pdf instanceof Document)
        {
            return DataGroup.DOCUMENTS;
        }        
        return null;
    }    
    
    @Override
    public void save(DrawboardPdf pdf, OutputStream os, String comments) throws IOException
    {
        pdf.getProperties().store(os, comments);
        LOG.info("Drawboard PDF saved");      
    } 
    
    private static final class BookImpl extends AbstractDrawboardPdf implements Book, DescriptionProvider, LanguageProvider, MultiViewDescription
    { 
        private static final String PROP_WEB_PAGE = "web.page";         
        private static final String PROP_GITHUB   = "github";            
     
        public BookImpl(Properties props)
        {
            super(props);
        } 
        
        @Override
        public String getSourceID()
        {
            return getISBN();
        }                
        
        public String getWebPage()
        {
            return props.getProperty(PROP_WEB_PAGE);
        }
        
        public void setWebPage(String url)
        {
            if(url == null)
            {
                props.remove(PROP_WEB_PAGE);
            }
            else
            {
                props.setProperty(PROP_WEB_PAGE, url);
            }            
        }
        
        public String getGitHub()
        {
            return props.getProperty(PROP_GITHUB);
        }
        
        public void setGitHub(String url)
        {
            if(url == null)
            {
                props.remove(PROP_GITHUB);
            }
            else
            {
                props.setProperty(PROP_GITHUB, url);
            }            
        }  
        
        @Override
        public String getTitle()
        {
            return props.getProperty(PROP_TITLE);
        }        
        
        @Override
        public String getSubtitle() 
        {
            return props.getProperty(PROP_SUBTITLE);
        }

        @Override
        public void setSubtitle(String subtitle)
        {
            if(subtitle == null)
            {
                props.remove(PROP_SUBTITLE);
            }
            else
            {
                props.setProperty(PROP_SUBTITLE, subtitle);
            }
        }

        @Override
        public String getAuthors() 
        {
            return props.getProperty(PROP_AUTHORS);
        }

        @Override
        public void setAuthors(String authors) 
        {
            if(authors == null)
            {
                props.remove(PROP_AUTHORS);
            }
            else
            {
                props.setProperty(PROP_AUTHORS, authors);
            }
        }

        @Override
        public String getPublisher() 
        {
            return props.getProperty(PROP_PUBLISHER);
        }

        @Override
        public void setPublisher(String publisher) 
        {
            if(publisher == null)
            {
                props.remove(PROP_PUBLISHER);
            }
            else
            {
                props.setProperty(PROP_PUBLISHER, publisher);
            }
        }

        @Override
        public LocalDate getPublishDate() 
        {
            String string = props.getProperty(PROP_PUBLISH_DATE);
            if(string != null)
            {
                return LocalDate.parse(string, DateTimeFormatter.ISO_DATE);
            }
            return null;
        }

        @Override
        public void setPublishDate(LocalDate date) 
        {
            if(date == null)
            {
                props.remove(PROP_PUBLISH_DATE);
            }
            else
            {
                props.setProperty(PROP_PUBLISH_DATE, date.format(DateTimeFormatter.ISO_DATE));
            }
        }

        @Override
        public String getLanguage() 
        {
            return props.getProperty(PROP_LANGUAGE);
        }

        @Override
        public String getISBN() 
        {
            return props.getProperty(PROP_ISBN);
        }

        @Override
        public void setISBN(String isbn) 
        {
            if(isbn == null)
            {
                props.remove(PROP_ISBN);
            }
            else
            {
                props.setProperty(PROP_ISBN, isbn);
            }
        }
        
        @Override
        public String getDescription()
        {
            return props.getProperty(PROP_DESCRIPTION);
        }          
        
        @Override
        public String preferredID() 
        {
            return "book";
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
            return "Book";
        }   
        
        @Override
        public int getPersistenceType() 
        {
            return TopComponent.PERSISTENCE_NEVER;
        }         

        @Override
        public Image getIcon()
        {
            IconProvider provider = getLookup().lookup(IconProvider.class);
            return provider.getIcon(BeanInfo.ICON_COLOR_16x16);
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
            return new BookImpl(properties);
        }          
    }
    
    private static final class ArticleImpl extends AbstractDrawboardPdf implements Article, LanguageProvider, FileNameProvider, MultiViewDescription
    {                      
        public ArticleImpl(Properties props)
        {
            super(props);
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
        public String getTitle()
        {
            return props.getProperty(PROP_TITLE);
        }        
        
        @Override
        public String getAuthor() 
        {
            return props.getProperty(PROP_AUTHOR);
        }

        @Override
        public void setAuthor(String author) 
        {
            if(author == null)
            {
                props.remove(PROP_AUTHOR);
            }
            else
            {
                props.setProperty(PROP_AUTHOR, author);
            }
        }        

        @Override
        public String getPublisher() 
        {
            return props.getProperty(PROP_PUBLISHER);
        }

        @Override
        public void setPublisher(String publisher) 
        {
            if(publisher == null)
            {
                props.remove(PROP_PUBLISHER);
            }
            else
            {
                props.setProperty(PROP_PUBLISHER, publisher);
            }
        }
        
        @Override
        public LocalDate getPublishDate() 
        {
            String string = props.getProperty(PROP_PUBLISH_DATE);
            if(string != null)
            {
                return LocalDate.parse(string, DateTimeFormatter.ISO_DATE);
            }
            return null;
        }

        @Override
        public void setPublishDate(LocalDate date) 
        {
            if(date == null)
            {
                props.remove(PROP_PUBLISH_DATE);
            }
            else
            {
                props.setProperty(PROP_PUBLISH_DATE, date.format(DateTimeFormatter.ISO_DATE));
            }
        }          

        @Override
        public String getLanguage() 
        {
            return props.getProperty(PROP_LANGUAGE);
        }
        
        @Override
        public String preferredID() 
        {
            return "article";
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
            return "Article";
        }   
        
        @Override
        public int getPersistenceType() 
        {
            return TopComponent.PERSISTENCE_NEVER;
        }  
        
        @Override
        public Image getIcon()
        {
            IconProvider provider = getLookup().lookup(IconProvider.class);
            return provider.getIcon(BeanInfo.ICON_COLOR_16x16);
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
            return new ArticleImpl(properties);
        }          
    }    
    
    private static final class DocumentImpl extends AbstractDrawboardPdf implements Document, FileNameProvider, MultiViewDescription
    {                   
        public DocumentImpl(Properties props)
        {
            super(props);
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
        public String getNumber()
        {
            return props.getProperty(PROP_DOCUMENT_NUMBER);
        }
        
        @Override
        public String getTitle()
        {
            return props.getProperty(PROP_TITLE);
        }

        @Override
        public Type getType()
        {
            String string = props.getProperty(PROP_DOCUMENT_TYPE);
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
        public String getOrganization() 
        {
            return props.getProperty(PROP_ORGANIZATION);
        }

        @Override
        public LocalDate getReleaseDate() 
        {
            String string = props.getProperty(PROP_RELEASE_DATE);
            if(string != null)
            {
                return LocalDate.parse(string, DateTimeFormatter.ISO_DATE);
            }
            return null;
        }

        @Override
        public String getLanguage() 
        {
            return props.getProperty(PROP_LANGUAGE);
        }  
        
        @Override
        public String preferredID() 
        {
            return "document";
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
            return "Document";
        }   
        
        @Override
        public int getPersistenceType() 
        {
            return TopComponent.PERSISTENCE_NEVER;
        }  

        @Override
        public Image getIcon()
        {
            IconProvider provider = getLookup().lookup(IconProvider.class);
            return provider.getIcon(BeanInfo.ICON_COLOR_16x16);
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
            return new DocumentImpl(properties);
        }          
    }    
    
    private static final class MultiViewElementImpl extends JPanel implements MultiViewElement
    {
        private CefBrowser browser; 
        private JToolBar toolbar;
        
        private transient MultiViewElementCallback callback;  
        
        private final DrawboardPdf pdf;

        public MultiViewElementImpl(DrawboardPdf pdf) 
        {
            this.pdf = pdf;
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
            return Lookup.EMPTY;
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
                        browser = provider.getCefClient().createBrowser(pdf.getLink(), false, false); 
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
