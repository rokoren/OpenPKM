/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package openpkm.core.neo4j;

import java.awt.Component;
import java.awt.EventQueue;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.io.IOException;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.SortedSet;
import java.util.StringJoiner;
import java.util.TreeSet;
import java.util.logging.Logger;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.JComponent;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import openpkm.base.ChangeSupportProvider;
import openpkm.base.CollectionsGraphProvider;
import openpkm.base.Domain;
import openpkm.base.DomainsGraphProvider;
import openpkm.base.GtdCollection;
import openpkm.base.Topic;
import openpkm.core.raindrop.TopicRaindropWizardPanel1;
import openpkm.raindrop.RaindropChildrenCollection;
import openpkm.raindrop.RaindropCollection;
import openpkm.raindrop.RaindropCollectionProvider;
import org.netbeans.api.annotations.common.StaticResource;
import org.netbeans.api.project.Project;
import org.netbeans.spi.project.ui.support.NodeFactory;
import org.netbeans.spi.project.ui.support.NodeFactorySupport;
import org.netbeans.spi.project.ui.support.NodeList;
import org.openide.DialogDisplayer;
import org.openide.WizardDescriptor;
import org.openide.nodes.AbstractNode;
import org.openide.nodes.Children;
import org.openide.nodes.Node;
import org.openide.util.ImageUtilities;
import org.openide.util.lookup.Lookups;
import openpkm.base.TopicsGraphProvider;
import openpkm.core.raindrop.DomainRaindropWizardPanel1;
import openpkm.core.trello.CollectionTrelloWizardPanel1;
import openpkm.javafx.CalendarProvider;
import openpkm.trello.TrelloList;

/**
 *
 * @author Rok Koren
 */
@NodeFactory.Registration(projectType="openpkm-project", position=100)
public class GraphNodeFactory implements NodeFactory
{
    @StaticResource()
    public static final String ICON = "openpkm/core/resources/tree_list.png";     
    
    private static final Logger LOG = Logger.getLogger(GraphNodeFactory.class.getName());

    @Override
    public NodeList createNodes(Project project)
    {
        assert project != null; 
        
        List<AbstractNode> list = new ArrayList();

        DomainsGraphProvider domainsProvider = project.getLookup().lookup(DomainsGraphProvider.class);
        if(domainsProvider != null)
        {
            list.add(new DomainsNode(project, domainsProvider));
        }          
        
        TopicsGraphProvider topicsProvider = project.getLookup().lookup(TopicsGraphProvider.class);
        if(topicsProvider != null)
        {
            list.add(new TopicsNode(project, topicsProvider));
        }   
        
        CollectionsGraphProvider collectionsProvider = project.getLookup().lookup(CollectionsGraphProvider.class);
        if(collectionsProvider != null)
        {
            list.add(new CollectionsNode(project, collectionsProvider));
        }         

        AbstractNode[] nodes = new AbstractNode[list.size()];
        list.toArray(nodes);        
        
        if(list.isEmpty())
        {
            return NodeFactorySupport.fixedNodeList();                                   
        }                     
        return NodeFactorySupport.fixedNodeList(nodes); 
    }   

    static final class DomainsNode extends AbstractNode implements ChangeListener 
    {        
        private final DomainsGraphProvider domainsProvider;

        DomainsNode(Project project, DomainsGraphProvider domainsProvider)
        {
            super(new DomainsChildren(project, domainsProvider), Lookups.fixed(project));
            this.domainsProvider = domainsProvider;
            setName("domains"); // NOI18N
            
            if(domainsProvider instanceof ChangeSupportProvider provider)
            {
                provider.addChangeListener(this);                    
            }             
        } 
        
        private String getDomainsName(Collection<Domain> domains)
        {
            if(!domains.isEmpty())
            {
                StringJoiner joiner = new StringJoiner(", ");
                Iterator<Domain> iterator = domains.iterator();
                while(iterator.hasNext())
                {
                    joiner.add(iterator.next().getName());
                } 

                LOG.info("Domains: " + joiner.toString());

                return joiner.toString();                
            }
            return null;
        }        

