/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package openpkm.core.goal;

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
import openpkm.base.ChildrenGoal;
import openpkm.base.Goal;
import openpkm.base.GoalsGraphProvider;
import openpkm.base.GoalsProvider;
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
@ServiceProvider(service = GoalsGraphProvider.class)
public class GoalsGraphProviderImpl implements GoalsGraphProvider, ChangeSupportProvider, Runnable
{
    private static final Logger LOG = Logger.getLogger(GoalsGraphProvider.class.getName()); 
    
    private static final RequestProcessor RP = new RequestProcessor(GoalsGraphProvider.class);      
       
    private List<Goal> rootGoals; 
    
    private final Map<String, Goal> goals = new HashMap<>(); ;       
    private final Map<String, List<ChildrenGoal>> childrenGoals = new HashMap<>();        
    private final ChangeSupport changeSupport = new ChangeSupport(this);     
    private final List<Goal> selectedGoals = new ArrayList(); 
    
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
        for(Goal goal : getNeo4jInstance().getRootGoals(Utils.getUserID()))
        { 
            rootGoals.add(putIfAbsent(goal));
        }
        changeSupport.fireChange();
    }
    
    private Goal putIfAbsent(Goal goal)
    {
        Goal existing = goals.get(goal.getGoalID());
        if(existing == null)
        {
            goals.put(goal.getGoalID(), goal);
            return goal;
        }
        return existing;
    }
    
    @Override
    public Goal getGoal(String goalID)
    {
        Goal goal = goals.get(goalID);
        if(goal == null)
        {
            try
            {
                goal = getNeo4jInstance().getGoal(goalID);
                goals.put(goalID, goal);                   
            }
            catch(NoSuchElementException e)
            {
                LOG.info(e.getMessage());
            }
        }
        return goal;
    }
    
    @Override
    public boolean setGoal(Goal goal, Boolean achieved)
    {
        Session session = null;
        try
        {
            session = getNeo4jInstance().getSession();
            String goalID = getNeo4jInstance().updateGoal(session, goal.getGoalID(), achieved);
            if(goal.getGoalID().equals(goalID))
            {
                goal.setAchieved(achieved);
                return true;
            }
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
        return false;        
    }  
    
    @Override
    public synchronized List<Goal> getRootGoals()
    {
        if(rootGoals == null)
        {
            rootGoals = new ArrayList<>();
            RP.post(this);
        }
        return rootGoals;
    }

    @Override
    public List<ChildrenGoal> getChildrenGoals(String parentID)
    {
        List<ChildrenGoal> list1 = childrenGoals.get(parentID);
        if(list1 == null)
        {
            List<ChildrenGoal> list2 = new ArrayList<>();
            list1 = getNeo4jInstance().getChildrenGoals(parentID);
            VisibilityProvider.Modifier visibility = VisibilityProvider.Modifier.get(Utils.getVisibilityID()).get();              
            for(ChildrenGoal goal : list1)
            {  
                if(goal.getVisibility() == VisibilityProvider.Modifier.PUBLIC || visibility == VisibilityProvider.Modifier.PRIVATE)
                {
                    list2.add((ChildrenGoal)putIfAbsent(goal));
                }
                else if(goal.getVisibility() == VisibilityProvider.Modifier.DEFAULT)
                {
                    if (visibility != VisibilityProvider.Modifier.PUBLIC) list2.add((ChildrenGoal)putIfAbsent(goal));
                }
                else if(goal.getVisibility() == VisibilityProvider.Modifier.PROTECTED && visibility == VisibilityProvider.Modifier.PROTECTED)
                {
                    list2.add((ChildrenGoal)putIfAbsent(goal));
                }                                                                                                               
            }
            childrenGoals.put(parentID, list2);
            return list2;
        }  
        return list1;
    }          

    @Override
    public Goal addRootGoal(String name, String description, Goal.Level level, Goal.Priority priority, Set<String> tags)
    {
        Session session = null;
        try
        {
            session = getNeo4jInstance().getSession();
            Goal goal = getNeo4jInstance().addRootGoal(session, Utils.getUserID(), name, description, level, priority, tags);
            getRootGoals().add(goal);                           
            goals.put(goal.getGoalID(), goal);
            changeSupport.fireChange();  
            return goal;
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
    public ChildrenGoal addChildrenGoal(Goal parent, String name, String description, Goal.Level level, Goal.Priority priority, VisibilityProvider.Modifier visibility, Set<String> tags)
    {
        Session session = null;
        try
        {
            session = getNeo4jInstance().getSession();
            ChildrenGoal goal = getNeo4jInstance().addChildrenGoal(session, parent, name, description, level, priority, visibility, tags);                
            getChildrenGoals(parent.getGoalID()).add(goal);                             
            goals.put(goal.getGoalID(), goal);
            return goal;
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
    public void selectGoal(Goal goal)
    {
        if(selectedGoals.add(goal))
        {
            changeSupport.fireChange();                              
        }
    }

    @Override
    public void clearSelectedGoal(Goal goal)
    {
        if(selectedGoals.remove(goal))
        {
            changeSupport.fireChange();
        }
    }

    @Override
    public Collection<Goal> getSelectedGoals() 
    {
        if(selectedGoals == null)
        {
            return Collections.EMPTY_LIST;
        }
        return Collections.unmodifiableCollection(selectedGoals);
    }

    @Override
    public void clearSelectedGoals()
    {
        selectedGoals.clear();
        changeSupport.fireChange();
    }   

    private boolean isParent(Goal selectedGoal, ChildrenGoal childrenGoal)
    {
        if(selectedGoal.getGoalID().equals(childrenGoal.getParentID()))
        {
            return true;
        }
        Goal parentGoal = getGoal(childrenGoal.getParentID());
        if(parentGoal instanceof ChildrenGoal goal)
        {
            return isParent(selectedGoal, goal);
        }
        return false;
    }

    @Override
    public boolean isGoal(GoalsProvider provider)
    {
        if(!selectedGoals.isEmpty())
        {
            Set<Goal> goals = provider.getGoals();
            if(!goals.isEmpty())
            {
                for(Goal selectedGoal : selectedGoals)
                {
                    for(Goal goal : goals)
                    {
                        if(selectedGoal.getGoalID().equals(goal.getGoalID()))
                        {
                            return true;
                        }
                        else if(goal instanceof ChildrenGoal childrenGoal)
                        {
                            if(isParent(selectedGoal, childrenGoal))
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
