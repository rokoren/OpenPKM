/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package openpkm.core.trello;

import java.awt.Component;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyVetoException;
import java.io.IOException;
import java.io.OutputStream;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.StringJoiner;
import java.util.logging.Logger;
import javax.swing.JComponent;
import openpkm.base.FileTypeProvider;
import openpkm.base.Goal;
import openpkm.base.GoalsProvider;
import openpkm.base.ModelProvider;
import openpkm.base.PropertiesProvider;
import openpkm.base.TagsProvider;
import openpkm.base.Topic;
import openpkm.base.TopicsGraphProvider;
import openpkm.base.TopicsProvider;
import openpkm.base.VisibilityProvider;
import openpkm.core.neo4j.TopicWizardPanel;
import openpkm.trello.TrelloCard;
import openpkm.trello.TrelloCardFactory;
import openpkm.trello.TrelloCardProvider;
import openpkm.trello.TrelloLabel;
import openpkm.trello.TrelloList;
import openpkm.utils.DescriptionWizardPanel;
import openpkm.utils.GoalWizardPanel;
import openpkm.utils.TagsWizardPanel;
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
        id = "openpkm.core.trello.TrelloCardAction"
)
@ActionRegistration(
        iconBase = "openpkm/core/resources/trello-logo-icon.png",
        displayName = "#CTL_TrelloCardAction"
)
@Messages("CTL_TrelloCardAction=Add Trello Card")
public class TrelloCardAction implements ActionListener
{
    private static final Logger LOG = Logger.getLogger(TrelloCardAction.class.getName());     
    
    private final TrelloCardProvider provider;

    public TrelloCardAction(TrelloCardProvider provider) 
    {
        this.provider = provider;
    }
    
    @Override
    public void actionPerformed(ActionEvent evt)
    {
        List<WizardDescriptor.Panel<WizardDescriptor>> panels = new ArrayList<WizardDescriptor.Panel<WizardDescriptor>>();
        panels.add(new TrelloCardWizardPanel());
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
        wiz.setTitle("Add Trello Card");  
        //wiz.putProperty("WizardPanel_image", ImageUtilities.loadImage(BANNER, true));                    
        wiz.putProperty("provider", provider.getProvider());
        if (DialogDisplayer.getDefault().notify(wiz) == WizardDescriptor.FINISH_OPTION) 
        { 
            LocalDateTime now = LocalDateTime.now();
            
            ModelProvider modelProvider = Lookup.getDefault().lookup(ModelProvider.class);
            VisibilityProvider.Modifier visibiltyModifier = (VisibilityProvider.Modifier) modelProvider.getVisibiltyModifiers().getSelectedItem();            
            FileTypeProvider fileType = (FileTypeProvider) modelProvider.getFileTypes().getSelectedItem();
            TrelloList trelloList = (TrelloList) wiz.getProperty(TrelloCardWizardPanel.PROP_TRELLO_LIST);
            String name = (String) wiz.getProperty(TrelloCardFactory.PROP_CARD_NAME);  
            LocalDate startDate = (LocalDate)wiz.getProperty(TrelloCardFactory.PROP_CARD_START_DATE);  
            LocalDate dueDate = (LocalDate)wiz.getProperty(TrelloCardFactory.PROP_CARD_DUE_DATE);  
            TrelloLabel trelloLabel = (TrelloLabel)wiz.getProperty(TrelloCardWizardPanel.PROP_TRELLO_LABEL);  
            String description = (String) wiz.getProperty(DescriptionWizardPanel.PROP_DESCRIPTION);  
                                     
            Set<String> tags = (Set<String>) wiz.getProperty(TagsProvider.PROP_TAGS);
            Set<Topic> topics = (Set<Topic>) wiz.getProperty(TopicsProvider.PROP_TOPICS);
            Set<Goal> goals = (Set<Goal>) wiz.getProperty(GoalsProvider.PROP_GOALS);

            Properties props = provider.createCard(trelloList.getListID(), name, description);
          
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

            TrelloCard card = provider.getFactory().getCard(props);
            try
            {
                FileObject file = provider.createData(card, fileType); 
                OutputStream os = provider.getRootFolder().createAndOpen(card.getSourceID() + "." + PropertiesProvider.EXTENSION);  
                provider.getFactory().save(card, os, "New Trello Card created by Wizard");
                os.close();  

                StatusDisplayer.getDefault().setStatusText("Trello Card saved with name: " + name); 

                NotifyDescriptor d = new NotifyDescriptor.Confirmation("Do you want to open task in editor?", name, NotifyDescriptor.YES_NO_OPTION);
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
