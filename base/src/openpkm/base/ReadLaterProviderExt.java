/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.base;

/**
 *
 * @author Rok Koren
 */
public interface ReadLaterProviderExt extends ReadLaterProvider
{
    String PROP_READ_LATER = "read.later";
    
    void setReadLater(boolean readLater);
}
