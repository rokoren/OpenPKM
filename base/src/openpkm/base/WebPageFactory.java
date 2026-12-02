/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.base;

import java.util.Properties;

/**
 *
 * @author Rok Koren
 */
public interface WebPageFactory extends SourceFactory<WebPage>
{    
    WebPage getWebPage(Properties props);                  
}
