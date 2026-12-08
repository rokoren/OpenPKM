/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package openpkm.core.task;

import java.awt.Image;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.IOException;
import java.io.OutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.Optional;
import java.util.Properties;
import java.util.Set;
import java.util.logging.Logger;
import openpkm.base.BacklinksProvider;
import openpkm.base.FileNameProvider;
import openpkm.base.IconProvider;
import openpkm.base.IconsProvider;
import openpkm.base.PropertiesProvider;
import openpkm.base.Source;
import openpkm.base.TagsProvider;
import openpkm.base.Task;
import openpkm.base.TaskFactory;
import openpkm.base.TopicsProvider;
import openpkm.base.VisibilityProvider;
import openpkm.utils.DisplayNameProviderImpl;
import openpkm.utils.ShortDescriptionProviderImpl;
import org.openide.util.Lookup;
import org.openide.util.lookup.Lookups;
import org.openide.util.lookup.ServiceProvider;

/**
 *
 * @author Rok Koren
 */
@ServiceProvider(service=TaskFactory.class)
public class TaskFactoryImpl implements TaskFactory
{
    private static final Logger LOG = Logger.getLogger(TaskFactory.class.getName());             
    
    @Override
    public Task getTask(Properties props) 
    {
        return new TaskImpl(props);
    } 
    
    @Override
    public DataGroup getDataGroup(Task task)
    {
        return DataGroup.NOTES;
    }
    
    @Override
    public void save(Task task, OutputStream os, String comments) throws IOException
    {
        task.getProperties().store(os, comments); 
        LOG.info("Task saved");
    }      
    
    private static class TaskImpl extends PropertyChangeSupport implements Task, FileNameProvider, IconProvider, TagsProvider, TopicsProvider, BacklinksProvider, VisibilityProvider
    { 
        protected final Properties props; 
        
        protected Lookup lkp;  
        
        private State state;        

        public TaskImpl(Properties props) 
        {
            super(props);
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
        public boolean isDone()
        {
            String string = props.getProperty(PROP_START_DATE);
            if(string != null)
            {
                return Boolean.parseBoolean(string);
            }
            return false;            
        }
        
        @Override
        public void setDone(boolean done)
        {
            boolean oldValue = isDone();
            props.setProperty(PROP_DONE, Boolean.toString(done));
            firePropertyChange(PROP_TAGS, oldValue, done);
        }
        
        @Override
        public LocalDate getStartDate() 
        {
            String string = props.getProperty(PROP_START_DATE);
            if(string != null)
            {
                return LocalDate.parse(string);
            }
            return null;
        }

        @Override
        public void setStartDate(LocalDate date) 
        {
            if(date == null)
            {
                Object oldValue = props.remove(PROP_START_DATE);
                if(oldValue != null)
                {
                    oldValue = LocalDate.parse(oldValue.toString());
                }
                firePropertyChange(PROP_START_DATE, oldValue, date);
            }
            else
            {
                Object oldValue = props.setProperty(PROP_START_DATE, date.format(DateTimeFormatter.ISO_DATE));
                if(oldValue != null)
                {
                    oldValue = LocalDate.parse(oldValue.toString());
                }                
                firePropertyChange(PROP_START_DATE, oldValue, date);                
            }
        }  
        
        @Override
        public LocalDate getDueDate() 
        {
            String string = props.getProperty(PROP_DUE_DATE);
            if(string != null)
            {
                return LocalDate.parse(string);
            }
            return null;
        }

        @Override
        public void setDueDate(LocalDate date) 
        {
            if(date == null)
            {
                Object oldValue = props.remove(PROP_DUE_DATE);
                if(oldValue != null)
                {
                    oldValue = LocalDate.parse(oldValue.toString());
                }
                firePropertyChange(PROP_DUE_DATE, oldValue, date);
            }
            else
            {
                Object oldValue = props.setProperty(PROP_DUE_DATE, date.format(DateTimeFormatter.ISO_DATE));
                if(oldValue != null)
                {
                    oldValue = LocalDate.parse(oldValue.toString());
                }                
                firePropertyChange(PROP_DUE_DATE, oldValue, date);                
            }
        } 

        @Override
        public Priority getPriority()
        {
            String string = props.getProperty(PROP_PRIORITY);
            if(string != null)
            {
                Optional<Priority> priority = Priority.get(string);
                if(priority.isPresent())
                {
                    return priority.get();
                }
            }
            return null;
        }
        
        @Override
        public void setPriority(Priority priority)
        {
            Priority oldValue = getPriority();
            if(priority == null)
            {
                props.remove(PROP_PRIORITY);
            }
            else
            {
                props.setProperty(PROP_PRIORITY, priority.toString());
            }
            firePropertyChange(PROP_PRIORITY, oldValue, priority);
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
        
        @Override
        public Image getIcon(int type) 
        {  
            IconsProvider provider = Lookup.getDefault().lookup(IconsProvider.class);
            return provider.getImage(IconsProvider.ICON.TASK);             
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
            return new TaskImpl(properties);
        }  
    }    
}
