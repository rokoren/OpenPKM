package openpkm.utils;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.HashSet;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.event.ChangeListener;
import openpkm.base.IconsProvider;
import openpkm.base.TagsProvider;
import org.openide.WizardDescriptor;
import org.openide.util.HelpCtx;
import org.openide.util.Lookup;

/**
 *
 * @author Rok Koren
 */
public class TagsWizardPanel implements WizardDescriptor.Panel<WizardDescriptor>, ActionListener
{
    /**
     * The visual component that displays this panel. If you need to access the
     * component from this class, just use getComponent().
     */
    private TagsVisualPanel component;   
    private JButton button;
    private JTextField field;

    // Get the visual component for the panel. In this template, the component
    // is kept separate. This can be more efficient: if the wizard is created
    // but never displayed, or not all panels are displayed, it is better to
    // create only those which really need to be visible.
    @Override
    public TagsVisualPanel getComponent() {
        if (component == null) {
            IconsProvider provider = Lookup.getDefault().lookup(IconsProvider.class);
            button = new JButton(provider.getIcon(IconsProvider.ICON.TAG_HASH));
            button.setToolTipText("Add Tag");
            field = new JTextField(12);
            button.addActionListener(this);
            field.addActionListener(this);
            component = new TagsVisualPanel();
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
    public void addChangeListener(ChangeListener l) {
    }

    @Override
    public void removeChangeListener(ChangeListener l) {
    }   
    
    @Override
    public void readSettings(WizardDescriptor descriptor) 
    { 
        JPanel panel = new JPanel();
        panel.add(button);
        panel.add(field);
        Object[] options = {panel};
        //Object[] options = {button, field};
        descriptor.setAdditionalOptions(options);          
        
        Lookup.Provider lookupProvider = (Lookup.Provider)descriptor.getProperty("provider");
        if(lookupProvider != null)
        {
            TagsProvider tagsProvider = lookupProvider.getLookup().lookup(TagsProvider.class);
            if(tagsProvider != null)
            {
                getComponent().setTags(tagsProvider.getTags());                                 
            }            
        }                
    }

    @Override
    public void storeSettings(WizardDescriptor descriptor) 
    {  
        descriptor.putProperty(TagsProvider.PROP_TAGS, new HashSet<String>(getComponent().getSelectedTags()));

        Object[] options = {};
        descriptor.setAdditionalOptions(options);           

    }      

    @Override
    public void actionPerformed(ActionEvent e) 
    {
        String tag = field.getText().trim();
        if(!tag.isEmpty())
        {
            getComponent().addTag(tag);
            field.setText("");
        }
    }
}
