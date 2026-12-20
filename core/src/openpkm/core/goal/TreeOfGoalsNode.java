/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package openpkm.core.goal;

import java.awt.Component;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.logging.Logger;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.JComponent;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import openpkm.base.ChangeSupportProvider;
import openpkm.base.ChildrenGoal;
import openpkm.base.Goal;
import openpkm.base.GoalProvider;
import openpkm.base.GoalsGraphProvider;
import openpkm.base.GoalsProvider;
import openpkm.base.IconsProvider;
import openpkm.base.ModelProvider;
import openpkm.base.TagsProvider;
import openpkm.base.VisibilityProvider;
import openpkm.utils.DescriptionWizardPanel;
import openpkm.utils.TagsWizardPanel;
import org.openide.DialogDisplayer;
import org.openide.WizardDescriptor;
import org.openide.awt.StatusDisplayer;
import org.openide.explorer.view.CheckableNode;
import org.openide.nodes.AbstractNode;
import org.openide.nodes.Children;
import org.openide.nodes.Node;
import org.openide.util.ChangeSupport;
import org.openide.util.ImageUtilities;
import org.openide.util.Lookup;
import org.openide.util.lookup.Lookups;

/**
 *
 * @author Rok Koren
 */
public class TreeOfGoalsNode extends AbstractNode implements ChangeListener
{
    private static final Logger LOG = Logger.getLogger(TreeOfGoalsNode.class.getName());  
    
    private final GoalProvider goalProvider;

    public TreeOfGoalsNode(GoalProvider goalProvider) 
    {
        super(new GoalChildren(goalProvider), Lookups.singleton(goalProvider));
        setName(goalProvider.getGoal().getGoalID());
        setDisplayName(goalProvider.getGoal().getName());
        setShortDescription(goalProvider.getGoal().getDescription());
        this.goalProvider = goalProvider;
        goalProvider.addChangeListener(this);
    }        
    
    public GoalProvider getGoalProvider()
    {
        return goalProvider;
    }
    
    @Override
    public Action[] getActions(boolean context) 
    {
        return new Action[]
        {
            new SelectGoal(goalProvider),
            new DeselectGoal(goalProvider),
            new AddGoal(goalProvider)
        };
    }  
    
    @Override
    public Action getPreferredAction()
    {
        return new SelectDeselectGoal(goalProvider);
    }    
    
    private Image getIcon(Image icon) 
    {
        if(goalProvider.isGoalSelected())
        {
            IconsProvider provider = Lookup.getDefault().lookup(IconsProvider.class);
            Image bullet = provider.getImage(IconsProvider.ICON.BULLET_MAGNIFY);
            return ImageUtilities.mergeImages(icon, bullet, 7, -4);            
        }
        return icon;        
    }

    @Override
    public Image getIcon(int type) 
    {
        Image icon = super.getIcon(type);
        return getIcon(icon);
    }

    @Override
    public Image getOpenedIcon(int type) 
    {
        Image icon = super.getOpenedIcon(type);
        return getIcon(icon);
    }    

    @Override
    public void stateChanged(ChangeEvent e) 
    {
        fireIconChange();
    }
    
    public static class GoalProviderImpl implements GoalProvider, GoalsProvider, CheckableNode, ChangeListener
    {
        private final Goal goal;
        private final GoalsGraphProvider provider;
        
        private final ChangeSupport changeSupport = new ChangeSupport(this);
        
        private boolean selected;

        public GoalProviderImpl(Goal goal, GoalsGraphProvider provider) 
        {
            this.goal = goal;
            this.provider = provider;
            if(provider instanceof ChangeSupportProvider csp)
            {
                csp.addChangeListener(this);
            }
        }                

        @Override
        public Goal getGoal() 
        {
            return goal;
        }

        @Override
        public GoalsGraphProvider getProvider() 
        {
            return provider;
        } 
        
        @Override
        public boolean isGoalSelected()
        {
            return selected;
        }        
        
        @Override
        public void setGoalSelected(boolean selected)
        {
            if(selected)
            {
                provider.selectGoal(goal);                
            }
            else
            {
                provider.clearSelectedGoal(goal);                
            }
        }  
        
        @Override
        public boolean isCheckable() 
        {
            return goal.getLevel() != Goal.Level.LIFE;
        }

        @Override
        public boolean isCheckEnabled() 
        {
            return true;
        }

        @Override
        public Boolean isSelected() 
        {
            return goal.isAchieved();
        }

        @Override
        public void setSelected(Boolean selected) 
        {
            boolean update = provider.setGoal(goal, selected);
            if(update)
            {
                changeSupport.fireChange();
            }
        }          
        
        @Override
        public Goal addChildrenGoal(String name, String description, Goal.Level level, Goal.Priority priority, VisibilityProvider.Modifier visibility, Set<String> tags) 
        {
            Goal child = provider.addChildrenGoal(goal, name, description, level, priority, visibility, tags);
            if(child != null)
            {
                changeSupport.fireChange();
            }
            return child;
        }        
        
