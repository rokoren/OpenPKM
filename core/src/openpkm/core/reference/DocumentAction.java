/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package openpkm.core.reference;

import java.awt.Component;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyVetoException;
import java.io.IOException;
import java.io.OutputStream;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.StringJoiner;
import java.util.logging.Logger;
import javax.swing.JComponent;
import openpkm.base.Document;
import openpkm.base.Domain;
import openpkm.base.DomainsGraphProvider;
import openpkm.base.DomainsProvider;
import openpkm.base.FileNameProvider;
import openpkm.base.FileTypeProvider;
import openpkm.base.Goal;
import openpkm.base.GoalsGraphProvider;
import openpkm.base.GoalsProvider;
import openpkm.base.ModelProvider;
import openpkm.base.PropertiesProvider;
import openpkm.base.TagsProvider;
import openpkm.base.Topic;
import openpkm.base.TopicsProvider;
import openpkm.base.VisibilityProvider;
import openpkm.core.neo4j.TopicWizardPanel;
import openpkm.reference.AbstractFilesProvider;
import openpkm.reference.Reference;
import openpkm.reference.ReferenceProvider;
import openpkm.utils.FileWizardPanel1;
import openpkm.utils.Utils;
import org.openide.DialogDisplayer;
import org.openide.NotifyDescriptor;
import org.openide.WizardDescriptor;
import org.openide.awt.ActionID;
import org.openide.awt.ActionRegistration;
import org.openide.awt.StatusDisplayer;
import org.openide.cookies.OpenCookie;
import org.openide.filesystems.FileObject;
import org.openide.loaders.DataObject;
import org.openide.loaders.DataObjectNotFoundException;
import org.openide.util.NbBundle.Messages;
import openpkm.reference.ReferenceFactory;
import openpkm.base.TopicsGraphProvider;
import openpkm.utils.DocumentWizardPanel;
import openpkm.utils.DomainWizardPanel;
import openpkm.utils.FileUtils;
import openpkm.utils.GoalWizardPanel;
import openpkm.utils.TagsWizardPanel;
import org.openide.util.Lookup;

/**
 *
 * @author Rok Koren
 */
@ActionID(
        category = "OpenPKM/Document",
        id = "openpkm.core.reference.DocumentAction"
)
@ActionRegistration(
        iconBase = "openpkm/reference/resources/link.png",
        displayName = "#CTL_DocumentAction"
)
@Messages("CTL_DocumentAction=Add Document Reference")
public class DocumentAction implements ActionListener
{
    private static final Logger LOG = Logger.getLogger(DocumentAction.class.getName());     
    
    private final ReferenceProvider provider;

    public DocumentAction(ReferenceProvider provider) 
    {
        this.provider = provider;
    }
    
