/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package openpkm.core.trello;

import javax.swing.JComboBox;
import javax.swing.event.ChangeListener;
import openpkm.base.ModelProvider;
import openpkm.base.VisibilityProvider;
import openpkm.trello.TrelloBoard;
import openpkm.trello.TrelloBoardProvider;
import org.openide.WizardDescriptor;
import org.openide.WizardValidationException;
import org.openide.util.HelpCtx;
import org.openide.util.Lookup;

/**
 *
 * @author Rok Koren
 */
public class CollectionTrelloWizardPanel1 implements WizardDescriptor.ValidatingPanel<WizardDescriptor>
{ 
    public static final String PROP_TRELLO_LIST = "trello.list";
    public static final String PROP_TAG         = "tag";
    public static final String PROP_STLE        = "style";
    public static final String PROP_CALENDAR    = "calendar";    
    
    /**
     * The visual component that displays this panel. If you need to access the
     * component from this class, just use getComponent().
     */
    private CollectionTrelloVisualPanel1 component;
    
    private JComboBox<VisibilityProvider.Modifier> comboBox;     

    // Get the visual component for the panel. In this template, the component
    // is kept separate. This can be more efficient: if the wizard is created
    // but never displayed, or not all panels are displayed, it is better to
    // create only those which really need to be visible.
    @Override
    public CollectionTrelloVisualPanel1 getComponent() 
    {
        if (component == null) 
        {
            ModelProvider provider = Lookup.getDefault().lookup(ModelProvider.class);
            comboBox = new javax.swing.JComboBox<>();
            comboBox.setModel(provider.getVisibiltyModifiers());               
            component = new CollectionTrelloVisualPanel1();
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
        if(getComponent().getTrelloList()== null)
        {
            throw new WizardValidationException(null, "Trello List can not be empty", null);
        }   
        if(getComponent().isCalendar())
        {
            if(getComponent().getCalendarStyle() == null)
            {
                throw new WizardValidationException(null, "Calendar style can not be empty", null);    
            }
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
        Lookup.Provider provider = (Lookup.Provider)wiz.getProperty("provider");
        if(provider != null)
        {
            TrelloBoardProvider trelloProvider = provider.getLookup().lookup(TrelloBoardProvider.class);
            if(trelloProvider != null)
            {
                TrelloBoard trelloBoard = trelloProvider.getTrelloBoard();
                if(trelloBoard != null)
                {
                    getComponent().setTrelloLists(trelloBoard);                                                     
                }
            }            
        }  
        
        Object[] options = {comboBox};
        wiz.setAdditionalOptions(options);          
    }

    @Override
    public void storeSettings(WizardDescriptor wiz) 
    {
        // use wiz.putProperty to remember current panel state
        wiz.putProperty(PROP_TRELLO_LIST, getComponent().getTrelloList()); 
        wiz.putProperty(PROP_TAG, getComponent().getTag()); 
        boolean isCalendar = getComponent().isCalendar();
        wiz.putProperty(PROP_CALENDAR, isCalendar);
        if(isCalendar)
        {
            wiz.putProperty(PROP_STLE, getComponent().getCalendarStyle());
        }        
    }      
}
