/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package openpkm.core.project;

import java.util.HashSet;
import java.util.Set;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import org.openide.WizardDescriptor;
import org.openide.WizardValidationException;
import org.openide.util.HelpCtx;

/**
 *
 * @author Rok Koren
 */
public class RaindropWizardPanel implements WizardDescriptor.ValidatingPanel<WizardDescriptor> 
{
    public static final String PROP_RAINDROP_ACCOUNT    = "raindrop.account";
    public static final String PROP_RAINDROP_COLLECTION = "raindrop.collection";
    
    private RaindropVisualPanel component;

    @Override
    public RaindropVisualPanel getComponent() 
    {
        if (component == null) 
        {
            component = new RaindropVisualPanel();
        }
        return component;
    }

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

    public final void addChangeListener(ChangeListener l) {
        synchronized (listeners) {
            listeners.add(l);
        }
    }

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
        descriptor.putProperty(PROP_RAINDROP_ACCOUNT, getComponent().getAccount());
        descriptor.putProperty(PROP_RAINDROP_COLLECTION, getComponent().getCollection());
    }

    @Override
    public void validate() throws WizardValidationException 
    {
        if(getComponent().getCollection() == null)
        {
            throw new WizardValidationException(null, "Collection can not be empty", null);
        } 
    }    
}
