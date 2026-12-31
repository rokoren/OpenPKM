/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package openpkm.core.instapaper;

import java.awt.event.ActionEvent;
import java.util.Collections;
import java.util.logging.Logger;
import java.util.prefs.BackingStoreException;
import javax.swing.AbstractAction;
import javax.swing.Action;
import openpkm.base.InstapaperFolder;
import openpkm.raindrop.InstapaperAccount;
import openpkm.raindrop.InstapaperAccountProvider;
import org.netbeans.api.annotations.common.StaticResource;
import org.openide.DialogDisplayer;
import org.openide.NotifyDescriptor;
import org.openide.nodes.AbstractNode;
import org.openide.nodes.Children;
import org.openide.nodes.Node;
import org.openide.util.Lookup;
import org.openide.util.lookup.Lookups;

/**
 *
 * @author Rok Koren
 */
public class InstapaperAccountNode extends AbstractNode
{
    @StaticResource()
    public static final String ICON = "openpkm/core/resources/account.png"; 
    
    private static final Logger LOG = Logger.getLogger(InstapaperAccountNode.class.getName());      
    
    private final InstapaperAccount account;
    
    public InstapaperAccountNode(InstapaperAccount account) 
    {
        super(new InstapaperAccountChildren(account), Lookups.fixed(account));
        setName(account.getAccountID() + "");
        setDisplayName(account.getUsername());      
        setIconBaseWithExtension(ICON);
        this.account = account;
    }   
    
    @Override
    public Action[] getActions(boolean context) 
    {
        return new Action[]
        {
            new RemoveAccount(account)
        };
    }     
    
    static final class InstapaperAccountChildren extends Children.Keys<InstapaperFolder>
    {  
        private InstapaperAccount account;
        
        public InstapaperAccountChildren(InstapaperAccount account)
        {
            this.account = account;
        }  

        @Override
        protected void addNotify() {
            updateKeys();                             
        }

        private void updateKeys() 
        {
            /*
            EventQueue.invokeLater(new Runnable() 
            {
                @Override
                public void run() 
                { 
                    Collection<RaindropCollection> collections = account.getRootCollections();
                    SortedSet<RaindropCollection> sorted = new TreeSet<RaindropCollection>(RaindropCollection.titleComparator());
                    sorted.addAll(collections);                    
                    setKeys(sorted);                      
                }
            });
            */
        }        

        protected @Override void removeNotify() 
        {                      
            setKeys(Collections.<InstapaperFolder>emptySet());
        }

        @Override
        protected Node[] createNodes(InstapaperFolder folder) 
        {
            return new Node[] {new InstapaperFolderNode(account, folder)};
        }        
    } 
    
    private static final class RemoveAccount extends AbstractAction
    {
        private final InstapaperAccount account;

        public RemoveAccount(InstapaperAccount account) 
        {
            super("Remove Account");
            this.account = account;
        }

        @Override
        public void actionPerformed(ActionEvent evt) 
        {
            NotifyDescriptor d = new NotifyDescriptor(
                    "Do you want to remove account?", // message
                    account.getUsername(), // title
                    NotifyDescriptor.YES_NO_OPTION, // option type
                    NotifyDescriptor.QUESTION_MESSAGE, // message type
                    null, // custom buttons (as Object[])
                    null); // default value
            if(DialogDisplayer.getDefault().notify(d) == NotifyDescriptor.YES_OPTION)
            {
                try
                {
                    account.getPreferences().removeNode(); 
                    account.getPreferences().flush();
                    InstapaperAccountProvider provider = Lookup.getDefault().lookup(InstapaperAccountProvider.class);
                    provider.removeAccount(account);
                }
                catch(BackingStoreException e)
                {
                    LOG.warning(e.getMessage());
                }
            }
        }
    }     
}
