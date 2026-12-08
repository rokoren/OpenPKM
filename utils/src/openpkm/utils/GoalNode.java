package openpkm.utils;

import java.awt.EventQueue;
import java.awt.Image;
import java.util.Collections;
import java.util.SortedSet;
import java.util.TreeSet;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import openpkm.base.ChangeSupportProvider;
import openpkm.base.Goal;
import openpkm.base.GoalsGraphProvider;
import org.openide.nodes.AbstractNode;
import org.openide.nodes.Children;
import org.openide.nodes.Node;
import org.openide.util.lookup.Lookups;

/**
 *
 * @author Rok Koren
 */
public class GoalNode extends AbstractNode
{
    private final GoalsGraphProvider provider;
    private final Goal goal;

    public GoalNode(GoalsGraphProvider provider, Goal goal) 
    {
        super(new GoalChildren(provider, goal), Lookups.singleton(goal));
        setName(goal.getGoalID());
        setDisplayName(goal.getName());
        this.provider = provider;
        this.goal = goal;
    }   
    
    private Image getIcon(boolean opened) 
    {
        return Utils.getTreeFolderIcon(opened);
    }

    @Override
    public Image getIcon(int type) 
    {
        return getIcon(false);
    }

    @Override
    public Image getOpenedIcon(int type) 
    {
        return getIcon(true);
    }    
    
    static final class GoalChildren extends Children.Keys<Goal> implements ChangeListener 
    {
        private final GoalsGraphProvider goalsProvider;
        private final Goal goal;        

        public GoalChildren(GoalsGraphProvider goalsProvider, Goal goal)
        {
            this.goalsProvider = goalsProvider;
            this.goal = goal;
            
            if(goalsProvider instanceof ChangeSupportProvider provider)
            {
                provider.addChangeListener(this);                    
            }              
        }  

        @Override
        protected void addNotify() 
        {
            updateKeys();                             
        }

        private void updateKeys() 
        {
            EventQueue.invokeLater(new Runnable() 
            {
                @Override
                public void run()
                {                                                
                    SortedSet<Goal> goals = new TreeSet<Goal>(Goal.nameComparator());
                    goals.addAll(goalsProvider.getChildrenGoals(goal.getGoalID()));           
                    setKeys(goals);                   
                }
            });
        }        

        @Override
        protected void removeNotify() 
        {
            if(goalsProvider instanceof ChangeSupportProvider provider)
            {
                provider.removeChangeListener(this);                    
            }             
                                        
            setKeys(Collections.<Goal>emptySet());
        }

        @Override
        protected Node[] createNodes(Goal goal) 
        {
            return new Node[] {new GoalNode(goalsProvider, goal)};
        }

        @Override
        public void stateChanged(ChangeEvent ev) 
        {
            updateKeys();
        }            
    }      
}
