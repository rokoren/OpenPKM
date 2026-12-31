/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package openpkm.core.instapaper;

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
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.JComponent;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import openpkm.base.IconsProvider;
import openpkm.instapaper.InstapaperAccount;
import openpkm.instapaper.InstapaperAccountProvider;
import org.netbeans.api.annotations.common.StaticResource;
import org.netbeans.api.core.ide.ServicesTabNodeRegistration;
import org.openide.DialogDisplayer;
import org.openide.WizardDescriptor;
import org.openide.nodes.AbstractNode;
import org.openide.nodes.Children;
import org.openide.nodes.Node;
import org.openide.util.Lookup;

/**
 *
 * @author Rok Koren
 */
@ServicesTabNodeRegistration(name="instapaper", displayName="Instapaper", iconResource = "openpkm/core/resources/instapaper-16.png")
public class InstapaperServiceNode extends AbstractNode
{
    @StaticResource()
    public static final String BANNER = "openpkm/core/resources/instapaper-64.png";      
    
    public InstapaperServiceNode() 
    {
        super(new InstapaperChildren());
        setName("instapaper");
        setDisplayName("Instapaper");
        setShortDescription("A simple tool for saving web pages to read later");
    } 
    
    private Image getIcon(boolean opened) 
    {
        IconsProvider provider = Lookup.getDefault().lookup(IconsProvider.class);
        return provider.getImage(IconsProvider.ICON.INSTAPAPER);   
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
    public Action[] getActions(boolean context) 
    {
        return new Action[]
        {
            new AddAccount()
        };
    }  
    
    static final class InstapaperChildren extends Children.Keys<InstapaperAccount> implements ChangeListener 
    {        
        @Override        
        protected void addNotify() 
        {
            updateKeys(); 
            InstapaperAccountProvider provider = Lookup.getDefault().lookup(InstapaperAccountProvider.class);
            provider.addListener(this);
        }

        private void updateKeys() 
        {
            InstapaperAccountProvider provider = Lookup.getDefault().lookup(InstapaperAccountProvider.class);
            EventQueue.invokeLater(new Runnable() 
            {
                public void run() 
                {                   
                    SortedSet<InstapaperAccount> accounts = new TreeSet<InstapaperAccount>(InstapaperAccount.usernameComparator());
                    accounts.addAll(provider.getAccounts());           
                    setKeys(accounts);                   
                }
            });
        }        

        protected @Override void removeNotify() 
        { 
            InstapaperAccountProvider provider = Lookup.getDefault().lookup(InstapaperAccountProvider.class);
            provider.removeListener(this);                            
            setKeys(Collections.<InstapaperAccount>emptySet());
        }

        @Override
        protected Node[] createNodes(InstapaperAccount account) 
        {
            return new Node[] {new InstapaperAccountNode(account)};
        }

        @Override
        public void stateChanged(ChangeEvent ev) 
        {
            updateKeys();
        }            
    }      
    
    private static final class AddAccount extends AbstractAction
    {
        public AddAccount() 
        {
            super("Add Account");
        }

        @Override
        public void actionPerformed(ActionEvent evt) 
        {
            List<WizardDescriptor.Panel<WizardDescriptor>> panels = new ArrayList<WizardDescriptor.Panel<WizardDescriptor>>();
            panels.add(new InstapaperWizardPanel1());
            panels.add(new InstapaperWizardPanel2());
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
            wiz.setTitle("Add Instapaper Account");
            //wiz.putProperty("WizardPanel_image", Utils.getWizardImage(ImageUtilities.loadImage(BANNER), 156, 128));            
            if (DialogDisplayer.getDefault().notify(wiz) == WizardDescriptor.FINISH_OPTION) 
            {
                Integer accountID = (Integer) wiz.getProperty(InstapaperAccount.PROP_ACCOUNT_ID);
                String username = (String) wiz.getProperty(InstapaperAccount.PROP_USERNAME);
                Boolean premium = (Boolean) wiz.getProperty(InstapaperAccount.PROP_PREMIUM);
                String accessToken = (String) wiz.getProperty(InstapaperAccount.PROP_ACCESS_TOKEN);
                
                InstapaperAccount account = new InstapaperAccountImpl(accountID);  
                account.setUsername(username);
                account.setPremium(premium);
                account.setAccessToken(accessToken);
                
                InstapaperAccountProvider provider = Lookup.getDefault().lookup(InstapaperAccountProvider.class);
                provider.addAccount(account);
                provider.store(account);                
            }
        }
    }      
}