        @Override
        public Action[] getActions(boolean context) 
        {
            return new Action[]
            {
                new AddNode(domainsProvider),
                new AddNodeRaindrop(domainsProvider),
                new ClearSelectedNodes(domainsProvider)
            };
        }
        
        @Override
        public String getDisplayName() 
        {
            String domainsName = getDomainsName(domainsProvider.getSelectedDomains());
            if(domainsName != null)
            {
                return "Domains [" + domainsName + "]";      
            }
            return "Domains";
        }         

        private Image getIcon(boolean opened) 
        {
            return ImageUtilities.loadImage(ICON);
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

        @Override
        public void stateChanged(ChangeEvent e) 
        {
            fireIconChange();
        }

        static final class DomainsChildren extends Children.Keys<Domain> implements ChangeListener 
        {
            private final Project project;
            private final DomainsGraphProvider domainsProvider;

            public DomainsChildren(Project project, DomainsGraphProvider domainsProvider)
            {
                this.project = project;
                this.domainsProvider = domainsProvider;
                
                if(domainsProvider instanceof ChangeSupportProvider provider)
                {
                    provider.addChangeListener(this);                    
                }                 
            }  
                        
            protected @Override void addNotify() 
            {
                updateKeys();                             
            }

            private void updateKeys() 
            {
                EventQueue.invokeLater(new Runnable() 
                {
                    public void run()
                    {                                                
                        SortedSet<Domain> domains = new TreeSet<Domain>(Domain.nameComparator());
                        domains.addAll(domainsProvider.getRootDomains());           
                        setKeys(domains);                   
                    }
                });
            }        

            @Override
            protected void removeNotify() 
            {
                if(domainsProvider instanceof ChangeSupportProvider provider)
                {
                    provider.removeChangeListener(this);                    
                }                  
                                             
                setKeys(Collections.<Domain>emptySet());
            }

            @Override
            protected Node[] createNodes(Domain domain) 
            {
                return new Node[] {new DomainNode(project, domainsProvider, domain)};
            }

            @Override
            public void stateChanged(ChangeEvent ev) 
            {
                updateKeys();
            }            
        }  
        
        private static final class AddNode extends AbstractAction
        {
            private final DomainsGraphProvider provider;            
            
            public AddNode(DomainsGraphProvider provider) 
            {
                super("Add Root Domain");
                this.provider = provider;
            }

            @Override
            public void actionPerformed(ActionEvent evt) 
            {
                List<WizardDescriptor.Panel<WizardDescriptor>> panels = new ArrayList<WizardDescriptor.Panel<WizardDescriptor>>();
                panels.add(new GraphWizardPanel1());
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
                wiz.setTitle("Add Root Domain");        
                if (DialogDisplayer.getDefault().notify(wiz) == WizardDescriptor.FINISH_OPTION) 
                {
                    String name = (String) wiz.getProperty(GraphWizardPanel1.PROP_NAME);
                    String tag = (String) wiz.getProperty(GraphWizardPanel1.PROP_TAG);
                    provider.addRootDomain(name, tag);
                }
            }
        }  
        
        private static final class AddNodeRaindrop extends AbstractAction
        {
            private final DomainsGraphProvider provider; 
            
            private List<RaindropChildrenCollection> collections;             
            
            public AddNodeRaindrop(DomainsGraphProvider provider) 
            {
                super("Add Root Domain from Raindrop");
                this.provider = provider;
                RaindropCollectionProvider raindrop = provider.getProvider().getLookup().lookup(RaindropCollectionProvider.class);
                if(raindrop != null)
                {
                    try
                    {
                        collections = raindrop.getRaindropAccount().getChildrenCollections(raindrop.getRaindropCollection().getCollectionID());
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
                panels.add(new DomainRaindropWizardPanel1(collections));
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
                wiz.setTitle("Add Root Domain from Raindrop");        
                if (DialogDisplayer.getDefault().notify(wiz) == WizardDescriptor.FINISH_OPTION) 
                {
                    String tag = (String) wiz.getProperty("tag");
                    RaindropCollection collection = (RaindropCollection) wiz.getProperty("collection");                    
                    provider.addRootDomain(collection.getCollectionID() + "", collection.getTitle(), tag);
                }
            }
        }          

        private static final class ClearSelectedNodes extends AbstractAction
        {
            private final DomainsGraphProvider provider;            
            
            public ClearSelectedNodes(DomainsGraphProvider provider) 
            {
                super("Clear Selected Domains");
                this.provider = provider;
            }

            @Override
            public void actionPerformed(ActionEvent evt) 
            {
                provider.clearSelectedDomains();
            }
        } 
    }     
    
    static final class TopicsNode extends AbstractNode implements ChangeListener 
    {        
        private final TopicsGraphProvider topicProvider;

        TopicsNode(Project project, TopicsGraphProvider topicProvider)
        {
            super(new TopicsChildren(project, topicProvider), Lookups.fixed(project));
            this.topicProvider = topicProvider;
            setName("topics"); // NOI18N
            
            if(topicProvider instanceof ChangeSupportProvider provider)
            {
                provider.addChangeListener(this);                    
            }             
        } 
        
        private String getTopicsName(Collection<Topic> topics)
        {
            if(!topics.isEmpty())
            {
                StringJoiner joiner = new StringJoiner(", ");
                Iterator<Topic> iterator = topics.iterator();
                while(iterator.hasNext())
                {
                    joiner.add(iterator.next().getName());
                } 

                LOG.info("Topics: " + joiner.toString());

                return joiner.toString();                
            }
            return null;
        }        

        @Override
        public Action[] getActions(boolean context) 
        {
            return new Action[]
            {
                new AddNode(topicProvider),
                new AddNodeRaindrop(topicProvider),
                new ClearSelectedNodes(topicProvider)
            };
        }
        
        @Override
        public String getDisplayName() 
        {
            String topicsName = getTopicsName(topicProvider.getSelectedTopics());
            if(topicsName != null)
            {
                return "Topics [" + topicsName + "]";      
            }
            return "Topics";
        }         

        private Image getIcon(boolean opened) 
        {
            return ImageUtilities.loadImage(ICON);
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

        @Override
        public void stateChanged(ChangeEvent e) 
        {
            fireIconChange();
        }

        static final class TopicsChildren extends Children.Keys<Topic> implements ChangeListener 
        {
            private final Project project;
            private final TopicsGraphProvider topicProvider;

            public TopicsChildren(Project project, TopicsGraphProvider topicProvider)
            {
                this.project = project;
                this.topicProvider = topicProvider;
                
                if(topicProvider instanceof ChangeSupportProvider provider)
                {
                    provider.addChangeListener(this);                    
                }                 
            }  
                        
            protected @Override void addNotify() 
            {
                updateKeys();                             
            }

            private void updateKeys() 
            {
                EventQueue.invokeLater(new Runnable() 
                {
                    public void run()
                    {                                                
                        SortedSet<Topic> topics = new TreeSet<Topic>(Topic.nameComparator());
                        topics.addAll(topicProvider.getRootTopics());           
                        setKeys(topics);                   
                    }
                });
            }        

            @Override
            protected void removeNotify() 
            {
                if(topicProvider instanceof ChangeSupportProvider provider)
                {
                    provider.removeChangeListener(this);                    
                }                  
                                             
                setKeys(Collections.<Topic>emptySet());
            }

            @Override
            protected Node[] createNodes(Topic topic) 
            {
                return new Node[] {new TopicNode(project, topicProvider, topic)};
            }

            @Override
            public void stateChanged(ChangeEvent ev) 
            {
                updateKeys();
            }            
        }  
        
        private static final class AddNode extends AbstractAction
        {
            private final TopicsGraphProvider provider;            
            
            public AddNode(TopicsGraphProvider provider) 
            {
                super("Add Root Topic");
                this.provider = provider;
            }

            @Override
            public void actionPerformed(ActionEvent evt) 
            {
                List<WizardDescriptor.Panel<WizardDescriptor>> panels = new ArrayList<WizardDescriptor.Panel<WizardDescriptor>>();
                panels.add(new GraphWizardPanel1());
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
                wiz.setTitle("Add Root Topic");        
                if (DialogDisplayer.getDefault().notify(wiz) == WizardDescriptor.FINISH_OPTION) 
                {
                    String name = (String) wiz.getProperty(GraphWizardPanel1.PROP_NAME);
                    String tag = (String) wiz.getProperty(GraphWizardPanel1.PROP_TAG);
                    provider.addRootTopic(name, tag);
                }
            }
        }  
        
        private static final class AddNodeRaindrop extends AbstractAction
        {
            private final TopicsGraphProvider provider; 
            
            private List<RaindropChildrenCollection> collections;             
            
            public AddNodeRaindrop(TopicsGraphProvider provider) 
            {
                super("Add Root Topic from Raindrop");
                this.provider = provider;
                RaindropCollectionProvider raindrop = provider.getProvider().getLookup().lookup(RaindropCollectionProvider.class);
                if(raindrop != null)
                {
                    try
                    {
                        collections = raindrop.getRaindropAccount().getChildrenCollections(raindrop.getRaindropCollection().getCollectionID());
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
                wiz.setTitle("Add Root Topic from Raindrop");        
                if (DialogDisplayer.getDefault().notify(wiz) == WizardDescriptor.FINISH_OPTION) 
                {
                    RaindropCollection collection = (RaindropCollection) wiz.getProperty("collection");
                    String tag = (String) wiz.getProperty("tag");
                    provider.addRootTopic(collection.getCollectionID() + "", collection.getTitle(), tag);
                }
            }
        }          

        private static final class ClearSelectedNodes extends AbstractAction
        {
            private final TopicsGraphProvider provider;            
            
            public ClearSelectedNodes(TopicsGraphProvider provider) 
            {
                super("Clear Selected Topics");
                this.provider = provider;
            }

            @Override
            public void actionPerformed(ActionEvent evt) 
            {
                provider.clearSelectedTopics();
            }
        } 
    }          
    
    static final class CollectionsNode extends AbstractNode implements ChangeListener 
    {        
        private final CollectionsGraphProvider collectionProvider;

        CollectionsNode(Project project, CollectionsGraphProvider collectionProvider)
        {
            super(new CollectionsChildren(project, collectionProvider), Lookups.fixed(project));
            this.collectionProvider = collectionProvider;
            setName("collections"); // NOI18N
            
            if(collectionProvider instanceof ChangeSupportProvider provider)
            {
                provider.addChangeListener(this);                    
            }             
        } 
        
        private String getCollectionsName(Collection<GtdCollection> collections)
        {
            if(!collections.isEmpty())
            {
                StringJoiner joiner = new StringJoiner(", ");
                Iterator<GtdCollection> iterator = collections.iterator();
                while(iterator.hasNext())
                {
                    joiner.add(iterator.next().getName());
                } 

                LOG.info("Collections: " + joiner.toString());

                return joiner.toString();                
            }
            return null;
        }        

        @Override
        public Action[] getActions(boolean context) 
        {
            return new Action[]
            {
                new AddNode(collectionProvider),
                new AddNodeTrello(collectionProvider),
                new ClearSelectedNodes(collectionProvider)
            };
        }
        
        @Override
        public String getDisplayName() 
        {
            String collectionsName = getCollectionsName(collectionProvider.getSelectedCollections());
            if(collectionsName != null)
            {
                return "Collections [" + collectionsName + "]";      
            }
            return "Collections";
        }         

        private Image getIcon(boolean opened) 
        {
            return ImageUtilities.loadImage(ICON);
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

        @Override
        public void stateChanged(ChangeEvent e) 
        {
            fireIconChange();
        }

        static final class CollectionsChildren extends Children.Keys<GtdCollection> implements ChangeListener 
        {
            private final Project project;
            private final CollectionsGraphProvider collectionProvider;

            public CollectionsChildren(Project project, CollectionsGraphProvider collectionProvider)
            {
                this.project = project;
                this.collectionProvider = collectionProvider;
                
                if(collectionProvider instanceof ChangeSupportProvider provider)
                {
                    provider.addChangeListener(this);                    
                }                 
            }  
                        
            protected @Override void addNotify() 
            {
                updateKeys();                             
            }

            private void updateKeys() 
            {
                EventQueue.invokeLater(new Runnable() 
                {
                    public void run()
                    {                                                
                        SortedSet<GtdCollection> collections = new TreeSet<GtdCollection>(GtdCollection.nameComparator());
                        collections.addAll(collectionProvider.getRootCollections());           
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
        
        private static final class AddNode extends AbstractAction
        {
            private final CollectionsGraphProvider provider;            
            
            public AddNode(CollectionsGraphProvider provider) 
            {
                super("Add Root Collection");
                this.provider = provider;
            }

            @Override
            public void actionPerformed(ActionEvent evt) 
            {
                List<WizardDescriptor.Panel<WizardDescriptor>> panels = new ArrayList<WizardDescriptor.Panel<WizardDescriptor>>();
                panels.add(new CollectionWizardPanel1());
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
                wiz.setTitle("Add Root Collection");        
                if (DialogDisplayer.getDefault().notify(wiz) == WizardDescriptor.FINISH_OPTION) 
                {
                    String name = (String) wiz.getProperty(CollectionWizardPanel1.PROP_NAME);
                    String tag = (String) wiz.getProperty(CollectionWizardPanel1.PROP_TAG);
                    Boolean calendar = (Boolean) wiz.getProperty(CollectionWizardPanel1.PROP_CALENDAR);
                    if(calendar)
                    {
                        CalendarProvider.CalendarStyle style = (CalendarProvider.CalendarStyle) wiz.getProperty(CollectionWizardPanel1.PROP_STLE);
                        provider.addRootCollection(name, tag, calendar, style.toString());
                    }
                    else
                    {
                        provider.addRootCollection(name, tag, false, null);                        
                    }
                }
            }
        }  
        
        private static final class AddNodeTrello extends AbstractAction
        {
            private final CollectionsGraphProvider provider;                       
            
            public AddNodeTrello(CollectionsGraphProvider provider) 
            {
                super("Add Root Collection from Trello");
                this.provider = provider;
            }

            @Override
            public void actionPerformed(ActionEvent evt) 
            {
                List<WizardDescriptor.Panel<WizardDescriptor>> panels = new ArrayList<WizardDescriptor.Panel<WizardDescriptor>>();
                panels.add(new CollectionTrelloWizardPanel1());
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
                wiz.setTitle("Add Root Collection from Trello");    
                wiz.putProperty("provider", provider.getProvider());
                if (DialogDisplayer.getDefault().notify(wiz) == WizardDescriptor.FINISH_OPTION) 
                {
                    TrelloList trelloList = (TrelloList) wiz.getProperty(CollectionTrelloWizardPanel1.PROP_TRELLO_LIST);
                    String tag = (String) wiz.getProperty(CollectionTrelloWizardPanel1.PROP_TAG);                    
                    Boolean calendar = (Boolean) wiz.getProperty(CollectionWizardPanel1.PROP_CALENDAR);
                    if(calendar)
                    {
                        CalendarProvider.CalendarStyle style = (CalendarProvider.CalendarStyle) wiz.getProperty(CollectionWizardPanel1.PROP_STLE);
                        provider.addRootCollection(trelloList.getListID(), trelloList.getListName(), tag, calendar, style.toString());
                    }
                    else
                    {
                        provider.addRootCollection(trelloList.getListID(), trelloList.getListName(), tag, false, null);                        
                    }                                        
                }
            }
        }          

        private static final class ClearSelectedNodes extends AbstractAction
        {
            private final CollectionsGraphProvider provider;            
            
            public ClearSelectedNodes(CollectionsGraphProvider provider) 
            {
                super("Clear Selected Collections");
                this.provider = provider;
            }

            @Override
            public void actionPerformed(ActionEvent evt) 
            {
                provider.clearSelectedCollections();
            }
        } 
    }      
}
