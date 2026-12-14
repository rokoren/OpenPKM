/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.base;

/**
 *
 * @author Rok Koren
 */
public interface NoteEventListener extends SourceEventListener
{
    DisplayNameProvider DISPLAY_NAME_PROVIDER_NOTE = new DisplayNameProviderImpl("Notes");
    IconProvider ICON_PROVIDER_NOTE = new IconProviderImpl(IconsProvider.ICON.NOTES);    
    ActionsProvider ACTIONS_PROVIDER_NOTE = new ActionsProviderImpl("Actions/OpenPKM/Note,Actions/OpenPKM/Idea,Actions/OpenPKM/Task");     
}
