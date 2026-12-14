/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.base;

/**
 *
 * @author Rok Koren
 */
public interface ChannelEventListener extends SourceEventListener
{
    DisplayNameProvider DISPLAY_NAME_PROVIDER_CHANNEL = new DisplayNameProviderImpl("Channels");
    IconProvider ICON_PROVIDER_CHANNEL = new IconProviderImpl(IconsProvider.ICON.CHANNEL);    
    ActionsProvider ACTIONS_PROVIDER_CHANNEL = new ActionsProviderImpl("Actions/OpenPKM/Channel");       
}
