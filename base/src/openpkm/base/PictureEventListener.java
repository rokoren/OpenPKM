/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.base;

/**
 *
 * @author Rok Koren
 */
public interface PictureEventListener extends SourceEventListener
{
    DisplayNameProvider DISPLAY_NAME_PROVIDER_PICTURE = new DisplayNameProviderImpl("Pictures");
    IconProvider ICON_PROVIDER_PICTURE = new IconProviderImpl(IconsProvider.ICON.PICTURES);    
    ActionsProvider ACTIONS_PROVIDER_PICTURE = new ActionsProviderImpl("Actions/OpenPKM/Picture");      
}
