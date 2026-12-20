/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package openpkm.core.reference;

import java.awt.Image;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.Optional;
import java.util.Properties;
import java.util.Set;
import openpkm.base.BacklinksProvider;
import openpkm.base.DisplayNameProvider;
import openpkm.base.IconProvider;
import openpkm.base.IconsProvider;
import openpkm.base.PropertiesProvider;
import openpkm.base.ShortDescriptionProvider;
import openpkm.base.TagsProvider;
import openpkm.base.TopicsProvider;
import openpkm.base.VisibilityProvider;
import openpkm.reference.AbstractFilesProvider;
import openpkm.reference.Reference;
import org.openide.filesystems.FileObject;
import org.openide.util.Lookup;

/**
 *
 * @author Rok Koren
 */
public abstract class AbstractReference implements Reference, DisplayNameProvider, IconProvider, ShortDescriptionProvider, TagsProvider, BacklinksProvider, TopicsProvider, VisibilityProvider
{
    public static final String EXT_GIF = "gif";
    public static final String EXT_JPG = "jpg";
    public static final String EXT_PNG = "png";    
    public static final String EXT_PDF = "pdf";
    public static final String EXT_MP4 = "mp4";        

    protected final Properties props; 

    protected Lookup lkp;  
    protected State state;

    public AbstractReference(Properties props) 
    {
        this.props = props;        
    } 
    
    public abstract String getTitle();
    
    @Override
    public String getDisplayName(TextFormat format)
    {
        return getTitle();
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
    public VisibilityProvider.Modifier getVisibility()
    {
        String string = props.getProperty(VisibilityProvider.PROP_VISIBILITY_ID);
        if(string != null)
        {
            Optional<VisibilityProvider.Modifier> optional = VisibilityProvider.Modifier.get(string);
            if(optional.isPresent())
            {
                return optional.get();
            }
        }
        return VisibilityProvider.Modifier.DEFAULT;
    }

    @Override
    public void setVisibility(VisibilityProvider.Modifier visibility)
    {
        if(visibility == null)
        {
            props.remove(VisibilityProvider.PROP_VISIBILITY_ID);         
        }
        else
        {
            props.setProperty(VisibilityProvider.PROP_VISIBILITY_ID, visibility.getVisibilityID());  
        }
    }     

    protected FileObject getFile(AbstractFilesProvider provider) throws IOException
    {
        String filePath = props.getProperty(PROP_FILE_PATH);
        if(filePath == null)
        {
            throw new IOException("File path not set");
        }            
        return provider.getFile(filePath);
    }  

    public void setFile(FileObject file, AbstractFilesProvider provider) throws IOException
    {
        if(file == null)
        {
            props.remove(PROP_FILE_PATH);
            props.remove(PROP_FILE_NAME);
            props.remove(PROP_FILE_EXT);
        }
        else
        {                 
            props.setProperty(PROP_FILE_NAME, file.getName());
            props.setProperty(PROP_FILE_EXT, file.getExt());
            props.setProperty(PROP_FILE_PATH, provider.getRelativePath(file));                                              
        }
    }

    @Override
    public Image getIcon(int type) 
    {
        String nameExt = props.getProperty(Reference.PROP_FILE_EXT);
        if(nameExt != null)
        {
            IconsProvider provider = Lookup.getDefault().lookup(IconsProvider.class);
            if(nameExt.equalsIgnoreCase(AbstractReference.EXT_GIF))
            {
                return provider.getImage(IconsProvider.ICON.FILE_GIF);                
            }
            else if(nameExt.equalsIgnoreCase(AbstractReference.EXT_JPG))
            {
                return provider.getImage(IconsProvider.ICON.FILE_JPG); 
            } 
            else if(nameExt.equalsIgnoreCase(AbstractReference.EXT_PNG))
            {
                return provider.getImage(IconsProvider.ICON.FILE_PNG);                 
            }             
            else if(nameExt.equalsIgnoreCase(AbstractReference.EXT_MP4))
            {
                return provider.getImage(IconsProvider.ICON.FILE_MP4);                 
            }  
            else if(nameExt.equalsIgnoreCase(AbstractReference.EXT_PDF))
            {
                return provider.getImage(IconsProvider.ICON.FILE_PDF);                 
            }             
        }    
        return null;
    } 
    
    @Override
    public String getShortDescription() 
    {
        try
        {
            return getFile().getPath();            
        }
        catch(IOException e)
        {
        }
        return null;
    }     
}
