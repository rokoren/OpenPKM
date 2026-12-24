/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package openpkm.core.thought;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.logging.Logger;
import javax.swing.event.ChangeListener;
import openpkm.base.ChangeSupportProvider;
import openpkm.base.ChildrenThought;
import openpkm.base.Thought;
import openpkm.base.ThoughtsGraphProvider;
import openpkm.base.ThoughtsProvider;
import openpkm.base.VisibilityProvider;
import openpkm.neo4j.Neo4jInstance;
import openpkm.neo4j.Neo4jProvider;
import openpkm.utils.Utils;
import org.neo4j.driver.Session;
import org.openide.util.ChangeSupport;
import org.openide.util.Lookup;
import org.openide.util.RequestProcessor;
import org.openide.util.lookup.ServiceProvider;

/**
 *
 * @author Rok Koren
 */
@ServiceProvider(service = ThoughtsGraphProvider.class)
public class ThoughtsGraphProviderImpl implements ThoughtsGraphProvider, ChangeSupportProvider, Runnable
{
    private static final Logger LOG = Logger.getLogger(ThoughtsGraphProvider.class.getName()); 
    
    private static final RequestProcessor RP = new RequestProcessor(ThoughtsGraphProvider.class); 
    
    private List<Thought> rootThoughts; 

    private final Map<String, Thought> thoughts = new HashMap<>();        
    private final Map<String, List<ChildrenThought>> childrenThoughts = new HashMap<>();        
    private final ChangeSupport changeSupport = new ChangeSupport(this);   
    private final List<Thought> selectedThoughts = new ArrayList();  

    private Neo4jInstance getNeo4jInstance()
    {
        Neo4jProvider provider = Lookup.getDefault().lookup(Neo4jProvider.class);
        if(provider != null)
        {
            return provider.getGlobal();
        }  
        return null;
    }  
    
    @Override
    public void run()
    {
        for(Thought thought : getNeo4jInstance().getRootThoughts(Utils.getUserID()))
        {
            rootThoughts.add(putIfAbsent(thought));
        }  
        changeSupport.fireChange();
    }
    
    private Thought putIfAbsent(Thought thought)
    {
        Thought existing = thoughts.get(thought.getThoughtID());
        if(existing == null)
        {
            thoughts.put(thought.getThoughtID(), thought);
            return thought;
        }
        return existing;
    }    
    
    @Override
    public Thought getThought(String toughtID)
    {
        Thought thought = thoughts.get(toughtID);
        if(thought == null)
        {
            try
            {
                thought = getNeo4jInstance().getThought(toughtID);
                thoughts.put(toughtID, thought);                   
            }
            catch(NoSuchElementException e)
            {
                LOG.info(e.getMessage());
            }
        }
        return thought;
    }

    @Override
    public synchronized List<Thought> getRootThoughts()
    {
        if(rootThoughts == null)
        {
            rootThoughts = new ArrayList<>();
            RP.post(this);
        }
        return rootThoughts;
    }

    @Override
    public List<ChildrenThought> getChildrenThoughts(String parentID)
    {
        List<ChildrenThought> list1 = childrenThoughts.get(parentID);
        if(list1 == null)
        {
            List<ChildrenThought> list2 = new ArrayList<>();
            list1 = getNeo4jInstance().getChildrenThoughts(parentID);
            VisibilityProvider.Modifier visibility = VisibilityProvider.Modifier.get(Utils.getVisibilityID()).get(); 
            for(ChildrenThought thought : list1)
            {  
                if(thought.getVisibility() == VisibilityProvider.Modifier.PUBLIC || visibility == VisibilityProvider.Modifier.PRIVATE)
                {
                    list2.add((ChildrenThought)putIfAbsent(thought));
                }
                else if(thought.getVisibility() == VisibilityProvider.Modifier.DEFAULT)
                {
                    if (visibility != VisibilityProvider.Modifier.PUBLIC) list2.add((ChildrenThought)putIfAbsent(thought));
                }
                else if(thought.getVisibility() == VisibilityProvider.Modifier.PROTECTED && visibility == VisibilityProvider.Modifier.PROTECTED)
                {
                    list2.add((ChildrenThought)putIfAbsent(thought));
                }                                                                                                                                 
            }
            childrenThoughts.put(parentID, list2);
            return list2;          
        }  
        return list1;
    }          

    @Override
    public Thought addRootThought(String text, Thought.Type type, Set<String> tags)
    {
        Session session = null;
        try
        {
            session = getNeo4jInstance().getSession();
            Thought thought = getNeo4jInstance().addRootThought(session, Utils.getUserID(), text, type, tags);
            getRootThoughts().add(thought);                          
            thoughts.put(thought.getThoughtID(), thought);
            changeSupport.fireChange();  
            return thought;
        }
        catch(Exception e)
        {
            LOG.warning(e.getMessage());
        }
        finally
        {
            if(session != null)
            {
                session.close();
            }
        }  
        return null;
    }        

    @Override
    public ChildrenThought addChildrenThought(Thought parent, String text, Thought.Type type, VisibilityProvider.Modifier visibility, Set<String> tags)
    {
        Session session = null;
        try
        {
            session = getNeo4jInstance().getSession();
            ChildrenThought thought = getNeo4jInstance().addChildrenThought(session, parent, text, type, visibility, tags);                
            getChildrenThoughts(parent.getThoughtID()).add(thought);                            
            thoughts.put(thought.getThoughtID(), thought);
            return thought;
        }
        catch(Exception e)
        {
            LOG.warning(e.getMessage());
        }
        finally
        {
            if(session != null)
            {
                session.close();
            }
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
    public void selectThought(Thought thought)
    {
        if(selectedThoughts.add(thought))
        {
            changeSupport.fireChange();                              
        }
    }

    @Override
    public void clearSelectedThought(Thought thought)
    {
        if(selectedThoughts.remove(thought))
        {
            changeSupport.fireChange();
        }
    }

    @Override
    public Collection<Thought> getSelectedThoughts() 
    {
        if(selectedThoughts == null)
        {
            return Collections.EMPTY_LIST;
        }
        return Collections.unmodifiableCollection(selectedThoughts);
    }

    @Override
    public void clearSelectedThoughts()
    {
        selectedThoughts.clear();
        changeSupport.fireChange();
    }   

    private boolean isParent(Thought selectedThought, ChildrenThought childrenThought)
    {
        if(selectedThought.getThoughtID().equals(childrenThought.getParentID()))
        {
            return true;
        }
        Thought parentThought = getThought(childrenThought.getParentID());
        if(parentThought instanceof ChildrenThought thought)
        {
            return isParent(selectedThought, thought);
        }
        return false;
    }

    @Override
    public boolean isThought(ThoughtsProvider provider)
    {
        if(!selectedThoughts.isEmpty())
        {
            Set<Thought> thoughts = provider.getThoughts();
            if(!thoughts.isEmpty())
            {
                for(Thought selectedThought : selectedThoughts)
                {
                    for(Thought thought : thoughts)
                    {
                        if(selectedThought.getThoughtID().equals(thought.getThoughtID()))
                        {
                            return true;
                        }
                        else if(thought instanceof ChildrenThought childrenThought)
                        {
                            if(isParent(selectedThought, childrenThought))
                            {
                                return true;
                            }
                        }
                    }
                }
            }
            return false;
        }
        return true;
    }       
}
