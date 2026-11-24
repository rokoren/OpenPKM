/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.base;

import java.beans.PropertyChangeListener;

/**
 *
 * @author rok
 */
public interface LanguageProviderExt extends LanguageProvider
{    
    void setLanguage(String language);
    void addLanguageListener(PropertyChangeListener listener);
    void removeLanguageListener(PropertyChangeListener listener);        
}
