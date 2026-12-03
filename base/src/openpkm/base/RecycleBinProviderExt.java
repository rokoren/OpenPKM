/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.base;

/**
 *
 * @author Rok Koren
 */
public interface RecycleBinProviderExt extends RecycleBinProvider
{
    String PROP_RECYCLE_BIN = "recycle.bin";
    
    void setRecycleBin(boolean recycleBin);
}
