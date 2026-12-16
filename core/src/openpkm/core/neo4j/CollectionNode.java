/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package openpkm.core.neo4j;

import java.awt.Component;
import java.awt.EventQueue;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.logging.Logger;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.JComponent;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import openpkm.base.ChangeSupportProvider;
import openpkm.base.CollectionsGraphProvider;
import openpkm.base.GtdCollection;
import openpkm.base.VisibilityProvider;
import org.netbeans.api.project.Project;
import org.openide.DialogDisplayer;
import org.openide.WizardDescriptor;
import org.openide.nodes.AbstractNode;
import org.openide.nodes.Children;
import org.openide.nodes.Node;
import org.openide.util.lookup.Lookups;

/**
 *
 * @author Rok Koren
 */
public class CollectionNode extends AbstractNode
{
    private static final Logger LOG = Logger.getLogger(CollectionNode.class.getName());      
    
    private final CollectionsGraphProvider provider;
    private final GtdCollection collection;

    public CollectionNode(Project project, CollectionsGraphProvider provider, GtdCollection collection) 
    {
        super(new CollectionChildren(project, provider, collection), Lookups.fixed(project, collection));
        setName(collection.getCollectionID());
        setDisplayName(collection.getName());
        this.provider = provider;
        this.collection = collection;
    }  
    
    @Override
    public Action[] getActions(boolean context) 
    {
        return new Action[]
        {
            new SelectCollection(provider, collection),
            new AddCollection(provider, collection),
            new AddCollectionTrello(provider, collection)
        };
    }  
    
    @Override
    public Action getPreferredAction()
    {
        return new SelectTopic(provider, topic);
    }    
    
    private Image getIcon(boolean opened) 
    {
        RaindropCollectionProvider raindrop = provider.getProvider().getLookup().lookup(RaindropCollectionProvider.class);
        if(raindrop != null)
        {
            try
            {
                RaindropCollection collection = raindrop.getRaindropAccount().getCollection(Integer.parseInt(topic.getTopicID()));  
                if(collection != null)
                {
                    BufferedImage image = collection.getImage();
                    if(image != null)
                    {
                        return Utils.resizeImage(image, 16, 16);
                    }                    
                }
            }
            catch(NumberFormatException e)
            {
                LOG.fine(e.getMessage());
            }             
            catch(IOException e)
            {
                LOG.warning(e.getMessage());
            }            
        }
        return Utils.getTreeFolderIcon(opened);
    }

    @Override
    public Image getIcon(int type) 
    {
        return getIcon(false);
    }

    @Override
    public Image getOpenedIcon(int type) 
    {
        return getIcon(true);
    }    
    
    static final class CollectionChildren extends Children.Keys<GtdCollection> implements ChangeListener 
    {
        private final Project project;
        private final CollectionsGraphProvider collectionProvider;
        private final GtdCollection collection;        

        public CollectionChildren(Project project, CollectionsGraphProvider collectionProvider, GtdCollection collection)
        {
            this.project = project;
            this.collectionProvider = collectionProvider;
            this.collection = collection;
            
            if(collectionProvider instanceof ChangeSupportProvider provider)
            {
                provider.addChangeListener(this);                    
            } 
        }  

        @Override
        protected void addNotify() 
        {
            updateKeys();                             
        }

        private void updateKeys() 
        {
            EventQueue.invokeLater(new Runnable() 
            {
                @Override
                public void run()
                {                                                
                    SortedSet<GtdCollection> collections = new TreeSet<GtdCollection>(GtdCollection.nameComparator());
                    collections.addAll(collectionProvider.getChildrenCollections(collection.getCollectionID()));           
                    setKeys(collections);                   
                }
            });
        }        

        @Override
        protected void removeNotify() 
        {
            if(collectionProvider instanceof ChangeSupportProvider provider)
            {
                provider.removeChangeListener(this);                    
            }  
            
            setKeys(Collections.<GtdCollection>emptySet());
        }

        @Override
        protected Node[] createNodes(GtdCollection collection) 
        {
            return new Node[] {new CollectionNode(project, collectionProvider, collection)};
        }

        @Override
        public void stateChanged(ChangeEvent ev) 
        {
            updateKeys();
        }            
    }  

