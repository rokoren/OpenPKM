/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package openpkm.core.instapaper;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.prefs.Preferences;
import openpkm.instapaper.InstapaperAccount;
import openpkm.instapaper.InstapaperFactory;
import openpkm.instapaper.InstapaperFolder;
import openpkm.instapaper.InstapaperService;
import org.json.JSONArray;
import org.json.JSONObject;
import org.openide.util.Lookup;

/**
 *
 * @author Rok Koren
 */
public class InstapaperAccountImpl implements InstapaperAccount
{
    private final int accountID;

    private String username, accessToken;  
    private boolean premium; 
    
    private Map<Integer, InstapaperFolder> folders;

    public InstapaperAccountImpl(int accountID) 
    {
        this.accountID = accountID;
    } 

    @Override
    public int getAccountID()
    {
        return accountID;
    }

    @Override
    public String getAccessToken()
    {
        return accessToken;
    }

    @Override
    public void setAccessToken(String accessToken)
    {
        this.accessToken = accessToken;
    }

    @Override
    public String getUsername()
    {
        return username;
    }

    @Override
    public void setUsername(String username)
    {
        this.username = username;
    }

    @Override
    public boolean isPremium()
    {
        return premium;

    }

    @Override
    public void setPremium(boolean premium)
    {
        this.premium = premium;
    }
    
    private synchronized Map<Integer, InstapaperFolder> getFoldersById()
    {            
        if(folders == null)
        {
            folders = new HashMap<>();   
            InstapaperService service = Lookup.getDefault().lookup(InstapaperService.class);
            if(service != null)
            {                   
                JSONArray jsons = service.getFolders(accessToken); 
                InstapaperFactory factory = Lookup.getDefault().lookup(InstapaperFactory.class);
                for (int i = 0; i < jsons.length(); i++) 
                {
                    JSONObject json = jsons.getJSONObject(i);
                    InstapaperFolder folder = factory.getFolder(json);
                    folders.put(folder.getFolderID(), folder);
                }                                   
            }           
        }  
        return folders;
    } 
    
    @Override
    public Collection<InstapaperFolder> getFolders()
    {
        return Collections.unmodifiableCollection(getFoldersById().values());
    }
    
    @Override
    public InstapaperFolder getFolder(int folderID)
    {
        return getFoldersById().get(folderID);
    }

    @Override
    public Preferences getPreferences() 
    {
        return PREFERENCES.node(accountID + "");
    }          

    @Override
    public String toString()
    {
        return username;
    }      
}
