/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.base;

import java.beans.PropertyChangeListener;

/**
 *
 * @author Rok Koren
 */
public interface StateSupport 
{
    String PROP_STATE = "state";  
    
    void addListener(PropertyChangeListener listener);
    void removeListener(PropertyChangeListener listener);
    void markModified(); 
    boolean isModified();
    boolean isDeleted();
    
    public enum State 
    {
        MODIFIED,
        DELETED;    
    }      
}
