/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package openpkm.core.project;

import java.util.HashSet;
import java.util.Set;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import openpkm.instapaper.InstapaperService;
import org.json.JSONObject;
import org.openide.WizardDescriptor;
import org.openide.WizardValidationException;
import org.openide.util.HelpCtx;
import org.openide.util.Lookup;

/**
 *
 * @author Rok Koren
 */
public class InstapaperWizardPanel implements WizardDescriptor.ValidatingPanel<WizardDescriptor>
{    
    private InstapaperVisualPanel component;
    private JSONObject json;

    @Override
    public InstapaperVisualPanel getComponent() 
    {
        if (component == null) 
        {
            component = new InstapaperVisualPanel();
        }
        return component;
    }

    @Override
    public HelpCtx getHelp() 
    {
        return new HelpCtx(TestWizardPanel.class);
    }

    @Override
    public boolean isValid() 
    {
        return true;
    }

    private final Set<ChangeListener> listeners = new HashSet<ChangeListener>(1); // or can use ChangeSupport in NB 6.0

    @Override
    public final void addChangeListener(ChangeListener l) {
        synchronized (listeners) {
            listeners.add(l);
        }
    }

    @Override
    public final void removeChangeListener(ChangeListener l) {
        synchronized (listeners) {
            listeners.remove(l);
        }
    }

    protected final void fireChangeEvent() {
        Set<ChangeListener> ls;
        synchronized (listeners) {
            ls = new HashSet<ChangeListener>(listeners);
        }
        ChangeEvent ev = new ChangeEvent(this);
        for (ChangeListener l : ls) {
            l.stateChanged(ev);
        }
    }

    @Override
    public void readSettings(WizardDescriptor wiz) 
    {
    }

    @Override
    public void storeSettings(WizardDescriptor descriptor) 
    {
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
            throw new WizardValidationException(null, "Instapaper user not found", null);
        } 
    }      
}
