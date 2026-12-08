/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package openpkm.core.task;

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
import openpkm.base.FileNameProvider;
import openpkm.base.FileTypeProvider;
import openpkm.base.Goal;
import openpkm.base.GoalsProvider;
import openpkm.base.ModelProvider;
import openpkm.base.PropertiesProvider;
import openpkm.base.TagsProvider;
import openpkm.base.Task;
import openpkm.base.Topic;
import openpkm.base.TopicsGraphProvider;
import openpkm.base.TopicsProvider;
import openpkm.base.VisibilityProvider;
import openpkm.core.neo4j.TopicWizardPanel;
import openpkm.utils.DescriptionWizardPanel;
import openpkm.utils.FileUtils;
import openpkm.utils.GoalWizardPanel;
import openpkm.utils.TagsWizardPanel;
import openpkm.utils.TaskProvider;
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
import org.openide.util.Lookup;
import org.openide.util.NbBundle.Messages;

/**
 *
 * @author Rok Koren
 */
@ActionID(
        category = "OpenPKM/Task",
        id = "openpkm.core.task.TaskAction"
)
@ActionRegistration(
        iconBase = "openpkm/core/resources/date_task.png",
        displayName = "#CTL_TaskAction"
)
@Messages("CTL_TaskAction=Add Task")
public class TaskAction implements ActionListener
{
    private static final Logger LOG = Logger.getLogger(TaskAction.class.getName());     
    
    private final TaskProvider provider;

    public TaskAction(TaskProvider provider) 
    {
        this.provider = provider;
    }
    
    @Override
    public void actionPerformed(ActionEvent evt)
    {
        List<WizardDescriptor.Panel<WizardDescriptor>> panels = new ArrayList<WizardDescriptor.Panel<WizardDescriptor>>();
        panels.add(new TaskWizardPanel());
        panels.add(new DescriptionWizardPanel());
        panels.add(new TagsWizardPanel());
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
        wiz.setTitle("Add Task");  
        //wiz.putProperty("WizardPanel_image", ImageUtilities.loadImage(BANNER, true));                    
        wiz.putProperty("provider", provider.getProvider());
        if (DialogDisplayer.getDefault().notify(wiz) == WizardDescriptor.FINISH_OPTION) 
        { 
            LocalDateTime now = LocalDateTime.now();
            
            ModelProvider modelProvider = Lookup.getDefault().lookup(ModelProvider.class);
            VisibilityProvider.Modifier visibiltyModifier = (VisibilityProvider.Modifier) modelProvider.getVisibiltyModifiers().getSelectedItem();            
            FileTypeProvider fileType = (FileTypeProvider) modelProvider.getFileTypes().getSelectedItem();
            String title = (String) wiz.getProperty(Task.PROP_TITLE);  
            LocalDate startDate = (LocalDate)wiz.getProperty(Task.PROP_START_DATE);  
            LocalDate dueDate = (LocalDate)wiz.getProperty(Task.PROP_DUE_DATE);  
            Task.Priority priority = (Task.Priority)wiz.getProperty(Task.PROP_PRIORITY);  
            String description = (String) wiz.getProperty(DescriptionWizardPanel.PROP_DESCRIPTION);  
                                     
            Set<String> tags = (Set<String>) wiz.getProperty(TagsProvider.PROP_TAGS);
            Set<Topic> topics = (Set<Topic>) wiz.getProperty(TopicsProvider.PROP_TOPICS);
            Set<Goal> goals = (Set<Goal>) wiz.getProperty(GoalsProvider.PROP_GOALS);

            Properties props = new Properties();
            props.setProperty(Task.PROP_TIME_CREATED, now.format(DateTimeFormatter.ISO_DATE_TIME));
            props.setProperty(Task.PROP_APP_ID, Utils.getAppID());          
            props.setProperty(VisibilityProvider.PROP_VISIBILITY_MODIFIER, visibiltyModifier.toString()); 
            
            props.setProperty(Task.PROP_TITLE, title);
            if(startDate != null)
            {
                props.setProperty(Task.PROP_START_DATE, startDate.format(DateTimeFormatter.ISO_DATE));
            }
            if(dueDate != null)
            {
                props.setProperty(Task.PROP_DUE_DATE, dueDate.format(DateTimeFormatter.ISO_DATE));
            }
            if(priority != null)
            {
                props.setProperty(Task.PROP_PRIORITY, priority.toString());
            }            
            if(description != null)
            {
                props.setProperty(Task.PROP_DESCRIPTION, description);                
            }            

            if(!tags.isEmpty())
            {
                StringJoiner joiner = new StringJoiner(",");
                for(String tag : tags)
                {
                    joiner.add(tag);
                }
                props.setProperty(TagsProvider.PROP_TAGS, joiner.toString());
            }                         
            
            if(!topics.isEmpty())
            {
                TopicsGraphProvider topicsProvider = provider.getProvider().getLookup().lookup(TopicsGraphProvider.class);
                if(topicsProvider != null)
                {
                    StringJoiner joiner = new StringJoiner(",");
                    for(Topic topic : topics)
                    {
                        joiner.add(topicsProvider.getTreeID(topic));
                    }
                    props.setProperty(TopicsProvider.PROP_TOPICS, joiner.toString());                    
                }
            }   
            
            if(!goals.isEmpty())
            {
                StringJoiner joiner = new StringJoiner(",");
                for(Goal goal : goals)
                {
                    joiner.add(goal.getGoalID());
                }
                props.setProperty(GoalsProvider.PROP_GOALS, joiner.toString());   
            }             

            String fileName = FileUtils.getFileName(provider.getRootFolder(), PropertiesProvider.EXTENSION);
            props.setProperty(FileNameProvider.PROP_FILE_NAME, fileName);  

            Task task = provider.getFactory().getTask(props);
            try
            {
                FileObject file = provider.createData(task, fileType); 
                OutputStream os = provider.getRootFolder().createAndOpen(task.getSourceID() + "." + PropertiesProvider.EXTENSION);  
                provider.getFactory().save(task, os, "New Task created by Wizard");
                os.close();  

                StatusDisplayer.getDefault().setStatusText("Task saved with title: " + title); 

                NotifyDescriptor d = new NotifyDescriptor.Confirmation("Do you want to open task in editor?", title, NotifyDescriptor.YES_NO_OPTION);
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
