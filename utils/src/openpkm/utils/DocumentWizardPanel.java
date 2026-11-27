/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package openpkm.utils;

import java.time.LocalDate;
import javax.swing.event.ChangeListener;
import openpkm.base.Document;
import org.openide.WizardDescriptor;
import org.openide.WizardValidationException;
import org.openide.util.HelpCtx;

/**
 *
 * @author Rok Koren
 */
public class DocumentWizardPanel implements WizardDescriptor.ValidatingPanel<WizardDescriptor>
{
    /**
     * The visual component that displays this panel. If you need to access the
     * component from this class, just use getComponent().
     */
    private DocumentVisualPanel component;

    // Get the visual component for the panel. In this template, the component
    // is kept separate. This can be more efficient: if the wizard is created
    // but never displayed, or not all panels are displayed, it is better to
    // create only those which really need to be visible.
    @Override
    public DocumentVisualPanel getComponent() 
    {
        if (component == null) 
        {
            component = new DocumentVisualPanel();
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
        if (getComponent().getDocumentTitle().isEmpty()) 
        {
            throw new WizardValidationException(null, "Document title can not be empty", null);
        }         
        if (getComponent().getDocumentType()== null) 
        {
            throw new WizardValidationException(null, "Document type can not be empty", null);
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
    }

    @Override
    public void storeSettings(WizardDescriptor descriptor) 
    {
        String number = getComponent().getDocumentNumber();
        if(!number.isEmpty())
        {
            descriptor.putProperty(Document.PROP_DOCUMENT_NUMBER, number); 
        }
        descriptor.putProperty(Document.PROP_TITLE, getComponent().getDocumentTitle()); 
        descriptor.putProperty(Document.PROP_DOCUMENT_TYPE, getComponent().getDocumentType()); 
        
        String organization = getComponent().getDocumentOrganization();
        if(!organization.isEmpty())
        {
            descriptor.putProperty(Document.PROP_ORGANIZATION, organization); 
        } 
        
        LocalDate publishDate = getComponent().getDocumentPublishDate();
        if(publishDate != null)
        {
            descriptor.putProperty(Document.PROP_PUBLISH_DATE, publishDate); 
        }
        
        String language = getComponent().getDocumentLanguage();
        if(!language.isEmpty())
        {
            descriptor.putProperty(Document.PROP_LANGUAGE, language); 
        }
    }      
}
