/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package openpkm.core.content;

import java.time.LocalDate;
import javax.swing.JComboBox;
import javax.swing.event.ChangeListener;
import openpkm.base.Content;
import openpkm.base.FileTypeProvider;
import openpkm.base.ModelProvider;
import openpkm.base.Note;
import openpkm.base.SomedayMaybeProvider;
import openpkm.base.VisibilityProvider;
import org.openide.WizardDescriptor;
import org.openide.WizardValidationException;
import org.openide.util.HelpCtx;
import org.openide.util.Lookup;

/**
 *
 * @author Rok Koren
 */
public class IdeaWizardPanel implements WizardDescriptor.ValidatingPanel<WizardDescriptor>
{    
    private JComboBox<VisibilityProvider.Modifier> comboBox1;  
    private JComboBox<FileTypeProvider> comboBox2;     
    
    /**
     * The visual component that displays this panel. If you need to access the
     * component from this class, just use getComponent().
     */
    private IdeaVisualPanel component;    
    
    // Get the visual component for the panel. In this template, the component
    // is kept separate. This can be more efficient: if the wizard is created
    // but never displayed, or not all panels are displayed, it is better to
    // create only those which really need to be visible.
    @Override
    public IdeaVisualPanel getComponent() 
    {
        if (component == null) 
        {
            ModelProvider provider = Lookup.getDefault().lookup(ModelProvider.class);
            comboBox1 = new javax.swing.JComboBox<>();
            comboBox1.setModel(provider.getVisibiltyModifiers());                                
            comboBox2 = new javax.swing.JComboBox<>();
            comboBox2.setModel(provider.getFileTypes());
            component = new IdeaVisualPanel();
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
        if (getComponent().getTitle().isEmpty()) 
        {
            throw new WizardValidationException(getComponent(), "Title can not be empty", null);
        }                               
    }    

    @Override
    public void addChangeListener(ChangeListener l) {
    }

    @Override
    public void removeChangeListener(ChangeListener l) {
    }  

    @Override
    public void readSettings(WizardDescriptor descriptor) 
    {
        Object[] options = {comboBox1, comboBox2};
        descriptor.setAdditionalOptions(options);           
    }

    @Override
    public void storeSettings(WizardDescriptor descriptor) 
    {        
        descriptor.putProperty(Note.PROP_TITLE, getComponent().getTitle()); 
        
        String creator = getComponent().getCreator();
        if(!creator.isEmpty())
        {
            descriptor.putProperty(Content.PROP_CONTENT_CREATOR, creator);             
        }   
        
        LocalDate tickleDate = getComponent().getTickleDate();
        if(tickleDate != null)
        {
            descriptor.putProperty(SomedayMaybeProvider.PROP_TICKLE_DATE, getComponent().getTickleDate()); 
        }         
    }       
}
