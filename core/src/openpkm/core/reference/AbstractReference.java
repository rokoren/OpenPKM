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
import openpkm.base.GoalsProvider;
import openpkm.base.IconProvider;
import openpkm.base.IconsProvider;
import openpkm.base.PropertiesProvider;
import openpkm.base.ShortDescriptionProvider;
import openpkm.base.TagsProvider;
import openpkm.base.TitleProvider;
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
public abstract class AbstractReference implements Reference, TitleProvider, DisplayNameProvider, IconProvider, ShortDescriptionProvider, TagsProvider, BacklinksProvider, TopicsProvider, GoalsProvider, VisibilityProvider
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
