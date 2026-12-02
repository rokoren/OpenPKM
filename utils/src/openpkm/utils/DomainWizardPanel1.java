package openpkm.utils;

import javax.swing.DefaultComboBoxModel;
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
public class DomainWizardPanel1 implements WizardDescriptor.ValidatingPanel<WizardDescriptor> 
{
    private final DefaultComboBoxModel<VisibilityProvider.Modifier> visibilityModifiers = new DefaultComboBoxModel<>();  
    
    private JComboBox<VisibilityProvider.Modifier> comboBox;        
    
    /**
     * The visual component that displays this panel. If you need to access the
     * component from this class, just use getComponent().
     */
    private DomainVisualPanel1 component;

    // Get the visual component for the panel. In this template, the component
    // is kept separate. This can be more efficient: if the wizard is created
    // but never displayed, or not all panels are displayed, it is better to
    // create only those which really need to be visible.
    @Override
    public DomainVisualPanel1 getComponent() 
    {
        if (component == null) 
        {
            ModelProvider provider = Lookup.getDefault().lookup(ModelProvider.class);
            comboBox = new javax.swing.JComboBox<>();
            comboBox.setModel(provider.getVisibiltyModifiers());                                          
            component = new DomainVisualPanel1();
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
        if (getComponent().getDomainName().equals("")) 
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
        Object[] options = {comboBox};
        wiz.setAdditionalOptions(options);  
    }

    @Override
    public void storeSettings(WizardDescriptor wiz) 
    {
        VisibilityProvider.Modifier visibiltyModifier = (VisibilityProvider.Modifier)visibilityModifiers.getSelectedItem();
        wiz.putProperty(VisibilityProvider.PROP_VISIBILITY_MODIFIER, visibiltyModifier);           
        
        // use wiz.putProperty to remember current panel state
        String name = getComponent().getDomainName();
        String tag = getComponent().getDomainTag();
        wiz.putProperty("name", name); 
        wiz.putProperty("tag", tag); 
    }    
}
