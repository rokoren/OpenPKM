/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.base;

/**
 *
 * @author Rok Koren
 */
public interface ArticleEventListener extends SourceEventListener
{
    DisplayNameProvider DISPLAY_NAME_PROVIDER_ARTICLE = new DisplayNameProviderImpl("Articles");
    IconProvider ICON_PROVIDER_ARTICLE = new IconProviderImpl(IconsProvider.ICON.ARTICLES);    
    ActionsProvider ACTIONS_PROVIDER_ARTICLE = new ActionsProviderImpl("Actions/OpenPKM/Article");    
}
