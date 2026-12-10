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
import openpkm.base.Book;
import openpkm.base.Domain;
import openpkm.base.DomainsGraphProvider;
import openpkm.base.DomainsProvider;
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
import openpkm.utils.BookWizardPanel;
import openpkm.utils.DescriptionWizardPanel;
import openpkm.utils.DomainWizardPanel;
import openpkm.utils.GoalWizardPanel;
import openpkm.utils.TagsWizardPanel;
import org.openide.util.Lookup;

/**
 *
 * @author Rok Koren
 */
@ActionID(
        category = "OpenPKM/Book",
        id = "openpkm.core.reference.BookAction"
)
@ActionRegistration(
        iconBase = "openpkm/reference/resources/link.png",
        displayName = "#CTL_BookAction"
)
@Messages("CTL_BookAction=Add Reference")
public class BookAction implements ActionListener
{
    private static final Logger LOG = Logger.getLogger(BookAction.class.getName());     
    
    private final ReferenceProvider provider;

    public BookAction(ReferenceProvider provider)
    {
        this.provider = provider;
    }
    
    @Override
    public void actionPerformed(ActionEvent evt)
    {
        List<WizardDescriptor.Panel<WizardDescriptor>> panels = new ArrayList<WizardDescriptor.Panel<WizardDescriptor>>();
        panels.add(new FileWizardPanel1(AbstractFilesProvider.BOOKS));        
        panels.add(new BookWizardPanel());
        panels.add(new DescriptionWizardPanel());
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
        wiz.setTitle("Add Reference");  
        //wiz.putProperty("WizardPanel_image", ImageUtilities.loadImage(BANNER, true));                    
        wiz.putProperty("provider", provider.getProvider());
        if (DialogDisplayer.getDefault().notify(wiz) == WizardDescriptor.FINISH_OPTION) 
        { 
            LocalDateTime now = LocalDateTime.now();
            
            ModelProvider modelProvider = Lookup.getDefault().lookup(ModelProvider.class);
            VisibilityProvider.Modifier visibiltyModifier = (VisibilityProvider.Modifier) modelProvider.getVisibiltyModifiers().getSelectedItem();            
            FileTypeProvider fileType = (FileTypeProvider) modelProvider.getFileTypes().getSelectedItem();
            String fileName = (String)wiz.getProperty(Reference.PROP_FILE_NAME);
            String fileExt = (String)wiz.getProperty(Reference.PROP_FILE_EXT);
            String filePath = (String)wiz.getProperty(Reference.PROP_FILE_PATH);            
            String isbn = (String)wiz.getProperty(Book.PROP_ISBN);  
            String title = (String) wiz.getProperty(Book.PROP_TITLE);  
            String subtitle = (String)wiz.getProperty(Book.PROP_SUBTITLE);
            String authors = (String)wiz.getProperty(Book.PROP_AUTHORS);
            String language = (String)wiz.getProperty(Book.PROP_LANGUAGE); 
            
            String publisher = (String)wiz.getProperty(Book.PROP_PUBLISHER);
            LocalDate publishDate = (LocalDate)wiz.getProperty(Book.PROP_PUBLISH_DATE);            
            
            String description = (String)wiz.getProperty(DescriptionWizardPanel.PROP_DESCRIPTION);  
            
            Set<String> tags = (Set<String>) wiz.getProperty(TagsProvider.PROP_TAGS);
            Set<Domain> domains = (Set<Domain>) wiz.getProperty(DomainsProvider.PROP_DOMAINS);
            Set<Topic> topics = (Set<Topic>) wiz.getProperty(TopicsProvider.PROP_TOPICS);
            Set<Goal> goals = (Set<Goal>) wiz.getProperty(GoalsProvider.PROP_GOALS);

            Properties props = new Properties();
            props.setProperty(Reference.PROP_TIME_CREATED, now.format(DateTimeFormatter.ISO_DATE_TIME));
            props.setProperty(ReferenceFactory.PROP_TYPE, ReferenceFactory.Type.BOOK.getName());
            props.setProperty(Reference.PROP_APP_ID, Utils.getAppID());                       
            props.setProperty(VisibilityProvider.PROP_VISIBILITY_MODIFIER, visibiltyModifier.toString()); 
            
            props.setProperty(Reference.PROP_FILE_NAME, fileName); 
            props.setProperty(Reference.PROP_FILE_EXT, fileExt);
            props.setProperty(Reference.PROP_FILE_PATH, filePath);             
            props.setProperty(Book.PROP_ISBN, isbn); 
            props.setProperty(Book.PROP_TITLE, title);
            if(subtitle != null)
            {
                props.setProperty(Book.PROP_SUBTITLE, subtitle);    
            }
            if(authors != null)
            {
                props.setProperty(Book.PROP_AUTHORS, authors);                
            }
            if(language != null)
            {
                props.setProperty(Book.PROP_LANGUAGE, language);                                       
            }
            if(publisher != null)
            {
                props.setProperty(Book.PROP_PUBLISHER, publisher);
            }            
            if(publishDate != null)
            {
                props.setProperty(Book.PROP_PUBLISH_DATE, publishDate.format(DateTimeFormatter.ISO_DATE));                
            }
            props.setProperty(Book.PROP_LANGUAGE, language);
                  
            if(description != null)
            {
                props.setProperty(Book.PROP_DESCRIPTION, description);                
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

            FileObject root = provider.getRootFolder();
            if(root != null)
            {
                Reference reference = provider.getFactory().getReference(props);
                try
                {
                    FileObject file = provider.createData(reference, fileType); 
                    OutputStream os = root.createAndOpen(reference.getSourceID() + "." + PropertiesProvider.EXTENSION);  
                    provider.getFactory().save(reference, os, "New Book Reference created by Wizard");
                    os.close();  

                    StatusDisplayer.getDefault().setStatusText("Book reference saved with title: " + title);    

                    NotifyDescriptor d = new NotifyDescriptor.Confirmation("Do you want to open book in editor?", title, NotifyDescriptor.YES_NO_OPTION);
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
}
