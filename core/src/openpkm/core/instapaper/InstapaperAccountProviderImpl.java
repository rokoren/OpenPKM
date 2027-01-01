/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package openpkm.core.instapaper;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;
import javax.swing.event.ChangeListener;
import openpkm.instapaper.InstapaperAccount;
import openpkm.instapaper.InstapaperAccountProvider;
import org.openide.util.ChangeSupport;
import org.openide.util.lookup.ServiceProvider;

/**
 *
 * @author Rok Koren
 */
@ServiceProvider(service=InstapaperAccountProvider.class)
public class InstapaperAccountProviderImpl implements InstapaperAccountProvider
{
    private static final Logger LOG = Logger.getLogger(InstapaperAccountProvider.class.getName());       
    
    private final Accounts accounts = new Accounts();
    
    @Override
    public void addListener(ChangeListener listener)
    {
        accounts.getChangeSupport().addChangeListener(listener);
    }
    
    @Override
    public void removeListener(ChangeListener listener)
    {
        accounts.getChangeSupport().removeChangeListener(listener);
    }    
    
    @Override
    public void addAccount(InstapaperAccount account) 
    {
        accounts.getAccounts().put(account.getAccountID(), account);
        accounts.getChangeSupport().fireChange();
    }

    @Override
    public void removeAccount(InstapaperAccount account) 
    {
        accounts.getAccounts().remove(account.getUsername());
        accounts.getChangeSupport().fireChange();
    }

    @Override
    public InstapaperAccount getAccount(int accountID) 
    {
        return accounts.getAccounts().get(accountID);
    } 
    
    @Override
    public Collection<InstapaperAccount> getAccounts() 
    {
        return Collections.unmodifiableCollection(accounts.getAccounts().values());
    }

    @Override
    public void store(InstapaperAccount account) 
    {
        // Store the account
        Preferences preferences =  account.getPreferences();                
        preferences.putInt(InstapaperAccount.PROP_ACCOUNT_ID, account.getAccountID());
        preferences.put(InstapaperAccount.PROP_USERNAME, account.getUsername());        
        preferences.putBoolean(InstapaperAccount.PROP_PREMIUM, account.isPremium());
        preferences.put(InstapaperAccount.PROP_ACCESS_TOKEN, account.getAccessToken());
    }
    
    private static final class Accounts
    {
        private Map<Integer, InstapaperAccount> accounts; 
        private ChangeSupport changeSupport;
        
        public synchronized Map<Integer, InstapaperAccount> getAccounts()
        {
            if(accounts == null)
            {
                accounts = new HashMap<>();  
                try
                {
                    load();                    
                }
                catch(BackingStoreException e)
                {
                    LOG.warning(e.getMessage());
                }
            }  
            return accounts;
        }
        
        public ChangeSupport getChangeSupport() 
        {
            if(changeSupport == null)
            {
                changeSupport = new ChangeSupport(this);            
            }
            return changeSupport;
        }        
        
        private void load() throws BackingStoreException
        {
            // Load the accounts list        
            String[] names = InstapaperAccount.PREFERENCES.childrenNames();
            for (String name : names)
            {
                Preferences preferences = InstapaperAccount.PREFERENCES.node(name);
                InstapaperAccount account = getAccount(preferences);
                if(account != null)
                {
                    accounts.put(account.getAccountID(), account);                
                }
            }
        } 
        
        private InstapaperAccount getAccount(Preferences preferences)
        {
            int accountID = preferences.getInt(InstapaperAccount.PROP_ACCOUNT_ID, -1);
            if(accountID != -1)
            {
                InstapaperAccount account = new InstapaperAccountImpl(accountID);
                
                String username = preferences.get(InstapaperAccount.PROP_USERNAME, null);
                String accessToken = preferences.get(InstapaperAccount.PROP_ACCESS_TOKEN, null); 
                boolean premium = preferences.getBoolean(InstapaperAccount.PROP_PREMIUM, false);
                
                account.setUsername(username);
                account.setAccessToken(accessToken);
                account.setPremium(premium);
                return account;            
            }
            return null;
        }                 
    }   
}