        @Override
        public Set<Goal> getGoals() 
        {
            List<ChildrenGoal> goals = provider.getChildrenGoals(goal.getGoalID());
            if(goals.isEmpty())
            {
                return Collections.EMPTY_SET;
            }
            return new HashSet<>(goals);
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
        public void stateChanged(ChangeEvent e) 
        {
            boolean isSelected = provider.getSelectedGoals().contains(goal);
            if(isSelected != selected)
            {
                selected = isSelected;
                changeSupport.fireChange();
            }
        }
    }
    
    static final class GoalChildren extends Children.Keys<Goal> implements ChangeListener 
    {
        private final GoalProvider provider;      

        public GoalChildren(GoalProvider provider)
        {
            this.provider = provider;
            provider.addChangeListener(this);           
        }  

        @Override
        protected void addNotify() 
        {
            updateKeys();                             
        }

        private void updateKeys() 
        { 
            SortedSet<Goal> goals = new TreeSet<>(Goal.nameComparator());
            goals.addAll(provider.getProvider().getChildrenGoals(provider.getGoal().getGoalID()));           
            setKeys(goals);                 
            
            /*
            EventQueue.invokeLater(new Runnable() 
            {
                @Override
                public void run()
                {                                                
                    SortedSet<Thought> thoughts = new TreeSet<>(Thought.textComparator());
                    thoughts.addAll(thoughtsProvider.getChildrenThoughts(thought.getThoughtID()));           
                    setKeys(thoughts);                   
                }
            });
            */
        }        

        @Override
        protected void removeNotify() 
        {
            provider.removeChangeListener(this);
            setKeys(Collections.<Goal>emptySet());
        }

        @Override
        protected Node[] createNodes(Goal goal) 
        {
            GoalProvider goalProvider = new TreeOfGoalsNode.GoalProviderImpl(goal, provider.getProvider());
            return new Node[] {new TreeOfGoalsNode(goalProvider)};
        }

        @Override
        public void stateChanged(ChangeEvent ev) 
        {
            updateKeys();
        }            
    }  

    private static final class SelectGoal extends AbstractAction
    {
        private final GoalProvider provider; 

        public SelectGoal(GoalProvider provider) 
        {
            super("Add Goal to Filter");
            this.provider = provider;
            setEnabled(!provider.isGoalSelected());
        }

        @Override
        public void actionPerformed(ActionEvent evt) 
        {            
            provider.setGoalSelected(true);
        }
    } 
    
    private static final class DeselectGoal extends AbstractAction
    {
        private final GoalProvider provider; 

        public DeselectGoal(GoalProvider provider) 
        {
            super("Remove Goal from Filter");
            this.provider = provider;
            setEnabled(provider.isGoalSelected());
        }

        @Override
        public void actionPerformed(ActionEvent evt) 
        {            
            provider.setGoalSelected(false);
        }
    }   
    
    private static final class SelectDeselectGoal extends AbstractAction
    {
        private final GoalProvider provider; 

        public SelectDeselectGoal(GoalProvider provider) 
        {
            this.provider = provider;
        }

        @Override
        public void actionPerformed(ActionEvent evt) 
        {              
            provider.setGoalSelected(!provider.isGoalSelected());
        }
    }     
    
    private static final class AddGoal extends AbstractAction
    {
        private final GoalProvider provider;

        public AddGoal(GoalProvider provider) 
        {
            super("Add Goal");
            this.provider = provider;
        }

        @Override
        public void actionPerformed(ActionEvent evt) 
        {            
            // TODO use context
            List<WizardDescriptor.Panel<WizardDescriptor>> panels = new ArrayList<WizardDescriptor.Panel<WizardDescriptor>>();
            panels.add(new GoalWizardPanel1());
            panels.add(new DescriptionWizardPanel());
            panels.add(new TagsWizardPanel());         
            String[] steps = new String[panels.size()];
            for (int i = 0; i < panels.size(); i++) 
            {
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
            //wiz.putProperty("WizardPanel_image", ImageUtilities.loadImage(BANNER, true));                    
            if (DialogDisplayer.getDefault().notify(wiz) == WizardDescriptor.FINISH_OPTION) 
            { 
                ModelProvider modelProvider = Lookup.getDefault().lookup(ModelProvider.class);
                VisibilityProvider.Modifier visibility = (VisibilityProvider.Modifier) modelProvider.getVisibiltyModifiers().getSelectedItem();  
                
                String name = (String) wiz.getProperty(GoalWizardPanel1.PROP_NAME); 
                String description = (String) wiz.getProperty(DescriptionWizardPanel.PROP_DESCRIPTION);
                Goal.Level level = (Goal.Level) wiz.getProperty(GoalWizardPanel1.PROP_LEVEL); 
                Goal.Priority priority = (Goal.Priority) wiz.getProperty(GoalWizardPanel1.PROP_PRIORITY);  
                Set<String> tags = (Set<String>) wiz.getProperty(TagsProvider.PROP_TAGS);
                Goal goal = provider.addChildrenGoal(name, description, level, priority, visibility, tags);
                if(goal != null)
                {
                    StatusDisplayer.getDefault().setStatusText("Goal saved with name: " + name);                
                }
            } 
        }
    }     
}
