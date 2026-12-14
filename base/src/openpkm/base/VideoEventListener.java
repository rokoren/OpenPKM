/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.base;

/**
 *
 * @author Rok Koren
 */
public interface VideoEventListener extends SourceEventListener
{
    DisplayNameProvider DISPLAY_NAME_PROVIDER_VIDEO = new DisplayNameProviderImpl("Videos");
    IconProvider ICON_PROVIDER_VIDEO = new IconProviderImpl(IconsProvider.ICON.VIDEOS);    
    ActionsProvider ACTIONS_PROVIDER_VIDEO = new ActionsProviderImpl("Actions/OpenPKM/Video");      
}
