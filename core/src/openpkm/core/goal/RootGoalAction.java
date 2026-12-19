/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/NetBeansModuleDevelopment-files/actionListener.java to edit this template
 */
package openpkm.core.goal;

import java.awt.Component;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import javax.swing.JComponent;
import openpkm.base.Goal;
import openpkm.base.GoalsGraphProvider;
import openpkm.base.TagsProvider;
import openpkm.base.VisibilityProvider;
import openpkm.utils.DescriptionWizardPanel;
import openpkm.utils.TagsWizardPanel;
import org.openide.DialogDisplayer;
import org.openide.WizardDescriptor;
import org.openide.awt.ActionID;
import org.openide.awt.ActionReference;
import org.openide.awt.ActionRegistration;
import org.openide.awt.StatusDisplayer;
import org.openide.util.Lookup;
import org.openide.util.NbBundle.Messages;

@ActionID(
        category = "OpenPKM",
        id = "openpkm.core.goal.RootGoalAction"
)
@ActionRegistration(
        iconBase = "openpkm/core/resources/medal_gold_red.png",
        displayName = "#CTL_RootGoalAction"
)
@ActionReference(path = "Toolbars/OpenPKM", position =25)
@Messages("CTL_RootGoalAction=Add Root Goal")
public final class RootGoalAction implements ActionListener {

    @Override
    public void actionPerformed(ActionEvent e) {
        // TODO implement action body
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
        wiz.setTitle("Add Root Goal");  
        //wiz.putProperty("WizardPanel_image", ImageUtilities.loadImage(BANNER, true));                    
        //wiz.putProperty("provider", context.getProvider());
        if (DialogDisplayer.getDefault().notify(wiz) == WizardDescriptor.FINISH_OPTION) 
        { 
            GoalsGraphProvider provider = Lookup.getDefault().lookup(GoalsGraphProvider.class);
            VisibilityProvider.Modifier visibility = (VisibilityProvider.Modifier) wiz.getProperty(VisibilityProvider.PROP_VISIBILITY_MODIFIER);  
            String name = (String) wiz.getProperty(GoalWizardPanel1.PROP_NAME);  
            String description = (String) wiz.getProperty("description");  
            Goal.Level level = (Goal.Level) wiz.getProperty(GoalWizardPanel1.PROP_LEVEL);             
            Goal.Priority priority = (Goal.Priority) wiz.getProperty(GoalWizardPanel1.PROP_PRIORITY);    
            Set<String> tags = (Set<String>) wiz.getProperty(TagsProvider.PROP_TAGS);
            Goal goal = provider.addRootGoal(visibility.getVisibilityID(), name, description, level, priority, tags);
            if(goal != null)
            {
                StatusDisplayer.getDefault().setStatusText("Goal saved with title: " + name);                
            }
        }         
    }
}
