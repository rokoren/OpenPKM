/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package openpkm.core.goal;

import javax.swing.event.ChangeListener;
import openpkm.base.Goal;
import openpkm.core.raindrop.RaindropProject;
import org.openide.WizardDescriptor;
import org.openide.WizardValidationException;
import org.openide.util.HelpCtx;

/**
 *
 * @author Rok Koren
 */
public class GoalWizardPanel1 implements WizardDescriptor.ValidatingPanel<WizardDescriptor>
{
    public static final String PROP_PROJECT  = "goal.project";
    public static final String PROP_NAME     = "goal.name";
    public static final String PROP_LEVEL    = "goal.level";
    public static final String PROP_PRIORITY = "goal.priority";
    
    /**
     * The visual component that displays this panel. If you need to access the
     * component from this class, just use getComponent().
     */
    private GoalVisualPanel1 component;

    // Get the visual component for the panel. In this template, the component
    // is kept separate. This can be more efficient: if the wizard is created
    // but never displayed, or not all panels are displayed, it is better to
    // create only those which really need to be visible.
    @Override
    public GoalVisualPanel1 getComponent() {
        if (component == null) {
            component = new GoalVisualPanel1();
        }
        return component;
    }

    @Override
    public HelpCtx getHelp() {
        // Show no Help button for this panel:
        return HelpCtx.DEFAULT_HELP;
        // If you have context help:
        // return new HelpCtx("help.key.here");
    }

    @Override
    public boolean isValid() {
        // If it is always OK to press Next or Finish, then:
        return true;
        // If it depends on some condition (form filled out...) and
        // this condition changes (last form field filled in...) then
        // use ChangeSupport to implement add/removeChangeListener below.
        // WizardDescriptor.ERROR/WARNING/INFORMATION_MESSAGE will also be useful.
    }
    
    @Override
    public void validate() throws WizardValidationException 
    {
        RaindropProject project = getComponent().getProject();
        if(project == null) 
        {
            throw new WizardValidationException(null, "Project can not be empty", null);
        }         
        
        if(getComponent().getTitle().isEmpty()) 
        {
            throw new WizardValidationException(null, "Title can not be empty", null);
        }  
    }    

    @Override
    public void addChangeListener(ChangeListener l) {
    }

    @Override
    public void removeChangeListener(ChangeListener l) {
    }

    @Override
    public void readSettings(WizardDescriptor wiz) 
    {
        // use wiz.getProperty to retrieve previous panel state            
    }

    @Override
    public void storeSettings(WizardDescriptor wiz) 
    {
        // use wiz.putProperty to remember current panel state
        wiz.putProperty(PROP_PROJECT, getComponent().getProject()); 
        wiz.putProperty(PROP_NAME, getComponent().getTitle());   
        
        Goal.Level level = getComponent().getLevel();
        if(level != null)
        {
            wiz.putProperty(PROP_LEVEL, level);                 
        }
        
        Goal.Priority priority = getComponent().getPriority();
        if(priority != null)
        {
            wiz.putProperty(PROP_PRIORITY, priority);                 
        }        
    }     
}
