/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.base;

/**
 *
 * @author Rok Koren
 */
public interface BookEventListener extends SourceEventListener
{
    DisplayNameProvider DISPLAY_NAME_PROVIDER_BOOK = new DisplayNameProviderImpl("Books");
    IconProvider ICON_PROVIDER_BOOK = new IconProviderImpl(IconsProvider.ICON.BOOKS);    
    ActionsProvider ACTIONS_PROVIDER_BOOK = new ActionsProviderImpl("Actions/OpenPKM/Book");  
}
