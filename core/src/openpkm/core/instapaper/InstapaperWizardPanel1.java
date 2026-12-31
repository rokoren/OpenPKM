/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package openpkm.core.instapaper;

import javax.swing.event.ChangeListener;
import openpkm.raindrop.InstapaperAccount;
import openpkm.raindrop.InstapaperService;
import org.json.JSONObject;
import org.openide.WizardDescriptor;
import org.openide.WizardValidationException;
import org.openide.util.HelpCtx;
import org.openide.util.Lookup;

/**
 *
 * @author Rok Koren
 */
public class InstapaperWizardPanel1 implements WizardDescriptor.ValidatingPanel<WizardDescriptor>, WizardDescriptor.FinishablePanel<WizardDescriptor> 
{
    /**
     * The visual component that displays this panel. If you need to access the
     * component from this class, just use getComponent().
     */
    private InstapaperVisualPanel1 component;
    private JSONObject json;

    // Get the visual component for the panel. In this template, the component
    // is kept separate. This can be more efficient: if the wizard is created
    // but never displayed, or not all panels are displayed, it is better to
    // create only those which really need to be visible.
    @Override
    public InstapaperVisualPanel1 getComponent() 
    {
        if (component == null) 
        {
            component = new InstapaperVisualPanel1();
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
    public void readSettings(WizardDescriptor wiz) {
        // use wiz.getProperty to retrieve previous panel state
    }

    @Override
    public void storeSettings(WizardDescriptor descriptor) 
    {
        descriptor.putProperty(InstapaperAccount.PROP_ACCOUNT_ID, json.getInt("id"));        
        descriptor.putProperty(InstapaperAccount.PROP_USERNAME, json.getString("username")); 
        descriptor.putProperty(InstapaperAccount.PROP_PREMIUM, json.getBoolean("premium")); 
        descriptor.putProperty(InstapaperAccount.PROP_ACCESS_TOKEN, getComponent().getAccessToken());
    }

    @Override
    public void validate() throws WizardValidationException 
    {
        String accessToken = getComponent().getAccessToken();
        if(accessToken.isEmpty())
        {
            throw new WizardValidationException(null, "Access Token can not be empty", null);
        }
        
        InstapaperService service = Lookup.getDefault().lookup(InstapaperService.class);
        json = service.getAccount(accessToken);
                
        if(json == null)
        {
            throw new WizardValidationException(null, "Instapaper account not found", null);
        }       
    }    

    @Override
    public boolean isFinishPanel() 
    {
        return json != null;
    }
}
