/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.base;

/**
 *
 * @author Rok Koren
 */
public interface TaskEventListener extends SourceEventListener
{
    DisplayNameProvider DISPLAY_NAME_PROVIDER_TASK = new DisplayNameProviderImpl("Tasks");
    IconProvider ICON_PROVIDER_TASK = new IconProviderImpl(IconsProvider.ICON.TASK);    
    ActionsProvider ACTIONS_PROVIDER_TASK = new ActionsProviderImpl("Actions/OpenPKM/Task");       
}
