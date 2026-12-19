/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package openpkm.core.neo4j;

import javax.swing.JComboBox;
import javax.swing.event.ChangeListener;
import openpkm.base.ModelProvider;
import openpkm.base.VisibilityProvider;
import org.openide.WizardDescriptor;
import org.openide.WizardValidationException;
import org.openide.util.HelpCtx;
import org.openide.util.Lookup;

/**
 *
 * @author Rok Koren
 */
public class GraphWizardPanel1 implements WizardDescriptor.ValidatingPanel<WizardDescriptor>
{
    public static final String PROP_NAME = "name";
    public static final String PROP_TAG  = "tag";
    
    private JComboBox<VisibilityProvider.Modifier> comboBox;     
    
    /**
     * The visual component that displays this panel. If you need to access the
     * component from this class, just use getComponent().
     */
    private GraphVisualPanel1 component;

    // Get the visual component for the panel. In this template, the component
    // is kept separate. This can be more efficient: if the wizard is created
    // but never displayed, or not all panels are displayed, it is better to
    // create only those which really need to be visible.
    @Override
    public GraphVisualPanel1 getComponent() 
    {
        if (component == null) 
        {
            ModelProvider provider = Lookup.getDefault().lookup(ModelProvider.class);
            comboBox = new javax.swing.JComboBox<>();
            comboBox.setModel(provider.getVisibiltyModifiers());               
            component = new GraphVisualPanel1();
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
        if (getComponent().getTitle().equals("")) 
        {
            throw new WizardValidationException(null, "Name can not be empty", null);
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
        Object[] options = {comboBox};
        wiz.setAdditionalOptions(options);           
    }

    @Override
    public void storeSettings(WizardDescriptor wiz) 
    {
        // use wiz.putProperty to remember current panel state
        wiz.putProperty(PROP_NAME, getComponent().getTitle()); 
        wiz.putProperty(PROP_TAG, getComponent().getTag()); 
    }    
}
