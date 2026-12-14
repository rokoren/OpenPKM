/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.base;

/**
 *
 * @author Rok Koren
 */
public interface ReadLaterEventListener extends SourceEventListener
{
    DisplayNameProvider DISPLAY_NAME_PROVIDER_READ_LATER = new DisplayNameProviderImpl("Reading List");
    IconProvider ICON_PROVIDER_READ_LATER = new IconProviderImpl(IconsProvider.ICON.READ_LATER);    
    ActionsProvider ACTIONS_PROVIDER_READ_LATER = new ActionsProviderImpl("Actions/OpenPKM/ReadLater");     
}
