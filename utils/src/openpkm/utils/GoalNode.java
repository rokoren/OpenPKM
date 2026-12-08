package openpkm.utils;

import java.awt.Component;
import java.awt.EventQueue;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.JComponent;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import openpkm.base.ChangeSupportProvider;
import openpkm.base.Goal;
import openpkm.base.GoalsGraphProvider;
import openpkm.base.TagsProvider;
import openpkm.base.VisibilityProvider;
import org.openide.DialogDisplayer;
import org.openide.WizardDescriptor;
import org.openide.explorer.view.CheckableNode;
import org.openide.nodes.AbstractNode;
import org.openide.nodes.Children;
import org.openide.nodes.Node;
import org.openide.util.lookup.Lookups;

/**
 *
 * @author Rok Koren
 */
public class GoalNode extends AbstractNode implements CheckableNode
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
    
    @Override
    public Action[] getActions(boolean context) 
    {
        return new Action[]
        {
            new SelectGoal(provider, goal),
            new AddGoal(provider, goal)
        };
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

    @Override
    public boolean isCheckable() 
    {
        return true;
    }

    @Override
    public boolean isCheckEnabled() {
        return true;
    }

    @Override
    public Boolean isSelected() {
        return true;
    }

    @Override
    public void setSelected(Boolean bln) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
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

    private static final class SelectGoal extends AbstractAction
    {
        private final GoalsGraphProvider provider;      
        private final Goal goal;   

        public SelectGoal(GoalsGraphProvider provider, Goal goal) 
        {
            super("Select Goal");
            this.provider = provider;
            this.goal = goal;
            setEnabled(!provider.getSelectedGoals().contains(goal));
        }

        @Override
        public void actionPerformed(ActionEvent evt) 
        {            
            provider.selectGoal(goal);
        }
    }     
    
    private static final class AddGoal extends AbstractAction
    {
        private final GoalsGraphProvider provider;      
        private final Goal goal;   

        public AddGoal(GoalsGraphProvider provider, Goal goal) 
        {
            super("Add Goal");
            this.provider = provider;
            this.goal = goal;
        }

        @Override
        public void actionPerformed(ActionEvent evt) 
        {            
            List<WizardDescriptor.Panel<WizardDescriptor>> panels = new ArrayList<WizardDescriptor.Panel<WizardDescriptor>>();
            panels.add(new GoalWizardPanel1());
            panels.add(new DescriptionWizardPanel());
            panels.add(new TagsWizardPanel());
            String[] steps = new String[panels.size()];
            for (int i = 0; i < panels.size(); i++) {
                Component c = panels.get(i).getComponent();
                // Default step name to component name of panel.
                steps[i] = c.getName();
                if (c instanceof JComponent) { // assume Swing components
                    JComponent jc = (JComponent) c;
                    jc.putClientProperty(WizardDescriptor.PROP_CONTENT_SELECTED_INDEX, i);
                    jc.putClientProperty(WizardDescriptor.PROP_CONTENT_DATA, steps);
                    jc.putClientProperty(WizardDescriptor.PROP_AUTO_WIZARD_STYLE, true);
                    jc.putClientProperty(WizardDescriptor.PROP_CONTENT_DISPLAYED, true);
                    jc.putClientProperty(WizardDescriptor.PROP_CONTENT_NUMBERED, true);
                }
            }
            WizardDescriptor wiz = new WizardDescriptor(new WizardDescriptor.ArrayIterator<WizardDescriptor>(panels));
            // {0} will be replaced by WizardDesriptor.Panel.getComponent().getName()
            wiz.setTitleFormat(new MessageFormat("{0}"));
            wiz.setTitle("Add Goal");        
            if (DialogDisplayer.getDefault().notify(wiz) == WizardDescriptor.FINISH_OPTION) 
            {
                String name = (String) wiz.getProperty("name");
                String description = (String) wiz.getProperty(DescriptionWizardPanel.PROP_DESCRIPTION);
                Goal.Level level = (Goal.Level) wiz.getProperty(GoalWizardPanel1.PROP_GOAL_LEVEL);
                Set<String> tags = (Set<String>) wiz.getProperty(TagsProvider.PROP_TAGS);                               
                VisibilityProvider.Modifier visibilityModifier = (VisibilityProvider.Modifier) wiz.getProperty(VisibilityProvider.PROP_VISIBILITY_MODIFIER);
                provider.addChildrenGoal(goal, name, description, level, tags);
            }
        }
    }     
}
