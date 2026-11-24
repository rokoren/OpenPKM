/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package openpkm.core.content;

import java.awt.Component;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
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
import openpkm.base.Content;
import openpkm.base.FileTypeProvider;
import openpkm.base.PropertiesProvider;
import openpkm.base.TagsProvider;
import openpkm.base.Topic;
import openpkm.base.TopicsProvider;
import openpkm.base.VisibilityProvider;
import openpkm.utils.ContentProvider;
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
import openpkm.base.ContentFactory;
import openpkm.base.Domain;
import openpkm.base.DomainsGraphProvider;
import openpkm.base.DomainsProvider;
import openpkm.base.Goal;
import openpkm.base.GoalsGraphProvider;
import openpkm.base.GoalsProvider;
import openpkm.core.neo4j.TopicWizardPanel;
import openpkm.base.TopicsGraphProvider;
import openpkm.utils.AuthorWizardPanel;
import openpkm.utils.DomainWizardPanel;
import openpkm.utils.FileTypeWizardPanel;
import openpkm.utils.GoalWizardPanel;
import openpkm.utils.IsbnWizardPanel;
import openpkm.utils.LanguageWizardPanel;
import openpkm.utils.PublishDateWizardPanel;
import openpkm.utils.PublisherWizardPanel;
import openpkm.utils.SubtitleWizardPanel;
import openpkm.utils.TagsWizardPanel;
import openpkm.utils.TitleWizardPanel;
import openpkm.utils.VisibilityWizardPanel;

/**
 *
 * @author Rok Koren
 */
@ActionID(
        category = "OpenPKM/Book",
        id = "openpkm.core.content.BookAction"
)
@ActionRegistration(
        iconBase = "openpkm/core/resources/book.png",
        displayName = "#CTL_BookAction"
)
@Messages("CTL_BookAction=Add Book")
public class BookAction implements ActionListener
{
    private static final Logger LOG = Logger.getLogger(BookAction.class.getName());     
    
    private final ContentProvider provider;

    public BookAction(ContentProvider provider) 
    {
        this.provider = provider;
    }
    
    @Override
    public void actionPerformed(ActionEvent evt)
    {
        List<WizardDescriptor.Panel<WizardDescriptor>> panels = new ArrayList<WizardDescriptor.Panel<WizardDescriptor>>();
        panels.add(new IsbnWizardPanel());
        panels.add(new TitleWizardPanel());
        panels.add(new SubtitleWizardPanel());
        panels.add(new FileTypeWizardPanel());
        panels.add(new VisibilityWizardPanel());
        panels.add(new AuthorWizardPanel());
        panels.add(new PublisherWizardPanel());
        panels.add(new PublishDateWizardPanel());
        panels.add(new LanguageWizardPanel());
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
        wiz.setTitle("Add Book");  
        //wiz.putProperty("WizardPanel_image", ImageUtilities.loadImage(BANNER, true));                    
        wiz.putProperty("provider", provider.getProvider());
        if (DialogDisplayer.getDefault().notify(wiz) == WizardDescriptor.FINISH_OPTION) 
        { 
            LocalDateTime now = LocalDateTime.now();
            
            FileTypeProvider fileType = (FileTypeProvider) wiz.getProperty(FileTypeProvider.PROP_FILE_TYPE);
            String title = (String) wiz.getProperty(TitleWizardPanel.PROP_TITLE);  
            String author = (String)wiz.getProperty(AuthorWizardPanel.PROP_AUTHOR);
            String language = (String)wiz.getProperty(LanguageWizardPanel.PROP_LANGUAGE);             
            Set<String> tags = (Set<String>) wiz.getProperty(TagsProvider.PROP_TAGS);
            Set<Domain> domains = (Set<Domain>) wiz.getProperty(DomainsProvider.PROP_DOMAINS);
            Set<Topic> topics = (Set<Topic>) wiz.getProperty(TopicsProvider.PROP_TOPICS);
            Set<Goal> goals = (Set<Goal>) wiz.getProperty(GoalsProvider.PROP_GOALS);

            Properties props = new Properties();
            props.setProperty(Content.PROP_TIME_CREATED, now.format(DateTimeFormatter.ISO_DATE_TIME));
            props.setProperty(ContentFactory.PROP_TYPE, ContentFactory.Type.BOOK.getName());
            props.setProperty(Content.PROP_APP_ID, Utils.getAppID());           
            VisibilityProvider.Modifier visibiltyModifier = (VisibilityProvider.Modifier)wiz.getProperty(VisibilityProvider.PROP_VISIBILITY_MODIFIER);
            if(visibiltyModifier != null)
            {
                props.setProperty(VisibilityProvider.PROP_VISIBILITY_MODIFIER, visibiltyModifier.toString());                  
            }          
            props.setProperty(Book.PROP_TITLE, title);
            props.setProperty(Book.PROP_AUTHORS, author);
            props.setProperty(Book.PROP_LANGUAGE, language);  

            String subtitle = (String)wiz.getProperty(SubtitleWizardPanel.PROP_SUBTITLE);
            String authors = (String)wiz.getProperty(AuthorWizardPanel.PROP_AUTHOR);
            String publisher = (String)wiz.getProperty(PublisherWizardPanel.PROP_PUBLISHER);
            LocalDate publishDate = (LocalDate)wiz.getProperty(PublishDateWizardPanel.PROP_PUBLISH_DATE);
            String isbn = (String)wiz.getProperty(IsbnWizardPanel.PROP_ISBN);             
            
            props.setProperty(Book.PROP_SUBTITLE, subtitle);
            props.setProperty(Book.PROP_AUTHORS, authors);
            props.setProperty(Book.PROP_PUBLISHER, publisher);
            if(publishDate != null)
            {
                props.setProperty(Book.PROP_PUBLISH_DATE, publishDate.format(DateTimeFormatter.ISO_DATE));                
            }
            props.setProperty(Book.PROP_LANGUAGE, language);
            props.setProperty(Book.PROP_ISBN, isbn);       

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
                        joiner.add(goalsGraphProvider.getTreeID(goal));
                    }
                    props.setProperty(GoalsProvider.PROP_GOALS, joiner.toString());                    
                }
            }             

            FileObject root = provider.getRootFolder();
            if(root != null)
            {
                Content content = provider.getFactory().getContent(props);
                try
                {
                    FileObject file = provider.createData(content, fileType); 
                    OutputStream os = root.createAndOpen(content.getSourceID() + "." + PropertiesProvider.EXTENSION);  
                    provider.getFactory().save(content, os, "New Book Content created by Wizard");
                    os.close();  

                    StatusDisplayer.getDefault().setStatusText("Book content saved with title: " + title);  
                    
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
            }             
                                           
        }        
    }     
}
