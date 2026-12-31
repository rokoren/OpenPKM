/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.instapaper;

import java.util.Collection;
import javax.swing.event.ChangeListener;

/**
 *
 * @author Rok Koren
 */
public interface InstapaperAccountProvider 
{
    Collection<InstapaperAccount> getAccounts(); 
    InstapaperAccount getAccount(String accountID);
    void addAccount(InstapaperAccount account);
    void removeAccount(InstapaperAccount account);
    void store(InstapaperAccount account);
    void addListener(ChangeListener listener);
    void removeListener(ChangeListener listener);        
}
