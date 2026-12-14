/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.base;

/**
 *
 * @author Rok Koren
 */
public interface RecycleBinEventListener extends SourceEventListener
{
    DisplayNameProvider DISPLAY_NAME_PROVIDER_RECYCLE_BIN = new DisplayNameProviderImpl("Recycle Bin");
    IconProvider ICON_PROVIDER_RECYCLE_BIN = new IconProviderImpl(IconsProvider.ICON.BIN);    
    ActionsProvider ACTIONS_PROVIDER_RECYCLE_BIN = new ActionsProviderImpl("Actions/OpenPKM/RecycleBin");       
}
