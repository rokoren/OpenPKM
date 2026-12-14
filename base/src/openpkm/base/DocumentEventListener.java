/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.base;

/**
 *
 * @author Rok Koren
 */
public interface DocumentEventListener extends SourceEventListener
{
    DisplayNameProvider DISPLAY_NAME_PROVIDER_DOCUMENT = new DisplayNameProviderImpl("Documents");
    IconProvider ICON_PROVIDER_DOCUMENT = new IconProviderImpl(IconsProvider.ICON.DOCUMENTS);    
    ActionsProvider ACTIONS_PROVIDER_DOCUMENT = new ActionsProviderImpl("Actions/OpenPKM/Document");      
}