    @Override
    public void actionPerformed(ActionEvent evt)
    {
        List<WizardDescriptor.Panel<WizardDescriptor>> panels = new ArrayList<WizardDescriptor.Panel<WizardDescriptor>>();
        panels.add(new FileWizardPanel1(AbstractFilesProvider.DOCUMENTS));        
        panels.add(new DocumentWizardPanel());
        panels.add(new TagsWizardPanel());
        panels.add(new DomainWizardPanel());
        panels.add(new TopicWizardPanel());
        panels.add(new GoalWizardPanel());         
        String[] steps = new String[panels.size()];
        for (int i = 0; i < panels.size(); i++) 
        {
            Component c = panels.get(i).getComponent();
            // Default step name to component name of panel.
            steps[i] = c.getName();
            if (c instanceof JComponent) { // assume Swing components
                JComponent jc = (JComponent) c;
                jc.putClientProperty(WizardDescriptor.PROP_CONTENT_SELECTED_INDEX, i);
                jc.putClientProperty(WizardDescriptor.PROP_CONTENT_DATA, steps);
                jc.putClientProperty(WizardDescriptor.PROP_AUTO_WIZARD_STYLE, true);
                jc.putClientProperty(WizardDescriptor.PROP_CONTENT_DISPLAYED, true);
                jc.putClientProperty(WizardDescriptor.PROP_CONTENT_NUMBERED, true);
            }
        }
        WizardDescriptor wiz = new WizardDescriptor(new WizardDescriptor.ArrayIterator<WizardDescriptor>(panels));
        // {0} will be replaced by WizardDesriptor.Panel.getComponent().getName()  
        wiz.setTitleFormat(new MessageFormat("{0}"));
        wiz.setTitle("Add Document Reference");  
        //wiz.putProperty("WizardPanel_image", ImageUtilities.loadImage(BANNER, true));                    
        wiz.putProperty("provider", provider.getProvider());
        if (DialogDisplayer.getDefault().notify(wiz) == WizardDescriptor.FINISH_OPTION) 
        { 
            LocalDateTime now = LocalDateTime.now();
            
            ModelProvider modelProvider = Lookup.getDefault().lookup(ModelProvider.class);
            VisibilityProvider.Modifier visibilty = (VisibilityProvider.Modifier) modelProvider.getVisibiltyModifiers().getSelectedItem();            
            FileTypeProvider fileType = (FileTypeProvider) modelProvider.getFileTypes().getSelectedItem();
            
            String fileName = (String)wiz.getProperty(Reference.PROP_FILE_NAME);
            String fileExt = (String)wiz.getProperty(Reference.PROP_FILE_EXT);
            String filePath = (String)wiz.getProperty(Reference.PROP_FILE_PATH);            
            String number = (String) wiz.getProperty(Document.PROP_DOCUMENT_NUMBER); 
            String title = (String) wiz.getProperty(Document.PROP_TITLE);  
            Document.Type type = (Document.Type) wiz.getProperty(Document.PROP_DOCUMENT_TYPE);  
            String organization = (String)wiz.getProperty(Document.PROP_ORGANIZATION);
            LocalDate releaseDate = (LocalDate)wiz.getProperty(Document.PROP_RELEASE_DATE);  
            String language = (String)wiz.getProperty(Document.PROP_LANGUAGE);                 
            Set<String> tags = (Set<String>) wiz.getProperty(TagsProvider.PROP_TAGS);
            Set<Domain> domains = (Set<Domain>) wiz.getProperty(DomainsProvider.PROP_DOMAINS);
            Set<Topic> topics = (Set<Topic>) wiz.getProperty(TopicsProvider.PROP_TOPICS);
            Set<Goal> goals = (Set<Goal>) wiz.getProperty(GoalsProvider.PROP_GOALS);

            Properties props = new Properties();
            props.setProperty(Reference.PROP_TIME_CREATED, now.format(DateTimeFormatter.ISO_DATE_TIME));
            props.setProperty(ReferenceFactory.PROP_TYPE, ReferenceFactory.Type.DOCUMENT.getName());
            props.setProperty(Reference.PROP_APP_ID, Utils.getAppID());   
            props.setProperty(VisibilityProvider.PROP_VISIBILITY_ID, visibilty.getVisibilityID());  
            
            props.setProperty(Reference.PROP_FILE_NAME, fileName); 
            props.setProperty(Reference.PROP_FILE_EXT, fileExt);
            props.setProperty(Reference.PROP_FILE_PATH, filePath);             
            if(number != null)
            {
                props.setProperty(Document.PROP_DOCUMENT_NUMBER, number);
            }
            props.setProperty(Document.PROP_TITLE, title);
            props.setProperty(Document.PROP_DOCUMENT_TYPE, type.toString());
            if(organization != null)
            {
                props.setProperty(Document.PROP_ORGANIZATION, organization);                
            }
            if(releaseDate != null)
            {
                props.setProperty(Document.PROP_RELEASE_DATE, releaseDate.format(DateTimeFormatter.ISO_DATE));                
            }
            if(language != null)
            {
                props.setProperty(Document.PROP_LANGUAGE, language);                   
            }

            if(tags != null)
            {
                StringJoiner joiner = new StringJoiner(",");
                for(String tag : tags)
                {
                    joiner.add(tag);
                }
                props.setProperty(TagsProvider.PROP_TAGS, joiner.toString());
            }  
            
            if(!domains.isEmpty())
            {
                DomainsGraphProvider domainsProvider = provider.getProvider().getLookup().lookup(DomainsGraphProvider.class);
                if(domainsProvider != null)
                {
                    StringJoiner joiner = new StringJoiner(",");
                    for(Domain domain : domains)
                    {
                        joiner.add(domainsProvider.getTreeID(domain));
                    }
                    props.setProperty(DomainsProvider.PROP_DOMAINS, joiner.toString());                    
                }
            }             
            
            if(!topics.isEmpty())
            {
                TopicsGraphProvider knowledgeGraphProvider = provider.getProvider().getLookup().lookup(TopicsGraphProvider.class);
                if(knowledgeGraphProvider != null)
                {
                    StringJoiner joiner = new StringJoiner(",");
                    for(Topic topic : topics)
                    {
                        joiner.add(knowledgeGraphProvider.getTreeID(topic));
                    }
                    props.setProperty(TopicsProvider.PROP_TOPICS, joiner.toString());                    
                }
            } 
            
            if(!goals.isEmpty())
            {
                GoalsGraphProvider goalsGraphProvider = provider.getProvider().getLookup().lookup(GoalsGraphProvider.class);
                if(goalsGraphProvider != null)
                {
                    StringJoiner joiner = new StringJoiner(",");
                    for(Goal goal : goals)
                    {
                        joiner.add(goal.getGoalID());
                    }
                    props.setProperty(GoalsProvider.PROP_GOALS, joiner.toString());                    
                }
            } 
            
            String filename = FileUtils.getFileName(provider.getRootFolder(), PropertiesProvider.EXTENSION);
            props.setProperty(FileNameProvider.PROP_FILE_NAME, filename);  

            Reference reference = provider.getFactory().getReference(props);
            try
            {
                FileObject file = provider.createData(reference, fileType); 
                OutputStream os = provider.getRootFolder().createAndOpen(reference.getSourceID() + "." + PropertiesProvider.EXTENSION);  
                provider.getFactory().save(reference, os, "New Document refernce created by Wizard");
                os.close();  

                StatusDisplayer.getDefault().setStatusText("Document reference saved with title: " + title); 

                NotifyDescriptor d = new NotifyDescriptor.Confirmation("Do you want to open document in editor?", title, NotifyDescriptor.YES_NO_OPTION);
                if(DialogDisplayer.getDefault().notify(d) == NotifyDescriptor.YES_OPTION)
                {
                    try
                    {
                        DataObject data = DataObject.find(file);
                        OpenCookie open = data.getCookie(OpenCookie.class);
                        open.open();                            
                    }
                    catch(DataObjectNotFoundException e)
                    {
                        LOG.warning(e.getMessage());
                    }
                }                                            
            }                      
            catch(IOException e)
            {
                LOG.warning(e.getMessage());
            } 
            catch(PropertyVetoException e)
            {
                LOG.warning(e.getMessage());
            }              
        }        
    }    
}
