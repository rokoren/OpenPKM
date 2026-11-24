/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package openpkm.utils;

import javax.swing.event.ChangeListener;
import org.openide.WizardDescriptor;
import org.openide.util.HelpCtx;

/**
 *
 * @author Rok Koren
 */
public class AuthorWizardPanel implements WizardDescriptor.Panel<WizardDescriptor>
{
    public static final String PROP_AUTHOR = "author";
    
    /**
     * The visual component that displays this panel. If you need to access the
     * component from this class, just use getComponent().
     */
    private AuthorVisualPanel component;

    // Get the visual component for the panel. In this template, the component
    // is kept separate. This can be more efficient: if the wizard is created
    // but never displayed, or not all panels are displayed, it is better to
    // create only those which really need to be visible.
    @Override
    public AuthorVisualPanel getComponent() 
    {
        if (component == null) 
        {
            component = new AuthorVisualPanel();
        }
        return component;
    }

    @Override
    public HelpCtx getHelp() 
    {
        // Show no Help button for this panel:
        return HelpCtx.DEFAULT_HELP;
        // If you have context help:
        // return new HelpCtx("help.key.here");
    }

    @Override
    public boolean isValid() 
    {
        // If it is always OK to press Next or Finish, then:
        return true;
        // If it depends on some condition (form filled out...) and
        // this condition changes (last form field filled in...) then
        // use ChangeSupport to implement add/removeChangeListener below.
        // WizardDescriptor.ERROR/WARNING/INFORMATION_MESSAGE will also be useful.
    }    

    @Override
    public void addChangeListener(ChangeListener l) 
    {
    }

    @Override
    public void removeChangeListener(ChangeListener l) 
    {
    }

    @Override
    public void readSettings(WizardDescriptor descriptor) 
    {
        String author = (String)descriptor.getProperty(PROP_AUTHOR);
        if(author != null)
        {
            getComponent().setAuthor(author);
        }        
    }

    @Override
    public void storeSettings(WizardDescriptor descriptor) 
    {
        descriptor.putProperty(PROP_AUTHOR, getComponent().getAuthor());               
    }     
}
