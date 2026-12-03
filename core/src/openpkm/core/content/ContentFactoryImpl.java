/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package openpkm.core.content;

import java.awt.Image;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.IOException;
import java.io.OutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Collections;
import java.util.Optional;
import java.util.Properties;
import java.util.Set;
import java.util.logging.Logger;
import openpkm.base.Article;
import openpkm.base.BacklinksProvider;
import openpkm.base.Book;
import openpkm.base.Content;
import openpkm.base.Document;
import openpkm.base.IconProvider;
import openpkm.base.Note;
import openpkm.base.PropertiesProvider;
import openpkm.base.SomedayMaybeProvider;
import openpkm.base.TagsProvider;
import openpkm.base.TopicsProvider;
import openpkm.base.VisibilityProvider;
import openpkm.utils.DisplayNameProviderImpl;
import org.netbeans.api.annotations.common.StaticResource;
import org.openide.util.ImageUtilities;
import org.openide.util.Lookup;
import org.openide.util.lookup.Lookups;
import org.openide.util.lookup.ServiceProvider;
import openpkm.base.ContentFactory;
import openpkm.base.DescriptionProviderExt;
import openpkm.base.DisplayNameProvider;
import openpkm.base.FileNameProvider;
import openpkm.base.GoalsProvider;
import openpkm.base.IconsProvider;
import openpkm.base.LanguageProviderExt;
import openpkm.base.LiteratureNote;
import openpkm.base.Source;
import openpkm.base.TitleProviderExt;
import openpkm.utils.ShortDescriptionProviderImpl;

/**
 *
 * @author Rok Koren
 */
@ServiceProvider(service=ContentFactory.class)
public class ContentFactoryImpl implements ContentFactory
{
    private static final Logger LOG = Logger.getLogger(ContentFactory.class.getName());             
    