    private static final class SelectCollection extends AbstractAction
    {
        private final CollectionsGraphProvider provider;      
        private final GtdCollection collection;   

        public SelectCollection(CollectionsGraphProvider provider, GtdCollection collection) 
        {
            super("Select Collection");
            this.provider = provider;
            this.collection = collection;
            setEnabled(!provider.getSelectedCollections().contains(collection));
        }

        @Override
        public void actionPerformed(ActionEvent evt) 
        {            
            provider.selectCollection(collection);
        }
    }     
    
    private static final class AddCollection extends AbstractAction
    {
        private final CollectionsGraphProvider provider;      
        private final GtdCollection collection;   

        public AddCollection(CollectionsGraphProvider provider, GtdCollection collection) 
        {
            super("Add Collection");
            this.provider = provider;
            this.collection = collection;
        }

        @Override
        public void actionPerformed(ActionEvent evt) 
        {            
            List<WizardDescriptor.Panel<WizardDescriptor>> panels = new ArrayList<WizardDescriptor.Panel<WizardDescriptor>>();
            panels.add(new TopicWizardPanel1());
            panels.add(new AccessibilityWizardPanel2());
            String[] steps = new String[panels.size()];
            for (int i = 0; i < panels.size(); i++) {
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
            wiz.setTitle("Add Collection");        
            if (DialogDisplayer.getDefault().notify(wiz) == WizardDescriptor.FINISH_OPTION) 
            {
                String name = (String) wiz.getProperty("name");
                String tag = (String) wiz.getProperty("tag");
                VisibilityProvider.Modifier visibilityModifier = (VisibilityProvider.Modifier) wiz.getProperty(VisibilityProvider.PROP_VISIBILITY_MODIFIER);
                provider.addChildrenCollection(collection.getCollectionID(), name, tag, visibilityModifier);
            }
        }
    } 
    
    private static final class AddCollectionTrello extends AbstractAction
    {
        private final CollectionsGraphProvider provider;      
        private final GtdCollection collection; 
        
        private List<RaindropChildrenCollection> collections;        

        public AddCollectionTrello(CollectionsGraphProvider provider, GtdCollection collection) 
        {
            super("Add Topic from Raindrop");
            this.provider = provider;
            this.collection = collection;
            RaindropCollectionProvider raindrop = provider.getProvider().getLookup().lookup(RaindropCollectionProvider.class);
            if(raindrop != null)
            {
                try
                {
                    RaindropCollection collection = raindrop.getRaindropAccount().getCollection(Integer.parseInt(topic.getTopicID())); 
                    if(collection != null)
                    {
                        collections = raindrop.getRaindropAccount().getChildrenCollections(collection.getCollectionID());                        
                    }
                }
                catch(NumberFormatException e)
                {
                    LOG.fine(e.getMessage());
                }
                catch(IOException e)
                {
                    LOG.warning(e.getMessage());
                }                  
            }          
            setEnabled(collections != null && !collections.isEmpty());            
        }

        @Override
        public void actionPerformed(ActionEvent evt) 
        {            
            List<WizardDescriptor.Panel<WizardDescriptor>> panels = new ArrayList<WizardDescriptor.Panel<WizardDescriptor>>();
            panels.add(new TopicRaindropWizardPanel1(collections));
            panels.add(new AccessibilityWizardPanel2());
            String[] steps = new String[panels.size()];
            for (int i = 0; i < panels.size(); i++) {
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
            wiz.setTitle("Add Topic from Raindrop");        
            if (DialogDisplayer.getDefault().notify(wiz) == WizardDescriptor.FINISH_OPTION) 
            {
                RaindropCollection collection = (RaindropCollection) wiz.getProperty("collection");
                String tag = (String) wiz.getProperty("tag");
                VisibilityProvider.Modifier visibilityModifier = (VisibilityProvider.Modifier) wiz.getProperty(VisibilityProvider.PROP_VISIBILITY_MODIFIER);
                provider.addChildrenTopic(topic.getTopicID(), collection.getCollectionID() + "", collection.getTitle(), tag, visibilityModifier);
            }
        }
    }     
}
