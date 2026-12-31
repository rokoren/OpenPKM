/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package openpkm.core.instapaper;

import java.util.prefs.Preferences;
import openpkm.raindrop.InstapaperAccount;

/**
 *
 * @author Rok Koren
 */
public class InstapaperAccountImpl implements InstapaperAccount
{
    private final int accountID;

    private String username, accessToken;  
    private boolean premium;        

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