    @Override
    public Content getContent(Properties props) 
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
                else if(type.get() == Type.NOTE)
                {
                    return new NoteImpl(props);
                } 
                else if(type.get() == Type.IDEA)
                {
                    return new Idea(props);
                }  
                else if(type.get() == Type.LITERATURE_NOTE)
                {
                    return new LiteratureNoteImpl(props);
                }   
                else if(type.get() == Type.DAILY_JOT)
                {
                    return new DailyJot(props);
                }                  
            }
        }
        return null;
    } 
    
    @Override
    public DataGroup getDataGroup(Content content)
    {
        String name = content.getProperties().getProperty(PROP_TYPE);
        if(name != null)
        {
            Optional<Type> type = Type.get(name);
            if(type.isPresent())
            {
                if(type.get() == Type.BOOK)
                {
                    return DataGroup.BOOKS;
                }
                else if(type.get() == Type.ARTICLE)
                {
                    return DataGroup.ARTICLES;
                }                  
                else if(type.get() == Type.DOCUMENT)
                {
                    return DataGroup.DOCUMENTS;
                }                
                else if(type.get() == Type.NOTE)
                {
                    return DataGroup.NOTES;
                } 
                else if(type.get() == Type.IDEA)
                {
                    return DataGroup.NOTES;
                }  
                else if(type.get() == Type.LITERATURE_NOTE)
                {
                    return DataGroup.NOTES;
                }   
                else if(type.get() == Type.DAILY_JOT)
                {
                    return DataGroup.NOTES;
                }                  
            }
        }
        return null;
    }
    
    @Override
    public void save(Content content, OutputStream os, String comments) throws IOException
    {
        content.getProperties().store(os, comments); 
        LOG.info("Content saved");
    }      
    
    private static abstract class AbstractContent extends PropertyChangeSupport implements Content, IconProvider, TagsProvider, TopicsProvider, GoalsProvider, BacklinksProvider, VisibilityProvider
    {          
        protected static final Logger LOG = Logger.getLogger(AbstractContent.class.getName());     

        protected final Properties props; 
        
        protected Lookup lkp;  
        
        private State state;        

        public AbstractContent(Properties props) 
        {
            super(props);
            this.props = props;           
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
        public String getAppID()
        {
            return props.getProperty(PROP_APP_ID);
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
        public String getCreator()
        {
            return props.getProperty(PROP_CONTENT_CREATOR);
        }

        @Override
        public void setCreator(String creator)
        {
            if(creator == null)
            {
                props.remove(PROP_CONTENT_CREATOR);
            }
            else
            {
                props.setProperty(PROP_CONTENT_CREATOR, creator);
            }
        }                   

        @Override
        public Set<String> getTags()
        {
            String tags = props.getProperty(PROP_TAGS);
            if(tags != null && !tags.isBlank())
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
        public Set<String> getGoals()
        {
            String goals = props.getProperty(PROP_GOALS);
            if(goals != null)
            {
                return Set.of(goals.split(","));                   
            }                
            return Collections.EMPTY_SET;
        }        

        @Override
        public VisibilityProvider.Modifier getModifier()
        {
            String name = props.getProperty(VisibilityProvider.PROP_VISIBILITY_MODIFIER);
            if(name != null)
            {
                Optional<VisibilityProvider.Modifier> optional = VisibilityProvider.Modifier.get(name);
                if(optional.isPresent())
                {
                    return optional.get();
                }
            }
            return VisibilityProvider.Modifier.NONE;
        }

        @Override
        public void setModifier(VisibilityProvider.Modifier modifier)
        {
            if(modifier == null)
            {
                props.remove(VisibilityProvider.PROP_VISIBILITY_MODIFIER);         
            }
            else
            {
                props.setProperty(VisibilityProvider.PROP_VISIBILITY_MODIFIER, modifier.toString());  
            }
        }               
    }  
    
    private static final class BookImpl extends AbstractContent implements Book, TitleProviderExt, DescriptionProviderExt, LanguageProviderExt
    {            
        public BookImpl(Properties props)
        {
            super(props);
        }  
        
        @Override
        public String getSourceID()
        {
            return getISBN();
        } 
        
        @Override
        public Lookup getLookup() 
        {
            if (lkp == null) 
            { 
                lkp = Lookups.fixed(this, new DisplayNameProviderImpl(this), new ShortDescriptionProviderImpl(this));              
            }
            return lkp;
        }         
        
        @Override
        public String getTitle()
        {
            return props.getProperty(PROP_TITLE);
        }

        @Override
        public void setTitle(String title)
        {
            if(title == null)
            {
                Object oldValue = props.remove(PROP_TITLE);
                firePropertyChange(PROP_TITLE, oldValue, title);
            }
            else
            {
                Object oldValue = props.setProperty(PROP_TITLE, title);
                firePropertyChange(PROP_TITLE, oldValue, title);
            }
        }  

        @Override
        public void addTitleListener(PropertyChangeListener listener)
        {
            addPropertyChangeListener(PROP_TITLE, listener);
        }

        @Override
        public void removeTitleListener(PropertyChangeListener listener)
        {
            removePropertyChangeListener(PROP_TITLE, listener);
        }  
        
        @Override
        public String getDescription()
        {
            return props.getProperty(PROP_DESCRIPTION);
        } 
        
        @Override
        public void setDescription(String description)
        {
            if(description == null)
            {
                Object oldValue = props.remove(PROP_DESCRIPTION);
                firePropertyChange(PROP_DESCRIPTION, oldValue, description);
            }
            else
            {
                Object oldValue = props.setProperty(PROP_DESCRIPTION, description);
                firePropertyChange(PROP_DESCRIPTION, oldValue, description);
            }
        } 

        @Override
        public void addDescriptionListener(PropertyChangeListener listener)
        {
            addPropertyChangeListener(PROP_DESCRIPTION, listener);
        }

        @Override
        public void removeDescriptionListener(PropertyChangeListener listener)
        {
            removePropertyChangeListener(PROP_DESCRIPTION, listener);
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
        public void setLanguage(String lang)
        {
            if(lang == null)
            {
                props.remove(PROP_LANGUAGE);
            }
            else
            {
                props.setProperty(PROP_LANGUAGE, lang);
            }
        }
        
        @Override
        public void addLanguageListener(PropertyChangeListener listener)
        {
            addPropertyChangeListener(PROP_LANGUAGE, listener);
        }

        @Override
        public void removeLanguageListener(PropertyChangeListener listener)
        {
            removePropertyChangeListener(PROP_LANGUAGE, listener);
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
        public Image getIcon(int type) 
        {  
            IconsProvider provider = Lookup.getDefault().lookup(IconsProvider.class);
            return provider.getImage(IconsProvider.ICON.BOOK);             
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
    
    private static final class ArticleImpl extends AbstractContent implements Article, TitleProviderExt, LanguageProviderExt, FileNameProvider
    { 
        @StaticResource()
        public static final String ICON = "openpkm/core/resources/document_image.png";        
        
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
        public Lookup getLookup() 
        {
            if (lkp == null) 
            { 
                lkp = Lookups.fixed(this, new DisplayNameProviderImpl(this));              
            }
            return lkp;
        }         
        
        @Override
        public String getTitle()
        {
            return props.getProperty(PROP_TITLE);
        }

        @Override
        public void setTitle(String title)
        {
            if(title == null)
            {
                Object oldValue = props.remove(PROP_TITLE);
                firePropertyChange(PROP_TITLE, oldValue, title);
            }
            else
            {
                Object oldValue = props.setProperty(PROP_TITLE, title);
                firePropertyChange(PROP_TITLE, oldValue, title);
            }
        }  

        @Override
        public void addTitleListener(PropertyChangeListener listener)
        {
            addPropertyChangeListener(PROP_TITLE, listener);
        }

        @Override
        public void removeTitleListener(PropertyChangeListener listener)
        {
            removePropertyChangeListener(PROP_TITLE, listener);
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
        public void setLanguage(String lang)
        {
            if(lang == null)
            {
                props.remove(PROP_LANGUAGE);
            }
            else
            {
                props.setProperty(PROP_LANGUAGE, lang);
            }
        } 
        
        @Override
        public void addLanguageListener(PropertyChangeListener listener)
        {
            addPropertyChangeListener(PROP_LANGUAGE, listener);
        }

        @Override
        public void removeLanguageListener(PropertyChangeListener listener)
        {
            removePropertyChangeListener(PROP_LANGUAGE, listener);
        }         

        @Override
        public Image getIcon(int type) 
        {  
            return ImageUtilities.loadImage(ICON);             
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
    
    private static final class DocumentImpl extends AbstractContent implements Document, DisplayNameProvider, FileNameProvider
    { 
        @StaticResource()
        public static final String ICON = "openpkm/core/resources/document_notes.png";         
        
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
        public String getDisplayName(TextFormat format)
        {
            return getTitle();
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
        public Image getIcon(int type) 
        {  
            return ImageUtilities.loadImage(ICON);             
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

    private static final class NoteImpl extends AbstractContent implements Note, TitleProviderExt
    { 
        @StaticResource()
        public static final String ICON = "openpkm/core/resources/note_pin.png";         
        
        public NoteImpl(Properties props)
        {
            super(props);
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
                lkp = Lookups.fixed(this, new DisplayNameProviderImpl(this));              
            }
            return lkp;
        }           
        
        @Override
        public String getTitle()
        {
            return props.getProperty(PROP_TITLE);
        }

        @Override
        public void setTitle(String title)
        {
            if(title == null)
            {
                Object oldValue = props.remove(PROP_TITLE);
                firePropertyChange(PROP_TITLE, oldValue, title);
            }
            else
            {
                Object oldValue = props.setProperty(PROP_TITLE, title);
                firePropertyChange(PROP_TITLE, oldValue, title);
            }
        }  

        @Override
        public void addTitleListener(PropertyChangeListener listener)
        {
            addPropertyChangeListener(PROP_TITLE, listener);
        }

        @Override
        public void removeTitleListener(PropertyChangeListener listener)
        {
            removePropertyChangeListener(PROP_TITLE, listener);
        } 
        
        @Override
        public String getFileName()
        {
            return props.getProperty(PROP_FILE_NAME);
        }                                   
        
        @Override
        public Image getIcon(int type) 
        {  
            return ImageUtilities.loadImage(ICON);             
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
            return new NoteImpl(properties);
        }          
    } 
    
    private static final class Idea extends AbstractContent implements Note, TitleProviderExt, SomedayMaybeProvider
    { 
        @StaticResource()
        public static final String ICON_ON = "openpkm/core/resources/lightbulb.png";
        
        @StaticResource()
        public static final String ICON_OFF = "openpkm/core/resources/lightbulb-off.png";         
        
        public Idea(Properties props)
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
        public Lookup getLookup() 
        {
            if (lkp == null) 
            { 
                lkp = Lookups.fixed(this, new DisplayNameProviderImpl(this));              
            }
            return lkp;
        }           
        
        @Override
        public String getTitle()
        {
            return props.getProperty(PROP_TITLE);
        }

        @Override
        public void setTitle(String title)
        {
            if(title == null)
            {
                Object oldValue = props.remove(PROP_TITLE);
                firePropertyChange(PROP_TITLE, oldValue, title);
            }
            else
            {
                Object oldValue = props.setProperty(PROP_TITLE, title);
                firePropertyChange(PROP_TITLE, oldValue, title);
            }
        }  

        @Override
        public void addTitleListener(PropertyChangeListener listener)
        {
            addPropertyChangeListener(PROP_TITLE, listener);
        }

        @Override
        public void removeTitleListener(PropertyChangeListener listener)
        {
            removePropertyChangeListener(PROP_TITLE, listener);
        }                
        
        @Override
        public boolean isActive()
        {
            if(props.containsKey(PROP_TICKLE_DATE))
            {
                String date = props.getProperty(PROP_TICKLE_DATE);
                if(LocalDate.parse(date).isAfter(LocalDate.now()))
                {
                    return false;
                }
            }
            return true;  
        }         
        
        @Override
        public Image getIcon(int type) 
        { 
            if(isActive())
            {
                return ImageUtilities.loadImage(ICON_ON);
            }    
            return ImageUtilities.loadImage(ICON_OFF);           
        }         

        @Override
        public LocalDate getTickleDate() 
        {
            String string = props.getProperty(PROP_TICKLE_DATE);
            if(string != null)
            {
                return LocalDate.parse(string);
            }
            return null;
        }

        @Override
        public void setTickleDate(LocalDate date) 
        {
            if(date == null)
            {
                props.remove(PROP_TICKLE_DATE);
            }
            else
            {
                props.setProperty(PROP_TICKLE_DATE, date.format(DateTimeFormatter.ISO_DATE));
            }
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
            return new Idea(properties);
        }          
    }  
    
    private static final class LiteratureNoteImpl extends AbstractContent implements LiteratureNote
    { 
        @StaticResource()
        public static final String ICON = "openpkm/core/resources/document_notes.png";        
        
        public LiteratureNoteImpl(Properties props)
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
        public String getPrimaryFileName()
        {
            return props.getProperty(PROP_PRIMARY_FILE_NAME);
        }

        @Override
        public String getPrimaryTitle()
        {
            return props.getProperty(PROP_PRIMARY_TITLE);
        }
        
        @Override
        public Lookup getLookup() 
        {
            if (lkp == null) 
            { 
                lkp = Lookups.fixed(this, new DisplayNameProviderImpl(this));              
            }
            return lkp;
        }           
        
        @Override
        public String getTitle()
        {
            return props.getProperty(PROP_TITLE);
        }

        @Override
        public void setTitle(String title)
        {
            if(title == null)
            {
                Object oldValue = props.remove(PROP_TITLE);
                firePropertyChange(PROP_TITLE, oldValue, title);
            }
            else
            {
                Object oldValue = props.setProperty(PROP_TITLE, title);
                firePropertyChange(PROP_TITLE, oldValue, title);
            }
        }  

        @Override
        public void addTitleListener(PropertyChangeListener listener)
        {
            addPropertyChangeListener(PROP_TITLE, listener);
        }

        @Override
        public void removeTitleListener(PropertyChangeListener listener)
        {
            removePropertyChangeListener(PROP_TITLE, listener);
        }                
        
        @Override
        public Image getIcon(int type) 
        {    
            return ImageUtilities.loadImage(ICON);           
        }         

        @Override
        public String getAuthorName() 
        {
            return props.getProperty(PROP_AUTHOR_NAME);
        }

        @Override
        public String getSubtitle() 
        {
            return props.getProperty(PROP_SUBTITLE);
        }

        @Override
        public String getSourceUrl() 
        {
            return props.getProperty(PROP_SOURCE_URL);
        }

        @Override
        public String getSummary() 
        {
            return props.getProperty(PROP_SUMMARY);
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
            return new LiteratureNoteImpl(properties);
        }          
    }   
    
    private static final class DailyJot extends AbstractContent implements Note
    { 
        @StaticResource()
        public static final String ICON = "openpkm/core/resources/calendar_edit.png";        
        
        public DailyJot(Properties props)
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
        public Lookup getLookup() 
        {
            if (lkp == null) 
            { 
                lkp = Lookups.fixed(this, new DisplayNameProviderImpl());              
            }
            return lkp;
        }                                
        
        @Override
        public Image getIcon(int type) 
        {    
            return ImageUtilities.loadImage(ICON);           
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
            return new DailyJot(properties);
        }          
        
        private final class DisplayNameProviderImpl implements DisplayNameProvider
        {
            @Override
            public String getDisplayName(TextFormat format)
            {
                if(format == TextFormat.PLAIN)
                {
                    return DateTimeFormatter.ofLocalizedDateTime(FormatStyle.LONG, FormatStyle.MEDIUM).format(getTimeCreated());
                }
                return null;
            }            
        }        
    }     
}
