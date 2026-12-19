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
import java.util.Collection;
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
import openpkm.base.IconsProvider;
import openpkm.base.ModelProvider;
import openpkm.base.VisibilityProvider;
import openpkm.core.trello.CollectionTrelloWizardPanel1;
import openpkm.trello.TrelloBoard;
import openpkm.trello.TrelloBoardProvider;
import openpkm.trello.TrelloList;
import openpkm.utils.Utils;
import org.netbeans.api.project.Project;
import org.openide.DialogDisplayer;
import org.openide.WizardDescriptor;
import org.openide.nodes.AbstractNode;
import org.openide.nodes.Children;
import org.openide.nodes.Node;
import org.openide.util.Lookup;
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
            //new AddCollectionTrello(provider, collection)
        };
    }  
    
    @Override
    public Action getPreferredAction()
    {
        return new SelectCollection(provider, collection);
    }    
    
    private Image getIcon(boolean opened) 
    {
        TrelloBoardProvider trelloProvider = provider.getProvider().getLookup().lookup(TrelloBoardProvider.class);
        if(trelloProvider != null)
        {
            TrelloBoard board = trelloProvider.getTrelloBoard();
            if(board != null)
            {
                TrelloList list = board.getList(collection.getCollectionID());
                if(list != null)
                {
                    IconsProvider icons = Lookup.getDefault().lookup(IconsProvider.class);
                    return icons.getImage(IconsProvider.ICON.TRELLO);
                }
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
            panels.add(new GraphWizardPanel1());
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
                ModelProvider modelProvider = Lookup.getDefault().lookup(ModelProvider.class);
                VisibilityProvider.Modifier visibilty = (VisibilityProvider.Modifier) modelProvider.getVisibiltyModifiers().getSelectedItem();                    
                String name = (String) wiz.getProperty(GraphWizardPanel1.PROP_NAME);
                String tag = (String) wiz.getProperty(GraphWizardPanel1.PROP_TAG);
                provider.addChildrenCollection(collection.getCollectionID(), name, tag, visibilty);
            }
        }
    } 
    
    private static final class AddCollectionTrello extends AbstractAction
    {
        private final CollectionsGraphProvider provider;      
        private final GtdCollection collection; 
        
        private Collection<TrelloList> lists;        

        public AddCollectionTrello(CollectionsGraphProvider provider, GtdCollection collection) 
        {
            super("Add Collection from Trello");
            this.provider = provider;
            this.collection = collection;
            TrelloBoardProvider trelloProvider = provider.getProvider().getLookup().lookup(TrelloBoardProvider.class);
            if(trelloProvider != null)
            {
                TrelloBoard board = trelloProvider.getTrelloBoard();
                if(board != null)
                {
                    lists = board.getLists();
                }                
            }          
            setEnabled(lists != null && !lists.isEmpty());            
        }

        @Override
        public void actionPerformed(ActionEvent evt) 
        {            
            List<WizardDescriptor.Panel<WizardDescriptor>> panels = new ArrayList<WizardDescriptor.Panel<WizardDescriptor>>();
            panels.add(new CollectionTrelloWizardPanel1());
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
            wiz.setTitle("Add Collection from Trello");  
            wiz.putProperty("provider", provider.getProvider());
            if (DialogDisplayer.getDefault().notify(wiz) == WizardDescriptor.FINISH_OPTION) 
            {
                ModelProvider modelProvider = Lookup.getDefault().lookup(ModelProvider.class);
                VisibilityProvider.Modifier visibilty = (VisibilityProvider.Modifier) modelProvider.getVisibiltyModifiers().getSelectedItem();                   
                TrelloList trelloList = (TrelloList) wiz.getProperty(CollectionTrelloWizardPanel1.PROP_TRELLO_LIST);
                String tag = (String) wiz.getProperty(CollectionTrelloWizardPanel1.PROP_TAG);
                provider.addChildrenCollection(collection.getCollectionID(), trelloList.getListID() + "", trelloList.getListName(), tag, visibilty);
            }
        }
    }     
}
