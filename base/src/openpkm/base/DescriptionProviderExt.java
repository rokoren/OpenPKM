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
public interface DescriptionProviderExt extends DescriptionProvider
{   
    void setDescription(String description);   
    void addDescriptionListener(PropertyChangeListener listener);
    void removeDescriptionListener(PropertyChangeListener listener);      
}
