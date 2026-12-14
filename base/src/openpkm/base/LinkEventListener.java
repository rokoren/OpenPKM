/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.base;

/**
 *
 * @author Rok Koren
 */
public interface LinkEventListener extends SourceEventListener
{
    DisplayNameProvider DISPLAY_NAME_PROVIDER_LINK = new DisplayNameProviderImpl("Links");
    IconProvider ICON_PROVIDER_LINK = new IconProviderImpl(IconsProvider.ICON.LINKS);    
    ActionsProvider ACTIONS_PROVIDER_LINK = new ActionsProviderImpl("Actions/OpenPKM/Link");       
}
