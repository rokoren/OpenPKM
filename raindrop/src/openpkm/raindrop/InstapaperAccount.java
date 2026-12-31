/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.raindrop;

import java.util.Collection;
import java.util.Comparator;
import java.util.prefs.Preferences;
import openpkm.base.InstapaperFolder;
import org.openide.util.NbPreferences;

/**
 *
 * @author Rok Koren
 */
public interface InstapaperAccount 
{
    Preferences PREFERENCES = NbPreferences.forModule(InstapaperAccount.class);  

    String PROP_ACCOUNT_ID   = "account.id"; 
    String PROP_USERNAME     = "account.username"; 
    String PROP_ACCESS_TOKEN = "account.access.token";  
    String PROP_PREMIUM      = "account.premium";       
    
    int getAccountID();
    String getUsername();
    void setUsername(String username);
    boolean isPremium();
    void setPremium(boolean premium);
    String getAccessToken();
    void setAccessToken(String accessToken);
    Collection<InstapaperFolder> getFolders();
    InstapaperFolder getFolder(int folderID);      
    Preferences getPreferences();
    
    public static Comparator<InstapaperAccount> usernameComparator() 
    {
        return new Comparator<InstapaperAccount>() 
        {
            @Override
            public int compare(InstapaperAccount account1, InstapaperAccount account2) 
            {
                return account1.getUsername().compareTo(account2.getUsername());
            }
        };
    }     
}
