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
public class Neo4jWizardPanel implements WizardDescriptor.ValidatingPanel<WizardDescriptor>
{
    public static final String PROP_NEO4J_INSTANCE = "neo4j.instance";
    
    private Neo4jVisualPanel component;

    @Override
    public Neo4jVisualPanel getComponent() 
    {
        if (component == null) 
        {
            component = new Neo4jVisualPanel();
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
        descriptor.putProperty(PROP_NEO4J_INSTANCE, getComponent().getInstance());
    }

    @Override
    public void validate() throws WizardValidationException 
    {
        if(getComponent().getInstance() == null)
        {
            throw new WizardValidationException(null, "Instance can not be empty", null);
        } 
    }    
}
